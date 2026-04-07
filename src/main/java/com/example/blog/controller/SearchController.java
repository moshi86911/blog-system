package com.example.blog.controller;

import com.example.blog.dto.response.ApiResponse;
import com.example.blog.dto.response.SearchResponse;
import com.example.blog.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<ApiResponse<SearchResponse>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        SearchResponse response = searchService.search(q, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
