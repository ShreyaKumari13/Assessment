package com.example.demo.mapper;

import com.example.demo.domain.entity.Ticket;
import com.example.demo.dto.request.TicketCreateRequest;
import com.example.demo.dto.request.TicketUpdateRequest;
import com.example.demo.dto.response.TicketResponse;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Ticket entity and DTOs.
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = {UserMapper.class, CategoryMapper.class, TagMapper.class}
)
public interface TicketMapper {

    /**
     * Convert Ticket entity to TicketResponse DTO
     */
    @Named("toResponse")
    @Mapping(target = "overdue", expression = "java(ticket.isOverdue())")
    @Mapping(target = "customer", source = "customer")
    @Mapping(target = "assignee", source = "assignee")
    @Mapping(target = "commentCount", ignore = true) // Will be set separately
    TicketResponse toResponse(Ticket ticket);

    /**
     * Convert list of Ticket entities to list of TicketResponse DTOs
     */
    @IterableMapping(qualifiedByName = "toResponse")
    List<TicketResponse> toResponseList(List<Ticket> tickets);

    /**
     * Convert TicketCreateRequest DTO to Ticket entity
     */
    @Mapping(target = "ticketNumber", ignore = true) // Generated automatically
    @Mapping(target = "status", constant = "OPEN")
    @Mapping(target = "resolvedAt", ignore = true)
    @Mapping(target = "closedAt", ignore = true)
    @Mapping(target = "resolutionNotes", ignore = true)
    @Mapping(target = "actualHours", ignore = true)
    @Mapping(target = "customer", ignore = true) // Set separately
    @Mapping(target = "assignee", ignore = true) // Set separately
    @Mapping(target = "category", ignore = true) // Set separately
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "tags", ignore = true) // Set separately
    Ticket toEntity(TicketCreateRequest request);

    /**
     * Update Ticket entity from TicketUpdateRequest DTO
     */
    @Mapping(target = "ticketNumber", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "assignee", ignore = true) // Set separately
    @Mapping(target = "category", ignore = true) // Set separately
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "tags", ignore = true) // Set separately
    @Mapping(target = "resolvedAt", ignore = true) // Set based on status change
    @Mapping(target = "closedAt", ignore = true) // Set based on status change
    void updateEntity(@MappingTarget Ticket ticket, TicketUpdateRequest request);

    /**
     * Create a simple TicketResponse with minimal information (for nested objects)
     */
    @Named("toSimpleResponse")
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "assignee", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "tags", ignore = true)
    @Mapping(target = "commentCount", ignore = true)
    @Mapping(target = "overdue", expression = "java(ticket.isOverdue())")
    TicketResponse toSimpleResponse(Ticket ticket);
}
