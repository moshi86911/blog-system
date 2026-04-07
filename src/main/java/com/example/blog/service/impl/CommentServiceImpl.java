package com.example.blog.service.impl;

import com.example.blog.dto.request.CommentRequest;
import com.example.blog.dto.response.CommentResponse;
import com.example.blog.entity.Article;
import com.example.blog.entity.Comment;
import com.example.blog.entity.User;
import com.example.blog.entity.enums.CommentStatus;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.exception.UnauthorizedException;
import com.example.blog.repository.ArticleRepository;
import com.example.blog.repository.CommentRepository;
import com.example.blog.repository.UserRepository;
import com.example.blog.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    @Override
    public CommentResponse createComment(Long articleId, CommentRequest request, Long authorId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article", articleId));

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", authorId));

        Comment comment = new Comment(request.getContent(), author, article);
        comment.setStatus(CommentStatus.PENDING);

        return toCommentResponse(commentRepository.save(comment));
    }

    @Override
    public CommentResponse replyToComment(Long parentId, CommentRequest request, Long authorId) {
        Comment parent = commentRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", parentId));

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", authorId));

        Comment reply = new Comment(request.getContent(), author, parent.getArticle());
        reply.setParent(parent);
        reply.setStatus(CommentStatus.PENDING);

        return toCommentResponse(commentRepository.save(reply));
    }

    @Override
    public CommentResponse updateComment(Long id, CommentRequest request, Long userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id));

        if (!comment.getAuthor().getId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to update this comment");
        }

        comment.setContent(request.getContent());
        return toCommentResponse(commentRepository.save(comment));
    }

    @Override
    public void deleteComment(Long id, Long userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id));

        if (!comment.getAuthor().getId().equals(userId) &&
                comment.getAuthor().getRole().name() != "ADMIN") {
            throw new UnauthorizedException("You are not authorized to delete this comment");
        }

        commentRepository.delete(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getArticleComments(Long articleId) {
        List<Comment> comments = commentRepository
                .findByArticleIdAndParentIsNullAndStatusOrderByCreatedAtAsc(articleId, CommentStatus.APPROVED);
        return comments.stream()
                .map(this::toCommentResponseWithReplies)
                .collect(Collectors.toList());
    }

    @Override
    public CommentResponse approveComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id));
        comment.setStatus(CommentStatus.APPROVED);
        return toCommentResponse(commentRepository.save(comment));
    }

    @Override
    public CommentResponse rejectComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id));
        comment.setStatus(CommentStatus.REJECTED);
        return toCommentResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CommentResponse> getPendingComments(Pageable pageable) {
        return commentRepository.findByStatus(CommentStatus.PENDING, pageable)
                .map(this::toCommentResponse);
    }

    private CommentResponse toCommentResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setContent(comment.getContent());
        response.setAuthorUsername(comment.getAuthor().getUsername());
        response.setAuthorId(comment.getAuthor().getId());
        response.setArticleId(comment.getArticle().getId());
        response.setParentId(comment.getParent() != null ? comment.getParent().getId() : null);
        response.setStatus(comment.getStatus().name());
        response.setCreatedAt(comment.getCreatedAt());
        return response;
    }

    private CommentResponse toCommentResponseWithReplies(Comment comment) {
        CommentResponse response = toCommentResponse(comment);

        List<CommentResponse> replies = comment.getReplies().stream()
                .filter(c -> c.getStatus() == CommentStatus.APPROVED)
                .map(this::toCommentResponseWithReplies)
                .collect(Collectors.toList());
        response.setReplies(replies);

        return response;
    }
}
