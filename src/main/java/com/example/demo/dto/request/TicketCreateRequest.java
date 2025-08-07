package com.example.demo.dto.request;

import com.example.demo.domain.enums.TicketPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Request DTO for creating a new ticket.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a new support ticket")
public class TicketCreateRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Schema(description = "Ticket title", example = "Unable to login to the system", required = true)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    @Schema(description = "Detailed description of the issue", required = true)
    private String description;

    @NotNull(message = "Priority is required")
    @Schema(description = "Ticket priority level", example = "MEDIUM", required = true)
    private TicketPriority priority;

    @Schema(description = "Category ID for ticket classification", example = "1")
    private Long categoryId;

    @Schema(description = "Due date for ticket resolution")
    private LocalDateTime dueDate;

    @Schema(description = "Estimated hours to resolve the ticket", example = "4.5")
    private Double estimatedHours;

    @Schema(description = "List of tag names to associate with the ticket")
    private List<String> tags;

    @Schema(description = "Customer ID (for admin/agent use)", example = "123")
    private Long customerId; // Only used by admins/agents when creating tickets for customers
}
