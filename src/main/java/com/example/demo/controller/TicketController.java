package com.example.demo.controller;

import com.example.demo.domain.entity.User;
import com.example.demo.dto.request.TicketCreateRequest;
import com.example.demo.dto.request.TicketFilterRequest;
import com.example.demo.dto.request.TicketUpdateRequest;
import com.example.demo.dto.response.TicketResponse;
import com.example.demo.exception.ErrorResponse;
import com.example.demo.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for ticket management operations.
 * Provides endpoints for creating, updating, and querying tickets with role-based access control.
 */
@Slf4j
@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Ticket management operations")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;

    @Operation(
            summary = "Create a new ticket",
            description = "Creates a new support ticket. Customers can only create tickets for themselves, while agents and admins can create tickets for any customer."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ticket created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody TicketCreateRequest request,
            @AuthenticationPrincipal User currentUser) {
        
        log.debug("Creating ticket with title: {}", request.getTitle());
        TicketResponse response = ticketService.createTicket(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Update an existing ticket",
            description = "Updates an existing ticket. Users can only update tickets they have permission to modify."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ticket updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ticket not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{ticketId}")
    public ResponseEntity<TicketResponse> updateTicket(
            @Parameter(description = "Ticket ID") @PathVariable Long ticketId,
            @Valid @RequestBody TicketUpdateRequest request,
            @AuthenticationPrincipal User currentUser) {
        
        log.debug("Updating ticket with ID: {}", ticketId);
        TicketResponse response = ticketService.updateTicket(ticketId, request, currentUser);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Get ticket by ID",
            description = "Retrieves a ticket by its ID. Users can only access tickets they have permission to view."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ticket retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ticket not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{ticketId}")
    public ResponseEntity<TicketResponse> getTicket(
            @Parameter(description = "Ticket ID") @PathVariable Long ticketId,
            @AuthenticationPrincipal User currentUser) {
        
        return ticketService.getTicketById(ticketId, currentUser)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }



    @Operation(
            summary = "Get tickets with filtering and pagination",
            description = "Retrieves tickets with advanced filtering, sorting, and pagination. Results are filtered based on user permissions."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tickets retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid filter parameters", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<Page<TicketResponse>> getTickets(
            @Parameter(description = "Filter criteria") @ModelAttribute TicketFilterRequest filter,
            @AuthenticationPrincipal User currentUser) {

        log.debug("Getting tickets with filter: {}", filter);
        Page<TicketResponse> tickets = ticketService.getTickets(filter, currentUser);
        return ResponseEntity.ok(tickets);
    }

    @Operation(
            summary = "Delete a ticket",
            description = "Soft deletes a ticket. Only admins can delete tickets."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Ticket deleted successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied - Admin only", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ticket not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping("/{ticketId}")
    public ResponseEntity<Void> deleteTicket(
            @Parameter(description = "Ticket ID") @PathVariable Long ticketId,
            @AuthenticationPrincipal User currentUser) {

        log.debug("Deleting ticket with ID: {}", ticketId);
        ticketService.deleteTicket(ticketId, currentUser);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Assign ticket to agent",
            description = "Assigns a ticket to an agent. Only agents and admins can assign tickets."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ticket assigned successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ticket or agent not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PutMapping("/{ticketId}/assign/{agentId}")
    public ResponseEntity<TicketResponse> assignTicket(
            @Parameter(description = "Ticket ID") @PathVariable Long ticketId,
            @Parameter(description = "Agent ID") @PathVariable Long agentId,
            @AuthenticationPrincipal User currentUser) {

        log.debug("Assigning ticket {} to agent {}", ticketId, agentId);
        TicketResponse response = ticketService.assignTicket(ticketId, agentId, currentUser);
        return ResponseEntity.ok(response);
    }
}
