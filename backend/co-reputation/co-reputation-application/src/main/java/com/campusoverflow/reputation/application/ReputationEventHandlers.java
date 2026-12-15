package com.campusoverflow.reputation.application;

import com.campusoverflow.identity.api.event.UserRegisteredEvent;
import com.campusoverflow.qa.api.event.AnswerAcceptedEvent;
import com.campusoverflow.qa.api.event.AnswerEndorsedEvent;
import com.campusoverflow.qa.api.event.AnswerSubmittedEvent;
import com.campusoverflow.qa.api.event.VoteCastEvent;
import com.campusoverflow.reputation.domain.BadgePolicy;
import com.campusoverflow.reputation.domain.BadgeType;
import com.campusoverflow.reputation.domain.LedgerRepository;
import com.campusoverflow.reputation.domain.ReputationAccount;
import com.campusoverflow.reputation.domain.ReputationAccountRepository;
import com.campusoverflow.reputation.domain.ReputationReason;
import com.campusoverflow.reputation.domain.ReputationRulebook;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 订阅上游上下文的集成事件（由 OutboxRelay 在事务提交后投递，至少一次语义）。
 * 每个处理器运行在自己的事务中，并通过账本唯一键 / 徽章存在性检查实现幂等。
 */
@Component
public class ReputationEventHandlers {

    private final ReputationAccountRepository accounts;
    private final LedgerRepository ledger;
    private final ReputationLedgerService ledgerService;
    private final BadgeService badges;
    private final BountyService bounties;
    private final Clock clock;

    public ReputationEventHandlers(ReputationAccountRepository accounts, LedgerRepository ledger,
                                   ReputationLedgerService ledgerService, BadgeService badges,
                                   BountyService bounties, Clock clock) {
        this.accounts = accounts;
        this.ledger = ledger;
        this.ledgerService = ledgerService;
        this.badges = badges;
        this.bounties = bounties;
        this.clock = clock;
    }

    /** 新用户注册：开立声誉账户，初始悬赏积分按角色发放（教师 1000，其他 0）。 */
    @EventListener
    @Transactional
    public void on(UserRegisteredEvent e) {
        long userId = e.userId();
        if (accounts.findByUserId(userId).isPresent()) {
            return; // 重复投递，账户已存在
        }
        accounts.save(ReputationAccount.open(userId, ReputationRulebook.initialPoints(e.role())));
    }

    /** 场景 R-2 的异步后半段：采纳 → 回答者 +15 → 徽章 → 悬赏结算。 */
    @EventListener
    @Transactional
    public void on(AnswerAcceptedEvent e) {
        int delta = ReputationRulebook.acceptedDelta(e.answerAuthorId(), e.questionAuthorId());
        if (ledgerService.record(e.answerAuthorId(), e.eventId(), ReputationReason.ANSWER_ACCEPTED, delta,
                "ANSWER", e.answerId())) {
            int acceptedTotal = (int) ledger.countByUserAndReason(e.answerAuthorId(),
                    ReputationReason.ANSWER_ACCEPTED);
            BadgePolicy.forAcceptedCount(acceptedTotal)
                    .forEach(type -> badges.grant(e.answerAuthorId(), type));
        }
        // 该问题若挂着未结算的悬赏，则在同一事务内结算或关闭退款（已结束则自动跳过）
        bounties.settleOnAccept(e.questionId(), e.answerId(), e.answerAuthorId(), e.eventId());
    }

    /** 投票：按“新效果 − 旧效果”算增量，正向增量受每日上限约束，负向不受限。 */
    @EventListener
    @Transactional
    public void on(VoteCastEvent e) {
        int rawDelta = ReputationRulebook.voteDelta(e.oldValue(), e.newValue());
        if (rawDelta == 0) {
            return; // 改投后效果相同，不产生流水
        }
        ReputationReason reason = "ANSWER".equalsIgnoreCase(e.targetType())
                ? ReputationReason.ANSWER_VOTE : ReputationReason.QUESTION_VOTE;
        int positiveToday = ledger.sumPositiveVoteDeltaSince(e.targetAuthorId(), startOfUtcDay());
        int delta = ReputationRulebook.applyDailyCap(rawDelta, positiveToday);
        if (delta == 0) {
            return; // 已达每日上限
        }
        ledgerService.record(e.targetAuthorId(), e.eventId(), reason, delta, e.targetType(), e.targetId());
    }

    /** 提交回答：规则手册未定义声誉加分，只授予“初来乍到”徽章（幂等）。 */
    @EventListener
    @Transactional
    public void on(AnswerSubmittedEvent e) {
        badges.grant(e.answerAuthorId(), BadgeType.FIRST_ANSWER);
    }

    /** 教师认证回答：规则手册未定义声誉加分，只授予“名师认可”徽章（幂等）。 */
    @EventListener
    @Transactional
    public void on(AnswerEndorsedEvent e) {
        badges.grant(e.answerAuthorId(), BadgeType.TEACHER_ENDORSED);
    }

    /** 每日上限按 UTC 自然日计算，与规则手册的口径保持一致。 */
    private Instant startOfUtcDay() {
        return LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC)
                .atStartOfDay()
                .toInstant(ZoneOffset.UTC);
    }
}
