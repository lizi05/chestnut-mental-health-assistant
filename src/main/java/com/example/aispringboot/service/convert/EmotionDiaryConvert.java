package com.example.aispringboot.service.convert;

import com.example.aispringboot.DTO.response.EmotionDiaryResponseDTO;
import com.example.aispringboot.entity.EmotionDiary;

// 只复制接口允许返回的字段，数据库实体与页面响应各自保持清晰职责
public final class EmotionDiaryConvert {

    private EmotionDiaryConvert() {}

    public static EmotionDiaryResponseDTO toResponse(EmotionDiary entity) {
        EmotionDiaryResponseDTO response = new EmotionDiaryResponseDTO();
        response.setId(entity.getId());
        response.setUserId(entity.getUserId());
        response.setDiaryDate(entity.getDiaryDate());
        response.setMoodScore(entity.getMoodScore());
        response.setDominantEmotion(entity.getDominantEmotion());
        response.setEmotionTriggers(entity.getEmotionTriggers());
        response.setDiaryContent(entity.getDiaryContent());
        response.setSleepQuality(entity.getSleepQuality());
        response.setStressLevel(entity.getStressLevel());
        response.setAiEmotionAnalysis(entity.getAiEmotionAnalysis());
        response.setAiAnalysisUpdatedAt(entity.getAiAnalysisUpdatedAt());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
