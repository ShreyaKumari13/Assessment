package com.example.demo.mapper;

import java.util.List;
import java.util.Set;

import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.example.demo.domain.entity.Category;
import com.example.demo.dto.response.CategoryResponse;

/**
 * MapStruct mapper for Category entity and DTOs.
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CategoryMapper {

    /**
     * Convert Category entity to CategoryResponse DTO
     */
    @Named("toResponse")
    @Mapping(target = "fullPath", expression = "java(category.getFullPath())")
    @Mapping(target = "level", expression = "java(category.getLevel())")
    @Mapping(target = "ticketCount", ignore = true) // Will be set separately
    @Mapping(target = "children", ignore = true) // Avoid circular references in basic mapping
    CategoryResponse toResponse(Category category);

    /**
     * Convert list of Category entities to list of CategoryResponse DTOs
     */
    @IterableMapping(qualifiedByName = "toResponse")
    List<CategoryResponse> toResponseList(List<Category> categories);

    /**
     * Convert set of Category entities to set of CategoryResponse DTOs
     */
    @IterableMapping(qualifiedByName = "toResponse")
    Set<CategoryResponse> toResponseSet(Set<Category> categories);

    /**
     * Create a simple CategoryResponse with minimal information (for nested objects)
     */
    @Named("toSimpleResponse")
    @Mapping(target = "fullPath", expression = "java(category.getFullPath())")
    @Mapping(target = "level", expression = "java(category.getLevel())")
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "children", ignore = true)
    @Mapping(target = "ticketCount", ignore = true)
    CategoryResponse toSimpleResponse(Category category);


}
