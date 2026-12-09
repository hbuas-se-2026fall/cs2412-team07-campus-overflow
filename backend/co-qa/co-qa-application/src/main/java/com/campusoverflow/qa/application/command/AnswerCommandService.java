package com.campusoverflow.qa.application.command;
import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.qa.api.event.AnswerAcceptedEvent;
import com.campusoverflow.qa.api.event.AnswerEndorsedEvent;
import com.campusoverflow.qa.api.event.AnswerSubmittedEvent;
import com.campusoverflow.qa.api.event.ContentDeletedEvent;
import com.campusoverflow.qa.application.port.QuestionListCache;
import com.campusoverflow.qa.domain.Answer;
import com.campusoverflow.qa.domain.AnswerRepository;
import com.campusoverflow.qa.domain.MarkdownBody;
import com.campusoverflow.qa.domain.Question;
import com.campusoverflow.qa.domain.QuestionRepository;
import com.campusoverflow.shared.audit.AuditTrail;
import com.campusoverflow.shared.domain.NotFoundException;
import com.campusoverflow.shared.event.EventIds;
import com.campusoverflow.shared.event.IntegrationEventPublisher;
import com.campusoverflow.shared.security.Actor;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** 用例：提交 / 编辑 / 删除回答，采纳最佳答案，教师认证。 */
@Service
public class AnswerCommandService {
    private final QuestionRepository questions;
    private final AnswerRepository answers;
    private final IdentityApi identity;
    private final IntegrationEventPublisher events;
    private final QuestionListCache listCache;
    private final AuditTrail audit;
    private final Clock clock;

    public AnswerCommandService(QuestionRepository questions,
                                AnswerRepository answers,
                                IdentityApi identity,
                                IntegrationEventPublisher events,
                                QuestionListCache listCache,
                                AuditTrail audit,
                                Clock clock) {
        this.questions = questions;
        this.answers = answers;
        this.identity = identity;
        this.events = events;
        this.listCache = listCache;
        this.audit = audit;
        this.clock = clock;
    }

    @Transactional
    public long submit(Actor actor, long questionId, String body) {
        Instant now = clock.instant();
        Question question = loadQuestion(questionId);
        MarkdownBody markdownBody = MarkdownBody.ofAnswer(body);
        Answer answer = Answer.submit(question, actor.userId(), markdownBody, now);
        Answer saved = answers.save(answer);
        questions.adjustAnswerCount(questionId, 1);
        audit.record("answer.submit", actor.userId(), "Answer", String.valueOf(saved.id()), "提交回答");

        events.publish(new AnswerSubmittedEvent(
                EventIds.next(),
                now,
                saved.id(),
                question.id(),
                saved.authorId(),
                question.authorId(),
                question.title().value()
        ));
        listCache.invalidateAll();
        return saved.id();
    }

    @Transactional
    public void edit(Actor actor, long answerId, String body) {
        Instant now = clock.instant();
        Answer answer = loadAnswer(answerId);
        Question question = loadQuestion(answer.questionId());
        boolean actorManagesCourse = identity.canManageCourse(actor.userId(), question.courseId());
        MarkdownBody newBody = MarkdownBody.ofAnswer(body);
        answer.edit(actor, actorManagesCourse, newBody, now);
        Answer saved = answers.save(answer);
        audit.record("answer.edit", actor.userId(), "Answer", String.valueOf(saved.id()), "编辑回答");
        listCache.invalidateAll();
    }

    @Transactional
    public void delete(Actor actor, long answerId) {
        Instant now = clock.instant();
        Answer answer = loadAnswer(answerId);
        Question question = loadQuestion(answer.questionId());
        boolean accepted = question.isAccepted(answerId);
        boolean actorManagesCourse = identity.canManageCourse(actor.userId(), question.courseId());
        answer.softDelete(actor, actorManagesCourse, accepted, now);
        Answer saved = answers.save(answer);
        questions.adjustAnswerCount(answer.questionId(), -1);
        audit.record("answer.delete", actor.userId(), "Answer", String.valueOf(saved.id()), "删除回答");

        events.publish(new ContentDeletedEvent(
                EventIds.next(),
                now,
                "ANSWER",
                saved.id(),
                saved.questionId()
        ));
        listCache.invalidateAll();
    }

    /** 采纳回答 */
    @Transactional
    public void accept(Actor actor, long questionId, long answerId) {
        Instant now = clock.instant();
        Question question = loadQuestion(questionId);
        Answer answer = loadAnswer(answerId);
        boolean actorManagesCourse = identity.canManageCourse(actor.userId(), question.courseId());
        question.accept(answer, actor, actorManagesCourse);
        questions.save(question);
        audit.record("ANSWER_ACCEPTED", actor.userId(), "Answer", String.valueOf(answerId), "采纳回答");

        events.publish(new AnswerAcceptedEvent(
                EventIds.next(),
                now,
                answer.id(),
                question.id(),
                answer.authorId(),
                question.authorId(),
                actor.userId(),
                question.title().value()
        ));
        listCache.invalidateAll();
    }

    @Transactional
    public void endorse(Actor actor, long answerId) {
        Instant now = clock.instant();
        Answer answer = loadAnswer(answerId);
        Question question = loadQuestion(answer.questionId());
        boolean actorManagesCourse = identity.canManageCourse(actor.userId(), question.courseId());
        answer.endorse(actor, actorManagesCourse, now);
        Answer saved = answers.save(answer);
        audit.record("answer.endorse", actor.userId(), "Answer", String.valueOf(saved.id()), "教师认证回答");

        events.publish(new AnswerEndorsedEvent(
                EventIds.next(),
                now,
                saved.id(),
                question.id(),
                saved.authorId(),
                actor.userId(),
                question.title().value()
        ));
        listCache.invalidateAll();
    }

    private Question loadQuestion(long id) {
        return questions.findById(id)
                .orElseThrow(() -> new NotFoundException("QA-4001", "问题不存在，id=" + id));
    }

    private Answer loadAnswer(long id) {
        return answers.findById(id)
                .orElseThrow(() -> new NotFoundException("QA-4002", "回答不存在，id=" + id));
    }
}
