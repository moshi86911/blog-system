package com.example.blog.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsResponse {

    private long totalUsers;
    private long totalArticles;
    private long totalPublishedArticles;
    private long totalComments;
    private long totalPendingComments;
    private long totalCategories;
    private long totalTags;
    private List<PopularArticle> popularArticles;
}
