package com.example.demo.mapper;

import java.util.List;
import java.util.Set;

import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.example.demo.domain.entity.User;
import com.example.demo.dto.request.UserCreateRequest;
import com.example.demo.dto.response.UserResponse;

/**
 * MapStruct mapper for User entity and DTOs.
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    /**
     * Convert User entity to UserResponse DTO
     */
    @Named("toResponse")
    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    UserResponse toResponse(User user);

    /**
     * Convert list of User entities to list of UserResponse DTOs
     */
    @IterableMapping(qualifiedByName = "toResponse")
    List<UserResponse> toResponseList(List<User> users);

    /**
     * Convert set of User entities to set of UserResponse DTOs
     */
    @IterableMapping(qualifiedByName = "toResponse")
    Set<UserResponse> toResponseSet(Set<User> users);

    /**
     * Convert UserCreateRequest DTO to User entity
     */
    @Mapping(target = "emailVerified", constant = "false")
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "failedLoginAttempts", constant = "0")
    @Mapping(target = "lockedUntil", ignore = true)
    @Mapping(target = "customerTickets", ignore = true)
    @Mapping(target = "assignedTickets", ignore = true)
    @Mapping(target = "comments", ignore = true)
    User toEntity(UserCreateRequest request);

    /**
     * Update User entity from UserCreateRequest DTO (for updates)
     */
    @Mapping(target = "password", ignore = true) // Don't update password through this method
    @Mapping(target = "emailVerified", ignore = true)
    @Mapping(target = "lastLoginAt", ignore = true)
    @Mapping(target = "failedLoginAttempts", ignore = true)
    @Mapping(target = "lockedUntil", ignore = true)
    @Mapping(target = "customerTickets", ignore = true)
    @Mapping(target = "assignedTickets", ignore = true)
    @Mapping(target = "comments", ignore = true)
    void updateEntity(@MappingTarget User user, UserCreateRequest request);

    /**
     * Create a simple UserResponse with minimal information (for nested objects)
     */
    @Named("toSimpleResponse")
    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    @Mapping(target = "lastLoginAt", ignore = true)
    UserResponse toSimpleResponse(User user);
}
