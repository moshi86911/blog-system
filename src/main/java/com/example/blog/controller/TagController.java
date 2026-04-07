package com.example.blog.controller;

import com.example.blog.dto.request.TagRequest;
import com.example.blog.dto.response.ApiResponse;
import com.example.blog.dto.response.TagResponse;
import com.example.blog.entity.Tag;
import com.example.blog.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TagResponse>>> getAllTags() {
        Page<TagResponse> tags = tagService.getPopularTags(PageRequest.of(0, 100));
        return ResponseEntity.ok(ApiResponse.success(tags.getContent()));
    }

    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<Page<TagResponse>>> getPopularTags(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<TagResponse> tags = tagService.getPopularTags(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(tags));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Tag>> getTag(@PathVariable Long id) {
        Tag tag = tagService.getTagById(id);
        return ResponseEntity.ok(ApiResponse.success(tag));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<Tag>> getTagBySlug(@PathVariable String slug) {
        Tag tag = tagService.getTagBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(tag));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TagResponse>>> searchTags(@RequestParam String keyword) {
        List<TagResponse> tags = tagService.searchTags(keyword);
        return ResponseEntity.ok(ApiResponse.success(tags));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Tag>> createTag(@Valid @RequestBody TagRequest request) {
        Tag tag = tagService.createTag(request);
        return ResponseEntity.ok(ApiResponse.success("Tag created", tag));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Tag>> updateTag(
            @PathVariable Long id,
            @Valid @RequestBody TagRequest request) {
        Tag tag = tagService.updateTag(id, request);
        return ResponseEntity.ok(ApiResponse.success("Tag updated", tag));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.ok(ApiResponse.success("Tag deleted", null));
    }
}
