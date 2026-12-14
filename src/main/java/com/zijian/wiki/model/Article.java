/*
 * Name: Zijian Zheng
 * Student ID: 1580881
 * BIT235 Assessment 2 Part B
 */
package com.zijian.wiki.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Article entity. An article always belongs to one category.
 * createdDate is set automatically by ArticleService when a new article is saved.
 */
@Entity
@Table(name = "article")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 120, message = "Title must be 3 to 120 characters")
    @Column(nullable = false, length = 120)
    private String title;

    @NotBlank(message = "Content is required")
    @Size(min = 20, max = 5000, message = "Content must be 20 to 5000 characters")
    @Lob
    @Column(nullable = false, length = 5000)
    private String content;

    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;

    /**
     * Many articles can point at the same category.
     * The @NotNull check is done in AdminController against the submitted categoryId,
     * because the form posts the id instead of the whole Category object.
     */
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public Article() {
    }

    public Article(String title, String content, LocalDate createdDate, Category category) {
        this.title = title;
        this.content = content;
        this.createdDate = createdDate;
        this.category = category;
    }

    /**
     * Returns the first part of the content so the home page can show a preview
     * followed by a "Read more" link.
     */
    public String getPreview() {
        if (content == null) {
            return "";
        }
        return content.length() <= 150 ? content : content.substring(0, 150);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
