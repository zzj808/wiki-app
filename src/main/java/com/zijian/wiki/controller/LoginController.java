/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.controller;

import com.zijian.wiki.config.AdminAuthInterceptor;
import com.zijian.wiki.model.Admin;
import com.zijian.wiki.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Handles login, registration and logout.
 * On a successful login the admin username is stored in the HTTP session, which
 * is what keeps the admin logged in while browsing the application.
 */
@Controller
public class LoginController {

    private final AdminService adminService;

    public LoginController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** Shows the login form. "required" is present when an interceptor sent us here. */
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String required,
                            @RequestParam(required = false) String redirect,
                            Model model,
                            HttpSession session) {

        // Already logged in, no need to show the form again.
        if (session.getAttribute(AdminAuthInterceptor.SESSION_ADMIN) != null) {
            return "redirect:/admin/articles";
        }
        model.addAttribute("loginRequired", required != null);
        model.addAttribute("redirect", redirect);
        return "login";
    }

    /** Checks the submitted credentials against the hashed password in the database. */
    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam(required = false) String redirect,
                          Model model,
                          HttpSession session) {

        Optional<Admin> admin = adminService.authenticate(username, password);
        if (admin.isEmpty()) {
            // Same message for unknown user and wrong password, so the form cannot
            // be used to discover which usernames exist.
            model.addAttribute("error", "Wrong username or password.");
            model.addAttribute("username", username);
            model.addAttribute("redirect", redirect);
            return "login";
        }

        // Session based login: the interceptor reads this attribute on every /admin request.
        session.setAttribute(AdminAuthInterceptor.SESSION_ADMIN, admin.get().getUsername());
        if (redirect != null && redirect.startsWith("/")) {
            return "redirect:" + redirect;
        }
        return "redirect:/admin/articles";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /** Creates a new admin account, the service hashes the password before saving. */
    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             Model model) {

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "The two passwords do not match.");
            model.addAttribute("username", username);
            return "register";
        }
        try {
            adminService.register(username, password);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            return "register";
        }
        model.addAttribute("message", "Account created. You can log in now.");
        return "login";
    }

    /** Invalidates the session so the admin is logged out on every page. */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
