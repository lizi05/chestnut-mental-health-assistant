package com.example.aispringboot.service.convert;

import com.example.aispringboot.DTO.response.MessageHistoryResponseDTO;
import com.example.aispringboot.entity.ConsultationMessage;

// 只复制接口允许返回的字段，数据库实体与页面响应各自保持清晰职责
public final class ConsultationMessageConvert {

    private ConsultationMessageConvert() {}

    public static MessageHistoryResponseDTO toResponse(ConsultationMessage entity) {
        MessageHistoryResponseDTO response = new MessageHistoryResponseDTO();
        response.setId(entity.getId());
        response.setSessionId(entity.getSessionId());
        response.setSenderType(entity.getSenderType());
        response.setMessageType(entity.getMessageType());
        response.setContent(entity.getContent());
        response.setEmotionTag(entity.getEmotionTag());
        response.setAiModel(entity.getAiModel());
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}
