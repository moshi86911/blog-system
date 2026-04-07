package com.example.blog.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {

    private Long id;
    private String content;
    private String authorUsername;
    private Long authorId;
    private Long articleId;
    private Long parentId;
    private String status;
    private LocalDateTime createdAt;
    private List<CommentResponse> replies;
}
