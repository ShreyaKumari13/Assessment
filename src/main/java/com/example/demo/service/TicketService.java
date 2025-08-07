package com.example.demo.service;

import com.example.demo.domain.entity.User;
import com.example.demo.domain.enums.TicketPriority;
import com.example.demo.domain.enums.TicketStatus;
import com.example.demo.dto.request.TicketCreateRequest;
import com.example.demo.dto.request.TicketFilterRequest;
import com.example.demo.dto.request.TicketUpdateRequest;
import com.example.demo.dto.response.TicketResponse;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Ticket management operations.
 * Provides business logic for ticket creation, assignment, and lifecycle management.
 */
public interface TicketService {

    /**
     * Create a new ticket
     */
    TicketResponse createTicket(TicketCreateRequest request, User currentUser);

    /**
     * Update an existing ticket
     */
    TicketResponse updateTicket(Long ticketId, TicketUpdateRequest request, User currentUser);

    /**
     * Get ticket by ID
     */
    Optional<TicketResponse> getTicketById(Long ticketId, User currentUser);

    /**
     * Get ticket by ticket number
     */
    Optional<TicketResponse> getTicketByNumber(String ticketNumber, User currentUser);

    /**
     * Get all tickets with filtering and pagination
     */
    Page<TicketResponse> getTickets(TicketFilterRequest filter, User currentUser);

    /**
     * Get tickets for a specific customer
     */
    Page<TicketResponse> getCustomerTickets(Long customerId, TicketFilterRequest filter, User currentUser);

    /**
     * Get tickets assigned to a specific agent
     */
    Page<TicketResponse> getAgentTickets(Long agentId, TicketFilterRequest filter, User currentUser);

    /**
     * Get unassigned tickets
     */
    Page<TicketResponse> getUnassignedTickets(TicketFilterRequest filter, User currentUser);

    /**
     * Assign ticket to an agent
     */
    TicketResponse assignTicket(Long ticketId, Long agentId, User currentUser);

    /**
     * Unassign ticket
     */
    TicketResponse unassignTicket(Long ticketId, User currentUser);

    /**
     * Change ticket status
     */
    TicketResponse changeTicketStatus(Long ticketId, TicketStatus newStatus, String notes, User currentUser);

    /**
     * Change ticket priority
     */
    TicketResponse changeTicketPriority(Long ticketId, TicketPriority newPriority, User currentUser);

    /**
     * Resolve ticket
     */
    TicketResponse resolveTicket(Long ticketId, String resolutionNotes, User currentUser);

    /**
     * Close ticket
     */
    TicketResponse closeTicket(Long ticketId, User currentUser);

    /**
     * Reopen ticket
     */
    TicketResponse reopenTicket(Long ticketId, User currentUser);

    /**
     * Add tags to ticket
     */
    TicketResponse addTagsToTicket(Long ticketId, List<String> tagNames, User currentUser);

    /**
     * Remove tags from ticket
     */
    TicketResponse removeTagsFromTicket(Long ticketId, List<String> tagNames, User currentUser);

    /**
     * Soft delete ticket
     */
    void deleteTicket(Long ticketId, User currentUser);

    /**
     * Get overdue tickets
     */
    List<TicketResponse> getOverdueTickets(User currentUser);

    /**
     * Get tickets due soon (within specified hours)
     */
    List<TicketResponse> getTicketsDueSoon(int hours, User currentUser);

    /**
     * Get recently updated tickets
     */
    List<TicketResponse> getRecentlyUpdatedTickets(LocalDateTime since, User currentUser);

    /**
     * Get ticket statistics
     */
    TicketStatistics getTicketStatistics(User currentUser);

    /**
     * Check if user can access ticket
     */
    boolean canUserAccessTicket(Long ticketId, User user);

    /**
     * Check if user can modify ticket
     */
    boolean canUserModifyTicket(Long ticketId, User user);

    /**
     * Inner class for ticket statistics
     */
    class TicketStatistics {
        private final long totalTickets;
        private final long openTickets;
        private final long inProgressTickets;
        private final long resolvedTickets;
        private final long closedTickets;
        private final long overdueTickets;
        private final long unassignedTickets;
        private final long highPriorityTickets;

        public TicketStatistics(long totalTickets, long openTickets, long inProgressTickets, 
                               long resolvedTickets, long closedTickets, long overdueTickets, 
                               long unassignedTickets, long highPriorityTickets) {
            this.totalTickets = totalTickets;
            this.openTickets = openTickets;
            this.inProgressTickets = inProgressTickets;
            this.resolvedTickets = resolvedTickets;
            this.closedTickets = closedTickets;
            this.overdueTickets = overdueTickets;
            this.unassignedTickets = unassignedTickets;
            this.highPriorityTickets = highPriorityTickets;
        }

        // Getters
        public long getTotalTickets() { return totalTickets; }
        public long getOpenTickets() { return openTickets; }
        public long getInProgressTickets() { return inProgressTickets; }
        public long getResolvedTickets() { return resolvedTickets; }
        public long getClosedTickets() { return closedTickets; }
        public long getOverdueTickets() { return overdueTickets; }
        public long getUnassignedTickets() { return unassignedTickets; }
        public long getHighPriorityTickets() { return highPriorityTickets; }
    }
}
