package com.example.demo.dto.websocket;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * WebSocket message for user presence updates.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "User presence message for real-time status updates")
public class UserPresenceMessage {

    @Schema(description = "Username", example = "john.doe")
    private String username;

    @Schema(description = "Full name", example = "John Doe")
    private String fullName;

    @Schema(description = "Whether the user is online", example = "true")
    private Boolean online;

    @Schema(description = "User role", example = "AGENT")
    private String userRole;

    @Schema(description = "Last activity timestamp")
    private LocalDateTime lastActivity;

    @Schema(description = "Status message", example = "Available for support")
    private String status;
}
