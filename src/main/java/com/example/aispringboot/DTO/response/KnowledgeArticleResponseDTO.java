package com.example.aispringboot.DTO.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

// 明确响应字段，避免依赖 Map 的字符串键和强制类型转换
@Data
public class KnowledgeArticleResponseDTO {

    private String id;

    private String title;

    private String content;

    private Long categoryId;

    private String summary;

    private String tags;

    private String coverImage;

    private Long authorId;

    private Integer status;

    private Long readCount;

    private LocalDateTime publishedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String categoryName;

    private String authorName;

    private String author;

    private List<String> tagArray;

    private String statusDesc;
}
