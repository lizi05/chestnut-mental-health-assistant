package com.example.aispringboot.service.convert;

import com.example.aispringboot.DTO.response.KnowledgeArticleResponseDTO;
import com.example.aispringboot.entity.KnowledgeArticle;

// 只复制接口允许返回的字段，数据库实体与页面响应各自保持清晰职责
public final class KnowledgeArticleConvert {

    private KnowledgeArticleConvert() {}

    public static KnowledgeArticleResponseDTO toResponse(KnowledgeArticle entity) {
        KnowledgeArticleResponseDTO response = new KnowledgeArticleResponseDTO();
        response.setId(entity.getId());
        response.setTitle(entity.getTitle());
        response.setContent(entity.getContent());
        response.setCategoryId(entity.getCategoryId());
        response.setSummary(entity.getSummary());
        response.setTags(entity.getTags());
        response.setCoverImage(entity.getCoverImage());
        response.setAuthorId(entity.getAuthorId());
        response.setStatus(entity.getStatus());
        response.setReadCount(entity.getReadCount());
        response.setPublishedAt(entity.getPublishedAt());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
