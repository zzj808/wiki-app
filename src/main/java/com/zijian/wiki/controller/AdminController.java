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
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin console: complete CRUD for articles and for categories.
 *
 * Every method here is protected by AdminAuthInterceptor, so only a logged in
 * admin can reach it.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public AdminController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /** /admin simply forwards to the article console. */
    @GetMapping
    public String adminHome() {
        return "redirect:/admin/articles";
    }

    // ---------------------------------------------------------------- articles

    /** READ: the admin list of all articles, each with Edit and Delete actions. */
    @GetMapping("/articles")
    public String listArticles(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/articles";
    }

    /** CREATE form. */
    @GetMapping("/articles/new")
    public String newArticleForm(Model model) {
        if (!model.containsAttribute("article")) {
            model.addAttribute("article", new Article());
        }
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formTitle", "Create New Article");
        return "admin/article-form";
    }

    /** CREATE: saves a brand new article. */
    @PostMapping("/articles")
    public String createArticle(@Valid @ModelAttribute("article") Article article,
                                BindingResult bindingResult,
                                @RequestParam(required = false) Long categoryId,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        if (categoryId == null) {
            bindingResult.rejectValue("category", "required", "Please choose a category");
        } else {
            Category category = categoryService.findById(categoryId).orElse(null);
            if (category == null) {
                bindingResult.rejectValue("category", "invalid", "That category no longer exists");
            } else {
                article.setCategory(category);
            }
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("formTitle", "Create New Article");
            return "admin/article-form";
        }

        articleService.save(article);
        redirectAttributes.addFlashAttribute("message", "Article \"" + article.getTitle() + "\" was created.");
        return "redirect:/admin/articles";
    }

    /** UPDATE form, filled with the existing values. */
    @GetMapping("/articles/{id}/edit")
    public String editArticleForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("error", "That article does not exist.");
            return "redirect:/admin/articles";
        }
        model.addAttribute("article", article);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formTitle", "Edit Article");
        return "admin/article-form";
    }

    /** UPDATE: writes the edited article back to the database. */
    @PostMapping("/articles/{id}")
    public String updateArticle(@PathVariable Long id,
                                @Valid @ModelAttribute("article") Article article,
                                BindingResult bindingResult,
                                @RequestParam(required = false) Long categoryId,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        Article existing = articleService.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("error", "That article does not exist.");
            return "redirect:/admin/articles";
        }

        if (categoryId == null) {
            bindingResult.rejectValue("category", "required", "Please choose a category");
        } else {
            Category category = categoryService.findById(categoryId).orElse(null);
            if (category == null) {
                bindingResult.rejectValue("category", "invalid", "That category no longer exists");
            } else {
                article.setCategory(category);
            }
        }

        if (bindingResult.hasErrors()) {
            article.setId(id);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("formTitle", "Edit Article");
            return "admin/article-form";
        }

        // The original creation date is kept, only the text and category change.
        article.setId(id);
        article.setCreatedDate(existing.getCreatedDate());
        articleService.save(article);
        redirectAttributes.addFlashAttribute("message", "Article \"" + article.getTitle() + "\" was updated.");
        return "redirect:/admin/articles";
    }

    /** DELETE: the confirmation dialog on the list page posts to this method. */
    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("error", "That article does not exist.");
            return "redirect:/admin/articles";
        }
        articleService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Article \"" + article.getTitle() + "\" was deleted.");
        return "redirect:/admin/articles";
    }

    // -------------------------------------------------------------- categories

    @GetMapping("/categories")
    public String listCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }

    @GetMapping("/categories/new")
    public String newCategoryForm(Model model) {
        if (!model.containsAttribute("category")) {
            model.addAttribute("category", new Category());
        }
        model.addAttribute("formTitle", "Create New Category");
        return "admin/category-form";
    }

    /** CREATE: saves a new category after checking the name is not already used. */
    @PostMapping("/categories")
    public String createCategory(@Valid @ModelAttribute("category") Category category,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        if (!bindingResult.hasFieldErrors("name") && categoryService.nameExists(category.getName())) {
            bindingResult.rejectValue("name", "duplicate", "A category with that name already exists");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "Create New Category");
            return "admin/category-form";
        }
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("message", "Category \"" + category.getName() + "\" was created.");
        return "redirect:/admin/categories";
    }

    @GetMapping("/categories/{id}/edit")
    public String editCategoryForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryService.findById(id).orElse(null);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "That category does not exist.");
            return "redirect:/admin/categories";
        }
        model.addAttribute("category", category);
        model.addAttribute("formTitle", "Edit Category");
        return "admin/category-form";
    }

    @PostMapping("/categories/{id}")
    public String updateCategory(@PathVariable Long id,
                                 @Valid @ModelAttribute("category") Category category,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        if (categoryService.findById(id).isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "That category does not exist.");
            return "redirect:/admin/categories";
        }
        if (bindingResult.hasErrors()) {
            category.setId(id);
            model.addAttribute("formTitle", "Edit Category");
            return "admin/category-form";
        }
        category.setId(id);
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("message", "Category \"" + category.getName() + "\" was updated.");
        return "redirect:/admin/categories";
    }

    /** DELETE: refused while the category still contains articles. */
    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Category was deleted.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
