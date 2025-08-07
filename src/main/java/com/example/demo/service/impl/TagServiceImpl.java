package com.example.demo.service.impl;

import com.example.demo.dto.response.TagResponse;
import com.example.demo.mapper.TagMapper;
import com.example.demo.repository.TagRepository;
import com.example.demo.service.TagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of TagService providing tag management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;
    private final TagMapper tagMapper;

    @Override
    public Page<TagResponse> getAllTags(String search, Pageable pageable) {
        log.debug("Getting all tags with search: {}", search);
        
        if (search != null && !search.trim().isEmpty()) {
            return tagRepository.searchByName(search.trim(), pageable)
                    .map(tagMapper::toResponse);
        } else {
            return tagRepository.findAllActive(pageable)
                    .map(tagMapper::toResponse);
        }
    }

    @Override
    public Optional<TagResponse> getTagById(Long tagId) {
        log.debug("Getting tag by ID: {}", tagId);
        return tagRepository.findById(tagId)
                .filter(tag -> !tag.isDeleted())
                .map(tagMapper::toResponse);
    }

    @Override
    public List<TagResponse> getMostPopularTags(int limit) {
        log.debug("Getting {} most popular tags", limit);
        Pageable pageable = PageRequest.of(0, limit);
        return tagMapper.toResponseList(tagRepository.findMostPopular(pageable));
    }

    @Override
    public List<TagResponse> getPopularTags(long threshold) {
        log.debug("Getting popular tags with threshold: {}", threshold);
        return tagMapper.toResponseList(tagRepository.findPopularTags(threshold));
    }

    @Override
    public Page<TagResponse> searchTags(String searchTerm, Pageable pageable) {
        log.debug("Searching tags with term: {}", searchTerm);
        return tagRepository.searchByName(searchTerm, pageable)
                .map(tagMapper::toResponse);
    }

    @Override
    public List<TagResponse> getUnusedTags() {
        log.debug("Getting unused tags");
        return tagMapper.toResponseList(tagRepository.findUnusedTags());
    }

    @Override
    public List<Object[]> getTagUsageStats() {
        log.debug("Getting tag usage statistics");
        return tagRepository.getTagUsageStats();
    }

    @Override
    public long countActiveTags() {
        log.debug("Counting active tags");
        return tagRepository.countActiveTags();
    }
}
