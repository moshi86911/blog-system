package com.example.blog.service.impl;

import com.example.blog.dto.request.TagRequest;
import com.example.blog.dto.response.TagResponse;
import com.example.blog.entity.Tag;
import com.example.blog.exception.BlogException;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.repository.TagRepository;
import com.example.blog.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    @Override
    public Tag createTag(TagRequest request) {
        if (tagRepository.existsBySlug(request.getSlug())) {
            throw new BlogException(400, "Tag slug already exists");
        }
        if (tagRepository.existsByName(request.getName())) {
            throw new BlogException(400, "Tag name already exists");
        }

        Tag tag = new Tag(request.getName(), request.getSlug());
        return tagRepository.save(tag);
    }

    @Override
    public Tag updateTag(Long id, TagRequest request) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", id));

        if (!tag.getSlug().equals(request.getSlug()) && tagRepository.existsBySlug(request.getSlug())) {
            throw new BlogException(400, "Tag slug already exists");
        }
        if (!tag.getName().equals(request.getName()) && tagRepository.existsByName(request.getName())) {
            throw new BlogException(400, "Tag name already exists");
        }

        tag.setName(request.getName());
        tag.setSlug(request.getSlug());
        return tagRepository.save(tag);
    }

    @Override
    public void deleteTag(Long id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", id));
        tagRepository.delete(tag);
    }

    @Override
    @Transactional(readOnly = true)
    public Tag getTagById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Tag getTagBySlug(String slug) {
        return tagRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found: " + slug));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TagResponse> getPopularTags(Pageable pageable) {
        return tagRepository.findAllByOrderByArticleCountDesc(pageable)
                .map(this::toTagResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagResponse> searchTags(String keyword) {
        return tagRepository.findByNameContaining(keyword).stream()
                .map(this::toTagResponse)
                .collect(Collectors.toList());
    }

    private TagResponse toTagResponse(Tag tag) {
        return new TagResponse(
                tag.getId(),
                tag.getName(),
                tag.getSlug(),
                tag.getArticleCount(),
                tag.getCreatedAt()
        );
    }
}
