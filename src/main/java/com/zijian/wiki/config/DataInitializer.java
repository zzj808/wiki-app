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
 * Fills an empty database with one test admin and some sample wiki content, so
 * the marker can open the application straight after extraction and log in.
 *
 * The test account "1" / "1" is only there to make marking easy and would be
 * removed before the application went into production. Its password is hashed
 * exactly like every other admin password.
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
        if (adminRepository.count() > 0) {
            return;
        }
        // Test record required by the assessment brief: username 1, password 1.
        adminRepository.save(new Admin("1", passwordService.hash("1")));
        // Personal account carried over from Part A.
        adminRepository.save(new Admin("zijian", passwordService.hash("123")));
    }

    private void seedContent() {
        if (categoryRepository.count() > 0) {
            return;
        }
        Category history = categoryRepository.save(new Category("History", "Past events and revolutions."));
        Category science = categoryRepository.save(new Category("Science", "Biology and the natural world."));
        Category technology = categoryRepository.save(new Category("Technology",
                "Software engineering and programming ideas."));

        articleRepository.save(new Article(
                "American Revolution",
                "The American Revolution was an ideological and political revolution that occurred in "
                        + "British America between 1765 and 1791. The Americans in the Thirteen Colonies "
                        + "formed independent states that defeated the British in the American Revolutionary "
                        + "War (1775-1783), gaining independence from the British Crown and establishing the "
                        + "United States as the first nation-state founded on Enlightenment principles of "
                        + "liberal democracy.",
                LocalDate.of(2023, 3, 20), history));

        articleRepository.save(new Article(
                "Ants",
                "Ants are eusocial insects of the family Formicidae and, along with the related wasps and "
                        + "bees, belong to the order Hymenoptera. Ants evolved from vespoid wasp ancestors in "
                        + "the Cretaceous period. More than 13,800 of an estimated total of 22,000 species "
                        + "have been classified.",
                LocalDate.of(2023, 4, 2), science));

        articleRepository.save(new Article(
                "Object-oriented programming",
                "Object-oriented programming (OOP) is a programming paradigm based on the concept of "
                        + "\"objects\", which can contain data and code. The data is in the form of fields, "
                        + "and the code is in the form of procedures. A common feature of objects is that "
                        + "procedures (methods) can access and modify the data fields of the object they "
                        + "belong to.",
                LocalDate.of(2023, 5, 18), technology));
    }
}
