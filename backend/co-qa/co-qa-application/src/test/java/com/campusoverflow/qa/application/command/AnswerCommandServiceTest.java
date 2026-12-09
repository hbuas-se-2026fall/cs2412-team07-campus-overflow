package com.campusoverflow.qa.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.campusoverflow.qa.api.event.AnswerEndorsedEvent;
import com.campusoverflow.qa.api.event.ContentDeletedEvent;
import com.campusoverflow.qa.application.fake.QaTestFixtures.CountingCache;
import com.campusoverflow.qa.application.fake.QaTestFixtures.InMemoryAnswers;
import com.campusoverflow.qa.application.fake.QaTestFixtures.InMemoryQuestions;
import com.campusoverflow.qa.application.fake.QaTestFixtures.RecordingAudit;
import com.campusoverflow.qa.application.fake.QaTestFixtures.RecordingEvents;
import com.campusoverflow.qa.application.fake.QaTestFixtures.StubIdentity;
import com.campusoverflow.qa.domain.Answer;
import com.campusoverflow.qa.domain.MarkdownBody;
import com.campusoverflow.qa.domain.Question;
import com.campusoverflow.qa.domain.Tags;
import com.campusoverflow.qa.domain.Title;
import com.campusoverflow.shared.domain.ForbiddenException;
import com.campusoverflow.shared.domain.NotFoundException;
import com.campusoverflow.shared.security.Actor;
import com.campusoverflow.shared.security.Role;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** 应用服务用例测试：验证回答编辑 / 删除 / 教师认证的编排逻辑（权限入口、计数、事件、缓存、审计）。 */
class AnswerCommandServiceTest {

    private static final Instant NOW = Instant.parse("2026-10-08T06:00:00Z");
    private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

    private final InMemoryQuestions questions = new InMemoryQuestions();
    private final InMemoryAnswers answers = new InMemoryAnswers();
    private final RecordingEvents events = new RecordingEvents();
    private final CountingCache cache = new CountingCache();
    private final RecordingAudit audit = new RecordingAudit();
    private final StubIdentity identity = new StubIdentity()
            .withUser(1, "小明", Role.STUDENT)
            .withUser(2, "小红", Role.STUDENT)
            .withUser(9, "王老师", Role.TEACHER)
            .withCourseManager(9);

    private final Actor ming = new Actor(1, "小明", Role.STUDENT);
    private final Actor hong = new Actor(2, "小红", Role.STUDENT);
    private final Actor teacher = new Actor(9, "王老师", Role.TEACHER);

    private AnswerCommandService service;
    private long questionId;

    @BeforeEach
    void setUp() {
        service = new AnswerCommandService(questions, answers, identity, events, cache, audit, clock);
        Question q = questions.save(Question.post(ming.userId(), 100L,
                new Title("红黑树插入后为什么必须旋转？"),
                MarkdownBody.ofQuestion("变色为什么不够？希望有直观解释，最好能给出一个反例。"),
                Tags.of(List.of("数据结构", "红黑树")), NOW));
        questionId = q.id();
    }

    private long submitAnswer(Actor author) {
        return service.submit(author, questionId, "关键在于黑高这个不变量，仅靠变色无法调整。");
    }

    @Test
    void edit_authorSuccess_updatesBodyAndInvalidatesCache() {
        long answerId = submitAnswer(ming);
        int invalidationsBefore = cache.invalidations;

        service.edit(ming, answerId, "补充：红高才是不变量，变色无法恢复黑高。");

        Answer saved = answers.findById(answerId).orElseThrow();
        assertThat(saved.body().value()).contains("红高");
        assertThat(audit.actions).contains("answer.edit");
        assertThat(cache.invalidations).isEqualTo(invalidationsBefore + 1);
    }

    @Test
    void edit_forbiddenForNonAuthorWithoutManagerRole() {
        long answerId = submitAnswer(ming);

        assertThatThrownBy(() -> service.edit(hong, answerId, "他人尝试编辑回答的正文内容。"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void delete_authorSuccess_publishesDeletedEventAndSoftDeletes() {
        long answerId = submitAnswer(ming);
        int invalidationsBefore = cache.invalidations;

        service.delete(ming, answerId);

        Answer saved = answers.findById(answerId).orElseThrow();
        assertThat(saved.isDeleted()).isTrue();
        assertThat(events.ofType(ContentDeletedEvent.class)).hasSize(1);
        assertThat(audit.actions).contains("answer.delete");
        assertThat(cache.invalidations).isEqualTo(invalidationsBefore + 1);
    }

    @Test
    void delete_notFound_throwsNotFound() {
        assertThatThrownBy(() -> service.delete(ming, 999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void endorse_managerSuccess_recordsEndorsementAndPublishesEvent() {
        long answerId = submitAnswer(ming);
        int invalidationsBefore = cache.invalidations;

        service.endorse(teacher, answerId);

        Answer saved = answers.findById(answerId).orElseThrow();
        assertThat(saved.endorsedBy()).isEqualTo(teacher.userId());
        assertThat(events.ofType(AnswerEndorsedEvent.class)).hasSize(1);
        assertThat(audit.actions).contains("answer.endorse");
        assertThat(cache.invalidations).isEqualTo(invalidationsBefore + 1);
    }

    @Test
    void endorse_forbiddenForNonManager() {
        long answerId = submitAnswer(ming);

        assertThatThrownBy(() -> service.endorse(hong, answerId))
                .isInstanceOf(ForbiddenException.class);
    }
}
