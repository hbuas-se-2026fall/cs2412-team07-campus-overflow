package com.campusoverflow.reputation.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.identity.api.UserSummary;
import com.campusoverflow.reputation.domain.BadgeAward;
import com.campusoverflow.reputation.domain.BadgeRepository;
import com.campusoverflow.reputation.domain.BadgeType;
import com.campusoverflow.reputation.domain.LedgerEntry;
import com.campusoverflow.reputation.domain.LedgerRepository;
import com.campusoverflow.reputation.domain.ReputationAccount;
import com.campusoverflow.reputation.domain.ReputationAccountRepository;
import com.campusoverflow.reputation.domain.ReputationReason;
import com.campusoverflow.shared.domain.ForbiddenException;
import com.campusoverflow.shared.event.ProcessedEventStore;
import com.campusoverflow.shared.page.PageRequest;
import com.campusoverflow.shared.page.PageResult;
import com.campusoverflow.shared.security.Actor;
import com.campusoverflow.shared.security.Role;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReputationQueryAndLeaderboardTest {

    private static final Instant NOW = Instant.parse("2026-12-08T02:00:00Z");
    private static final long ME = 3L;
    private static final long OTHER = 7L;

    private final Actor me = new Actor(ME, "夏同学", Role.STUDENT);
    private final Actor stranger = new Actor(OTHER, "路人", Role.STUDENT);
    private final Actor admin = new Actor(99L, "管理员", Role.ADMIN);

    @Mock private ReputationAccountRepository accounts;
    @Mock private LedgerRepository ledger;
    @Mock private BadgeRepository badges;
    @Mock private IdentityApi identity;
    @Mock private LeaderboardStore store;
    @Mock private ProcessedEventStore processed;

    private ReputationQueryService query;
    private ReputationApiImpl api;
    private ReconciliationService reconciliation;
    private LeaderboardService leaderboard;

    @BeforeEach
    void setUp() {
        query = new ReputationQueryService(accounts, ledger, badges, identity);
        api = new ReputationApiImpl(accounts);
        reconciliation = new ReconciliationService(accounts, ledger);
        leaderboard = new LeaderboardService(store, accounts, identity, processed, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("档案：本人可见悬赏积分，他人只看声誉")
    void profile_hidesPointsFromStrangers() {
        ReputationAccount account = ReputationAccount.open(ME, 500);
        account.applyReputation(120);
        when(accounts.findByUserId(ME)).thenReturn(Optional.of(account));
        when(identity.findUser(ME)).thenReturn(Optional.of(new UserSummary(ME, "夏同学", Role.STUDENT, true, "计科")));
        when(badges.findByUser(ME)).thenReturn(List.of(new BadgeAward(ME, BadgeType.FIRST_ACCEPTED, NOW)));

        ReputationProfileView mine = query.profile(ME, me);
        assertThat(mine.reputation()).isEqualTo(120);
        assertThat(mine.availablePoints()).isEqualTo(500);
        assertThat(mine.frozenPoints()).isZero();
        assertThat(mine.badges()).hasSize(1);
        assertThat(mine.badges().get(0).code()).isEqualTo("FIRST_ACCEPTED");
        assertThat(mine.badges().get(0).name()).isEqualTo("初露锋芒");

        ReputationProfileView others = query.profile(ME, stranger);
        assertThat(others.reputation()).isEqualTo(120);
        assertThat(others.availablePoints()).isNull();
        assertThat(others.frozenPoints()).isNull();
    }

    @Test
    @DisplayName("流水：非本人且非管理员被拒，管理员可查")
    void ledger_enforcesVisibility() {
        assertThatThrownBy(() -> query.ledger(ME, stranger, new PageRequest(1, 20)))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("只能查看自己的");
        verify(ledger, never()).findByUser(anyLong(), any());

        when(ledger.findByUser(eq(ME), any())).thenReturn(new PageResult<>(
                List.of(LedgerEntry.of(ME, "evt-1", ReputationReason.ANSWER_ACCEPTED, 15, "ANSWER", 42L, NOW)),
                1, 1, 20));

        PageResult<LedgerEntryView> page = query.ledger(ME, admin, new PageRequest(1, 20));
        assertThat(page.items()).hasSize(1);
        assertThat(page.items().get(0).reasonLabel()).isEqualTo("回答被采纳");
        assertThat(page.items().get(0).delta()).isEqualTo(15);
    }

    @Test
    @DisplayName("API：单查缺省 0，批量按 ID 汇总")
    void api_summaryAndBatch() {
        when(accounts.findByUserId(404L)).thenReturn(Optional.empty());
        assertThat(api.summary(404L).reputation()).isZero();

        ReputationAccount a = ReputationAccount.open(ME, 0);
        a.applyReputation(30);
        ReputationAccount b = ReputationAccount.open(OTHER, 0);
        b.applyReputation(-2);
        when(accounts.findAllByUserId(anyCollection())).thenReturn(List.of(a, b));

        Map<Long, Integer> reputations = api.reputations(List.of(ME, OTHER, 404L));
        assertThat(reputations).containsEntry(ME, 30).containsEntry(OTHER, -2).doesNotContainKey(404L);
    }

    @Test
    @DisplayName("对账 FF-8：账户声誉与流水总和不等即为不一致")
    void reconcile_findsMismatch() {
        ReputationAccount ok = ReputationAccount.open(ME, 0);
        ok.applyReputation(15);
        ReputationAccount broken = ReputationAccount.open(OTHER, 0);
        broken.applyReputation(50);
        when(accounts.findAll()).thenReturn(List.of(ok, broken));
        when(ledger.sumByUser()).thenReturn(Map.of(ME, 15L, OTHER, 20L));

        List<ReconciliationService.Mismatch> mismatches = reconciliation.reconcile();

        assertThat(mismatches).hasSize(1);
        assertThat(mismatches.get(0).userId()).isEqualTo(OTHER);
        assertThat(mismatches.get(0).accountReputation()).isEqualTo(50);
        assertThat(mismatches.get(0).ledgerSum()).isEqualTo(20L);
    }

    @Test
    @DisplayName("排行榜：总榜读账户表并补齐昵称，重复事件不重复加分")
    void leaderboard_totalAndIdempotency() {
        ReputationAccount top1 = ReputationAccount.open(ME, 0);
        top1.applyReputation(300);
        when(accounts.topByReputation(3)).thenReturn(List.of(top1));
        when(identity.findUsers(anyCollection()))
                .thenReturn(Map.of(ME, new UserSummary(ME, "夏同学", Role.STUDENT, true, "计科")));

        List<LeaderboardEntryView> top = leaderboard.top(LeaderboardPeriod.ALL, 3);
        assertThat(top).hasSize(1);
        assertThat(top.get(0).rank()).isEqualTo(1);
        assertThat(top.get(0).displayName()).isEqualTo("夏同学");
        assertThat(top.get(0).verified()).isTrue();
        assertThat(top.get(0).score()).isEqualTo(300);

        when(processed.markProcessed("evt-9", "reputation-leaderboard")).thenReturn(false);
        leaderboard.on(new com.campusoverflow.reputation.api.event.ReputationChangedEvent("evt-9", NOW, ME, 10, 310,
                "ANSWER_ACCEPTED"));
        verify(store, never()).increment(anyLong(), anyInt(), any());
    }

    @Test
    @DisplayName("排行榜：周榜走 Redis，首次消费才写入")
    void leaderboard_weekFromStore() {
        when(store.top(eq(LeaderboardPeriod.WEEK), any(), eq(2)))
                .thenReturn(List.of(new LeaderboardStore.Entry(ME, 88)));
        when(identity.findUsers(anyCollection()))
                .thenReturn(Map.of(ME, new UserSummary(ME, "夏同学", Role.STUDENT, false, "计科")));

        List<LeaderboardEntryView> top = leaderboard.top(LeaderboardPeriod.WEEK, 2);
        assertThat(top).hasSize(1);
        assertThat(top.get(0).score()).isEqualTo(88);
        assertThat(top.get(0).verified()).isFalse();

        when(processed.markProcessed("evt-10", "reputation-leaderboard")).thenReturn(true);
        leaderboard.on(new com.campusoverflow.reputation.api.event.ReputationChangedEvent("evt-10", NOW, ME, 10, 98,
                "ANSWER_ACCEPTED"));
        verify(store).increment(ME, 10, NOW);
    }
}
