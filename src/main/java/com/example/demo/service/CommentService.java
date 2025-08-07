package com.example.demo.service;

import com.example.demo.domain.entity.User;
import com.example.demo.dto.request.CommentCreateRequest;
import com.example.demo.dto.response.CommentResponse;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Comment management operations.
 * Provides business logic for comment creation, editing, and access control.
 */
public interface CommentService {

    /**
     * Create a new comment on a ticket
     */
    CommentResponse createComment(Long ticketId, CommentCreateRequest request, User currentUser);

    /**
     * Update an existing comment
     */
    CommentResponse updateComment(Long commentId, CommentCreateRequest request, User currentUser);

    /**
     * Get comment by ID
     */
    Optional<CommentResponse> getCommentById(Long commentId, User currentUser);

    /**
     * Get all comments for a ticket
     */
    List<CommentResponse> getTicketComments(Long ticketId, User currentUser);

    /**
     * Get public comments for a ticket (visible to customers)
     */
    List<CommentResponse> getPublicTicketComments(Long ticketId, User currentUser);

    /**
     * Get internal comments for a ticket (agent/admin only)
     */
    List<CommentResponse> getInternalTicketComments(Long ticketId, User currentUser);

    /**
     * Soft delete a comment
     */
    void deleteComment(Long commentId, User currentUser);

    /**
     * Check if user can view comment
     */
    boolean canUserViewComment(Long commentId, User user);

    /**
     * Check if user can edit comment
     */
    boolean canUserEditComment(Long commentId, User user);
}
