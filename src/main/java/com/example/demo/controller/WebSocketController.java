package com.example.demo.controller;

import com.example.demo.service.NotificationService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;

import java.util.Map;

/**
 * WebSocket controller for handling real-time messaging and interactions.
 */
@Controller
public class WebSocketController {

    private final NotificationService notificationService;

    public WebSocketController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Handle typing indicators for ticket comments
     */
    @MessageMapping("/tickets/{ticketId}/typing")
    public void handleTyping(
            @DestinationVariable Long ticketId,
            @Payload Map<String, Object> payload,
            SimpMessageHeaderAccessor headerAccessor) {

        // Get username from the authentication
        String username = getUsernameFromHeaders(headerAccessor);
        if (username == null) {
            System.out.println("Typing indicator received but user is null for ticket: " + ticketId);
            return;
        }

        System.out.println("Handling typing indicator for ticket: " + ticketId + " from user: " + username);

        Boolean isTyping = (Boolean) payload.get("isTyping");
        if (isTyping == null) {
            isTyping = false;
        }

        notificationService.notifyTyping(ticketId, username, isTyping);
    }

    /**
     * Handle user presence updates
     */
    @MessageMapping("/presence")
    public void handlePresence(
            @Payload Map<String, Object> payload,
            SimpMessageHeaderAccessor headerAccessor) {

        String username = getUsernameFromHeaders(headerAccessor);
        if (username == null) {
            System.out.println("Presence update received but user is null");
            return;
        }

        System.out.println("Handling presence update from user: " + username);

        Boolean online = (Boolean) payload.get("online");
        if (online == null) {
            online = true;
        }

        notificationService.notifyUserPresence(username, online);
    }

    /**
     * Handle ticket subscription (user starts watching a ticket)
     */
    @MessageMapping("/tickets/{ticketId}/subscribe")
    @SendToUser("/queue/subscription")
    public Map<String, Object> subscribeToTicket(
            @DestinationVariable Long ticketId,
            SimpMessageHeaderAccessor headerAccessor) {

        String username = getUsernameFromHeaders(headerAccessor);
        if (username == null) {
            System.out.println("Subscription request received but user is null for ticket: " + ticketId);
            return Map.of("type", "ERROR", "message", "Authentication required");
        }

        System.out.println("User " + username + " subscribed to ticket: " + ticketId);

        return Map.of(
            "type", "SUBSCRIPTION_CONFIRMED",
            "ticketId", ticketId,
            "message", "Successfully subscribed to ticket updates"
        );
    }

    /**
     * Handle ticket unsubscription
     */
    @MessageMapping("/tickets/{ticketId}/unsubscribe")
    @SendToUser("/queue/subscription")
    public Map<String, Object> unsubscribeFromTicket(
            @DestinationVariable Long ticketId,
            SimpMessageHeaderAccessor headerAccessor) {

        String username = getUsernameFromHeaders(headerAccessor);
        if (username == null) {
            System.out.println("Unsubscription request received but user is null for ticket: " + ticketId);
            return Map.of("type", "ERROR", "message", "Authentication required");
        }

        System.out.println("User " + username + " unsubscribed from ticket: " + ticketId);

        return Map.of(
            "type", "UNSUBSCRIPTION_CONFIRMED",
            "ticketId", ticketId,
            "message", "Successfully unsubscribed from ticket updates"
        );
    }

    /**
     * Handle ping/pong for connection health
     */
    @MessageMapping("/ping")
    @SendToUser("/queue/pong")
    public Map<String, Object> handlePing(SimpMessageHeaderAccessor headerAccessor) {
        String username = getUsernameFromHeaders(headerAccessor);
        if (username == null) {
            System.out.println("Ping received but user is null");
            return Map.of("type", "PONG", "timestamp", System.currentTimeMillis(), "user", "anonymous");
        }

        System.out.println("Ping received from user: " + username);

        return Map.of(
            "type", "PONG",
            "timestamp", System.currentTimeMillis(),
            "user", username
        );
    }

    /**
     * Handle general chat messages (for future use)
     */
    @MessageMapping("/chat")
    public void handleChatMessage(
            @Payload Map<String, Object> payload,
            SimpMessageHeaderAccessor headerAccessor) {

        String username = getUsernameFromHeaders(headerAccessor);
        if (username == null) {
            System.out.println("Chat message received but user is null");
            return;
        }

        System.out.println("Chat message from user: " + username);

        // This can be extended for general chat functionality
        // For now, we'll just log it
    }

    /**
     * Helper method to extract username from WebSocket headers
     */
    private String getUsernameFromHeaders(SimpMessageHeaderAccessor headerAccessor) {
        Authentication authentication = (Authentication) headerAccessor.getUser();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            return userDetails.getUsername();
        }
        return null;
    }
}
