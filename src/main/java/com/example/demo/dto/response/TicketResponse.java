package com.example.demo.dto.response;

import com.example.demo.domain.enums.TicketPriority;
import com.example.demo.domain.enums.TicketStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Response DTO for ticket information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ticket information response")
public class TicketResponse {

    @Schema(description = "Ticket ID", example = "1")
    private Long id;

    @Schema(description = "Unique ticket number", example = "TKT-20250807-12345")
    private String ticketNumber;

    @Schema(description = "Ticket title", example = "Unable to login to the system")
    private String title;

    @Schema(description = "Ticket description")
    private String description;

    @Schema(description = "Current ticket status", example = "OPEN")
    private TicketStatus status;

    @Schema(description = "Ticket priority level", example = "MEDIUM")
    private TicketPriority priority;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Due date for resolution")
    private LocalDateTime dueDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Resolution timestamp")
    private LocalDateTime resolvedAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Closure timestamp")
    private LocalDateTime closedAt;

    @Schema(description = "Resolution notes")
    private String resolutionNotes;

    @Schema(description = "Estimated hours to resolve", example = "4.5")
    private Double estimatedHours;

    @Schema(description = "Actual hours spent", example = "5.0")
    private Double actualHours;

    @Schema(description = "Whether the ticket is overdue", example = "false")
    private Boolean overdue;

    @Schema(description = "Customer information")
    private UserResponse customer;

    @Schema(description = "Assigned agent information")
    private UserResponse assignee;

    @Schema(description = "Category information")
    private CategoryResponse category;

    @Schema(description = "Associated tags")
    private Set<TagResponse> tags;

    @Schema(description = "Number of comments", example = "3")
    private Long commentCount;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
