-- Identity 上下文：选课申请表，只允许本上下文读写 id_course_application（禁止其他上下文 JOIN / 外键引用）
CREATE TABLE id_course_application (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    applicant_user_id BIGINT       NOT NULL COMMENT '申请人用户id',
    course_id         BIGINT       NOT NULL COMMENT '申请课程id',
    status            VARCHAR(16)  NOT NULL COMMENT 'PENDING / APPROVED / REJECTED',
    reject_reason     VARCHAR(500) NULL COMMENT '驳回理由，审批通过时为 NULL',
    apply_time        DATETIME(6)  NOT NULL COMMENT '申请时间',
    operate_time      DATETIME(6)  NULL COMMENT '审批操作时间',
    PRIMARY KEY (id),
    KEY idx_course_application_course (course_id),
    KEY idx_course_application_user (applicant_user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;
