package com.example.demo.service.impl;

import com.example.demo.domain.entity.User;
import com.example.demo.domain.enums.UserRole;
import com.example.demo.dto.response.CommentResponse;
import com.example.demo.dto.response.TicketResponse;
import com.example.demo.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementation of NotificationService for real-time WebSocket notifications.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void notifyNewTicket(TicketResponse ticket) {
        log.debug("Sending new ticket notification for ticket: {}", ticket.getId());
        
        Map<String, Object> notification = createNotification(
            "NEW_TICKET", 
            "New ticket created: " + ticket.getTitle(),
            ticket
        );
        
        // Notify all agents and admins about new tickets
        messagingTemplate.convertAndSend("/topic/tickets/new", notification);
        
        // Notify the customer who created the ticket
        if (ticket.getCustomer() != null) {
            notifyUser(ticket.getCustomer().getUsername(), "TICKET_CREATED", notification);
        }
    }

    @Override
    public void notifyTicketUpdate(TicketResponse ticket, String updateType, User updatedBy) {
        log.debug("Sending ticket update notification for ticket: {} type: {}", ticket.getId(), updateType);
        
        Map<String, Object> notification = createNotification(
            "TICKET_UPDATE",
            String.format("Ticket %s updated by %s", ticket.getTicketNumber(), updatedBy.getFullName()),
            Map.of(
                "ticket", ticket,
                "updateType", updateType,
                "updatedBy", updatedBy.getFullName()
            )
        );
        
        // Notify all users watching this ticket
        notifyTicketWatchers(ticket.getId(), "TICKET_UPDATE", notification);
        
        // Notify specific ticket channel
        messagingTemplate.convertAndSend("/topic/tickets/" + ticket.getId() + "/updates", notification);
    }

    @Override
    public void notifyNewComment(CommentResponse comment, Long ticketId) {
        log.debug("Sending new comment notification for ticket: {}", ticketId);
        
        Map<String, Object> notification = createNotification(
            "NEW_COMMENT",
            String.format("New comment by %s", comment.getAuthor().getFullName()),
            Map.of(
                "comment", comment,
                "ticketId", ticketId
            )
        );
        
        // Notify all users watching this ticket
        notifyTicketWatchers(ticketId, "NEW_COMMENT", notification);
        
        // Notify specific ticket channel
        messagingTemplate.convertAndSend("/topic/tickets/" + ticketId + "/comments", notification);
    }

    @Override
    public void notifyTicketAssignment(TicketResponse ticket, User assignedTo, User assignedBy) {
        log.debug("Sending ticket assignment notification for ticket: {}", ticket.getId());
        
        Map<String, Object> notification = createNotification(
            "TICKET_ASSIGNED",
            String.format("Ticket %s assigned to %s by %s",
                ticket.getTicketNumber(),
                assignedTo.getFullName(),
                assignedBy.getFullName()),
            Map.of(
                "ticket", ticket,
                "assignedTo", assignedTo.getFullName(),
                "assignedBy", assignedBy.getFullName()
            )
        );
        
        // Notify the assigned agent
        notifyUser(assignedTo.getUsername(), "TICKET_ASSIGNED", notification);
        
        // Notify the customer
        if (ticket.getCustomer() != null) {
            notifyUser(ticket.getCustomer().getUsername(), "TICKET_ASSIGNED", notification);
        }
        
        // Notify ticket watchers
        notifyTicketWatchers(ticket.getId(), "TICKET_ASSIGNED", notification);
    }

    @Override
    public void notifyTicketStatusChange(TicketResponse ticket, String oldStatus, String newStatus, User changedBy) {
        log.debug("Sending ticket status change notification for ticket: {}", ticket.getId());
        
        Map<String, Object> notification = createNotification(
            "STATUS_CHANGE",
            String.format("Ticket %s status changed from %s to %s by %s",
                ticket.getTicketNumber(), oldStatus, newStatus, changedBy.getFullName()),
            Map.of(
                "ticket", ticket,
                "oldStatus", oldStatus,
                "newStatus", newStatus,
                "changedBy", changedBy.getFullName()
            )
        );
        
        // Notify ticket watchers
        notifyTicketWatchers(ticket.getId(), "STATUS_CHANGE", notification);
        
        // Notify specific ticket channel
        messagingTemplate.convertAndSend("/topic/tickets/" + ticket.getId() + "/status", notification);
    }

    @Override
    public void notifyUser(String username, String type, Object payload) {
        log.debug("Sending notification to user: {} type: {}", username, type);
        messagingTemplate.convertAndSendToUser(username, "/queue/notifications", 
            createNotification(type, "", payload));
    }

    @Override
    public void notifyAllAgents(String type, Object payload) {
        log.debug("Sending notification to all agents, type: {}", type);
        messagingTemplate.convertAndSend("/topic/agents/notifications", 
            createNotification(type, "", payload));
    }

    @Override
    public void notifyTicketWatchers(Long ticketId, String type, Object payload) {
        log.debug("Sending notification to ticket watchers for ticket: {}", ticketId);
        messagingTemplate.convertAndSend("/topic/tickets/" + ticketId + "/watchers", 
            createNotification(type, "", payload));
    }

    @Override
    public void notifyUserPresence(String username, boolean online) {
        System.out.println("Sending presence notification for user: " + username + " online: " + online);

        // Handle null username
        String safeUsername = username != null ? username : "anonymous";

        Map<String, Object> data = new HashMap<>();
        data.put("username", safeUsername);
        data.put("online", online);
        data.put("timestamp", LocalDateTime.now());

        Map<String, Object> notification = createNotification(
            "USER_PRESENCE",
            "",
            data
        );

        messagingTemplate.convertAndSend("/topic/presence", notification);
    }

    @Override
    public void notifyTyping(Long ticketId, String username, boolean isTyping) {
        System.out.println("Sending typing notification for ticket: " + ticketId + " user: " + username + " typing: " + isTyping);

        // Handle null username
        String safeUsername = username != null ? username : "anonymous";

        Map<String, Object> data = new HashMap<>();
        data.put("ticketId", ticketId);
        data.put("username", safeUsername);
        data.put("isTyping", isTyping);
        data.put("timestamp", LocalDateTime.now());

        Map<String, Object> notification = createNotification(
            "TYPING_INDICATOR",
            "",
            data
        );

        messagingTemplate.convertAndSend("/topic/tickets/" + ticketId + "/typing", notification);
    }

    /**
     * Create a standardized notification object
     */
    private Map<String, Object> createNotification(String type, String message, Object data) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", type);
        notification.put("message", message);
        notification.put("data", data);
        notification.put("timestamp", LocalDateTime.now());
        return notification;
    }
}
