package com.example.demo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a new comment on a ticket.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create a new comment on a ticket")
public class CommentCreateRequest {

    @NotBlank(message = "Content is required")
    @Size(max = 2000, message = "Content must not exceed 2000 characters")
    @Schema(description = "Comment content", required = true)
    private String content;

    @Schema(description = "Whether this is an internal comment (visible only to agents/admins)", example = "false")
    @Builder.Default
    private Boolean internal = false;
}
