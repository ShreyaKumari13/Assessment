package com.example.demo.service.impl;

import com.example.demo.domain.entity.Comment;
import com.example.demo.domain.entity.Ticket;
import com.example.demo.domain.entity.User;
import com.example.demo.domain.enums.UserRole;
import com.example.demo.dto.request.CommentCreateRequest;
import com.example.demo.dto.response.CommentResponse;
import com.example.demo.mapper.CommentMapper;
import com.example.demo.repository.CommentRepository;
import com.example.demo.repository.TicketRepository;
import com.example.demo.service.CommentService;
import com.example.demo.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementation of CommentService providing comment management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final CommentMapper commentMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public CommentResponse createComment(Long ticketId, CommentCreateRequest request, User currentUser) {
        log.debug("Creating comment on ticket {} by user {}", ticketId, currentUser.getId());

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        // Validate user can comment on this ticket
        if (!canUserCommentOnTicket(ticket, currentUser)) {
            throw new SecurityException("Access denied to comment on this ticket");
        }

        // Create comment
        Comment comment = commentMapper.toEntity(request);
        comment.setTicket(ticket);
        comment.setAuthor(currentUser);

        // Only agents and admins can create internal comments
        if (request.getInternal() && !currentUser.hasRole(UserRole.AGENT) && !currentUser.hasRole(UserRole.ADMIN)) {
            comment.setInternal(false);
        }

        Comment savedComment = commentRepository.save(comment);
        log.info("Created comment with ID: {} on ticket {}", savedComment.getId(), ticketId);

        CommentResponse response = commentMapper.toResponse(savedComment);

        // Send real-time notification for new comment
        notificationService.notifyNewComment(response, ticketId);

        return response;
    }

    @Override
    @Transactional
    public CommentResponse updateComment(Long commentId, CommentCreateRequest request, User currentUser) {
        log.debug("Updating comment {} by user {}", commentId, currentUser.getId());

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found with ID: " + commentId));

        // Validate user can edit this comment
        if (!comment.canBeEditedBy(currentUser)) {
            throw new SecurityException("Access denied to edit this comment");
        }

        // Update comment content
        comment.edit(request.getContent());

        Comment savedComment = commentRepository.save(comment);
        log.info("Updated comment with ID: {}", savedComment.getId());

        return commentMapper.toResponse(savedComment);
    }

    @Override
    public Optional<CommentResponse> getCommentById(Long commentId, User currentUser) {
        return commentRepository.findById(commentId)
                .filter(comment -> comment.canBeViewedBy(currentUser))
                .map(commentMapper::toResponse);
    }

    @Override
    public List<CommentResponse> getTicketComments(Long ticketId, User currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        // Validate user can view ticket comments
        if (!canUserViewTicketComments(ticket, currentUser)) {
            throw new SecurityException("Access denied to view ticket comments");
        }

        List<Comment> comments = commentRepository.findByTicketOrderByCreatedAt(ticket);

        return comments.stream()
                .filter(comment -> comment.canBeViewedBy(currentUser))
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CommentResponse> getPublicTicketComments(Long ticketId, User currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        // Validate user can view ticket comments
        if (!canUserViewTicketComments(ticket, currentUser)) {
            throw new SecurityException("Access denied to view ticket comments");
        }

        List<Comment> comments = commentRepository.findPublicCommentsByTicket(ticket);

        return comments.stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CommentResponse> getInternalTicketComments(Long ticketId, User currentUser) {
        // Only agents and admins can view internal comments
        if (!currentUser.hasRole(UserRole.AGENT) && !currentUser.hasRole(UserRole.ADMIN)) {
            throw new SecurityException("Access denied to view internal comments");
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));

        // Validate user can view ticket comments
        if (!canUserViewTicketComments(ticket, currentUser)) {
            throw new SecurityException("Access denied to view ticket comments");
        }

        List<Comment> comments = commentRepository.findInternalCommentsByTicket(ticket);

        return comments.stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, User currentUser) {
        log.debug("Deleting comment {} by user {}", commentId, currentUser.getId());

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found with ID: " + commentId));

        // Only admins or comment authors can delete comments
        if (!currentUser.hasRole(UserRole.ADMIN) && !comment.getAuthor().equals(currentUser)) {
            throw new SecurityException("Access denied to delete this comment");
        }

        commentRepository.softDelete(commentId, LocalDateTime.now());
        log.info("Deleted comment with ID: {}", commentId);
    }

    @Override
    public boolean canUserViewComment(Long commentId, User user) {
        return commentRepository.findById(commentId)
                .map(comment -> comment.canBeViewedBy(user))
                .orElse(false);
    }

    @Override
    public boolean canUserEditComment(Long commentId, User user) {
        return commentRepository.findById(commentId)
                .map(comment -> comment.canBeEditedBy(user))
                .orElse(false);
    }

    // Helper methods
    private boolean canUserCommentOnTicket(Ticket ticket, User user) {
        // Customers can comment on their own tickets
        if (user.hasRole(UserRole.CUSTOMER)) {
            return ticket.getCustomer().equals(user);
        }

        // Agents can comment on any ticket (enterprise support model)
        if (user.hasRole(UserRole.AGENT)) {
            return true;
        }

        // Admins can comment on any ticket
        return user.hasRole(UserRole.ADMIN);
    }

    private boolean canUserViewTicketComments(Ticket ticket, User user) {
        // Same logic as commenting - if you can comment, you can view comments
        return canUserCommentOnTicket(ticket, user);
    }
}
