/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.config;

import com.zijian.wiki.service.CategoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds data that every page needs: the category list for the navigation pane and
 * a flag telling the layout whether an admin is logged in (used to show or hide
 * the Logout link and the Admin link).
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final CategoryService categoryService;

    public GlobalModelAttributes(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @ModelAttribute("navCategories")
    public Object navCategories() {
        return categoryService.findAll();
    }

    @ModelAttribute("loggedIn")
    public boolean loggedIn(HttpSession session) {
        return session.getAttribute(AdminAuthInterceptor.SESSION_ADMIN) != null;
    }

    @ModelAttribute("currentAdmin")
    public String currentAdmin(HttpSession session) {
        Object admin = session.getAttribute(AdminAuthInterceptor.SESSION_ADMIN);
        return admin == null ? null : admin.toString();
    }
}
