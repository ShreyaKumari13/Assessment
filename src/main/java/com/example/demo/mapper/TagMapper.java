package com.example.demo.mapper;

import com.example.demo.domain.entity.Tag;
import com.example.demo.dto.response.TagResponse;
import org.mapstruct.*;

import java.util.List;
import java.util.Set;

/**
 * MapStruct mapper for Tag entity and DTOs.
 */
@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface TagMapper {

    /**
     * Convert Tag entity to TagResponse DTO
     */
    @Named("toResponse")
    @Mapping(target = "popular", expression = "java(tag.isPopular())")
    TagResponse toResponse(Tag tag);

    /**
     * Convert list of Tag entities to list of TagResponse DTOs
     */
    @IterableMapping(qualifiedByName = "toResponse")
    List<TagResponse> toResponseList(List<Tag> tags);

    /**
     * Convert set of Tag entities to set of TagResponse DTOs
     */
    @IterableMapping(qualifiedByName = "toResponse")
    Set<TagResponse> toResponseSet(Set<Tag> tags);

    /**
     * Create a simple TagResponse with minimal information (for nested objects)
     */
    @Named("toSimpleResponse")
    @Mapping(target = "popular", expression = "java(tag.isPopular())")
    @Mapping(target = "description", ignore = true)
    TagResponse toSimpleResponse(Tag tag);
}
