package com.campusoverflow.qa.application.query;

import com.campusoverflow.identity.api.IdentityApi;
import com.campusoverflow.identity.api.UserSummary;
import com.campusoverflow.qa.application.port.ContentRenderer;
import com.campusoverflow.qa.application.port.QaReadModel;
import com.campusoverflow.qa.application.port.QuestionListCache;
import com.campusoverflow.shared.domain.NotFoundException;
import com.campusoverflow.shared.page.PageRequest;
import com.campusoverflow.shared.page.PageResult;
import com.campusoverflow.shared.security.Actor;
import com.campusoverflow.shared.security.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionQueryServiceTest {

    @Mock
    private QaReadModel readModel;
    @Mock
    private IdentityApi identity;
    @Mock
    private ContentRenderer renderer;
    @Mock
    private QuestionListCache cache;

    @InjectMocks
    private QuestionQueryService service;

    private final PageRequest page = new PageRequest(1, 10);
    private final Instant now = Instant.now();

    private QuestionRow sampleRow() {
        return new QuestionRow(10L, 2L, 1L, "标题", "正文", List.of("Java"),
                null, 3, 2, 10, now, now);
    }

    private UserSummary sampleAuthor() {
        return new UserSummary(2L, "作者", Role.STUDENT, true, "计算机工程学院");
    }

    @Test
    void list_cacheHit_returnsCachedWithoutReadModel() {
        QuestionSummaryView cached = new QuestionSummaryView(10L, "标题", "摘要", List.of("Java"),
                1L, new AuthorView(2L, "作者", "STUDENT", true), 3, 2, 10, false, now);
        when(cache.get(1L, page)).thenReturn(Optional.of(new PageResult<>(List.of(cached), 1, 1, 10)));

        PageResult<QuestionSummaryView> result = service.list(1L, page);

        assertEquals(10L, result.items().get(0).id());
        verify(readModel, never()).listQuestions(any(), any());
    }

    @Test
    void list_cacheMiss_mapsRowsAndWritesCache() {
        when(cache.get(1L, page)).thenReturn(Optional.empty());
        when(readModel.listQuestions(1L, page)).thenReturn(new PageResult<>(List.of(sampleRow()), 1, 1, 10));
        when(identity.findUsers(anyCollection())).thenReturn(Map.of(2L, sampleAuthor()));
        when(renderer.toPlainText("正文", 160)).thenReturn("摘要");

        PageResult<QuestionSummaryView> result = service.list(1L, page);

        assertEquals(1, result.items().size());
        QuestionSummaryView view = result.items().get(0);
        assertEquals(10L, view.id());
        assertEquals("标题", view.title());
        assertEquals("摘要", view.excerpt());
        assertEquals(2L, view.author().id());
        assertFalse(view.accepted());
        verify(cache).put(eq(1L), eq(page), any(PageResult.class));
    }

    @Test
    void list_emptyRows_writesEmptyCache() {
        when(cache.get(1L, page)).thenReturn(Optional.empty());
        when(readModel.listQuestions(1L, page)).thenReturn(PageResult.empty(1, 10));

        PageResult<QuestionSummaryView> result = service.list(1L, page);

        assertTrue(result.items().isEmpty());
        verify(cache).put(eq(1L), eq(page), any(PageResult.class));
    }

    @Test
    void detail_questionMissing_throwsNotFound() {
        when(readModel.findQuestion(404L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class,
                () -> service.detail(404L, null));

        assertEquals("QA-4001", ex.code());
    }

    @Test
    void detail_anonymousActor_hasNoPermissions() {
        when(readModel.findQuestion(10L)).thenReturn(Optional.of(sampleRow()));
        when(readModel.findAnswers(10L)).thenReturn(List.of());
        when(readModel.findComments(10L)).thenReturn(List.of());
        when(identity.findUsers(anyCollection())).thenReturn(Map.of(2L, sampleAuthor()));
        when(renderer.toSafeHtml("正文")).thenReturn("<p>正文</p>");

        QuestionDetailView detail = service.detail(10L, null);

        assertEquals(10L, detail.id());
        assertFalse(detail.permissions().canEdit());
        assertFalse(detail.permissions().canAccept());
        assertFalse(detail.permissions().canManage());
    }

    @Test
    void detail_owner_canEditAndAccept() {
        Actor owner = new Actor(2L, "作者", Role.STUDENT);
        when(readModel.findQuestion(10L)).thenReturn(Optional.of(sampleRow()));
        when(readModel.findAnswers(10L)).thenReturn(List.of());
        when(readModel.findComments(10L)).thenReturn(List.of());
        when(readModel.findMyVotes(eq(2L), eq(10L), anyCollection())).thenReturn(Map.of());
        when(identity.findUsers(anyCollection())).thenReturn(Map.of(2L, sampleAuthor()));
        when(renderer.toSafeHtml("正文")).thenReturn("<p>正文</p>");

        QuestionDetailView detail = service.detail(10L, owner);

        assertTrue(detail.permissions().canEdit());
        assertTrue(detail.permissions().canAccept());
        assertFalse(detail.permissions().canManage());
    }

    @Test
    void popularTags_delegatesToReadModel() {
        List<TagView> tags = List.of(new TagView("Java", 5));
        when(readModel.popularTags(10)).thenReturn(tags);

        assertEquals(tags, service.popularTags(10));
    }
}
