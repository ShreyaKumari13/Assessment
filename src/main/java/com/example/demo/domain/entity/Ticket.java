package com.example.demo.domain.entity;

import com.example.demo.domain.enums.TicketPriority;
import com.example.demo.domain.enums.TicketStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Ticket entity representing a support request or issue.
 * Central entity in the ticketing system with relationships to users, categories, tags, and comments.
 */
@Entity
@Table(name = "tickets", indexes = {
        @Index(name = "idx_ticket_number", columnList = "ticket_number"),
        @Index(name = "idx_ticket_status", columnList = "status"),
        @Index(name = "idx_ticket_priority", columnList = "priority"),
        @Index(name = "idx_ticket_customer", columnList = "customer_id"),
        @Index(name = "idx_ticket_assignee", columnList = "assignee_id"),
        @Index(name = "idx_ticket_category", columnList = "category_id"),
        @Index(name = "idx_ticket_created_at", columnList = "created_at"),
        @Index(name = "idx_ticket_due_date", columnList = "due_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket extends BaseEntity {

    @Column(name = "ticket_number", unique = true, nullable = false, length = 20)
    private String ticketNumber;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    @Column(name = "description", nullable = false, length = 5000)
    private String description;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TicketStatus status = TicketStatus.OPEN;

    @NotNull(message = "Priority is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    @Builder.Default
    private TicketPriority priority = TicketPriority.MEDIUM;

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Size(max = 1000, message = "Resolution notes must not exceed 1000 characters")
    @Column(name = "resolution_notes", length = 1000)
    private String resolutionNotes;

    @Column(name = "estimated_hours")
    private Double estimatedHours;

    @Column(name = "actual_hours")
    private Double actualHours;

    // Relationships
    @NotNull(message = "Customer is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    @Builder.Default
    private Set<Comment> comments = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "ticket_tags",
            joinColumns = @JoinColumn(name = "ticket_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<Tag> tags = new HashSet<>();

    // Business methods
    public void assignTo(User agent) {
        this.assignee = agent;
        if (this.status == TicketStatus.OPEN) {
            this.status = TicketStatus.IN_PROGRESS;
        }
    }

    public void unassign() {
        this.assignee = null;
        if (this.status == TicketStatus.IN_PROGRESS) {
            this.status = TicketStatus.OPEN;
        }
    }

    public void resolve(String resolutionNotes) {
        this.status = TicketStatus.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
        this.resolutionNotes = resolutionNotes;
    }

    public void close() {
        this.status = TicketStatus.CLOSED;
        this.closedAt = LocalDateTime.now();
        if (this.resolvedAt == null) {
            this.resolvedAt = LocalDateTime.now();
        }
    }

    public void reopen() {
        if (this.status == TicketStatus.CLOSED || this.status == TicketStatus.RESOLVED) {
            this.status = this.assignee != null ? TicketStatus.IN_PROGRESS : TicketStatus.OPEN;
            this.resolvedAt = null;
            this.closedAt = null;
            this.resolutionNotes = null;
        }
    }

    public boolean isOverdue() {
        return dueDate != null && dueDate.isBefore(LocalDateTime.now()) && !status.isFinal();
    }

    public boolean isAssigned() {
        return assignee != null;
    }

    public boolean canBeModifiedBy(User user) {
        if (user.hasRole(com.example.demo.domain.enums.UserRole.ADMIN)) {
            return true;
        }
        if (user.hasRole(com.example.demo.domain.enums.UserRole.AGENT)) {
            return isAssigned() && assignee.equals(user);
        }
        if (user.hasRole(com.example.demo.domain.enums.UserRole.CUSTOMER)) {
            return customer.equals(user) && status.isModifiable();
        }
        return false;
    }

    public void addTag(Tag tag) {
        tags.add(tag);
        tag.getTickets().add(this);
        tag.incrementUsage();
    }

    public void removeTag(Tag tag) {
        tags.remove(tag);
        tag.getTickets().remove(this);
        tag.decrementUsage();
    }

    public void addComment(Comment comment) {
        comments.add(comment);
        comment.setTicket(this);
    }

    @PrePersist
    private void generateTicketNumber() {
        if (ticketNumber == null) {
            // Generate ticket number: TKT-YYYYMMDD-XXXXX
            String dateStr = LocalDateTime.now().toString().substring(0, 10).replace("-", "");
            String randomStr = String.format("%05d", (int) (Math.random() * 100000));
            this.ticketNumber = "TKT-" + dateStr + "-" + randomStr;
        }
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + getId() +
                ", ticketNumber='" + ticketNumber + '\'' +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", priority=" + priority +
                '}';
    }
}
