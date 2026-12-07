package com.example.aispringboot.DTO.command;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// 情绪日记提交参数：情绪评分1至10，睡眠和压力评分1至5
public record EmotionDiaryCommand(
        @NotNull @PastOrPresent LocalDate diaryDate,
        @NotNull @Min(1) @Max(10) Integer moodScore,
        @Size(max = 50) String dominantEmotion,
        @Size(max = 1000) String emotionTriggers,
        @Size(max = 10000) String diaryContent,
        @Min(1) @Max(5) Integer sleepQuality,
        @Min(1) @Max(5) Integer stressLevel) {}
