package com.example.blog.service;

import com.example.blog.dto.request.CommentRequest;
import com.example.blog.dto.response.CommentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CommentService {

    CommentResponse createComment(Long articleId, CommentRequest request, Long authorId);

    CommentResponse replyToComment(Long parentId, CommentRequest request, Long authorId);

    CommentResponse updateComment(Long id, CommentRequest request, Long userId);

    void deleteComment(Long id, Long userId);

    List<CommentResponse> getArticleComments(Long articleId);

    CommentResponse approveComment(Long id);

    CommentResponse rejectComment(Long id);

    Page<CommentResponse> getPendingComments(Pageable pageable);
}
