package com.example.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for tag information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Tag information response")
public class TagResponse {

    @Schema(description = "Tag ID", example = "1")
    private Long id;

    @Schema(description = "Tag name", example = "urgent")
    private String name;

    @Schema(description = "Tag description")
    private String description;

    @Schema(description = "Tag color code", example = "#EF4444")
    private String color;

    @Schema(description = "Number of times this tag has been used", example = "15")
    private Long usageCount;

    @Schema(description = "Whether this is a popular tag", example = "true")
    private Boolean popular;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}
