package com.example.blog.service.impl;

import com.example.blog.dto.response.ArticleResponse;
import com.example.blog.dto.response.SearchResponse;
import com.example.blog.entity.Article;
import com.example.blog.repository.ArticleRepository;
import com.example.blog.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchServiceImpl implements SearchService {

    private final ArticleRepository articleRepository;

    @Override
    public SearchResponse search(String keyword, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);

        Page<Article> articlePage = articleRepository
                .findByTitleContainingOrContentContaining(keyword, keyword, pageRequest);

        List<ArticleResponse> articles = articlePage.getContent().stream()
                .map(this::toArticleResponse)
                .collect(Collectors.toList());

        return new SearchResponse(
                keyword,
                articlePage.getTotalElements(),
                page,
                size,
                articlePage.getTotalPages(),
                articles
        );
    }

    private ArticleResponse toArticleResponse(Article article) {
        ArticleResponse response = new ArticleResponse();
        response.setId(article.getId());
        response.setTitle(article.getTitle());
        response.setSummary(article.getSummary());
        response.setCoverImage(article.getCoverImage());
        response.setStatus(article.getStatus().name());
        response.setViewCount(article.getViewCount());
        response.setAuthorUsername(article.getAuthor().getUsername());
        response.setAuthorId(article.getAuthor().getId());
        response.setCreatedAt(article.getCreatedAt());
        response.setUpdatedAt(article.getUpdatedAt());

        if (article.getCategory() != null) {
            response.setCategoryName(article.getCategory().getName());
            response.setCategoryId(article.getCategory().getId());
        }

        return response;
    }
}
