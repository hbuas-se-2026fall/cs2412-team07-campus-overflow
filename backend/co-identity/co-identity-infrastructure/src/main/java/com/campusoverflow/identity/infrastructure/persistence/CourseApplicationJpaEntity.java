package com.campusoverflow.identity.infrastructure.persistence;

import com.campusoverflow.identity.domain.CourseApplication;
import com.campusoverflow.identity.domain.CourseApplicationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "id_course_application")
public class CourseApplicationJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "applicant_user_id", nullable = false)
    private Long applicantUserId;

    @Column(name = "course_id", nullable = false)
    private Long courseId;

    @Column(nullable = false, length = 16)
    private String status;

    @Column(name = "reject_reason", length = 500)
    private String rejectReason;

    @Column(name = "apply_time", nullable = false)
    private Instant applyTime;

    @Column(name = "operate_time")
    private Instant operateTime;

    protected CourseApplicationJpaEntity() {
    }

    public CourseApplicationJpaEntity(CourseApplication application) {
        this.id = application.getId();
        this.applicantUserId = application.getApplicantUserId();
        this.courseId = application.getCourseId();
        this.status = application.getStatus().name();
        this.rejectReason = application.getRejectReason();
        this.applyTime = application.getApplyTime();
        this.operateTime = application.getOperateTime();
    }

    public CourseApplication toDomain() {
        return CourseApplication.reconstitute(
                id,
                applicantUserId,
                courseId,
                CourseApplicationStatus.valueOf(status),
                rejectReason,
                applyTime,
                operateTime
        );
    }

    public Long getId() { return id; }
    public Long getApplicantUserId() { return applicantUserId; }
    public Long getCourseId() { return courseId; }
    public String getStatus() { return status; }
    public String getRejectReason() { return rejectReason; }
    public Instant getApplyTime() { return applyTime; }
    public Instant getOperateTime() { return operateTime; }
}
