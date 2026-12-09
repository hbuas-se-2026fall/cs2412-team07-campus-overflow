package com.campusoverflow.qa.application.command;

import com.campusoverflow.identity.api.CourseSummary;
import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.qa.api.event.ContentDeletedEvent;
import com.campusoverflow.qa.api.event.QuestionEditedEvent;
import com.campusoverflow.qa.api.event.QuestionPostedEvent;
import com.campusoverflow.qa.application.port.ContentRenderer;
import com.campusoverflow.qa.application.port.QuestionListCache;
import com.campusoverflow.qa.domain.MarkdownBody;
import com.campusoverflow.qa.domain.Question;
import com.campusoverflow.qa.domain.QuestionRepository;
import com.campusoverflow.qa.domain.TagRepository;
import com.campusoverflow.qa.domain.Tags;
import com.campusoverflow.qa.domain.Title;
import com.campusoverflow.shared.audit.AuditTrail;
import com.campusoverflow.shared.domain.NotFoundException;
import com.campusoverflow.shared.event.IntegrationEventPublisher;
import com.campusoverflow.shared.security.Actor;
import com.campusoverflow.shared.security.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionCommandServiceTest {

    @Mock
    private QuestionRepository questions;
    @Mock
    private TagRepository tagRepository;
    @Mock
    private IdentityApi identity;
    @Mock
    private IntegrationEventPublisher events;
    @Mock
    private ContentRenderer renderer;
    @Mock
    private QuestionListCache listCache;
    @Mock
    private AuditTrail audit;
    @Mock
    private Clock clock;

    @InjectMocks
    private QuestionCommandService service;

    private final Instant now = Instant.parse("2026-10-26T10:00:00Z");
    private final Actor actor = new Actor(1001L, "提问学生", Role.STUDENT);

    @Test
    void post_courseExists_savesAndPublishesEvent() {
        List<String> tags = List.of("Java", "DDD");
        PostQuestionCommand cmd = new PostQuestionCommand(1L, "Java DDD 领域驱动怎么落地",
                "我想学习 DDD 领域驱动设计，请教实际项目里的分层与聚合划分实践方法。", tags);
        when(clock.instant()).thenReturn(now);
        when(identity.findCourse(1L))
                .thenReturn(Optional.of(new CourseSummary(1L, "CS101", "计算机基础", "2026秋", 999L)));
        when(questions.save(any(Question.class))).thenAnswer(a -> {
            Question q = a.getArgument(0);
            q.assignId(2001L);
            return q;
        });
        when(renderer.toPlainText(any(), org.mockito.ArgumentMatchers.anyInt())).thenReturn("纯文本摘要");

        long questionId = service.post(actor, cmd);

        assertEquals(2001L, questionId);
        verify(identity).findCourse(1L);
        verify(tagRepository).adjustUsage(List.of("java", "ddd"), 1);
        verify(events).publish(any(QuestionPostedEvent.class));
        verify(listCache).invalidateAll();
        verify(audit).record(any(), any(), any(), any(), any());
    }

    @Test
    void post_courseMissing_throwsNotFoundAndDoesNotSave() {
        PostQuestionCommand cmd = new PostQuestionCommand(999L, "一条指向不存在课程的问题标题",
                "这里是一段满足长度校验的问题正文，用来触发课程不存在的异常分支。", List.of("java"));
        when(clock.instant()).thenReturn(now);
        when(identity.findCourse(999L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.post(actor, cmd));

        assertEquals("ID-4002", ex.code());
        verify(questions, never()).save(any(Question.class));
        verify(events, never()).publish(any(QuestionPostedEvent.class));
    }

    @Test
    void post_courseIdNull_skipsCourseCheck() {
        PostQuestionCommand cmd = new PostQuestionCommand(null, "未关联课程的问题标题",
                "这里是一段满足长度校验的问题正文，courseId 为空时不做课程存在性校验。", List.of("java"));
        when(clock.instant()).thenReturn(now);
        when(questions.save(any(Question.class))).thenAnswer(a -> {
            Question q = a.getArgument(0);
            q.assignId(2002L);
            return q;
        });
        when(renderer.toPlainText(any(), org.mockito.ArgumentMatchers.anyInt())).thenReturn("纯文本摘要");

        long questionId = service.post(actor, cmd);

        assertEquals(2002L, questionId);
        verify(identity, never()).findCourse(anyLong());
    }

    private Question persistedQuestion(long authorId, Long courseId, List<String> tags) {
        Question q = Question.post(authorId, courseId,
                new Title("红黑树插入后如何判断旋转方向？"),
                MarkdownBody.ofQuestion("插入节点后出现连续红色节点，什么时候左旋、什么时候右旋？"),
                Tags.of(tags), now);
        q.assignId(2001L);
        return q;
    }

    @Test
    void edit_authorSuccess_publishesEventAndAdjustsTags() {
        Question q = persistedQuestion(actor.userId(), 1L, List.of("java"));
        EditQuestionCommand cmd = new EditQuestionCommand("更新后的问题标题内容",
                "这里是一段更新后满足长度校验的问题正文，用来触发编辑问题的事件与标签差集调整。", List.of("ddd"));
        when(clock.instant()).thenReturn(now);
        when(questions.findById(2001L)).thenReturn(Optional.of(q));
        when(questions.save(any(Question.class))).thenReturn(q);
        when(renderer.toPlainText(any(), org.mockito.ArgumentMatchers.anyInt())).thenReturn("纯文本摘要");

        service.edit(actor, 2001L, cmd);

        verify(events).publish(any(QuestionEditedEvent.class));
        verify(listCache).invalidateAll();
        verify(audit).record(any(), any(), any(), any(), any());
        verify(tagRepository).adjustUsage(List.of("java"), -1);
        verify(tagRepository).adjustUsage(List.of("ddd"), 1);
    }

    @Test
    void edit_notFound_throwsNotFoundAndDoesNotSave() {
        EditQuestionCommand cmd = new EditQuestionCommand("指向不存在问题的标题文本",
                "这里是一段满足长度校验的问题正文，用来触发问题不存在的异常分支。", List.of("java"));
        when(clock.instant()).thenReturn(now);
        when(questions.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.edit(actor, 999L, cmd));

        verify(questions, never()).save(any(Question.class));
        verify(events, never()).publish(any(QuestionEditedEvent.class));
    }

    @Test
    void delete_managerSuccess_publishesDeletedEvent() {
        Question q = persistedQuestion(actor.userId(), 1L, List.of("java"));
        when(clock.instant()).thenReturn(now);
        when(questions.findById(2001L)).thenReturn(Optional.of(q));
        when(identity.canManageCourse(actor.userId(), 1L)).thenReturn(true);
        when(questions.save(any(Question.class))).thenReturn(q);

        service.delete(actor, 2001L);

        verify(tagRepository).adjustUsage(List.of("java"), -1);
        verify(events).publish(any(ContentDeletedEvent.class));
        verify(listCache).invalidateAll();
        verify(audit).record(any(), any(), any(), any(), any());
    }

    @Test
    void delete_notFound_throwsNotFoundAndDoesNotSave() {
        when(clock.instant()).thenReturn(now);
        when(questions.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.delete(actor, 999L));

        verify(questions, never()).save(any(Question.class));
        verify(events, never()).publish(any(ContentDeletedEvent.class));
    }
}
