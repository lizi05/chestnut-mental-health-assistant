package com.example.aispringboot.DTO.response;

import lombok.Data;

import java.time.LocalDateTime;

// 明确响应字段，避免依赖 Map 的字符串键和强制类型转换
@Data
public class MessageHistoryResponseDTO {

    private Long id;

    private Long sessionId;

    private Integer senderType;

    private Integer messageType;

    private String content;

    private String emotionTag;

    private String aiModel;

    private LocalDateTime createdAt;
}
