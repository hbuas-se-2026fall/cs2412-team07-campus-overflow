package com.campusoverflow.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.campusoverflow.shared.domain.BusinessRuleException;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 选课申请聚合（S1 增量扩展）的领域行为测试。
 * 只断言异常类型与状态迁移，不断言错误码字面量——错误码编码问题见 A 的处理，避免把 U+2011 写死进测试。
 */
class CourseApplicationTest {

    private static final Instant APPLY_AT = Instant.parse("2026-12-09T02:00:00Z");
    private static final Instant OPERATE_AT = Instant.parse("2026-12-09T03:00:00Z");

    @Test
    @DisplayName("发起申请：初始为待审批，申请人/课程/时间落库")
    void create_startsPending() {
        CourseApplication application = CourseApplication.create(11L, 7L, APPLY_AT);

        assertThat(application.getId()).isNull();
        assertThat(application.getApplicantUserId()).isEqualTo(11L);
        assertThat(application.getCourseId()).isEqualTo(7L);
        assertThat(application.getStatus()).isEqualTo(CourseApplicationStatus.PENDING);
        assertThat(application.getRejectReason()).isNull();
        assertThat(application.getApplyTime()).isEqualTo(APPLY_AT);
        assertThat(application.getOperateTime()).isEqualTo(APPLY_AT);
    }

    @Test
    @DisplayName("发起申请：申请人与课程不能为空")
    void create_rejectsNullKeys() {
        assertThatThrownBy(() -> CourseApplication.create(null, 7L, APPLY_AT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("申请人ID");

        assertThatThrownBy(() -> CourseApplication.create(11L, null, APPLY_AT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("课程ID");
    }

    @Test
    @DisplayName("审批通过：状态迁移为 APPROVED，清空驳回理由并记录操作时间")
    void approve_movesToApproved() {
        CourseApplication application = CourseApplication.create(11L, 7L, APPLY_AT);

        application.approve(OPERATE_AT);

        assertThat(application.getStatus()).isEqualTo(CourseApplicationStatus.APPROVED);
        assertThat(application.getRejectReason()).isNull();
        assertThat(application.getOperateTime()).isEqualTo(OPERATE_AT);
        assertThat(application.getApplyTime()).isEqualTo(APPLY_AT);
    }

    @Test
    @DisplayName("驳回：必须带理由，状态迁移为 REJECTED 并保留理由")
    void reject_requiresReason() {
        CourseApplication application = CourseApplication.create(11L, 7L, APPLY_AT);

        assertThatThrownBy(() -> application.reject("  ", OPERATE_AT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("驳回理由");
        assertThatThrownBy(() -> application.reject(null, OPERATE_AT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("驳回理由");
        assertThat(application.getStatus()).isEqualTo(CourseApplicationStatus.PENDING);

        application.reject("课程已满", OPERATE_AT);
        assertThat(application.getStatus()).isEqualTo(CourseApplicationStatus.REJECTED);
        assertThat(application.getRejectReason()).isEqualTo("课程已满");
        assertThat(application.getOperateTime()).isEqualTo(OPERATE_AT);
    }

    @Test
    @DisplayName("终态不可再审批：已通过/已驳回的申请重复操作被拦截")
    void guard_terminalStateCannotOperateAgain() {
        CourseApplication approved = CourseApplication.create(11L, 7L, APPLY_AT);
        approved.approve(OPERATE_AT);
        assertThatThrownBy(() -> approved.reject("重复操作", OPERATE_AT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("待审批");
        assertThatThrownBy(() -> approved.approve(OPERATE_AT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("待审批");

        CourseApplication rejected = CourseApplication.create(12L, 7L, APPLY_AT);
        rejected.reject("资料不全", OPERATE_AT);
        assertThatThrownBy(() -> rejected.approve(OPERATE_AT))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("待审批");

        assertThat(approved.getStatus()).isEqualTo(CourseApplicationStatus.APPROVED);
        assertThat(rejected.getStatus()).isEqualTo(CourseApplicationStatus.REJECTED);
    }
}
