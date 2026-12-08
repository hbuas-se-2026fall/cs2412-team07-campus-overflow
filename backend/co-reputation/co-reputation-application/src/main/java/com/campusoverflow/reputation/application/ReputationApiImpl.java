package com.campusoverflow.reputation.application;

import com.campusoverflow.reputation.api.ReputationApi;
import com.campusoverflow.reputation.api.ReputationSummary;
import com.campusoverflow.reputation.domain.ReputationAccount;
import com.campusoverflow.reputation.domain.ReputationAccountRepository;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReputationApiImpl implements ReputationApi {

    private final ReputationAccountRepository accounts;

    public ReputationApiImpl(ReputationAccountRepository accounts) {
        this.accounts = accounts;
    }

    /** 单个用户的声誉；账户尚未开户时按 0 返回，调用方不必处理空值。 */
    @Override
    public ReputationSummary summary(long userId) {
        return accounts.findByUserId(userId)
                .map(a -> new ReputationSummary(userId, a.reputation()))
                .orElseGet(() -> new ReputationSummary(userId, 0));
    }

    /** 批量查询声誉，避免调用方 N+1；查不到的 ID 不出现在结果中。 */
    @Override
    public Map<Long, Integer> reputations(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return accounts.findAllByUserId(userIds).stream()
                .collect(Collectors.toMap(ReputationAccount::userId, ReputationAccount::reputation,
                        (left, right) -> left));
    }
}
