package com.example.aispringboot.service.convert;

import com.example.aispringboot.DTO.response.KnowledgeCategoryResponseDTO;
import com.example.aispringboot.entity.KnowledgeCategory;

// 只复制接口允许返回的字段，数据库实体与页面响应各自保持清晰职责
public final class KnowledgeCategoryConvert {

    private KnowledgeCategoryConvert() {}

    public static KnowledgeCategoryResponseDTO toResponse(KnowledgeCategory entity) {
        KnowledgeCategoryResponseDTO response = new KnowledgeCategoryResponseDTO();
        response.setId(entity.getId());
        response.setCategoryName(entity.getCategoryName());
        response.setParentId(entity.getParentId());
        response.setSortOrder(entity.getSortOrder());
        response.setCategoryCode(entity.getCategoryCode());
        response.setDescription(entity.getDescription());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
