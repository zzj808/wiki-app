/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.controller;

import com.zijian.wiki.model.Admin;
import com.zijian.wiki.model.Article;
import com.zijian.wiki.model.Category;
import com.zijian.wiki.service.AdminService;
import com.zijian.wiki.service.ArticleService;
import com.zijian.wiki.service.CategoryService;
import jakarta.servlet.http.HttpSession;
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

import java.util.List;

/**
 * Admin console: complete CRUD for articles, categories and accounts.
 *
 * Every method here is protected by AdminAuthInterceptor, so only a logged in
 * admin can reach it.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final AdminService adminService;

    public AdminController(ArticleService articleService,
                           CategoryService categoryService,
                           AdminService adminService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
        this.adminService = adminService;
    }

    // ------------------------------------------------------- console landing

    /** The admin console home: article table plus all management shortcuts. */
    @GetMapping
    public String console(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/console";
    }

    /** Old article list link now points at the console. */
    @GetMapping("/articles")
    public String legacyArticles() {
        return "redirect:/admin";
    }

    // ---------------------------------------------------------------- articles

    /** CREATE form. */
    @GetMapping("/articles/new")
    public String newArticleForm(Model model) {
        if (!model.containsAttribute("article")) {
            model.addAttribute("article", new Article());
        }
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formTitle", "Create article");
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
            model.addAttribute("formTitle", "Create article");
            return "admin/article-form";
        }

        articleService.save(article);
        redirectAttributes.addFlashAttribute("message", "Article \"" + article.getTitle() + "\" was created.");
        return "redirect:/admin";
    }

    /** UPDATE form, filled with the existing values. */
    @GetMapping("/articles/{id}/edit")
    public String editArticleForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("error", "That article does not exist.");
            return "redirect:/admin";
        }
        model.addAttribute("article", article);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formTitle", "Edit article");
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
            return "redirect:/admin";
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
            model.addAttribute("formTitle", "Edit article");
            return "admin/article-form";
        }

        // The original creation date is kept, only the text and category change.
        article.setId(id);
        article.setCreatedDate(existing.getCreatedDate());
        articleService.save(article);
        redirectAttributes.addFlashAttribute("message", "Article \"" + article.getTitle() + "\" was updated.");
        return "redirect:/admin";
    }

    /** DELETE list: every article with a Delete button. */
    @GetMapping("/articles/delete")
    public String deleteArticles(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/delete-articles";
    }

    /** DELETE confirmation page for one article. */
    @GetMapping("/articles/{id}/delete")
    public String confirmDeleteArticle(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("error", "That article does not exist.");
            return "redirect:/admin/articles/delete";
        }
        model.addAttribute("article", article);
        return "admin/confirm-article-delete";
    }

    /** DELETE: removes the article after the confirmation page posts here. */
    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("error", "That article does not exist.");
            return "redirect:/admin/articles/delete";
        }
        articleService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Article \"" + article.getTitle() + "\" was deleted.");
        return "redirect:/admin/articles/delete";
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
        model.addAttribute("formTitle", "Create new category");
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
            model.addAttribute("formTitle", "Create new category");
            return "admin/category-form";
        }
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("message", "Category \"" + category.getName() + "\" was created.");
        return "redirect:/categories";
    }

    @GetMapping("/categories/{id}/edit")
    public String editCategoryForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryService.findById(id).orElse(null);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "That category does not exist.");
            return "redirect:/admin/categories";
        }
        model.addAttribute("category", category);
        model.addAttribute("formTitle", "Edit category");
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
            model.addAttribute("formTitle", "Edit category");
            return "admin/category-form";
        }
        category.setId(id);
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("message", "Category \"" + category.getName() + "\" was updated.");
        return "redirect:/admin/categories";
    }

    /** DELETE list: every category with a Delete button. */
    @GetMapping("/categories/delete")
    public String deleteCategories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/delete-categories";
    }

    /** DELETE confirmation page for one category. */
    @GetMapping("/categories/{id}/delete")
    public String confirmDeleteCategory(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryService.findById(id).orElse(null);
        if (category == null) {
            redirectAttributes.addFlashAttribute("error", "That category does not exist.");
            return "redirect:/admin/categories/delete";
        }
        model.addAttribute("category", category);
        return "admin/confirm-category-delete";
    }

    /** DELETE: refused while the category still contains articles. */
    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Category was deleted.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/categories/delete";
    }

    // -------------------------------------------------------------- accounts

    /** Manage accounts: list every registered user with a Delete action. */
    @GetMapping("/users")
    public String manageUsers(Model model, HttpSession session) {
        List<Admin> accounts = adminService.findAll();
        model.addAttribute("accounts", accounts);
        model.addAttribute("currentAdmin", session.getAttribute("loggedInAdmin"));
        return "admin/users";
    }

    /** Add Admin: the registration form for a new administrator account. */
    @GetMapping("/register")
    public String addAdminForm(Model model) {
        return "admin/admin-register";
    }

    /** CREATE: saves the new administrator account, the service hashes the password. */
    @PostMapping("/register")
    public String addAdmin(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           Model model,
                           RedirectAttributes redirectAttributes) {

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "The two passwords do not match.");
            model.addAttribute("username", username);
            return "admin/admin-register";
        }
        try {
            adminService.register(username, password);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            return "admin/admin-register";
        }
        redirectAttributes.addFlashAttribute("message", "Admin account \"" + username + "\" was created.");
        return "redirect:/admin/users";
    }

    /** DELETE confirmation page for one account. */
    @GetMapping("/users/{id}/delete")
    public String confirmDeleteUser(@PathVariable Long id, Model model,
                                    HttpSession session, RedirectAttributes redirectAttributes) {
        Admin account = adminService.findById(id).orElse(null);
        if (account == null) {
            redirectAttributes.addFlashAttribute("error", "That account does not exist.");
            return "redirect:/admin/users";
        }
        if (account.getUsername().equals(session.getAttribute("loggedInAdmin"))) {
            redirectAttributes.addFlashAttribute("error", "You cannot delete the account you are logged in with.");
            return "redirect:/admin/users";
        }
        model.addAttribute("account", account);
        return "admin/confirm-user-delete";
    }

    /** DELETE: removes the account after the confirmation page posts here. */
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Admin account = adminService.findById(id).orElse(null);
        if (account == null) {
            redirectAttributes.addFlashAttribute("error", "That account does not exist.");
            return "redirect:/admin/users";
        }
        if (account.getUsername().equals(session.getAttribute("loggedInAdmin"))) {
            redirectAttributes.addFlashAttribute("error", "You cannot delete the account you are logged in with.");
            return "redirect:/admin/users";
        }
        adminService.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Account \"" + account.getUsername() + "\" was deleted.");
        return "redirect:/admin/users";
    }
}
