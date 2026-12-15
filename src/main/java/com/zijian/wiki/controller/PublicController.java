/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.controller;

import com.zijian.wiki.model.Article;
import com.zijian.wiki.service.ArticleService;
import com.zijian.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Public pages: the welcome home page with recent article previews, the searchable
 * article list and the category list. No login is needed for these pages.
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

    /** Home page: newest article previews, personalised when someone is logged in. */
    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("recentArticles", articleService.findRecent(RECENT_LIMIT));
        model.addAttribute("articleCount", articleService.count());
        return "home";
    }

    /** Article list with keyword search and category filter chips. */
    @GetMapping("/articles")
    public String allArticles(@RequestParam(required = false) String q,
                              @RequestParam(required = false) Long category,
                              Model model) {
        List<Article> articles = articleService.search(q, category);
        model.addAttribute("articles", articles);
        model.addAttribute("q", q);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("categories", categoryService.findAll());
        return "articles";
    }

    @GetMapping("/categories")
    public String allCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "categories";
    }
}
