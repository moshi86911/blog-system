package com.example.blog.repository;

import com.example.blog.entity.Article;
import com.example.blog.entity.enums.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    Page<Article> findByStatus(ArticleStatus status, Pageable pageable);

    Page<Article> findByAuthorId(Long authorId, Pageable pageable);

    Page<Article> findByCategoryIdAndStatus(Long categoryId, ArticleStatus status, Pageable pageable);

    Page<Article> findByTitleContainingOrContentContaining(String title, String content, Pageable pageable);

    @Query(value = "SELECT * FROM articles WHERE MATCH(title, content) AGAINST(:keyword IN NATURAL LANGUAGE MODE) AND status = 'PUBLISHED'",
            countQuery = "SELECT COUNT(*) FROM articles WHERE MATCH(title, content) AGAINST(:keyword IN NATURAL LANGUAGE MODE) AND status = 'PUBLISHED'",
            nativeQuery = true)
    Page<Article> fullTextSearch(@Param("keyword") String keyword, Pageable pageable);

    long countByStatus(ArticleStatus status);

    long countByAuthorId(Long authorId);

    @Query("SELECT a FROM Article a WHERE a.status = :status ORDER BY a.viewCount DESC")
    Page<Article> findPopularArticles(@Param("status") ArticleStatus status, Pageable pageable);

    @Modifying
    @Query("UPDATE Article a SET a.viewCount = a.viewCount + 1 WHERE a.id = :id")
    void incrementViewCount(@Param("id") Long id);
}
