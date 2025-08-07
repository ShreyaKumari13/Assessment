package com.example.demo.repository;

import com.example.demo.domain.entity.Category;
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
 * Repository interface for Category entity operations.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Find category by name (case-insensitive)
     */
    @Query("SELECT c FROM Category c WHERE LOWER(c.name) = LOWER(:name) AND c.deletedAt IS NULL")
    Optional<Category> findByNameIgnoreCase(@Param("name") String name);

    /**
     * Find all active categories
     */
    @Query("SELECT c FROM Category c WHERE c.active = true AND c.deletedAt IS NULL ORDER BY c.sortOrder, c.name")
    List<Category> findAllActive();

    /**
     * Find root categories (no parent)
     */
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.deletedAt IS NULL ORDER BY c.sortOrder, c.name")
    List<Category> findRootCategories();

    /**
     * Find active root categories
     */
    @Query("SELECT c FROM Category c WHERE c.parent IS NULL AND c.active = true AND c.deletedAt IS NULL ORDER BY c.sortOrder, c.name")
    List<Category> findActiveRootCategories();

    /**
     * Find child categories of a parent
     */
    @Query("SELECT c FROM Category c WHERE c.parent = :parent AND c.deletedAt IS NULL ORDER BY c.sortOrder, c.name")
    List<Category> findByParent(@Param("parent") Category parent);

    /**
     * Find active child categories of a parent
     */
    @Query("SELECT c FROM Category c WHERE c.parent = :parent AND c.active = true AND c.deletedAt IS NULL ORDER BY c.sortOrder, c.name")
    List<Category> findActiveByParent(@Param("parent") Category parent);

    /**
     * Search categories by name
     */
    @Query("SELECT c FROM Category c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND c.deletedAt IS NULL ORDER BY c.name")
    Page<Category> searchByName(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Count tickets in category
     */
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.category = :category AND t.deletedAt IS NULL")
    long countTicketsInCategory(@Param("category") Category category);

    /**
     * Count active tickets in category
     */
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.category = :category AND t.status NOT IN ('CLOSED', 'CANCELLED') AND t.deletedAt IS NULL")
    long countActiveTicketsInCategory(@Param("category") Category category);

    /**
     * Find categories with ticket counts
     */
    @Query("SELECT c, COUNT(t) FROM Category c LEFT JOIN c.tickets t WHERE c.deletedAt IS NULL AND (t.deletedAt IS NULL OR t IS NULL) GROUP BY c ORDER BY c.sortOrder, c.name")
    List<Object[]> findCategoriesWithTicketCounts();

    /**
     * Check if category name exists (excluding current category)
     */
    @Query("SELECT COUNT(c) > 0 FROM Category c WHERE LOWER(c.name) = LOWER(:name) AND c.id != :excludeId AND c.deletedAt IS NULL")
    boolean existsByNameIgnoreCaseAndIdNot(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * Find categories by level (depth in hierarchy)
     */
    @Query("SELECT c FROM Category c WHERE " +
           "(:level = 0 AND c.parent IS NULL) OR " +
           "(:level = 1 AND c.parent IS NOT NULL AND c.parent.parent IS NULL) OR " +
           "(:level = 2 AND c.parent IS NOT NULL AND c.parent.parent IS NOT NULL AND c.parent.parent.parent IS NULL) " +
           "AND c.deletedAt IS NULL ORDER BY c.sortOrder, c.name")
    List<Category> findByLevel(@Param("level") int level);

    /**
     * Find all non-deleted categories
     */
    @Query("SELECT c FROM Category c WHERE c.deletedAt IS NULL ORDER BY c.sortOrder, c.name")
    Page<Category> findAllActive(Pageable pageable);

    /**
     * Update category active status
     */
    @Modifying
    @Query("UPDATE Category c SET c.active = :active WHERE c.id = :categoryId")
    void updateActiveStatus(@Param("categoryId") Long categoryId, @Param("active") boolean active);

    /**
     * Soft delete category
     */
    @Modifying
    @Query("UPDATE Category c SET c.deletedAt = :deletedAt WHERE c.id = :categoryId")
    void softDelete(@Param("categoryId") Long categoryId, @Param("deletedAt") LocalDateTime deletedAt);
}
