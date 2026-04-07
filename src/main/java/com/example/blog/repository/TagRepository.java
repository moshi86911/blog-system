package com.example.blog.repository;

import com.example.blog.entity.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findBySlug(String slug);

    Page<Tag> findAllByOrderByArticleCountDesc(Pageable pageable);

    List<Tag> findByNameContaining(String name);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);

    @Modifying
    @Query("UPDATE Tag t SET t.articleCount = t.articleCount + 1 WHERE t.id = :tagId")
    void incrementArticleCount(@Param("tagId") Long tagId);

    @Modifying
    @Query("UPDATE Tag t SET t.articleCount = t.articleCount - 1 WHERE t.id = :tagId AND t.articleCount > 0")
    void decrementArticleCount(@Param("tagId") Long tagId);
}
