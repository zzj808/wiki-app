/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.service;

import com.zijian.wiki.model.Article;
import com.zijian.wiki.repository.ArticleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for articles. It keeps the date handling and the "newest first"
 * ordering rules out of the controller.
 */
@Service
public class ArticleService {

    private final ArticleRepository articleRepository;

    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    /** All articles, newest created date first. */
    public List<Article> findAll() {
        return articleRepository.findAllByOrderByCreatedDateDesc();
    }

    /** The newest articles only, used for the preview list on the home page. */
    public List<Article> findRecent(int limit) {
        List<Article> all = findAll();
        return all.size() <= limit ? all : all.subList(0, limit);
    }

    public List<Article> findByCategory(Long categoryId) {
        return articleRepository.findByCategoryIdOrderByCreatedDateDesc(categoryId);
    }

    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    /**
     * Creates or updates an article.
     * A new article gets today's date, an edited article keeps its original date.
     */
    @Transactional
    public Article save(Article article) {
        if (article.getCreatedDate() == null) {
            article.setCreatedDate(LocalDate.now());
        }
        return articleRepository.save(article);
    }

    @Transactional
    public void deleteById(Long id) {
        articleRepository.deleteById(id);
    }

    public long count() {
        return articleRepository.count();
    }

    public long countByCategory(Long categoryId) {
        return articleRepository.countByCategoryId(categoryId);
    }
}
