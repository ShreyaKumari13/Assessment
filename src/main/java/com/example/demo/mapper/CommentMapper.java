package com.example.demo.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.example.demo.domain.entity.Comment;
import com.example.demo.dto.request.CommentCreateRequest;
import com.example.demo.dto.response.CommentResponse;

/**
 * MapStruct mapper for Comment entity and DTOs.
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    uses = {UserMapper.class}
)
public interface CommentMapper {

    /**
     * Convert Comment entity to CommentResponse DTO
     */
    @Named("toResponse")
    @Mapping(target = "author", source = "author")
    @Mapping(target = "ticketId", source = "ticket.id")
    CommentResponse toResponse(Comment comment);

    /**
     * Convert list of Comment entities to list of CommentResponse DTOs
     */
    List<CommentResponse> toResponseList(List<Comment> comments);

    /**
     * Convert CommentCreateRequest DTO to Comment entity
     */
    @Mapping(target = "edited", constant = "false")
    @Mapping(target = "originalContent", ignore = true)
    @Mapping(target = "ticket", ignore = true) // Set separately
    @Mapping(target = "author", ignore = true) // Set separately
    Comment toEntity(CommentCreateRequest request);
}
