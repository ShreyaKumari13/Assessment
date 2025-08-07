package com.example.demo.service.impl;

import com.example.demo.domain.entity.Category;
import com.example.demo.domain.entity.Tag;
import com.example.demo.domain.entity.Ticket;
import com.example.demo.domain.entity.User;
import com.example.demo.domain.enums.TicketPriority;
import com.example.demo.domain.enums.TicketStatus;
import com.example.demo.domain.enums.UserRole;
import com.example.demo.dto.request.TicketCreateRequest;
import com.example.demo.dto.request.TicketFilterRequest;
import com.example.demo.dto.request.TicketUpdateRequest;
import com.example.demo.dto.response.TicketResponse;
import com.example.demo.mapper.TicketMapper;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.CommentRepository;
import com.example.demo.repository.TagRepository;
import com.example.demo.repository.TicketRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.specification.TicketSpecification;
import com.example.demo.service.NotificationService;
import com.example.demo.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementation of TicketService providing ticket management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final CommentRepository commentRepository;
    private final TicketMapper ticketMapper;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public TicketResponse createTicket(TicketCreateRequest request, User currentUser) {
        log.debug("Creating new ticket with title: {}", request.getTitle());

        // Create ticket entity
        Ticket ticket = ticketMapper.toEntity(request);

        // Set customer (admin/agent can create tickets for other customers)
        if (request.getCustomerId() != null && canCreateTicketForCustomer(currentUser)) {
            User customer = userRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found with ID: " + request.getCustomerId()));
            ticket.setCustomer(customer);
        } else {
            ticket.setCustomer(currentUser);
        }

        // Set category if provided
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found with ID: " + request.getCategoryId()));
            ticket.setCategory(category);
        }

        // Process tags
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            Set<Tag> tags = processTicketTags(request.getTags());
            ticket.setTags(tags);
        }

        // Save ticket
        Ticket savedTicket = ticketRepository.save(ticket);
        log.info("Created new ticket with ID: {} and number: {}", savedTicket.getId(), savedTicket.getTicketNumber());

        TicketResponse response = enrichTicketResponse(ticketMapper.toResponse(savedTicket));

        // Send real-time notification for new ticket
        notificationService.notifyNewTicket(response);

        return response;
    }

    @Override
    @Transactional
    public TicketResponse updateTicket(Long ticketId, TicketUpdateRequest request, User currentUser) {
        log.debug("Updating ticket with ID: {}", ticketId);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        // Store original status for status change logic
        TicketStatus originalStatus = ticket.getStatus();

        // Update basic fields
        ticketMapper.updateEntity(ticket, request);

        // Handle status changes
        if (request.getStatus() != null && !request.getStatus().equals(originalStatus)) {
            handleStatusChange(ticket, request.getStatus(), request.getResolutionNotes());
        }

        // Handle assignee changes
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new IllegalArgumentException("Assignee not found with ID: " + request.getAssigneeId()));
            ticket.assignTo(assignee);
        }

        // Handle category changes
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Category not found with ID: " + request.getCategoryId()));
            ticket.setCategory(category);
        }

        // Handle tag changes
        if (request.getTags() != null) {
            updateTicketTags(ticket, request.getTags());
        }

        Ticket savedTicket = ticketRepository.save(ticket);
        log.info("Updated ticket with ID: {}", savedTicket.getId());

        TicketResponse response = enrichTicketResponse(ticketMapper.toResponse(savedTicket));

        // Send real-time notifications for ticket updates
        notificationService.notifyTicketUpdate(response, "TICKET_UPDATED", currentUser);

        // Send specific notifications for status changes
        if (request.getStatus() != null && !request.getStatus().equals(originalStatus)) {
            notificationService.notifyTicketStatusChange(response,
                originalStatus.name(), request.getStatus().name(), currentUser);
        }

        // Send specific notifications for assignee changes
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId()).orElse(null);
            if (assignee != null) {
                notificationService.notifyTicketAssignment(response, assignee, currentUser);
            }
        }

        return response;
    }

    @Override
    public Optional<TicketResponse> getTicketById(Long ticketId, User currentUser) {
        return ticketRepository.findById(ticketId)
                .filter(ticket -> canUserAccessTicket(ticket, currentUser))
                .map(ticketMapper::toResponse)
                .map(this::enrichTicketResponse);
    }

    @Override
    public Optional<TicketResponse> getTicketByNumber(String ticketNumber, User currentUser) {
        return ticketRepository.findByTicketNumber(ticketNumber)
                .filter(ticket -> canUserAccessTicket(ticket, currentUser))
                .map(ticketMapper::toResponse)
                .map(this::enrichTicketResponse);
    }

    @Override
    public Page<TicketResponse> getTickets(TicketFilterRequest filter, User currentUser) {
        Specification<Ticket> spec = buildTicketSpecification(filter, currentUser);
        Pageable pageable = buildPageable(filter);

        return ticketRepository.findAll(spec, pageable)
                .map(ticketMapper::toResponse)
                .map(this::enrichTicketResponse);
    }

    @Override
    public Page<TicketResponse> getCustomerTickets(Long customerId, TicketFilterRequest filter, User currentUser) {
        // Validate access to customer tickets
        if (!canAccessCustomerTickets(customerId, currentUser)) {
            throw new SecurityException("Access denied to customer tickets");
        }

        filter.setCustomerId(customerId);
        return getTickets(filter, currentUser);
    }

    @Override
    public Page<TicketResponse> getAgentTickets(Long agentId, TicketFilterRequest filter, User currentUser) {
        // Validate access to agent tickets
        if (!canAccessAgentTickets(agentId, currentUser)) {
            throw new SecurityException("Access denied to agent tickets");
        }

        filter.setAssigneeId(agentId);
        return getTickets(filter, currentUser);
    }

    @Override
    public Page<TicketResponse> getUnassignedTickets(TicketFilterRequest filter, User currentUser) {
        // Only agents and admins can see unassigned tickets
        if (!currentUser.hasRole(UserRole.AGENT) && !currentUser.hasRole(UserRole.ADMIN)) {
            throw new SecurityException("Access denied to unassigned tickets");
        }

        filter.setIsUnassigned(true);
        return getTickets(filter, currentUser);
    }

    @Override
    @Transactional
    public TicketResponse assignTicket(Long ticketId, Long agentId, User currentUser) {
        log.debug("Assigning ticket {} to agent {}", ticketId, agentId);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new IllegalArgumentException("Agent not found with ID: " + agentId));

        if (!agent.hasRole(UserRole.AGENT) && !agent.hasRole(UserRole.ADMIN)) {
            throw new IllegalArgumentException("User is not an agent or admin");
        }

        ticket.assignTo(agent);
        Ticket savedTicket = ticketRepository.save(ticket);

        log.info("Assigned ticket {} to agent {}", ticketId, agentId);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    @Override
    @Transactional
    public TicketResponse unassignTicket(Long ticketId, User currentUser) {
        log.debug("Unassigning ticket {}", ticketId);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        ticket.unassign();
        Ticket savedTicket = ticketRepository.save(ticket);

        log.info("Unassigned ticket {}", ticketId);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    @Override
    @Transactional
    public TicketResponse changeTicketStatus(Long ticketId, TicketStatus newStatus, String notes, User currentUser) {
        log.debug("Changing ticket {} status to {}", ticketId, newStatus);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        handleStatusChange(ticket, newStatus, notes);
        Ticket savedTicket = ticketRepository.save(ticket);

        log.info("Changed ticket {} status to {}", ticketId, newStatus);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    @Override
    @Transactional
    public TicketResponse changeTicketPriority(Long ticketId, TicketPriority newPriority, User currentUser) {
        log.debug("Changing ticket {} priority to {}", ticketId, newPriority);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        ticket.setPriority(newPriority);
        Ticket savedTicket = ticketRepository.save(ticket);

        log.info("Changed ticket {} priority to {}", ticketId, newPriority);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    // Helper methods will be added in the next part due to length constraints
    private Ticket getTicketEntityById(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found with ID: " + ticketId));
    }

    private void validateTicketAccess(Ticket ticket, User user, boolean requireModifyAccess) {
        if (requireModifyAccess) {
            if (!ticket.canBeModifiedBy(user)) {
                throw new SecurityException("Access denied to modify ticket");
            }
        } else {
            if (!canUserAccessTicket(ticket, user)) {
                throw new SecurityException("Access denied to view ticket");
            }
        }
    }

    private boolean canUserAccessTicket(Ticket ticket, User user) {
        if (user.hasRole(UserRole.ADMIN)) {
            return true;
        }
        if (user.hasRole(UserRole.AGENT)) {
            // Agents can access all tickets (for enterprise support model)
            return true;
        }
        if (user.hasRole(UserRole.CUSTOMER)) {
            return ticket.getCustomer().equals(user);
        }
        return false;
    }

    private boolean canCreateTicketForCustomer(User user) {
        return user.hasRole(UserRole.ADMIN) || user.hasRole(UserRole.AGENT);
    }

    private boolean canAccessCustomerTickets(Long customerId, User currentUser) {
        if (currentUser.hasRole(UserRole.ADMIN)) {
            return true;
        }
        if (currentUser.hasRole(UserRole.AGENT)) {
            return true; // Agents can see all customer tickets
        }
        return currentUser.getId().equals(customerId); // Customers can only see their own
    }

    private boolean canAccessAgentTickets(Long agentId, User currentUser) {
        if (currentUser.hasRole(UserRole.ADMIN)) {
            return true;
        }
        return currentUser.getId().equals(agentId); // Agents can only see their own assigned tickets
    }

    private TicketResponse enrichTicketResponse(TicketResponse response) {
        // Add comment count
        if (response.getId() != null) {
            Ticket ticket = ticketRepository.findById(response.getId()).orElse(null);
            if (ticket != null) {
                long commentCount = commentRepository.countByTicket(ticket);
                response.setCommentCount(commentCount);
            }
        }
        return response;
    }

    @Override
    @Transactional
    public TicketResponse resolveTicket(Long ticketId, String resolutionNotes, User currentUser) {
        log.debug("Resolving ticket {}", ticketId);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        ticket.resolve(resolutionNotes);
        Ticket savedTicket = ticketRepository.save(ticket);

        log.info("Resolved ticket {}", ticketId);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    @Override
    @Transactional
    public TicketResponse closeTicket(Long ticketId, User currentUser) {
        log.debug("Closing ticket {}", ticketId);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        ticket.close();
        Ticket savedTicket = ticketRepository.save(ticket);

        log.info("Closed ticket {}", ticketId);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    @Override
    @Transactional
    public TicketResponse reopenTicket(Long ticketId, User currentUser) {
        log.debug("Reopening ticket {}", ticketId);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        ticket.reopen();
        Ticket savedTicket = ticketRepository.save(ticket);

        log.info("Reopened ticket {}", ticketId);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    @Override
    @Transactional
    public TicketResponse addTagsToTicket(Long ticketId, List<String> tagNames, User currentUser) {
        log.debug("Adding tags to ticket {}: {}", ticketId, tagNames);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        Set<Tag> newTags = processTicketTags(tagNames);
        for (Tag tag : newTags) {
            ticket.addTag(tag);
        }

        Ticket savedTicket = ticketRepository.save(ticket);
        log.info("Added tags to ticket {}", ticketId);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    @Override
    @Transactional
    public TicketResponse removeTagsFromTicket(Long ticketId, List<String> tagNames, User currentUser) {
        log.debug("Removing tags from ticket {}: {}", ticketId, tagNames);

        Ticket ticket = getTicketEntityById(ticketId);
        validateTicketAccess(ticket, currentUser, true);

        for (String tagName : tagNames) {
            tagRepository.findByNameIgnoreCase(tagName).ifPresent(ticket::removeTag);
        }

        Ticket savedTicket = ticketRepository.save(ticket);
        log.info("Removed tags from ticket {}", ticketId);
        return enrichTicketResponse(ticketMapper.toResponse(savedTicket));
    }

    @Override
    @Transactional
    public void deleteTicket(Long ticketId, User currentUser) {
        log.debug("Soft deleting ticket {}", ticketId);

        Ticket ticket = getTicketEntityById(ticketId);
        if (!currentUser.hasRole(UserRole.ADMIN)) {
            throw new SecurityException("Only admins can delete tickets");
        }

        ticketRepository.softDelete(ticketId, LocalDateTime.now());
        log.info("Soft deleted ticket {}", ticketId);
    }

    @Override
    public List<TicketResponse> getOverdueTickets(User currentUser) {
        List<TicketStatus> finalStatuses = List.of(TicketStatus.CLOSED, TicketStatus.CANCELLED);
        List<Ticket> overdueTickets = ticketRepository.findOverdueTickets(LocalDateTime.now(), finalStatuses);

        return overdueTickets.stream()
                .filter(ticket -> canUserAccessTicket(ticket, currentUser))
                .map(ticketMapper::toResponse)
                .map(this::enrichTicketResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TicketResponse> getTicketsDueSoon(int hours, User currentUser) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueSoon = now.plusHours(hours);
        List<TicketStatus> finalStatuses = List.of(TicketStatus.CLOSED, TicketStatus.CANCELLED);

        List<Ticket> ticketsDueSoon = ticketRepository.findTicketsDueSoon(now, dueSoon, finalStatuses);

        return ticketsDueSoon.stream()
                .filter(ticket -> canUserAccessTicket(ticket, currentUser))
                .map(ticketMapper::toResponse)
                .map(this::enrichTicketResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TicketResponse> getRecentlyUpdatedTickets(LocalDateTime since, User currentUser) {
        List<Ticket> recentTickets = ticketRepository.findRecentlyUpdated(since);

        return recentTickets.stream()
                .filter(ticket -> canUserAccessTicket(ticket, currentUser))
                .map(ticketMapper::toResponse)
                .map(this::enrichTicketResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TicketStatistics getTicketStatistics(User currentUser) {
        // For customers, only show their own ticket statistics
        if (currentUser.hasRole(UserRole.CUSTOMER)) {
            return getCustomerTicketStatistics(currentUser.getId());
        }

        // For agents and admins, show global statistics
        long totalTickets = ticketRepository.count();
        long openTickets = ticketRepository.countByStatus(TicketStatus.OPEN);
        long inProgressTickets = ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long resolvedTickets = ticketRepository.countByStatus(TicketStatus.RESOLVED);
        long closedTickets = ticketRepository.countByStatus(TicketStatus.CLOSED);
        long unassignedTickets = ticketRepository.countUnassignedTickets();

        // Count overdue tickets
        List<TicketStatus> finalStatuses = List.of(TicketStatus.CLOSED, TicketStatus.CANCELLED);
        long overdueTickets = ticketRepository.findOverdueTickets(LocalDateTime.now(), finalStatuses).size();

        // Count high priority tickets
        Specification<Ticket> highPrioritySpec = TicketSpecification.isHighPriority()
                .and(TicketSpecification.notDeleted());
        long highPriorityTickets = ticketRepository.count(highPrioritySpec);

        return new TicketStatistics(totalTickets, openTickets, inProgressTickets,
                                  resolvedTickets, closedTickets, overdueTickets,
                                  unassignedTickets, highPriorityTickets);
    }

    @Override
    public boolean canUserAccessTicket(Long ticketId, User user) {
        return ticketRepository.findById(ticketId)
                .map(ticket -> canUserAccessTicket(ticket, user))
                .orElse(false);
    }

    @Override
    public boolean canUserModifyTicket(Long ticketId, User user) {
        return ticketRepository.findById(ticketId)
                .map(ticket -> ticket.canBeModifiedBy(user))
                .orElse(false);
    }

    // Helper methods
    private Set<Tag> processTicketTags(List<String> tagNames) {
        Set<Tag> tags = new HashSet<>();
        for (String tagName : tagNames) {
            Tag tag = tagRepository.findByNameIgnoreCase(tagName)
                    .orElseGet(() -> {
                        Tag newTag = Tag.builder()
                                .name(tagName.toLowerCase())
                                .description("Auto-created tag")
                                .build();
                        return tagRepository.save(newTag);
                    });
            tags.add(tag);
        }
        return tags;
    }

    private void updateTicketTags(Ticket ticket, List<String> newTagNames) {
        // Remove all existing tags
        Set<Tag> currentTags = new HashSet<>(ticket.getTags());
        for (Tag tag : currentTags) {
            ticket.removeTag(tag);
        }

        // Add new tags
        if (!newTagNames.isEmpty()) {
            Set<Tag> newTags = processTicketTags(newTagNames);
            for (Tag tag : newTags) {
                ticket.addTag(tag);
            }
        }
    }

    private void handleStatusChange(Ticket ticket, TicketStatus newStatus, String notes) {
        TicketStatus oldStatus = ticket.getStatus();
        ticket.setStatus(newStatus);

        switch (newStatus) {
            case RESOLVED:
                if (notes != null) {
                    ticket.resolve(notes);
                } else {
                    ticket.setResolvedAt(LocalDateTime.now());
                }
                break;
            case CLOSED:
                ticket.close();
                break;
            case OPEN:
            case IN_PROGRESS:
                if (oldStatus == TicketStatus.RESOLVED || oldStatus == TicketStatus.CLOSED) {
                    ticket.reopen();
                }
                break;
        }
    }

    private Specification<Ticket> buildTicketSpecification(TicketFilterRequest filter, User currentUser) {
        Specification<Ticket> spec = TicketSpecification.notDeleted();

        // Apply user-based filtering
        if (currentUser.hasRole(UserRole.CUSTOMER)) {
            spec = spec.and(TicketSpecification.hasCustomer(currentUser.getId()));
        }
        // Agents and Admins can see all tickets (no additional filtering)
        // Admins can see all tickets (no additional filtering)

        // Apply filter criteria
        return TicketSpecification.withFilters(
                filter.getStatus(),
                filter.getPriority(),
                filter.getAssigneeId(),
                filter.getCustomerId(),
                filter.getCategoryId(),
                filter.getTagName(),
                filter.getKeyword(),
                filter.getCreatedAfter(),
                filter.getCreatedBefore(),
                filter.getIsOverdue(),
                filter.getIsUnassigned()
        ).and(spec);
    }

    private Pageable buildPageable(TicketFilterRequest filter) {
        Sort.Direction direction = "desc".equalsIgnoreCase(filter.getSortDirection())
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, filter.getSortBy());
        return PageRequest.of(filter.getPage(), filter.getSize(), sort);
    }

    private TicketStatistics getCustomerTicketStatistics(Long customerId) {
        Specification<Ticket> customerSpec = TicketSpecification.hasCustomer(customerId)
                .and(TicketSpecification.notDeleted());

        long totalTickets = ticketRepository.count(customerSpec);
        long openTickets = ticketRepository.count(customerSpec.and(TicketSpecification.hasStatus(TicketStatus.OPEN)));
        long inProgressTickets = ticketRepository.count(customerSpec.and(TicketSpecification.hasStatus(TicketStatus.IN_PROGRESS)));
        long resolvedTickets = ticketRepository.count(customerSpec.and(TicketSpecification.hasStatus(TicketStatus.RESOLVED)));
        long closedTickets = ticketRepository.count(customerSpec.and(TicketSpecification.hasStatus(TicketStatus.CLOSED)));
        long overdueTickets = ticketRepository.count(customerSpec.and(TicketSpecification.isOverdue()));
        long highPriorityTickets = ticketRepository.count(customerSpec.and(TicketSpecification.isHighPriority()));

        return new TicketStatistics(totalTickets, openTickets, inProgressTickets,
                                  resolvedTickets, closedTickets, overdueTickets,
                                  0, highPriorityTickets); // Customers don't see unassigned count
    }
}
