package com.example.demo.service.impl;

import com.example.demo.dto.response.CategoryResponse;
import com.example.demo.mapper.CategoryMapper;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of CategoryService providing category management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryResponse> getAllActiveCategories() {
        log.debug("Getting all active categories");
        return categoryMapper.toResponseList(categoryRepository.findAllActive());
    }

    @Override
    public Page<CategoryResponse> getAllCategories(Pageable pageable) {
        log.debug("Getting all categories with pagination");
        return categoryRepository.findAllActive(pageable)
                .map(categoryMapper::toResponse);
    }

    @Override
    public Optional<CategoryResponse> getCategoryById(Long categoryId) {
        log.debug("Getting category by ID: {}", categoryId);
        return categoryRepository.findById(categoryId)
                .filter(category -> !category.isDeleted())
                .map(categoryMapper::toResponse);
    }

    @Override
    public Page<CategoryResponse> searchCategories(String searchTerm, Pageable pageable) {
        log.debug("Searching categories with term: {}", searchTerm);
        return categoryRepository.searchByName(searchTerm, pageable)
                .map(categoryMapper::toResponse);
    }

    @Override
    public List<CategoryResponse> getRootCategories() {
        log.debug("Getting root categories");
        return categoryMapper.toResponseList(categoryRepository.findRootCategories());
    }

    @Override
    public List<CategoryResponse> getActiveRootCategories() {
        log.debug("Getting active root categories");
        return categoryMapper.toResponseList(categoryRepository.findActiveRootCategories());
    }
}
