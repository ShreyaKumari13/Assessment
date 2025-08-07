package com.example.demo.repository;

import com.example.demo.domain.entity.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Tag entity operations.
 */
@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    /**
     * Find tag by name (case-insensitive)
     */
    @Query("SELECT t FROM Tag t WHERE LOWER(t.name) = LOWER(:name) AND t.deletedAt IS NULL")
    Optional<Tag> findByNameIgnoreCase(@Param("name") String name);

    /**
     * Search tags by name
     */
    @Query("SELECT t FROM Tag t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND t.deletedAt IS NULL ORDER BY t.usageCount DESC, t.name")
    Page<Tag> searchByName(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find most popular tags
     */
    @Query("SELECT t FROM Tag t WHERE t.deletedAt IS NULL ORDER BY t.usageCount DESC, t.name")
    List<Tag> findMostPopular(Pageable pageable);

    /**
     * Find tags with usage count greater than threshold
     */
    @Query("SELECT t FROM Tag t WHERE t.usageCount >= :threshold AND t.deletedAt IS NULL ORDER BY t.usageCount DESC, t.name")
    List<Tag> findPopularTags(@Param("threshold") long threshold);

    /**
     * Find unused tags (usage count = 0)
     */
    @Query("SELECT t FROM Tag t WHERE t.usageCount = 0 AND t.deletedAt IS NULL ORDER BY t.name")
    List<Tag> findUnusedTags();

    /**
     * Find tags by color
     */
    @Query("SELECT t FROM Tag t WHERE t.color = :color AND t.deletedAt IS NULL ORDER BY t.name")
    List<Tag> findByColor(@Param("color") String color);

    /**
     * Get tag usage statistics
     */
    @Query("SELECT t.name, t.usageCount FROM Tag t WHERE t.deletedAt IS NULL ORDER BY t.usageCount DESC")
    List<Object[]> getTagUsageStats();

    /**
     * Count total tags
     */
    @Query("SELECT COUNT(t) FROM Tag t WHERE t.deletedAt IS NULL")
    long countActiveTags();

    /**
     * Check if tag name exists (excluding current tag)
     */
    @Query("SELECT COUNT(t) > 0 FROM Tag t WHERE LOWER(t.name) = LOWER(:name) AND t.id != :excludeId AND t.deletedAt IS NULL")
    boolean existsByNameIgnoreCaseAndIdNot(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * Find all non-deleted tags
     */
    @Query("SELECT t FROM Tag t WHERE t.deletedAt IS NULL ORDER BY t.name")
    Page<Tag> findAllActive(Pageable pageable);

    /**
     * Update tag usage count
     */
    @Modifying
    @Query("UPDATE Tag t SET t.usageCount = :usageCount WHERE t.id = :tagId")
    void updateUsageCount(@Param("tagId") Long tagId, @Param("usageCount") long usageCount);

    /**
     * Increment tag usage count
     */
    @Modifying
    @Query("UPDATE Tag t SET t.usageCount = t.usageCount + 1 WHERE t.id = :tagId")
    void incrementUsageCount(@Param("tagId") Long tagId);

    /**
     * Decrement tag usage count
     */
    @Modifying
    @Query("UPDATE Tag t SET t.usageCount = CASE WHEN t.usageCount > 0 THEN t.usageCount - 1 ELSE 0 END WHERE t.id = :tagId")
    void decrementUsageCount(@Param("tagId") Long tagId);

    /**
     * Soft delete tag
     */
    @Modifying
    @Query("UPDATE Tag t SET t.deletedAt = :deletedAt WHERE t.id = :tagId")
    void softDelete(@Param("tagId") Long tagId, @Param("deletedAt") LocalDateTime deletedAt);
}
