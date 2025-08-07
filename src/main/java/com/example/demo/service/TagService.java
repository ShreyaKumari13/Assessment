package com.example.demo.service;

import com.example.demo.dto.response.TagResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Tag management operations.
 * Provides business logic for tag operations.
 */
public interface TagService {

    /**
     * Get all tags with pagination and optional search
     */
    Page<TagResponse> getAllTags(String search, Pageable pageable);

    /**
     * Get tag by ID
     */
    Optional<TagResponse> getTagById(Long tagId);

    /**
     * Get most popular tags
     */
    List<TagResponse> getMostPopularTags(int limit);

    /**
     * Get popular tags (usage count >= threshold)
     */
    List<TagResponse> getPopularTags(long threshold);

    /**
     * Search tags by name
     */
    Page<TagResponse> searchTags(String searchTerm, Pageable pageable);

    /**
     * Get unused tags
     */
    List<TagResponse> getUnusedTags();

    /**
     * Get tag usage statistics
     */
    List<Object[]> getTagUsageStats();

    /**
     * Count active tags
     */
    long countActiveTags();
}
