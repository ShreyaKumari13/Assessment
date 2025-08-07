package com.example.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * REST controller for the home page and welcome endpoints.
 */
@Slf4j
@RestController
@Tag(name = "Home", description = "Welcome and home page endpoints")
public class HomeController {

    @Operation(
            summary = "Welcome page",
            description = "Returns welcome information and available endpoints for the Ticketing System API."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Welcome information retrieved successfully")
    })
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> welcome() {
        log.debug("Welcome page requested");
        
        Map<String, Object> welcome = Map.of(
            "message", "Welcome to the Enterprise Ticketing System API",
            "description", "A scalable, enterprise-grade back-end support ticketing system",
            "version", "1.0.0",
            "timestamp", LocalDateTime.now(),
            "status", "RUNNING",
            "documentation", Map.of(
                "swagger", "/swagger-ui.html",
                "apiDocs", "/api-docs",
                "websocketTest", "/websocket-test.html"
            ),
            "endpoints", Map.of(
                "authentication", "/auth/*",
                "tickets", "/tickets/*",
                "users", "/users/*",
                "health", "/health/*",
                "websocket", "/ws"
            ),
            "features", List.of(
                "JWT Authentication & Authorization",
                "Role-based Access Control (CUSTOMER/AGENT/ADMIN)",
                "Real-time WebSocket notifications",
                "Comprehensive ticket management",
                "User management system",
                "Enterprise-grade security",
                "API documentation with Swagger",
                "Health monitoring"
            ),
            "quickStart", Map.of(
                "1", "Visit /swagger-ui.html for interactive API documentation",
                "2", "Register a new user via POST /auth/register",
                "3", "Login via POST /auth/login to get JWT token",
                "4", "Use the JWT token in Authorization header for protected endpoints",
                "5", "Create tickets, manage users, and explore the API"
            )
        );
        
        return ResponseEntity.ok(welcome);
    }
}
