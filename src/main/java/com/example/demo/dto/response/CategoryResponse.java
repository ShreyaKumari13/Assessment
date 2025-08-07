package com.example.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Response DTO for category information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Category information response")
public class CategoryResponse {

    @Schema(description = "Category ID", example = "1")
    private Long id;

    @Schema(description = "Category name", example = "Technical Support")
    private String name;

    @Schema(description = "Category description")
    private String description;

    @Schema(description = "Category color code", example = "#3B82F6")
    private String color;

    @Schema(description = "Whether the category is active", example = "true")
    private Boolean active;

    @Schema(description = "Sort order for display", example = "1")
    private Integer sortOrder;

    @Schema(description = "Full hierarchical path", example = "IT > Technical Support")
    private String fullPath;

    @Schema(description = "Category level in hierarchy", example = "1")
    private Integer level;

    @Schema(description = "Parent category information")
    private CategoryResponse parent;

    @Schema(description = "Child categories")
    private Set<CategoryResponse> children;

    @Schema(description = "Number of tickets in this category", example = "25")
    private Long ticketCount;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
