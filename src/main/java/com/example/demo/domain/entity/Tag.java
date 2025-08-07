package com.example.demo.domain.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tag entity for flexible ticket labeling and categorization.
 * Provides a many-to-many relationship with tickets for flexible organization.
 */
@Entity
@Table(name = "tags", indexes = {
        @Index(name = "idx_tag_name", columnList = "name"),
        @Index(name = "idx_tag_color", columnList = "color")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tag extends BaseEntity {

    @NotBlank(message = "Tag name is required")
    @Size(max = 50, message = "Tag name must not exceed 50 characters")
    @Column(name = "name", unique = true, nullable = false, length = 50)
    private String name;

    @Size(max = 200, message = "Description must not exceed 200 characters")
    @Column(name = "description", length = 200)
    private String description;

    @Size(max = 7, message = "Color must be a valid hex color code")
    @Column(name = "color", length = 7)
    @Builder.Default
    private String color = "#6B7280"; // Default gray color

    @Column(name = "usage_count", nullable = false)
    @Builder.Default
    private Long usageCount = 0L;

    // Many-to-many relationship with tickets
    @ManyToMany(mappedBy = "tags", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Ticket> tickets = new HashSet<>();

    // Business methods
    public void incrementUsage() {
        this.usageCount++;
    }

    public void decrementUsage() {
        if (this.usageCount > 0) {
            this.usageCount--;
        }
    }

    public boolean isPopular() {
        return usageCount >= 10;
    }

    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
        ticket.getTags().add(this);
        incrementUsage();
    }

    public void removeTicket(Ticket ticket) {
        tickets.remove(ticket);
        ticket.getTags().remove(this);
        decrementUsage();
    }

    @Override
    public String toString() {
        return "Tag{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", color='" + color + '\'' +
                ", usageCount=" + usageCount +
                '}';
    }
}
