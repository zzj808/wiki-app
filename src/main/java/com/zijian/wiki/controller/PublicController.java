/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.controller;

import com.zijian.wiki.service.ArticleService;
import com.zijian.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Public pages: the home page with recent article previews, the article list and
 * the category list. No login is needed for these pages.
 */
@Controller
public class PublicController {

    private static final int RECENT_LIMIT = 3;

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public PublicController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /** Home page: the newest articles with a short preview and a Read more link. */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("recentArticles", articleService.findRecent(RECENT_LIMIT));
        model.addAttribute("articleCount", articleService.count());
        return "home";
    }

    @GetMapping("/articles")
    public String allArticles(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "articles";
    }

    @GetMapping("/categories")
    public String allCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories";
    }
}
