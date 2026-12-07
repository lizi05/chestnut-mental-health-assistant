package com.example.aispringboot.DTO.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

// 明确响应字段，避免依赖 Map 的字符串键和强制类型转换
@Data
public class KnowledgeCategoryResponseDTO {

    private Long id;

    private String categoryName;

    private Long parentId;

    private Integer sortOrder;

    private List<KnowledgeCategoryResponseDTO> children;

    // 分类编码
    private String categoryCode;

    // 分类描述
    private String description;

    // 分类状态
    private Integer status;

    // 创建时间
    private LocalDateTime createdAt;

    // 更新时间
    private LocalDateTime updatedAt;
}
