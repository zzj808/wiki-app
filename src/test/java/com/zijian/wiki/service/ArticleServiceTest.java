/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.service;

import com.zijian.wiki.model.Article;
import com.zijian.wiki.model.Category;
import com.zijian.wiki.repository.ArticleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for ArticleService: the creation date handling, the preview text and
 * the limit used by the home page.
 */
@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    @Mock
    private ArticleRepository articleRepository;

    private ArticleService articleService;

    @BeforeEach
    void setUp() {
        articleService = new ArticleService(articleRepository);
    }

    private Article article(String content, LocalDate date) {
        Article a = new Article();
        a.setTitle("A test article");
        a.setContent(content);
        a.setCreatedDate(date);
        a.setCategory(new Category("History", "Past events"));
        return a;
    }

    @Test
    @DisplayName("A new article gets today's date when no date is set")
    void newArticleGetsTodayDate() {
        Article input = article("Some long enough content for the article body.", null);
        when(articleRepository.save(input)).thenReturn(input);

        Article saved = articleService.save(input);

        assertNotNull(saved.getCreatedDate());
        assertEquals(LocalDate.now(), saved.getCreatedDate());
    }

    @Test
    @DisplayName("An edited article keeps its original creation date")
    void editKeepsOriginalDate() {
        LocalDate original = LocalDate.of(2023, 3, 20);
        Article input = article("Edited content that is long enough to be valid.", original);
        when(articleRepository.save(input)).thenReturn(input);

        Article saved = articleService.save(input);

        assertEquals(original, saved.getCreatedDate());
    }

    @Test
    @DisplayName("findRecent returns no more than the requested number of articles")
    void recentListIsLimited() {
        when(articleRepository.findAllByOrderByCreatedDateDesc()).thenReturn(List.of(
                article("first article content, long enough", LocalDate.of(2023, 5, 1)),
                article("second article content, long enough", LocalDate.of(2023, 4, 1)),
                article("third article content, long enough", LocalDate.of(2023, 3, 1))));

        List<Article> recent = articleService.findRecent(2);

        assertEquals(2, recent.size());
        verify(articleRepository).findAllByOrderByCreatedDateDesc();
    }

    @Test
    @DisplayName("The preview is cut at 150 characters for long content")
    void previewIsTruncated() {
        String longText = "x".repeat(400);
        Article a = article(longText, LocalDate.now());

        assertEquals(150, a.getPreview().length());
        assertTrue(longText.startsWith(a.getPreview()));
    }

    @Test
    @DisplayName("Deleting an article calls the repository")
    void deleteCallsRepository() {
        articleService.deleteById(5L);

        ArgumentCaptor<Long> captor = ArgumentCaptor.forClass(Long.class);
        verify(articleRepository).deleteById(captor.capture());
        assertEquals(5L, captor.getValue());
    }
}
