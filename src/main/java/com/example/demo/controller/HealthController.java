package com.example.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * REST controller for health and system information endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/health")
@Tag(name = "Health", description = "System health and information endpoints")
public class HealthController {

    @Operation(
            summary = "Get system health status",
            description = "Returns the current health status of the ticketing system."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Health status retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<Map<String, Object>> getHealth() {
        log.debug("Health check requested");
        
        Map<String, Object> health = Map.of(
            "status", "UP",
            "service", "Ticketing System API",
            "version", "1.0.0",
            "environment", "development",
            "timestamp", LocalDateTime.now()
        );
        
        return ResponseEntity.ok(health);
    }

    @Operation(
            summary = "Get API information",
            description = "Returns detailed information about the API including features and endpoints."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API information retrieved successfully")
    })
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getApiInfo() {
        log.debug("API info requested");
        
        Map<String, Object> info = Map.of(
            "name", "Enterprise Ticketing System API",
            "description", "A scalable, enterprise-grade back-end support ticketing system",
            "version", "1.0.0",
            "documentation", "/swagger-ui.html",
            "apiDocs", "/api-docs",
            "websocketTest", "/websocket-test.html",
            "features", List.of(
                "Real-time collaboration",
                "Role-based access control",
                "JWT authentication",
                "WebSocket notifications",
                "Multi-user ticket watching",
                "Typing indicators",
                "User presence system",
                "Enterprise-grade security"
            ),
            "endpoints", Map.of(
                "authentication", "/auth/*",
                "tickets", "/tickets/*",
                "users", "/users/*",
                "comments", "/tickets/{id}/comments/*",
                "websocket", "/ws"
            )
        );
        
        return ResponseEntity.ok(info);
    }
}
