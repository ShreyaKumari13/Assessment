package com.example.demo.dto.request;

import com.example.demo.domain.enums.TicketPriority;
import com.example.demo.domain.enums.TicketStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Request DTO for filtering tickets with advanced criteria.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Advanced filter criteria for ticket search")
public class TicketFilterRequest {

    @Schema(description = "Filter by ticket status", example = "OPEN")
    private TicketStatus status;

    @Schema(description = "Filter by multiple ticket statuses")
    private List<TicketStatus> statuses;

    @Schema(description = "Filter by ticket priority", example = "HIGH")
    private TicketPriority priority;

    @Schema(description = "Filter by multiple ticket priorities")
    private List<TicketPriority> priorities;

    @Schema(description = "Filter by assignee user ID", example = "123")
    private Long assigneeId;

    @Schema(description = "Filter by customer user ID", example = "456")
    private Long customerId;

    @Schema(description = "Filter by category ID", example = "789")
    private Long categoryId;

    @Schema(description = "Filter by tag name", example = "urgent")
    private String tagName;

    @Schema(description = "Search keyword in title, description, or ticket number", example = "login issue")
    private String keyword;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Filter tickets created after this date")
    private LocalDateTime createdAfter;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Filter tickets created before this date")
    private LocalDateTime createdBefore;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Filter tickets due after this date")
    private LocalDateTime dueAfter;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Filter tickets due before this date")
    private LocalDateTime dueBefore;

    @Schema(description = "Filter only overdue tickets", example = "true")
    private Boolean isOverdue;

    @Schema(description = "Filter only unassigned tickets", example = "false")
    private Boolean isUnassigned;

    @Schema(description = "Filter only high priority tickets (URGENT or CRITICAL)", example = "false")
    private Boolean isHighPriority;

    @Schema(description = "Page number (0-based)", example = "0")
    @Builder.Default
    private Integer page = 0;

    @Schema(description = "Page size", example = "20")
    @Builder.Default
    private Integer size = 20;

    @Schema(description = "Sort field", example = "createdAt")
    @Builder.Default
    private String sortBy = "createdAt";

    @Schema(description = "Sort direction", example = "desc", allowableValues = {"asc", "desc"})
    @Builder.Default
    private String sortDirection = "desc";
}
