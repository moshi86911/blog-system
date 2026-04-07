package com.example.blog.repository;

import com.example.blog.entity.Comment;
import com.example.blog.entity.enums.CommentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByArticleIdAndParentIsNullAndStatusOrderByCreatedAtAsc(Long articleId, CommentStatus status);

    List<Comment> findByParentIdAndStatusOrderByCreatedAtAsc(Long parentId, CommentStatus status);

    long countByArticleIdAndStatus(Long articleId, CommentStatus status);

    Page<Comment> findByStatus(CommentStatus status, Pageable pageable);

    Page<Comment> findByAuthorId(Long authorId, Pageable pageable);
}
