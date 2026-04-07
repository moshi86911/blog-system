package com.example.blog.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称长度不能超过100个字符")
    private String name;

    @NotBlank(message = "slug不能为空")
    @Size(max = 100, message = "slug长度不能超过100个字符")
    private String slug;

    private Long parentId;

    private Integer sortOrder;
}
