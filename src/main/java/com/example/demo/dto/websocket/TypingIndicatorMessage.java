package com.example.demo.dto.websocket;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * WebSocket message for typing indicators.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Typing indicator message for real-time collaboration")
public class TypingIndicatorMessage {

    @Schema(description = "Ticket ID where typing is occurring", example = "123")
    private Long ticketId;

    @Schema(description = "Username of the person typing", example = "john.doe")
    private String username;

    @Schema(description = "Full name of the person typing", example = "John Doe")
    private String fullName;

    @Schema(description = "Whether the user is currently typing", example = "true")
    private Boolean isTyping;

    @Schema(description = "Timestamp of the typing event")
    private LocalDateTime timestamp;

    @Schema(description = "User role", example = "AGENT")
    private String userRole;
}
