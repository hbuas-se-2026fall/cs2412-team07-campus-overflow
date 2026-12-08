package com.campusoverflow.reputation.application;

import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.identity.api.UserSummary;
import com.campusoverflow.qa.api.QaQueryApi;
import com.campusoverflow.qa.api.QuestionRef;
import com.campusoverflow.reputation.api.event.BountyAwardedEvent;
import com.campusoverflow.reputation.api.event.BountyClosedEvent;
import com.campusoverflow.reputation.api.event.BountyOpenedEvent;
import com.campusoverflow.reputation.domain.Bounty;
import com.campusoverflow.reputation.domain.BountyRepository;
import com.campusoverflow.reputation.domain.ReputationAccount;
import com.campusoverflow.reputation.domain.ReputationAccountRepository;
import com.campusoverflow.reputation.domain.ReputationReason;
import com.campusoverflow.shared.audit.AuditTrail;
import com.campusoverflow.shared.domain.NotFoundException;
import com.campusoverflow.shared.event.EventIds;
import com.campusoverflow.shared.event.IntegrationEventPublisher;
import com.campusoverflow.shared.security.Actor;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 用例：悬赏的发起、结算、到期退款。积分冻结与悬赏状态在同一事务中变更。 */
@Service
public class BountyService {

    /** 单次到期扫描的批量上限，避免定时任务一口气锁住整张表。 */
    private static final int EXPIRE_BATCH = 50;

    private final BountyRepository bounties;
    private final ReputationAccountRepository accounts;
    private final ReputationLedgerService ledgerService;
    private final QaQueryApi qa;
    private final IdentityApi identity;
    private final IntegrationEventPublisher events;
    private final AuditTrail audit;
    private final Clock clock;

    public BountyService(BountyRepository bounties, ReputationAccountRepository accounts,
                         ReputationLedgerService ledgerService, QaQueryApi qa, IdentityApi identity,
                         IntegrationEventPublisher events, AuditTrail audit, Clock clock) {
        this.bounties = bounties;
        this.accounts = accounts;
        this.ledgerService = ledgerService;
        this.qa = qa;
        this.identity = identity;
        this.events = events;
        this.audit = audit;
        this.clock = clock;
    }

    /**
     * 发起悬赏：校验课程管理权 → 冻结发起人的可用积分 → 落库 → 发布 BountyOpened。
     * 冻结失败（可用积分不足）时整个事务回滚，不会出现“悬赏已建但积分没冻住”的半成品。
     */
    @Transactional
    public long open(Actor actor, long questionId, int points, int days) {
        Instant now = clock.instant();
        QuestionRef question = qa.findQuestion(questionId)
                .orElseThrow(() -> new NotFoundException("REP-4001", "问题不存在 id=" + questionId));

        boolean managesCourse = identity.canManageCourse(actor.userId(), question.courseId());
        boolean questionOpen = !question.deleted() && question.acceptedAnswerId() == null;

        Bounty bounty = Bounty.open(questionId, questionOpen, actor, managesCourse, points, days, now);

        ReputationAccount sponsor = accounts.findByUserId(actor.userId())
                .orElseThrow(() -> new NotFoundException("REP-4002", "发起人的声誉账户不存在，请先完成开户"));
        sponsor.freezePoints(points);
        accounts.save(sponsor);

        Bounty saved = bounties.save(bounty);
        events.publish(new BountyOpenedEvent(EventIds.next(), now, saved.id(), questionId, actor.userId(),
                points, saved.expiresAt()));
        audit.record("BOUNTY_OPEN", actor.userId(), "BOUNTY", String.valueOf(saved.id()),
                "questionId=" + questionId + ", points=" + points + ", days=" + days);
        return saved.id();
    }

    /**
     * 由 AnswerAccepted 事件触发（在处理器事务内）。幂等：悬赏已结束则直接返回。
     * 发起人自己的回答被采纳时不能自吃悬赏，按“关闭并退款”处理。
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void settleOnAccept(long questionId, long answerId, long winnerId, String sourceEventId) {
        bounties.findOpenByQuestion(questionId).ifPresent(bounty -> {
            Instant now = clock.instant();
            ReputationAccount sponsor = accounts.findByUserId(bounty.sponsorId())
                    .orElseThrow(() -> new NotFoundException("REP-4002", "发起人的声誉账户不存在"));

            if (winnerId == bounty.sponsorId()) {
                closeAndRefund(bounty, sponsor, now);
                return;
            }

            bounty.award(answerId, winnerId, now);
            sponsor.spendFrozen(bounty.points());
            accounts.save(sponsor);
            Bounty saved = bounties.save(bounty);

            // 悬赏积分以“声誉”的形式转给获奖者，走统一记账（同时保证幂等与每日对账）
            ledgerService.record(winnerId, sourceEventId, ReputationReason.BOUNTY_AWARDED, bounty.points(),
                    "BOUNTY", saved.id());
            events.publish(new BountyAwardedEvent(EventIds.next(), now, saved.id(), questionId, bounty.sponsorId(),
                    winnerId, bounty.points()));
            audit.record("BOUNTY_AWARD", winnerId, "BOUNTY", String.valueOf(saved.id()),
                    "questionId=" + questionId + ", points=" + bounty.points());
        });
    }

    /** 到期未采纳的悬赏：关闭并退回冻结积分。由定时任务调用，返回本次处理的条数。 */
    @Transactional
    public int expireDue() {
        Instant now = clock.instant();
        List<Bounty> due = bounties.findDue(now, EXPIRE_BATCH);
        int closed = 0;
        for (Bounty bounty : due) {
            Optional<ReputationAccount> sponsor = accounts.findByUserId(bounty.sponsorId());
            if (sponsor.isEmpty()) {
                // 账户缺失属于数据异常：至少把悬赏关掉，避免它被反复扫到
                bounty.close(now);
                bounties.save(bounty);
            } else {
                closeAndRefund(bounty, sponsor.get(), now);
            }
            closed++;
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public Optional<BountyView> latest(long questionId) {
        return bounties.findLatestByQuestion(questionId).map(b -> new BountyView(
                b.id(), b.questionId(), b.sponsorId(),
                identity.findUser(b.sponsorId()).map(UserSummary::displayName).orElse("未知用户"),
                b.points(), b.status().name(), b.createdAt(), b.expiresAt(), b.winnerId(), b.answerId()));
    }

    /** 关闭悬赏并把冻结积分退回发起人的可用额度。两种终态都走这里，保证积分守恒。 */
    private void closeAndRefund(Bounty bounty, ReputationAccount sponsor, Instant now) {
        bounty.close(now);
        sponsor.refundFrozen(bounty.points());
        accounts.save(sponsor);
        Bounty saved = bounties.save(bounty);
        events.publish(new BountyClosedEvent(EventIds.next(), now, saved.id(), bounty.questionId(),
                bounty.sponsorId(), bounty.points()));
        audit.record("BOUNTY_CLOSE_REFUND", bounty.sponsorId(), "BOUNTY", String.valueOf(saved.id()),
                "questionId=" + bounty.questionId() + ", refunded=" + bounty.points());
    }
}
