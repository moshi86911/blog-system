package com.example.blog.service.impl;

import com.example.blog.dto.request.ArticleRequest;
import com.example.blog.dto.response.ArticleDetailResponse;
import com.example.blog.dto.response.ArticleResponse;
import com.example.blog.dto.response.CommentResponse;
import com.example.blog.entity.*;
import com.example.blog.entity.enums.ArticleStatus;
import com.example.blog.entity.enums.CommentStatus;
import com.example.blog.exception.BlogException;
import com.example.blog.exception.ResourceNotFoundException;
import com.example.blog.exception.UnauthorizedException;
import com.example.blog.repository.*;
import com.example.blog.service.ArticleService;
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
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ArticleTagRepository articleTagRepository;
    private final CommentRepository commentRepository;

    @Override
    public ArticleResponse createArticle(ArticleRequest request, Long authorId) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", authorId));

        Article article = new Article(request.getTitle(), request.getContent(), author);
        article.setSummary(request.getSummary());
        article.setCoverImage(request.getCoverImage());
        article.setStatus(ArticleStatus.DRAFT);

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));
            article.setCategory(category);
        }

        Article savedArticle = articleRepository.save(article);

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            for (Long tagId : request.getTagIds()) {
                Tag tag = tagRepository.findById(tagId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tag", tagId));
                savedArticle.addTag(tag);
                tagRepository.incrementArticleCount(tagId);
            }
        }

        return toArticleResponse(savedArticle);
    }

    @Override
    public ArticleResponse updateArticle(Long id, ArticleRequest request, Long userId) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", id));

        if (!article.getAuthor().getId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to update this article");
        }

        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setSummary(request.getSummary());
        article.setCoverImage(request.getCoverImage());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));
            article.setCategory(category);
        } else {
            article.setCategory(null);
        }

        // Update tags
        if (!article.getArticleTags().isEmpty()) {
            for (ArticleTag at : article.getArticleTags()) {
                tagRepository.decrementArticleCount(at.getTag().getId());
            }
            article.getArticleTags().clear();
        }

        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            for (Long tagId : request.getTagIds()) {
                Tag tag = tagRepository.findById(tagId)
                        .orElseThrow(() -> new ResourceNotFoundException("Tag", tagId));
                article.addTag(tag);
                tagRepository.incrementArticleCount(tagId);
            }
        }

        return toArticleResponse(articleRepository.save(article));
    }

    @Override
    public void deleteArticle(Long id, Long userId) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", id));

        if (!article.getAuthor().getId().equals(userId) &&
                article.getAuthor().getRole().name() != "ADMIN") {
            throw new UnauthorizedException("You are not authorized to delete this article");
        }

        // Decrement tag counts
        for (ArticleTag at : article.getArticleTags()) {
            tagRepository.decrementArticleCount(at.getTag().getId());
        }

        articleRepository.delete(article);
    }

    @Override
    public ArticleResponse publishArticle(Long id, Long userId) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", id));

        if (!article.getAuthor().getId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to publish this article");
        }

        article.setStatus(ArticleStatus.PUBLISHED);
        return toArticleResponse(articleRepository.save(article));
    }

    @Override
    public ArticleResponse unpublishArticle(Long id, Long userId) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", id));

        if (!article.getAuthor().getId().equals(userId)) {
            throw new UnauthorizedException("You are not authorized to unpublish this article");
        }

        article.setStatus(ArticleStatus.DRAFT);
        return toArticleResponse(articleRepository.save(article));
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleDetailResponse getArticleDetail(Long id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", id));

        // Increment view count
        articleRepository.incrementViewCount(id);

        List<Comment> approvedComments = commentRepository
                .findByArticleIdAndParentIsNullAndStatusOrderByCreatedAtAsc(id, CommentStatus.APPROVED);

        return toArticleDetailResponse(article, approvedComments);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponse> getPublishedArticles(Pageable pageable) {
        return articleRepository.findByStatus(ArticleStatus.PUBLISHED, pageable)
                .map(this::toArticleResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponse> getArticlesByCategory(Long categoryId, Pageable pageable) {
        return articleRepository.findByCategoryIdAndStatus(categoryId, ArticleStatus.PUBLISHED, pageable)
                .map(this::toArticleResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponse> getArticlesByAuthor(Long authorId, Pageable pageable) {
        return articleRepository.findByAuthorId(authorId, pageable)
                .map(this::toArticleResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponse> searchArticles(String keyword, Pageable pageable) {
        return articleRepository.findByTitleContainingOrContentContaining(keyword, keyword, pageable)
                .map(this::toArticleResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponse> getPopularArticles(Pageable pageable) {
        return articleRepository.findPopularArticles(ArticleStatus.PUBLISHED, pageable)
                .map(this::toArticleResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponse> getArticlesByTag(Long tagId, Pageable pageable) {
        List<ArticleTag> articleTags = articleTagRepository.findByArticleId(tagId);
        List<Long> articleIds = articleTags.stream()
                .map(at -> at.getArticle().getId())
                .collect(Collectors.toList());
        return articleRepository.findAllById(articleIds)
                .map(this::toArticleResponse);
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

        List<String> tags = article.getArticleTags().stream()
                .map(at -> at.getTag().getName())
                .collect(Collectors.toList());
        response.setTags(tags);

        return response;
    }

    private ArticleDetailResponse toArticleDetailResponse(Article article, List<Comment> comments) {
        ArticleDetailResponse response = new ArticleDetailResponse();
        response.setId(article.getId());
        response.setTitle(article.getTitle());
        response.setContent(article.getContent());
        response.setSummary(article.getSummary());
        response.setCoverImage(article.getCoverImage());
        response.setStatus(article.getStatus().name());
        response.setViewCount(article.getViewCount());
        response.setAuthorUsername(article.getAuthor().getUsername());
        response.setAuthorId(article.getAuthor().getId());
        response.setCreatedAt(article.getCreatedAt());
        response.setUpdatedAt(article.getUpdatedAt());
        response.setCommentCount(comments.size());

        if (article.getCategory() != null) {
            response.setCategoryName(article.getCategory().getName());
            response.setCategoryId(article.getCategory().getId());
        }

        List<String> tags = article.getArticleTags().stream()
                .map(at -> at.getTag().getName())
                .collect(Collectors.toList());
        response.setTags(tags);

        List<CommentResponse> commentResponses = comments.stream()
                .map(this::toCommentResponse)
                .collect(Collectors.toList());
        response.setComments(commentResponses);

        return response;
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

        List<CommentResponse> replies = comment.getReplies().stream()
                .filter(c -> c.getStatus() == CommentStatus.APPROVED)
                .map(this::toCommentResponse)
                .collect(Collectors.toList());
        response.setReplies(replies);

        return response;
    }
}
