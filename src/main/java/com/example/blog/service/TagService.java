package com.example.blog.service;

import com.example.blog.dto.request.TagRequest;
import com.example.blog.dto.response.TagResponse;
import com.example.blog.entity.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TagService {

    Tag createTag(TagRequest request);

    Tag updateTag(Long id, TagRequest request);

    void deleteTag(Long id);

    Tag getTagById(Long id);

    Tag getTagBySlug(String slug);

    Page<TagResponse> getPopularTags(Pageable pageable);

    List<TagResponse> searchTags(String keyword);
}
