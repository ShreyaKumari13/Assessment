package com.example.demo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for real-time notifications.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Real-time notification response")
public class NotificationResponse {

    @Schema(description = "Notification type", example = "NEW_TICKET")
    private String type;

    @Schema(description = "Notification message", example = "New ticket created: Unable to login")
    private String message;

    @Schema(description = "Notification data payload")
    private Object data;

    @Schema(description = "Timestamp when notification was created")
    private LocalDateTime timestamp;

    @Schema(description = "Target user (for private notifications)", example = "john.doe")
    private String targetUser;

    @Schema(description = "Source user who triggered the notification", example = "jane.agent")
    private String sourceUser;

    @Schema(description = "Related ticket ID", example = "123")
    private Long ticketId;

    @Schema(description = "Notification priority", example = "HIGH")
    private String priority;

    @Schema(description = "Whether notification has been read", example = "false")
    @Builder.Default
    private Boolean read = false;
}
