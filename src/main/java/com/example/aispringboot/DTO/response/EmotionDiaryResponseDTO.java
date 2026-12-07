package com.example.aispringboot.DTO.response;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 明确响应字段，避免依赖 Map 的字符串键和强制类型转换
@Data
public class EmotionDiaryResponseDTO {

    private Long id;

    private Long userId;

    private LocalDate diaryDate;

    private Integer moodScore;

    private String dominantEmotion;

    private String emotionTriggers;

    private String diaryContent;

    private Integer sleepQuality;

    private Integer stressLevel;

    private String aiEmotionAnalysis;

    private LocalDateTime aiAnalysisUpdatedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String username;

    private String nickname;

    private String analysisStatus;
}
