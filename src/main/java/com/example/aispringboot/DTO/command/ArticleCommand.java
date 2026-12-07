package com.example.aispringboot.DTO.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// 新增和编辑文章的请求参数
public record ArticleCommand(
        // 文章标题
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 100000) String content,
        // 所属知识分类
        @NotNull @Positive Long categoryId,
        @Size(max = 1000) String summary,
        @Size(max = 500) String tags,
        // 上传接口返回的相对路径
        @Size(max = 500) String coverImage) {}
