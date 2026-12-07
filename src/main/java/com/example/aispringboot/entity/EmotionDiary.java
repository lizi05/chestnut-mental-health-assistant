package com.example.aispringboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

// 情绪日记，对应 emotion_diary 表
@Data
@TableName("emotion_diary")
public class EmotionDiary {

    @TableId(type = IdType.AUTO)
    private Long id;

    // 用户ID
    private Long userId;

    // 日记日期
    private LocalDate diaryDate;

    // 情绪评分
    private Integer moodScore;

    // 主要情绪
    private String dominantEmotion;

    // 情绪触发因素
    private String emotionTriggers;

    // 日记内容
    private String diaryContent;

    // 睡眠质量
    private Integer sleepQuality;

    // 压力程度
    private Integer stressLevel;

    // AI分析结果（JSON）
    private String aiEmotionAnalysis;

    // AI分析更新时间
    private LocalDateTime aiAnalysisUpdatedAt;

    // 创建时间
    private LocalDateTime createdAt;

    // 更新时间
    private LocalDateTime updatedAt;
}
