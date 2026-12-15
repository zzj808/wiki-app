/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.controller;

import com.zijian.wiki.model.Article;
import com.zijian.wiki.model.Category;
import com.zijian.wiki.service.ArticleService;
import com.zijian.wiki.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Public detail pages: one article and one category.
 */
@Controller
public class ArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public ArticleController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /** A single article. The Category name on this page links back to the category. */
    @GetMapping("/articles/{id}")
    public String viewArticle(@PathVariable Long id, Model model) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            model.addAttribute("message", "That article does not exist.");
            return "not-found";
        }
        model.addAttribute("article", article);
        return "article";
    }

    /** A single category and every article inside it, with the filter chips shown. */
    @GetMapping("/categories/{id}")
    public String viewCategory(@PathVariable Long id,
                               @RequestParam(required = false) String q,
                               Model model) {
        Category category = categoryService.findById(id).orElse(null);
        if (category == null) {
            model.addAttribute("message", "That category does not exist.");
            return "not-found";
        }
        List<Article> articles = articleService.search(q, id);
        model.addAttribute("category", category);
        model.addAttribute("articles", articles);
        model.addAttribute("q", q);
        model.addAttribute("selectedCategory", id);
        model.addAttribute("categories", categoryService.findAll());
        return "category";
    }
}
