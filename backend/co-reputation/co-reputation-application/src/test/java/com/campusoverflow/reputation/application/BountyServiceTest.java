package com.campusoverflow.reputation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.qa.api.QaQueryApi;
import com.campusoverflow.qa.api.QuestionRef;
import com.campusoverflow.reputation.domain.Bounty;
import com.campusoverflow.reputation.domain.BountyRepository;
import com.campusoverflow.reputation.domain.BountyStatus;
import com.campusoverflow.reputation.domain.ReputationAccount;
import com.campusoverflow.reputation.domain.ReputationAccountRepository;
import com.campusoverflow.shared.audit.AuditTrail;
import com.campusoverflow.shared.domain.ForbiddenException;
import com.campusoverflow.shared.domain.NotFoundException;
import com.campusoverflow.shared.event.IntegrationEventPublisher;
import com.campusoverflow.shared.security.Actor;
import com.campusoverflow.shared.security.Role;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BountyServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-08T02:00:00Z");
    private static final long QUESTION_ID = 100L;
    private static final long TEACHER_ID = 9L;
    private static final long STUDENT_ID = 3L;

    private final Actor teacher = new Actor(TEACHER_ID, "王老师", Role.TEACHER);

    @Mock private BountyRepository bounties;
    @Mock private ReputationAccountRepository accounts;
    @Mock private ReputationLedgerService ledgerService;
    @Mock private QaQueryApi qa;
    @Mock private IdentityApi identity;
    @Mock private IntegrationEventPublisher events;
    @Mock private AuditTrail audit;

    private BountyService service;

    @BeforeEach
    void setUp() {
        service = new BountyService(bounties, accounts, ledgerService, qa, identity, events, audit,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("发起悬赏：冻结发起人积分，落库并发布 BountyOpened")
    void open_freezesSponsorPoints() {
        when(qa.findQuestion(QUESTION_ID)).thenReturn(Optional.of(
                new QuestionRef(QUESTION_ID, 1L, 777L, "红黑树为什么必须旋转？", null, false)));
        when(identity.canManageCourse(TEACHER_ID, 777L)).thenReturn(true);
        ReputationAccount sponsor = ReputationAccount.open(TEACHER_ID, 1000);
        when(accounts.findByUserId(TEACHER_ID)).thenReturn(Optional.of(sponsor));
        when(bounties.save(any(Bounty.class))).thenAnswer(inv -> {
            Bounty b = inv.getArgument(0);
            b.assignId(1L);
            return b;
        });

        long id = service.open(teacher, QUESTION_ID, 50, 7);

        assertThat(id).isEqualTo(1L);
        assertThat(sponsor.availablePoints()).isEqualTo(950);
        assertThat(sponsor.frozenPoints()).isEqualTo(50);
        verify(accounts).save(sponsor);
        verify(audit).record(anyString(), anyLong(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("非课程管理者不能发起悬赏，且不产生任何写操作")
    void open_rejectsNonManager() {
        when(identity.canManageCourse(STUDENT_ID, 777L)).thenReturn(false);
        when(qa.findQuestion(QUESTION_ID)).thenReturn(Optional.of(
                new QuestionRef(QUESTION_ID, 1L, 777L, "标题", null, false)));

        assertThatThrownBy(() -> service.open(new Actor(STUDENT_ID, "学生", Role.STUDENT), QUESTION_ID, 50, 7))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("管理者");

        verify(accounts, never()).save(any());
        verify(bounties, never()).save(any());
    }

    @Test
    @DisplayName("问题不存在时抛 NotFound")
    void open_questionMissing() {
        when(qa.findQuestion(QUESTION_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.open(teacher, QUESTION_ID, 50, 7))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("采纳后结算：悬赏转为 AWARDED，冻结积分转出，获奖者入账")
    void settleOnAccept_awardsAndTransfers() {
        Bounty bounty = Bounty.reconstitute(5L, QUESTION_ID, TEACHER_ID, 50, BountyStatus.OPEN,
                NOW.minus(Duration.ofDays(1)), NOW.plus(Duration.ofDays(6)), null, null, null);
        when(bounties.findOpenByQuestion(QUESTION_ID)).thenReturn(Optional.of(bounty));
        ReputationAccount sponsor = ReputationAccount.open(TEACHER_ID, 1000);
        sponsor.freezePoints(50);
        when(accounts.findByUserId(TEACHER_ID)).thenReturn(Optional.of(sponsor));
        when(bounties.save(any(Bounty.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(ledgerService.record(anyLong(), anyString(), any(), anyInt(), anyString(), anyLong()))
                .thenReturn(true);

        service.settleOnAccept(QUESTION_ID, 400L, STUDENT_ID, "evt-1");

        assertThat(bounty.status()).isEqualTo(BountyStatus.AWARDED);
        assertThat(bounty.winnerId()).isEqualTo(STUDENT_ID);
        assertThat(bounty.answerId()).isEqualTo(400L);
        assertThat(sponsor.frozenPoints()).isZero();
        assertThat(sponsor.availablePoints()).isEqualTo(950);
        verify(ledgerService).record(eq(STUDENT_ID), eq("evt-1"), any(), eq(50), anyString(), eq(5L));
    }

    @Test
    @DisplayName("发起人自己的回答被采纳：不自吃悬赏，关闭并全额退款")
    void settleOnAccept_sponsorWinsRefunds() {
        Bounty bounty = Bounty.reconstitute(5L, QUESTION_ID, TEACHER_ID, 50, BountyStatus.OPEN,
                NOW.minus(Duration.ofDays(1)), NOW.plus(Duration.ofDays(6)), null, null, null);
        when(bounties.findOpenByQuestion(QUESTION_ID)).thenReturn(Optional.of(bounty));
        ReputationAccount sponsor = ReputationAccount.open(TEACHER_ID, 1000);
        sponsor.freezePoints(50);
        when(accounts.findByUserId(TEACHER_ID)).thenReturn(Optional.of(sponsor));
        when(bounties.save(any(Bounty.class))).thenAnswer(inv -> inv.getArgument(0));

        service.settleOnAccept(QUESTION_ID, 401L, TEACHER_ID, "evt-2");

        assertThat(bounty.status()).isEqualTo(BountyStatus.EXPIRED);
        assertThat(sponsor.frozenPoints()).isZero();
        assertThat(sponsor.availablePoints()).isEqualTo(1000);
        verify(ledgerService, never()).record(anyLong(), anyString(), any(), anyInt(), anyString(), anyLong());
    }

    @Test
    @DisplayName("到期扫描：关闭悬赏并退回冻结积分，返回处理条数")
    void expireDue_refundsFrozenPoints() {
        Bounty bounty = Bounty.reconstitute(7L, QUESTION_ID, TEACHER_ID, 50, BountyStatus.OPEN,
                NOW.minus(Duration.ofDays(8)), NOW.minus(Duration.ofDays(1)), null, null, null);
        when(bounties.findDue(NOW, 50)).thenReturn(List.of(bounty));
        ReputationAccount sponsor = ReputationAccount.open(TEACHER_ID, 300);
        sponsor.freezePoints(50);
        when(accounts.findByUserId(TEACHER_ID)).thenReturn(Optional.of(sponsor));
        when(bounties.save(any(Bounty.class))).thenAnswer(inv -> inv.getArgument(0));

        int closed = service.expireDue();

        assertThat(closed).isEqualTo(1);
        assertThat(bounty.status()).isEqualTo(BountyStatus.EXPIRED);
        assertThat(sponsor.frozenPoints()).isZero();
        assertThat(sponsor.availablePoints()).isEqualTo(300);
        verify(accounts).save(sponsor);
    }

    @Test
    @DisplayName("latest 组装视图：带上发起人昵称与状态")
    void latest_buildsView() {
        Bounty bounty = Bounty.reconstitute(5L, QUESTION_ID, TEACHER_ID, 50, BountyStatus.OPEN,
                NOW, NOW.plus(Duration.ofDays(7)), null, null, null);
        when(bounties.findLatestByQuestion(QUESTION_ID)).thenReturn(Optional.of(bounty));
        lenient().when(identity.findUser(TEACHER_ID))
                .thenReturn(Optional.of(new com.campusoverflow.identity.api.UserSummary(TEACHER_ID, "王老师",
                        Role.TEACHER, true, "计算机学院")));

        Optional<BountyView> view = service.latest(QUESTION_ID);

        assertThat(view).isPresent();
        assertThat(view.get().sponsorName()).isEqualTo("王老师");
        assertThat(view.get().status()).isEqualTo("OPEN");
        assertThat(view.get().points()).isEqualTo(50);
    }
}
