package com.example.demo.repository.specification;

import com.example.demo.domain.entity.Ticket;
import com.example.demo.domain.enums.TicketPriority;
import com.example.demo.domain.enums.TicketStatus;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for dynamic Ticket querying.
 * Provides type-safe, composable query building for complex filtering scenarios.
 */
public class TicketSpecification {

    /**
     * Base specification to exclude soft-deleted tickets
     */
    public static Specification<Ticket> notDeleted() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.isNull(root.get("deletedAt"));
    }

    /**
     * Filter by ticket status
     */
    public static Specification<Ticket> hasStatus(TicketStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) return criteriaBuilder.conjunction();
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    /**
     * Filter by ticket priority
     */
    public static Specification<Ticket> hasPriority(TicketPriority priority) {
        return (root, query, criteriaBuilder) -> {
            if (priority == null) return criteriaBuilder.conjunction();
            return criteriaBuilder.equal(root.get("priority"), priority);
        };
    }

    /**
     * Filter by assignee ID
     */
    public static Specification<Ticket> hasAssignee(Long assigneeId) {
        return (root, query, criteriaBuilder) -> {
            if (assigneeId == null) return criteriaBuilder.conjunction();
            return criteriaBuilder.equal(root.get("assignee").get("id"), assigneeId);
        };
    }

    /**
     * Filter by customer ID
     */
    public static Specification<Ticket> hasCustomer(Long customerId) {
        return (root, query, criteriaBuilder) -> {
            if (customerId == null) return criteriaBuilder.conjunction();
            return criteriaBuilder.equal(root.get("customer").get("id"), customerId);
        };
    }

    /**
     * Filter by category ID
     */
    public static Specification<Ticket> hasCategory(Long categoryId) {
        return (root, query, criteriaBuilder) -> {
            if (categoryId == null) return criteriaBuilder.conjunction();
            return criteriaBuilder.equal(root.get("category").get("id"), categoryId);
        };
    }

    /**
     * Filter by tag name
     */
    public static Specification<Ticket> hasTag(String tagName) {
        return (root, query, criteriaBuilder) -> {
            if (tagName == null || tagName.trim().isEmpty()) return criteriaBuilder.conjunction();
            
            Join<Object, Object> tagsJoin = root.join("tags", JoinType.LEFT);
            return criteriaBuilder.equal(
                criteriaBuilder.lower(tagsJoin.get("name")), 
                tagName.toLowerCase()
            );
        };
    }

    /**
     * Search by keyword in title, description, or ticket number
     */
    public static Specification<Ticket> containsKeyword(String keyword) {
        return (root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) return criteriaBuilder.conjunction();
            
            String searchPattern = "%" + keyword.toLowerCase() + "%";
            
            Predicate titleMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("title")), searchPattern
            );
            Predicate descriptionMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("description")), searchPattern
            );
            Predicate ticketNumberMatch = criteriaBuilder.like(
                criteriaBuilder.lower(root.get("ticketNumber")), searchPattern
            );
            
            return criteriaBuilder.or(titleMatch, descriptionMatch, ticketNumberMatch);
        };
    }

    /**
     * Filter by creation date range
     */
    public static Specification<Ticket> createdBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Filter by due date range
     */
    public static Specification<Ticket> dueBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("dueDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("dueDate"), endDate));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Filter overdue tickets
     */
    public static Specification<Ticket> isOverdue() {
        return (root, query, criteriaBuilder) -> {
            LocalDateTime now = LocalDateTime.now();
            
            Predicate dueDatePassed = criteriaBuilder.lessThan(root.get("dueDate"), now);
            Predicate notClosed = criteriaBuilder.notEqual(root.get("status"), TicketStatus.CLOSED);
            Predicate notCancelled = criteriaBuilder.notEqual(root.get("status"), TicketStatus.CANCELLED);
            
            return criteriaBuilder.and(dueDatePassed, notClosed, notCancelled);
        };
    }

    /**
     * Filter unassigned tickets
     */
    public static Specification<Ticket> isUnassigned() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.isNull(root.get("assignee"));
    }

    /**
     * Filter tickets with high priority (URGENT or CRITICAL)
     */
    public static Specification<Ticket> isHighPriority() {
        return (root, query, criteriaBuilder) -> {
            Predicate urgent = criteriaBuilder.equal(root.get("priority"), TicketPriority.URGENT);
            Predicate critical = criteriaBuilder.equal(root.get("priority"), TicketPriority.CRITICAL);
            return criteriaBuilder.or(urgent, critical);
        };
    }

    /**
     * Filter tickets by multiple statuses
     */
    public static Specification<Ticket> hasStatusIn(List<TicketStatus> statuses) {
        return (root, query, criteriaBuilder) -> {
            if (statuses == null || statuses.isEmpty()) return criteriaBuilder.conjunction();
            return root.get("status").in(statuses);
        };
    }

    /**
     * Filter tickets by multiple priorities
     */
    public static Specification<Ticket> hasPriorityIn(List<TicketPriority> priorities) {
        return (root, query, criteriaBuilder) -> {
            if (priorities == null || priorities.isEmpty()) return criteriaBuilder.conjunction();
            return root.get("priority").in(priorities);
        };
    }

    /**
     * Complex filter combining multiple criteria
     */
    public static Specification<Ticket> withFilters(
            TicketStatus status,
            TicketPriority priority,
            Long assigneeId,
            Long customerId,
            Long categoryId,
            String tagName,
            String keyword,
            LocalDateTime createdAfter,
            LocalDateTime createdBefore,
            Boolean isOverdue,
            Boolean isUnassigned
    ) {
        Specification<Ticket> spec = notDeleted();
        spec = spec.and(hasStatus(status));
        spec = spec.and(hasPriority(priority));
        spec = spec.and(hasAssignee(assigneeId));
        spec = spec.and(hasCustomer(customerId));
        spec = spec.and(hasCategory(categoryId));
        spec = spec.and(hasTag(tagName));
        spec = spec.and(containsKeyword(keyword));
        spec = spec.and(createdBetween(createdAfter, createdBefore));
        if (isOverdue != null && isOverdue) {
            spec = spec.and(isOverdue());
        }
        if (isUnassigned != null && isUnassigned) {
            spec = spec.and(isUnassigned());
        }
        return spec;
    }
}
