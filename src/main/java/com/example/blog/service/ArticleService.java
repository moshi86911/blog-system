package com.example.blog.service;

import com.example.blog.dto.request.ArticleRequest;
import com.example.blog.dto.response.ArticleDetailResponse;
import com.example.blog.dto.response.ArticleResponse;
import com.example.blog.entity.enums.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ArticleService {

    ArticleResponse createArticle(ArticleRequest request, Long authorId);

    ArticleResponse updateArticle(Long id, ArticleRequest request, Long userId);

    void deleteArticle(Long id, Long userId);

    ArticleResponse publishArticle(Long id, Long userId);

    ArticleResponse unpublishArticle(Long id, Long userId);

    ArticleDetailResponse getArticleDetail(Long id);

    Page<ArticleResponse> getPublishedArticles(Pageable pageable);

    Page<ArticleResponse> getArticlesByCategory(Long categoryId, Pageable pageable);

    Page<ArticleResponse> getArticlesByAuthor(Long authorId, Pageable pageable);

    Page<ArticleResponse> searchArticles(String keyword, Pageable pageable);

    Page<ArticleResponse> getPopularArticles(Pageable pageable);

    Page<ArticleResponse> getArticlesByTag(Long tagId, Pageable pageable);
}
