package com.example.blog.controller.admin;

import com.example.blog.dto.response.*;
import com.example.blog.entity.enums.ArticleStatus;
import com.example.blog.entity.enums.CommentStatus;
import com.example.blog.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final CommentRepository commentRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;

    @GetMapping("/dashboard/stats")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalArticles = articleRepository.count();
        long totalPublishedArticles = articleRepository.countByStatus(ArticleStatus.PUBLISHED);
        long totalComments = commentRepository.count();
        long totalPendingComments = commentRepository.findByStatus(CommentStatus.PENDING, PageRequest.of(0, 1)).getTotalElements();
        long totalCategories = categoryRepository.count();
        long totalTags = tagRepository.count();

        Page<com.example.blog.entity.Article> popularArticles =
                articleRepository.findPopularArticles(ArticleStatus.PUBLISHED, PageRequest.of(0, 5));

        List<PopularArticle> popular = popularArticles.getContent().stream()
                .map(a -> new PopularArticle(a.getId(), a.getTitle(), a.getViewCount()))
                .collect(Collectors.toList());

        DashboardStatsResponse stats = new DashboardStatsResponse(
                totalUsers,
                totalArticles,
                totalPublishedArticles,
                totalComments,
                totalPendingComments,
                totalCategories,
                totalTags,
                popular
        );

        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<com.example.blog.entity.User>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<com.example.blog.entity.User> users = userRepository.findAll(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(users));
    }
}
