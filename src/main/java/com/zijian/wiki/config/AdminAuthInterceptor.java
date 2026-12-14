/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protects every /admin page.
 *
 * Before an admin page is rendered this interceptor checks the session for the
 * logged in admin. If there is no admin in the session the request is redirected
 * to the login page, so typing /admin/articles in the address bar while logged
 * out does not work.
 */
public class AdminAuthInterceptor implements HandlerInterceptor {

    /** Session attribute set by LoginController after a successful login. */
    public static final String SESSION_ADMIN = "loggedInAdmin";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(SESSION_ADMIN) != null;

        if (loggedIn) {
            return true; // continue to the controller
        }

        // Not logged in: remember the page the user wanted and send them to login.
        String target = request.getRequestURI();
        response.sendRedirect(request.getContextPath() + "/login?required&redirect=" + target);
        return false;
    }
}
