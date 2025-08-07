package com.example.demo.controller;

import com.example.demo.dto.response.TagResponse;
import com.example.demo.exception.ErrorResponse;
import com.example.demo.service.TagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for tag management operations.
 * Provides endpoints for listing and searching tags.
 */
@Slf4j
@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
@Tag(name = "Tags", description = "Tag management operations")
public class TagController {

    private final TagService tagService;

    @Operation(
            summary = "Get all tags",
            description = "Retrieves all tags with pagination and optional search."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tags retrieved successfully")
    })
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('AGENT') or hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<TagResponse>> getAllTags(
            @Parameter(description = "Search term for tag names") @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        
        log.debug("Getting tags with search: {}", search);
        Page<TagResponse> tags = tagService.getAllTags(search, pageable);
        return ResponseEntity.ok(tags);
    }
}
