package com.example.demo.repository;

import com.example.demo.domain.entity.Comment;
import com.example.demo.domain.entity.Ticket;
import com.example.demo.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Comment entity operations.
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    /**
     * Find all comments for a ticket (ordered by creation date)
     */
    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT c FROM Comment c WHERE c.ticket = :ticket AND c.deletedAt IS NULL ORDER BY c.createdAt ASC")
    List<Comment> findByTicketOrderByCreatedAt(@Param("ticket") Ticket ticket);

    /**
     * Find public comments for a ticket (visible to customers)
     */
    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT c FROM Comment c WHERE c.ticket = :ticket AND c.internal = false AND c.deletedAt IS NULL ORDER BY c.createdAt ASC")
    List<Comment> findPublicCommentsByTicket(@Param("ticket") Ticket ticket);

    /**
     * Find internal comments for a ticket (agent/admin only)
     */
    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT c FROM Comment c WHERE c.ticket = :ticket AND c.internal = true AND c.deletedAt IS NULL ORDER BY c.createdAt ASC")
    List<Comment> findInternalCommentsByTicket(@Param("ticket") Ticket ticket);

    /**
     * Find comments by author
     */
    @EntityGraph(attributePaths = {"ticket", "author"})
    @Query("SELECT c FROM Comment c WHERE c.author = :author AND c.deletedAt IS NULL ORDER BY c.createdAt DESC")
    Page<Comment> findByAuthor(@Param("author") User author, Pageable pageable);

    /**
     * Find recent comments (within specified time)
     */
    @EntityGraph(attributePaths = {"ticket", "author"})
    @Query("SELECT c FROM Comment c WHERE c.createdAt >= :since AND c.deletedAt IS NULL ORDER BY c.createdAt DESC")
    List<Comment> findRecentComments(@Param("since") LocalDateTime since);

    /**
     * Count comments by ticket
     */
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.ticket = :ticket AND c.deletedAt IS NULL")
    long countByTicket(@Param("ticket") Ticket ticket);

    /**
     * Count public comments by ticket
     */
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.ticket = :ticket AND c.internal = false AND c.deletedAt IS NULL")
    long countPublicCommentsByTicket(@Param("ticket") Ticket ticket);

    /**
     * Count internal comments by ticket
     */
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.ticket = :ticket AND c.internal = true AND c.deletedAt IS NULL")
    long countInternalCommentsByTicket(@Param("ticket") Ticket ticket);

    /**
     * Find comments that can be edited by user (within edit window)
     */
    @Query("SELECT c FROM Comment c WHERE c.author = :author AND c.createdAt >= :editCutoff AND c.deletedAt IS NULL ORDER BY c.createdAt DESC")
    List<Comment> findEditableCommentsByAuthor(@Param("author") User author, @Param("editCutoff") LocalDateTime editCutoff);

    /**
     * Search comments by content
     */
    @EntityGraph(attributePaths = {"ticket", "author"})
    @Query("SELECT c FROM Comment c WHERE LOWER(c.content) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND c.deletedAt IS NULL ORDER BY c.createdAt DESC")
    Page<Comment> searchByContent(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Soft delete comment
     */
    @Modifying
    @Query("UPDATE Comment c SET c.deletedAt = :deletedAt WHERE c.id = :commentId")
    void softDelete(@Param("commentId") Long commentId, @Param("deletedAt") LocalDateTime deletedAt);
}
