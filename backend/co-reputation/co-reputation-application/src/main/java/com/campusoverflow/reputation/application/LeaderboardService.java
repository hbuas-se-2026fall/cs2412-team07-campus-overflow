package com.campusoverflow.reputation.application;

import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.identity.api.UserSummary;
import com.campusoverflow.reputation.api.event.ReputationChangedEvent;
import com.campusoverflow.reputation.domain.ReputationAccountRepository;
import com.campusoverflow.shared.event.ProcessedEventStore;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 排行榜：周/月/学期榜来自 Redis ZSET，总榜直接读账户表。 */
@Service
public class LeaderboardService {

    private final LeaderboardStore store;
    private final ReputationAccountRepository accounts;
    private final IdentityApi identity;
    private final ProcessedEventStore processed;
    private final Clock clock;

    public LeaderboardService(LeaderboardStore store, ReputationAccountRepository accounts, IdentityApi identity,
                              ProcessedEventStore processed, Clock clock) {
        this.store = store;
        this.accounts = accounts;
        this.identity = identity;
        this.processed = processed;
        this.clock = clock;
    }

    /**
     * 声誉变化 → 增量写入周/月/学期榜。消费端幂等：同一 eventId 重复投递直接跳过，
     * 否则 Redis 的 ZINCRBY 会把分数重复累加。
     */
    @EventListener
    @Transactional
    public void on(ReputationChangedEvent e) {
        if (!processed.markProcessed(e.eventId(), "reputation-leaderboard")) {
            return;
        }
        store.increment(e.userId(), e.delta(), e.occurredAt());
    }

    /**
     * 榜单：周/月/学期来自 Redis ZSET；总榜（ALL）直接读账户表当前声誉。
     * 昵称批量补齐，避免每人一次远程调用。
     */
    @Transactional(readOnly = true)
    public List<LeaderboardEntryView> top(LeaderboardPeriod period, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        List<LeaderboardStore.Entry> entries = period == LeaderboardPeriod.ALL
                ? totalFromAccounts(limit)
                : store.top(period, clock.instant(), limit);
        if (entries.isEmpty()) {
            return List.of();
        }
        Map<Long, UserSummary> users = identity.findUsers(entries.stream().map(LeaderboardStore.Entry::userId).toList());
        List<LeaderboardEntryView> views = new ArrayList<>(entries.size());
        int rank = 1;
        for (LeaderboardStore.Entry entry : entries) {
            UserSummary user = users.get(entry.userId());
            views.add(new LeaderboardEntryView(
                    rank++,
                    entry.userId(),
                    user == null ? "用户" + entry.userId() : user.displayName(),
                    user != null && user.verified(),
                    entry.score()));
        }
        return views;
    }

    private List<LeaderboardStore.Entry> totalFromAccounts(int limit) {
        return accounts.topByReputation(limit).stream()
                .map(a -> new LeaderboardStore.Entry(a.userId(), a.reputation()))
                .toList();
    }
}
