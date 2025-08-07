package com.example.demo.service;

import com.example.demo.dto.response.CategoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Category management operations.
 * Provides business logic for category operations.
 */
public interface CategoryService {

    /**
     * Get all active categories
     */
    List<CategoryResponse> getAllActiveCategories();

    /**
     * Get all categories with pagination
     */
    Page<CategoryResponse> getAllCategories(Pageable pageable);

    /**
     * Get category by ID
     */
    Optional<CategoryResponse> getCategoryById(Long categoryId);

    /**
     * Search categories by name
     */
    Page<CategoryResponse> searchCategories(String searchTerm, Pageable pageable);

    /**
     * Get root categories (no parent)
     */
    List<CategoryResponse> getRootCategories();

    /**
     * Get active root categories
     */
    List<CategoryResponse> getActiveRootCategories();
}
