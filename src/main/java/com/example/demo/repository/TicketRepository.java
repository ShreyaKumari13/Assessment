package com.example.demo.repository;

import com.example.demo.domain.entity.Ticket;
import com.example.demo.domain.entity.User;
import com.example.demo.domain.enums.TicketPriority;
import com.example.demo.domain.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Ticket entity operations.
 * Provides advanced querying capabilities with filtering, pagination, and custom queries.
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    /**
     * Find ticket by ticket number
     */
    @Query("SELECT t FROM Ticket t WHERE t.ticketNumber = :ticketNumber AND t.deletedAt IS NULL")
    Optional<Ticket> findByTicketNumber(@Param("ticketNumber") String ticketNumber);

    /**
     * Find tickets by customer with eager loading
     */
    @EntityGraph(attributePaths = {"customer", "assignee", "category", "tags"})
    @Query("SELECT t FROM Ticket t WHERE t.customer = :customer AND t.deletedAt IS NULL ORDER BY t.createdAt DESC")
    Page<Ticket> findByCustomer(@Param("customer") User customer, Pageable pageable);

    /**
     * Find tickets assigned to a specific agent
     */
    @EntityGraph(attributePaths = {"customer", "assignee", "category", "tags"})
    @Query("SELECT t FROM Ticket t WHERE t.assignee = :assignee AND t.deletedAt IS NULL ORDER BY t.priority DESC, t.createdAt ASC")
    Page<Ticket> findByAssignee(@Param("assignee") User assignee, Pageable pageable);

    /**
     * Find unassigned tickets
     */
    @EntityGraph(attributePaths = {"customer", "category", "tags"})
    @Query("SELECT t FROM Ticket t WHERE t.assignee IS NULL AND t.deletedAt IS NULL ORDER BY t.priority DESC, t.createdAt ASC")
    Page<Ticket> findUnassignedTickets(Pageable pageable);

    /**
     * Find tickets by status
     */
    @Query("SELECT t FROM Ticket t WHERE t.status = :status AND t.deletedAt IS NULL ORDER BY t.priority DESC, t.createdAt ASC")
    Page<Ticket> findByStatus(@Param("status") TicketStatus status, Pageable pageable);

    /**
     * Find tickets by priority
     */
    @Query("SELECT t FROM Ticket t WHERE t.priority = :priority AND t.deletedAt IS NULL ORDER BY t.createdAt ASC")
    Page<Ticket> findByPriority(@Param("priority") TicketPriority priority, Pageable pageable);

    /**
     * Find overdue tickets
     */
    @EntityGraph(attributePaths = {"customer", "assignee", "category"})
    @Query("SELECT t FROM Ticket t WHERE t.dueDate < :now AND t.status NOT IN :finalStatuses AND t.deletedAt IS NULL ORDER BY t.dueDate ASC")
    List<Ticket> findOverdueTickets(@Param("now") LocalDateTime now, @Param("finalStatuses") List<TicketStatus> finalStatuses);

    /**
     * Search tickets by keyword in title or description
     */
    @EntityGraph(attributePaths = {"customer", "assignee", "category", "tags"})
    @Query("SELECT t FROM Ticket t WHERE " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.ticketNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "t.deletedAt IS NULL")
    Page<Ticket> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * Find tickets by multiple criteria
     */
    @EntityGraph(attributePaths = {"customer", "assignee", "category", "tags"})
    @Query("SELECT DISTINCT t FROM Ticket t LEFT JOIN t.tags tag WHERE " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:assigneeId IS NULL OR t.assignee.id = :assigneeId) AND " +
           "(:customerId IS NULL OR t.customer.id = :customerId) AND " +
           "(:categoryId IS NULL OR t.category.id = :categoryId) AND " +
           "(:tagName IS NULL OR tag.name = :tagName) AND " +
           "(:keyword IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "t.deletedAt IS NULL")
    Page<Ticket> findByCriteria(
            @Param("status") TicketStatus status,
            @Param("priority") TicketPriority priority,
            @Param("assigneeId") Long assigneeId,
            @Param("customerId") Long customerId,
            @Param("categoryId") Long categoryId,
            @Param("tagName") String tagName,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    /**
     * Count tickets by status
     */
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = :status AND t.deletedAt IS NULL")
    long countByStatus(@Param("status") TicketStatus status);

    /**
     * Count tickets by assignee
     */
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignee = :assignee AND t.deletedAt IS NULL")
    long countByAssignee(@Param("assignee") User assignee);

    /**
     * Count unassigned tickets
     */
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignee IS NULL AND t.deletedAt IS NULL")
    long countUnassignedTickets();

    /**
     * Find tickets created in date range
     */
    @Query("SELECT t FROM Ticket t WHERE t.createdAt BETWEEN :startDate AND :endDate AND t.deletedAt IS NULL ORDER BY t.createdAt DESC")
    Page<Ticket> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    /**
     * Find tickets due soon (within specified hours)
     */
    @EntityGraph(attributePaths = {"customer", "assignee", "category"})
    @Query("SELECT t FROM Ticket t WHERE t.dueDate BETWEEN :now AND :dueSoon AND t.status NOT IN :finalStatuses AND t.deletedAt IS NULL ORDER BY t.dueDate ASC")
    List<Ticket> findTicketsDueSoon(@Param("now") LocalDateTime now, @Param("dueSoon") LocalDateTime dueSoon, @Param("finalStatuses") List<TicketStatus> finalStatuses);

    /**
     * Get ticket statistics by status
     */
    @Query("SELECT t.status, COUNT(t) FROM Ticket t WHERE t.deletedAt IS NULL GROUP BY t.status")
    List<Object[]> getTicketStatsByStatus();

    /**
     * Get ticket statistics by priority
     */
    @Query("SELECT t.priority, COUNT(t) FROM Ticket t WHERE t.deletedAt IS NULL GROUP BY t.priority")
    List<Object[]> getTicketStatsByPriority();

    /**
     * Find recently updated tickets
     */
    @EntityGraph(attributePaths = {"customer", "assignee", "category"})
    @Query("SELECT t FROM Ticket t WHERE t.updatedAt >= :since AND t.deletedAt IS NULL ORDER BY t.updatedAt DESC")
    List<Ticket> findRecentlyUpdated(@Param("since") LocalDateTime since);

    /**
     * Update ticket status
     */
    @Modifying
    @Query("UPDATE Ticket t SET t.status = :status, t.updatedAt = :updatedAt WHERE t.id = :ticketId")
    void updateStatus(@Param("ticketId") Long ticketId, @Param("status") TicketStatus status, @Param("updatedAt") LocalDateTime updatedAt);

    /**
     * Assign ticket to user
     */
    @Modifying
    @Query("UPDATE Ticket t SET t.assignee = :assignee, t.updatedAt = :updatedAt WHERE t.id = :ticketId")
    void assignTicket(@Param("ticketId") Long ticketId, @Param("assignee") User assignee, @Param("updatedAt") LocalDateTime updatedAt);

    /**
     * Soft delete ticket
     */
    @Modifying
    @Query("UPDATE Ticket t SET t.deletedAt = :deletedAt WHERE t.id = :ticketId")
    void softDelete(@Param("ticketId") Long ticketId, @Param("deletedAt") LocalDateTime deletedAt);
}
