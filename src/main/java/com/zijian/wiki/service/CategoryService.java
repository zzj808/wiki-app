/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.service;

import com.zijian.wiki.model.Category;
import com.zijian.wiki.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for categories.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /** All categories sorted by name so the navigation is predictable. */
    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public boolean nameExists(String name) {
        return name != null && categoryRepository.existsByName(name.trim());
    }

    @Transactional
    public Category save(Category category) {
        category.setName(category.getName() == null ? null : category.getName().trim());
        return categoryRepository.save(category);
    }

    /**
     * A category can only be deleted when no article uses it, otherwise the
     * articles would lose their category.
     */
    @Transactional
    public void deleteById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
        if (!category.getArticles().isEmpty()) {
            throw new IllegalStateException(
                    "This category still contains articles. Move or delete those articles first.");
        }
        categoryRepository.delete(category);
    }

    public long count() {
        return categoryRepository.count();
    }
}
