package com.campusoverflow.qa.application.command;

import com.campusoverflow.qa.api.event.CommentPostedEvent;
import com.campusoverflow.qa.domain.Answer;
import com.campusoverflow.qa.domain.AnswerRepository;
import com.campusoverflow.qa.domain.Comment;
import com.campusoverflow.qa.domain.CommentRepository;
import com.campusoverflow.qa.domain.MarkdownBody;
import com.campusoverflow.qa.domain.Question;
import com.campusoverflow.qa.domain.QuestionRepository;
import com.campusoverflow.qa.domain.Tags;
import com.campusoverflow.qa.domain.TargetType;
import com.campusoverflow.qa.domain.Title;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository comments;
    @Mock
    private QuestionRepository questions;
    @Mock
    private AnswerRepository answers;
    @Mock
    private IntegrationEventPublisher events;
    @Mock
    private Clock clock;

    @InjectMocks
    private CommentService service;

    private final Instant now = Instant.parse("2026-10-26T10:00:00Z");
    private final Actor actor = new Actor(1001L, "评论学生", Role.STUDENT);

    private Question sampleQuestion() {
        Question q = Question.post(actor.userId(), 1L,
                new Title("这是一条用于评论测试的问题标题"),
                MarkdownBody.ofQuestion("这里是一段满足长度校验的问题正文，用来支撑评论用例的领域构造。"),
                Tags.of(List.of("java")), now);
        q.assignId(10L);
        return q;
    }

    private Answer sampleAnswer(Question question) {
        Answer a = Answer.submit(question, 2002L,
                MarkdownBody.ofAnswer("这里是一段满足回答长度校验的回答正文，用来支撑评论用例。"), now);
        a.assignId(20L);
        return a;
    }

    @Test
    void post_commentOnQuestion_success() {
        when(clock.instant()).thenReturn(now);
        when(questions.findById(10L)).thenReturn(Optional.of(sampleQuestion()));
        when(comments.save(any(Comment.class))).thenAnswer(a -> {
            Comment c = a.getArgument(0);
            c.assignId(30L);
            return c;
        });

        PostCommentCommand cmd = new PostCommentCommand(TargetType.QUESTION, 10L, null,
                "同意楼主的观点，再补充一点实践上的经验");
        long commentId = service.post(actor, cmd);

        assertEquals(30L, commentId);
        verify(events).publish(any(CommentPostedEvent.class));
    }

    @Test
    void post_commentOnAnswer_success() {
        Question question = sampleQuestion();
        Answer answer = sampleAnswer(question);
        when(clock.instant()).thenReturn(now);
        when(answers.findById(20L)).thenReturn(Optional.of(answer));
        when(comments.save(any(Comment.class))).thenAnswer(a -> {
            Comment c = a.getArgument(0);
            c.assignId(31L);
            return c;
        });

        PostCommentCommand cmd = new PostCommentCommand(TargetType.ANSWER, 20L, null,
                "这个回答讲得很清楚，我照着做已经跑通了");
        long commentId = service.post(actor, cmd);

        assertEquals(31L, commentId);
        verify(events).publish(any(CommentPostedEvent.class));
    }

    @Test
    void post_targetQuestionMissing_throwsNotFound() {
        when(clock.instant()).thenReturn(now);
        when(questions.findById(404L)).thenReturn(Optional.empty());

        PostCommentCommand cmd = new PostCommentCommand(TargetType.QUESTION, 404L, null, "评论内容");
        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.post(actor, cmd));

        assertEquals("QA‑4001", ex.code());
    }

    @Test
    void post_parentCommentMissing_throwsNotFound() {
        when(clock.instant()).thenReturn(now);
        when(questions.findById(10L)).thenReturn(Optional.of(sampleQuestion()));
        when(comments.findById(300L)).thenReturn(Optional.empty());

        PostCommentCommand cmd = new PostCommentCommand(TargetType.QUESTION, 10L, 300L, "回复父评论");
        NotFoundException ex = assertThrows(NotFoundException.class, () -> service.post(actor, cmd));

        assertEquals("QA‑4003", ex.code());
    }
}
