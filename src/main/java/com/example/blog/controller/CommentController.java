package com.example.blog.controller;

import com.example.blog.dto.request.CommentRequest;
import com.example.blog.dto.response.ApiResponse;
import com.example.blog.dto.response.CommentResponse;
import com.example.blog.security.SecurityUser;
import com.example.blog.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/articles/{articleId}/comments")
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getArticleComments(@PathVariable Long articleId) {
        List<CommentResponse> comments = commentService.getArticleComments(articleId);
        return ResponseEntity.ok(ApiResponse.success(comments));
    }

    @PostMapping("/articles/{articleId}/comments")
    public ResponseEntity<ApiResponse<CommentResponse>> createComment(
            @PathVariable Long articleId,
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal SecurityUser user) {
        CommentResponse comment = commentService.createComment(articleId, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Comment submitted for review", comment));
    }

    @PostMapping("/comments/{id}/replies")
    public ResponseEntity<ApiResponse<CommentResponse>> replyToComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal SecurityUser user) {
        CommentResponse comment = commentService.replyToComment(id, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Reply submitted for review", comment));
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal SecurityUser user) {
        CommentResponse comment = commentService.updateComment(id, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Comment updated", comment));
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser user) {
        commentService.deleteComment(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Comment deleted", null));
    }

    @GetMapping("/admin/comments/pending")
    public ResponseEntity<ApiResponse<Page<CommentResponse>>> getPendingComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<CommentResponse> comments = commentService.getPendingComments(PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(comments));
    }

    @PostMapping("/admin/comments/{id}/approve")
    public ResponseEntity<ApiResponse<CommentResponse>> approveComment(@PathVariable Long id) {
        CommentResponse comment = commentService.approveComment(id);
        return ResponseEntity.ok(ApiResponse.success("Comment approved", comment));
    }

    @PostMapping("/admin/comments/{id}/reject")
    public ResponseEntity<ApiResponse<CommentResponse>> rejectComment(@PathVariable Long id) {
        CommentResponse comment = commentService.rejectComment(id);
        return ResponseEntity.ok(ApiResponse.success("Comment rejected", comment));
    }
}
