package com.example.demo.exception;

/**
 * Exception thrown when a requested resource is not found.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static ResourceNotFoundException forTicket(Long ticketId) {
        return new ResourceNotFoundException("Ticket not found with ID: " + ticketId);
    }

    public static ResourceNotFoundException forTicket(String ticketNumber) {
        return new ResourceNotFoundException("Ticket not found with number: " + ticketNumber);
    }

    public static ResourceNotFoundException forUser(Long userId) {
        return new ResourceNotFoundException("User not found with ID: " + userId);
    }

    public static ResourceNotFoundException forUser(String username) {
        return new ResourceNotFoundException("User not found with username: " + username);
    }

    public static ResourceNotFoundException forComment(Long commentId) {
        return new ResourceNotFoundException("Comment not found with ID: " + commentId);
    }

    public static ResourceNotFoundException forCategory(Long categoryId) {
        return new ResourceNotFoundException("Category not found with ID: " + categoryId);
    }

    public static ResourceNotFoundException forTag(Long tagId) {
        return new ResourceNotFoundException("Tag not found with ID: " + tagId);
    }
}
