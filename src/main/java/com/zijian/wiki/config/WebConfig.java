/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registers the admin authentication interceptor and tells Spring MVC which URLs
 * must be protected.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AdminAuthInterceptor())
                // Every admin page requires a logged in admin.
                .addPathPatterns("/admin", "/admin/**")
                // The login and registration pages must stay reachable.
                .excludePathPatterns("/login", "/register");
    }
}
