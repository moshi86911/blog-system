package com.example.blog.controller;

import com.example.blog.dto.request.ArticleRequest;
import com.example.blog.dto.response.ApiResponse;
import com.example.blog.dto.response.ArticleDetailResponse;
import com.example.blog.dto.response.ArticleResponse;
import com.example.blog.security.SecurityUser;
import com.example.blog.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ArticleResponse>>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleResponse> articles = articleService.getPublishedArticles(pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ArticleDetailResponse>> getArticle(@PathVariable Long id) {
        ArticleDetailResponse article = articleService.getArticleDetail(id);
        return ResponseEntity.ok(ApiResponse.success(article));
    }

    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<Page<ArticleResponse>>> getPopularArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleResponse> articles = articleService.getPopularArticles(pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<Page<ArticleResponse>>> getArticlesByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleResponse> articles = articleService.getArticlesByCategory(categoryId, pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<ApiResponse<Page<ArticleResponse>>> getArticlesByAuthor(
            @PathVariable Long authorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleResponse> articles = articleService.getArticlesByAuthor(authorId, pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    @GetMapping("/tag/{tagId}")
    public ResponseEntity<ApiResponse<Page<ArticleResponse>>> getArticlesByTag(
            @PathVariable Long tagId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleResponse> articles = articleService.getArticlesByTag(tagId, pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ArticleResponse>>> searchArticles(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ArticleResponse> articles = articleService.searchArticles(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(articles));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ArticleResponse>> createArticle(
            @Valid @RequestBody ArticleRequest request,
            @AuthenticationPrincipal SecurityUser user) {
        ArticleResponse article = articleService.createArticle(request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Article created", article));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ArticleResponse>> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody ArticleRequest request,
            @AuthenticationPrincipal SecurityUser user) {
        ArticleResponse article = articleService.updateArticle(id, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Article updated", article));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteArticle(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser user) {
        articleService.deleteArticle(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Article deleted", null));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<ArticleResponse>> publishArticle(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser user) {
        ArticleResponse article = articleService.publishArticle(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Article published", article));
    }

    @PostMapping("/{id}/unpublish")
    public ResponseEntity<ApiResponse<ArticleResponse>> unpublishArticle(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser user) {
        ArticleResponse article = articleService.unpublishArticle(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Article unpublished", article));
    }
}
