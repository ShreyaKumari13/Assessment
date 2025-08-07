package com.example.demo.dto.request;

import com.example.demo.domain.enums.TicketPriority;
import com.example.demo.domain.enums.TicketStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Request DTO for updating an existing ticket.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to update an existing support ticket")
public class TicketUpdateRequest {

    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Schema(description = "Updated ticket title", example = "Unable to login to the system - RESOLVED")
    private String title;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    @Schema(description = "Updated description of the issue")
    private String description;

    @Schema(description = "Updated ticket status", example = "IN_PROGRESS")
    private TicketStatus status;

    @Schema(description = "Updated ticket priority level", example = "HIGH")
    private TicketPriority priority;

    @Schema(description = "Updated category ID for ticket classification", example = "2")
    private Long categoryId;

    @Schema(description = "Updated due date for ticket resolution")
    private LocalDateTime dueDate;

    @Schema(description = "Updated estimated hours to resolve the ticket", example = "6.0")
    private Double estimatedHours;

    @Schema(description = "Actual hours spent on the ticket", example = "5.5")
    private Double actualHours;

    @Schema(description = "Assignee user ID (for admin/agent use)", example = "456")
    private Long assigneeId;

    @Size(max = 1000, message = "Resolution notes must not exceed 1000 characters")
    @Schema(description = "Resolution notes when closing the ticket")
    private String resolutionNotes;

    @Schema(description = "Updated list of tag names to associate with the ticket")
    private List<String> tags;
}
