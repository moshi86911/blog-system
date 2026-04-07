package com.example.blog.service;

import com.example.blog.dto.request.CategoryRequest;
import com.example.blog.dto.response.CategoryTreeResponse;
import com.example.blog.entity.Category;

import java.util.List;

public interface CategoryService {

    Category createCategory(CategoryRequest request);

    Category updateCategory(Long id, CategoryRequest request);

    void deleteCategory(Long id);

    List<CategoryTreeResponse> getCategoryTree();

    Category getCategoryById(Long id);

    Category getCategoryBySlug(String slug);
}
