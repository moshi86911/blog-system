package com.example.blog.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDetailResponse {

    private Long id;
    private String title;
    private String content;
    private String summary;
    private String coverImage;
    private String status;
    private Integer viewCount;
    private String authorUsername;
    private Long authorId;
    private String categoryName;
    private Long categoryId;
    private List<String> tags;
    private List<CommentResponse> comments;
    private Integer commentCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
