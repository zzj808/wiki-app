/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.repository;

import com.zijian.wiki.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for articles. The derived query methods are translated into SQL by
 * Spring Data JPA, which keeps the database code short and readable.
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** Newest articles first, used on the home page and the article list. */
    List<Article> findAllByOrderByCreatedDateDesc();

    /** All articles inside one category. */
    List<Article> findByCategoryIdOrderByCreatedDateDesc(Long categoryId);

    /** Used by CategoryService to stop a category being deleted while in use. */
    long countByCategoryId(Long categoryId);
}
