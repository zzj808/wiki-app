/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.config;

import com.zijian.wiki.model.Admin;
import com.zijian.wiki.model.Article;
import com.zijian.wiki.model.Category;
import com.zijian.wiki.repository.AdminRepository;
import com.zijian.wiki.repository.ArticleRepository;
import com.zijian.wiki.repository.CategoryRepository;
import com.zijian.wiki.service.PasswordService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

/**
 * Fills the database with the demo accounts and sample wiki content shown in the
 * assessment screenshots. Everything is added only when it is missing, so running
 * the application again never duplicates records.
 */
@Configuration
public class DataInitializer implements CommandLineRunner {

    private final AdminRepository adminRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final PasswordService passwordService;

    public DataInitializer(AdminRepository adminRepository,
                           CategoryRepository categoryRepository,
                           ArticleRepository articleRepository,
                           PasswordService passwordService) {
        this.adminRepository = adminRepository;
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
        this.passwordService = passwordService;
    }

    @Override
    public void run(String... args) {
        seedAdmins();
        seedContent();
    }

    private void seedAdmins() {
        ensureAdmin("Admin", "admin123");
        ensureAdmin("zijian", "123");
        ensureAdmin("Richard", "123456");
        ensureAdmin("Paul", "123456");
        ensureAdmin("Daniel", "123456");
        ensureAdmin("Eric", "123456");
        ensureAdmin("Shupeng", "123456");
    }

    private void ensureAdmin(String username, String plainPassword) {
        if (adminRepository.existsByUsername(username)) {
            return;
        }
        adminRepository.save(new Admin(username, passwordService.hash(plainPassword)));
    }

    private void seedContent() {
        Category community = ensureCategory("Community",
                "Shared notes, guides and ideas from the community.");
        Category programming = ensureCategory("Programming",
                "Programming languages and software development ideas.");
        Category technology = ensureCategory("Technology",
                "Technology, the web and digital systems.");

        ensureArticle("Welcome to the community",
                "This wiki is a shared place for useful notes, guides, and ideas. "
                        + "Browse the categories or open an article to learn more.",
                LocalDate.of(2024, 1, 12), community);

        ensureArticle("Getting started with Java",
                "Java is a general-purpose programming language built around readable code "
                        + "and a virtual machine that runs on many different platforms.",
                LocalDate.of(2024, 2, 3), programming);

        ensureArticle("A brief history of the web",
                "The World Wide Web began as a way to share information between researchers. "
                        + "Today it connects people, ideas, and services around the globe.",
                LocalDate.of(2024, 3, 8), technology);

        ensureArticle("Machine Learning",
                "Machine Learning (ML) is a subset of artificial intelligence that enables "
                        + "systems to learn patterns from data and make predictions or decisions "
                        + "without explicit programming. It is widely used in domains like image "
                        + "recognition, speech processing, recommendation systems, and autonomous systems.",
                LocalDate.of(2024, 4, 15), technology);
    }

    private Category ensureCategory(String name, String description) {
        return categoryRepository.findByName(name).orElseGet(() ->
                categoryRepository.save(new Category(name, description)));
    }

    private void ensureArticle(String title, String content, LocalDate date, Category category) {
        boolean exists = articleRepository.findAll().stream()
                .anyMatch(article -> title.equals(article.getTitle()));
        if (!exists) {
            articleRepository.save(new Article(title, content, date, category));
        }
    }
}
