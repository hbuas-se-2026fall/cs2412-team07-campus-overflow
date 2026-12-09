package com.campusoverflow.qa.application;

import com.campusoverflow.qa.api.QuestionRef;
import com.campusoverflow.qa.domain.MarkdownBody;
import com.campusoverflow.qa.domain.Question;
import com.campusoverflow.qa.domain.QuestionRepository;
import com.campusoverflow.qa.domain.Tags;
import com.campusoverflow.qa.domain.Title;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QaQueryApiImplTest {

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private QaQueryApiImpl api;

    private Question sampleQuestion() {
        Title title = new Title("Spring Bean 生命周期是怎样的？");
        MarkdownBody body = MarkdownBody.ofQuestion("请问 Spring 容器中 Bean 的生命周期包含哪些阶段？");
        Tags tags = Tags.of(List.of("Spring", "后端"));
        Question question = Question.post(2L, 1L, title, body, tags, Instant.now());
        question.assignId(10L);
        return question;
    }

    @Test
    void findQuestion_found_mapsQuestionRef() {
        when(questionRepository.findById(10L)).thenReturn(Optional.of(sampleQuestion()));

        Optional<QuestionRef> ref = api.findQuestion(10L);

        assertTrue(ref.isPresent());
        QuestionRef q = ref.get();
        assertEquals(10L, q.id());
        assertEquals(2L, q.authorId());
        assertEquals(1L, q.courseId());
        assertEquals("Spring Bean 生命周期是怎样的？", q.title());
        assertFalse(q.deleted());
    }

    @Test
    void findQuestion_missing_returnsEmpty() {
        when(questionRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<QuestionRef> ref = api.findQuestion(99L);

        assertTrue(ref.isEmpty());
    }
}
