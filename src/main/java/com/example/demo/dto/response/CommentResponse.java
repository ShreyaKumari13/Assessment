package com.example.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for comment information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Comment information response")
public class CommentResponse {

    @Schema(description = "Comment ID", example = "1")
    private Long id;

    @Schema(description = "Comment content")
    private String content;

    @Schema(description = "Whether this is an internal comment", example = "false")
    private Boolean internal;

    @Schema(description = "Whether the comment has been edited", example = "false")
    private Boolean edited;

    @Schema(description = "Original content before editing (if edited)")
    private String originalContent;

    @Schema(description = "Comment author information")
    private UserResponse author;

    @Schema(description = "Ticket ID this comment belongs to", example = "123")
    private Long ticketId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
