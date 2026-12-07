package com.example.aispringboot.DTO.response;

import lombok.Data;

import java.time.LocalDateTime;

// 明确响应字段，避免依赖 Map 的字符串键和强制类型转换
@Data
public class SessionSummaryResponseDTO {

    private Long id;

    private Long userId;

    private String sessionTitle;

    private LocalDateTime startedAt;

    private String lastEmotionAnalysis;

    private LocalDateTime lastEmotionUpdatedAt;

    private String userNickname;

    private String username;

    private Long messageCount;

    private String lastMessageContent;

    private LocalDateTime lastMessageTime;

    private Long durationMinutes;
}
