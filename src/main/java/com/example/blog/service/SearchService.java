package com.example.blog.service;

import com.example.blog.dto.response.SearchResponse;

public interface SearchService {

    SearchResponse search(String keyword, int page, int size);
}
