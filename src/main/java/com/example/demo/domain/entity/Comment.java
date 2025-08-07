package com.example.demo.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Comment entity representing messages/updates on tickets.
 * Supports both public comments (visible to customers) and internal notes (agent/admin only).
 */
@Entity
@Table(name = "comments", indexes = {
        @Index(name = "idx_comment_ticket", columnList = "ticket_id"),
        @Index(name = "idx_comment_author", columnList = "author_id"),
        @Index(name = "idx_comment_created_at", columnList = "created_at"),
        @Index(name = "idx_comment_internal", columnList = "internal")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comment extends BaseEntity {

    @NotBlank(message = "Content is required")
    @Size(max = 2000, message = "Content must not exceed 2000 characters")
    @Column(name = "content", nullable = false, length = 2000)
    private String content;

    @Column(name = "internal", nullable = false)
    @Builder.Default
    private Boolean internal = false;

    @Column(name = "edited", nullable = false)
    @Builder.Default
    private Boolean edited = false;

    @Size(max = 2000, message = "Original content must not exceed 2000 characters")
    @Column(name = "original_content", length = 2000)
    private String originalContent;

    // Relationships
    @NotNull(message = "Ticket is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @NotNull(message = "Author is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    // Business methods
    public void edit(String newContent) {
        if (!this.content.equals(newContent)) {
            this.originalContent = this.content;
            this.content = newContent;
            this.edited = true;
        }
    }

    public boolean canBeEditedBy(User user) {
        // Only the author can edit their own comments within 24 hours
        if (!author.equals(user)) {
            return false;
        }
        
        // Admin can edit any comment
        if (user.hasRole(com.example.demo.domain.enums.UserRole.ADMIN)) {
            return true;
        }
        
        // Check if comment is within edit window (24 hours)
        return getCreatedAt().plusHours(24).isAfter(java.time.LocalDateTime.now());
    }

    public boolean canBeViewedBy(User user) {
        // Internal comments are only visible to agents and admins
        if (internal) {
            return user.hasRole(com.example.demo.domain.enums.UserRole.AGENT) || 
                   user.hasRole(com.example.demo.domain.enums.UserRole.ADMIN);
        }
        
        // Public comments are visible to everyone involved in the ticket
        return user.equals(ticket.getCustomer()) || 
               user.equals(ticket.getAssignee()) || 
               user.hasRole(com.example.demo.domain.enums.UserRole.ADMIN);
    }

    public boolean isFromCustomer() {
        return author.hasRole(com.example.demo.domain.enums.UserRole.CUSTOMER);
    }

    public boolean isFromAgent() {
        return author.hasRole(com.example.demo.domain.enums.UserRole.AGENT);
    }

    public boolean isFromAdmin() {
        return author.hasRole(com.example.demo.domain.enums.UserRole.ADMIN);
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + getId() +
                ", content='" + content.substring(0, Math.min(content.length(), 50)) + "..." + '\'' +
                ", internal=" + internal +
                ", author=" + (author != null ? author.getUsername() : "null") +
                '}';
    }
}
