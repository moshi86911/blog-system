package com.example.blog.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {

    private String keyword;
    private long totalResults;
    private int page;
    private int size;
    private int totalPages;
    private List<ArticleResponse> articles;
}
