package com.example.demo.service;

import com.example.demo.domain.entity.User;
import com.example.demo.dto.response.CommentResponse;
import com.example.demo.dto.response.TicketResponse;

/**
 * Service interface for real-time notifications.
 * Handles WebSocket-based notifications for ticket updates, comments, and system events.
 */
public interface NotificationService {

    /**
     * Notify about new ticket creation
     */
    void notifyNewTicket(TicketResponse ticket);

    /**
     * Notify about ticket updates (status, assignee, etc.)
     */
    void notifyTicketUpdate(TicketResponse ticket, String updateType, User updatedBy);

    /**
     * Notify about new comments on a ticket
     */
    void notifyNewComment(CommentResponse comment, Long ticketId);

    /**
     * Notify about ticket assignment changes
     */
    void notifyTicketAssignment(TicketResponse ticket, User assignedTo, User assignedBy);

    /**
     * Notify about ticket status changes
     */
    void notifyTicketStatusChange(TicketResponse ticket, String oldStatus, String newStatus, User changedBy);

    /**
     * Send notification to specific user
     */
    void notifyUser(String username, String type, Object payload);

    /**
     * Send notification to all agents
     */
    void notifyAllAgents(String type, Object payload);

    /**
     * Send notification to all users watching a ticket
     */
    void notifyTicketWatchers(Long ticketId, String type, Object payload);

    /**
     * Notify about user presence (online/offline)
     */
    void notifyUserPresence(String username, boolean online);

    /**
     * Notify about typing indicators
     */
    void notifyTyping(Long ticketId, String username, boolean isTyping);
}
