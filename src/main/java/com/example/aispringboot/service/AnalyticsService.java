package com.example.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aispringboot.DTO.response.SessionDurationDTO;
import com.example.aispringboot.entity.ConsultationSession;
import com.example.aispringboot.entity.EmotionDiary;
import com.example.aispringboot.entity.User;
import com.example.aispringboot.mapper.AnalyticsMapper;
import com.example.aispringboot.mapper.ConsultationSessionMapper;
import com.example.aispringboot.mapper.EmotionDiaryMapper;
import com.example.aispringboot.mapper.UserMapper;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AnalyticsService {

    private final AnalyticsMapper analyticsMapper;
    private final UserMapper userMapper;
    private final EmotionDiaryMapper diaryMapper;
    private final ConsultationSessionMapper sessionMapper;
    private final CurrentUser currentUser;

    public AnalyticsService(
            AnalyticsMapper analyticsMapper,
            UserMapper userMapper,
            EmotionDiaryMapper diaryMapper,
            ConsultationSessionMapper sessionMapper,
            CurrentUser currentUser) {
        this.analyticsMapper = analyticsMapper;
        this.userMapper = userMapper;
        this.diaryMapper = diaryMapper;
        this.sessionMapper = sessionMapper;
        this.currentUser = currentUser;
    }

    // 汇总后台首页：总量、最近7天情绪趋势、咨询趋势和用户活跃度
    public Map<String, Object> overview() {
        currentUser.requireAdmin();
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(6);
        long totalUsers = userMapper.selectCount(new LambdaQueryWrapper<>());
        long totalDiaries = diaryMapper.selectCount(new LambdaQueryWrapper<>());
        long totalSessions = sessionMapper.selectCount(new LambdaQueryWrapper<>());
        Map<String, Object> systemOverview =
                buildSystemOverview(today, startDate, totalUsers, totalDiaries, totalSessions);
        List<Map<String, Object>> emotionTrend = new ArrayList<>();
        List<Map<String, Object>> consultationTrend = new ArrayList<>();
        List<Map<String, Object>> userActivity = new ArrayList<>();

        // 使用左闭右开的时间范围，避免把次日零点重复计入当天
        for (LocalDate date = startDate; !date.isAfter(today); date = date.plusDays(1)) {
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();
            emotionTrend.add(buildEmotionTrend(date));
            Set<Long> diaryUserIds =
                    new HashSet<>(analyticsMapper.selectActiveDiaryUserIds(start, end));
            Set<Long> consultationUserIds =
                    new HashSet<>(analyticsMapper.selectActiveConsultationUserIds(start, end));
            Set<Long> activeUserIds = new HashSet<>(diaryUserIds);
            activeUserIds.addAll(consultationUserIds);

            consultationTrend.add(
                    Map.of(
                            "date", date.toString(),
                            "sessionCount", countSessions(start, end),
                            "userCount", consultationUserIds.size()));
            userActivity.add(
                    Map.of(
                            "date", date.toString(),
                            "activeUsers", activeUserIds.size(),
                            "newUsers", countUsers(start, end),
                            "diaryUsers", diaryUserIds.size(),
                            "consultationUsers", consultationUserIds.size()));
        }
        Map<String, Object> consultationStats =
                Map.of(
                        "totalSessions", totalSessions,
                        "avgDurationMinutes", calculateAverageDuration(),
                        "dailyTrend", consultationTrend);
        return Map.of(
                "systemOverview",
                systemOverview,
                "emotionTrend",
                emotionTrend,
                "consultationStats",
                consultationStats,
                "userActivity",
                userActivity);
    }

    private Map<String, Object> buildSystemOverview(
            LocalDate today,
            LocalDate startDate,
            long totalUsers,
            long totalDiaries,
            long totalSessions) {
        LocalDateTime start = startDate.atStartOfDay();
        Set<Long> activeUsers =
                new HashSet<>(analyticsMapper.selectActiveDiaryUserIds(start, null));
        activeUsers.addAll(analyticsMapper.selectActiveConsultationUserIds(start, null));
        Double averageMood = analyticsMapper.selectAverageMood(null);

        LambdaQueryWrapper<EmotionDiary> todayDiaries = new LambdaQueryWrapper<>();
        todayDiaries.ge(EmotionDiary::getCreatedAt, today.atStartOfDay());
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("totalUsers", totalUsers);
        overview.put("activeUsers", activeUsers.size());
        overview.put("totalDiaries", totalDiaries);
        overview.put("totalSessions", totalSessions);
        overview.put("todayNewDiaries", diaryMapper.selectCount(todayDiaries));
        overview.put("todayNewSessions", countSessions(today.atStartOfDay(), null));
        overview.put("avgMoodScore", roundMood(averageMood));
        return overview;
    }

    // 无日记时平均分保持null，避免前端误认为平均分是0
    private Map<String, Object> buildEmotionTrend(LocalDate date) {
        LambdaQueryWrapper<EmotionDiary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EmotionDiary::getDiaryDate, date);
        Map<String, Object> trend = new LinkedHashMap<>();
        trend.put("date", date.toString());
        trend.put("recordCount", diaryMapper.selectCount(queryWrapper));
        trend.put("avgMoodScore", roundMood(analyticsMapper.selectAverageMood(date)));
        return trend;
    }

    private Double roundMood(Double averageMood) {
        return averageMood == null ? null : Math.round(averageMood * 10.0) / 10.0;
    }

    private long countUsers(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ge(User::getCreatedAt, start);
        queryWrapper.lt(User::getCreatedAt, end);
        return userMapper.selectCount(queryWrapper);
    }

    private long countSessions(LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<ConsultationSession> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ge(ConsultationSession::getStartedAt, start);
        if (end != null) {
            queryWrapper.lt(ConsultationSession::getStartedAt, end);
        }
        return sessionMapper.selectCount(queryWrapper);
    }

    // 保持原统计口径：从开始时间到最后消息，没有消息的会话计为0分钟
    private double calculateAverageDuration() {
        List<SessionDurationDTO> sessions = analyticsMapper.selectSessionDurations();
        if (sessions.isEmpty()) {
            return 0;
        }
        double totalMinutes = 0;
        for (SessionDurationDTO session : sessions) {
            if (session.getStartedAt() != null && session.getLastMessageTime() != null) {
                long seconds =
                        Duration.between(session.getStartedAt(), session.getLastMessageTime())
                                .toSeconds();
                totalMinutes += Math.max(0, seconds / 60.0);
            }
        }
        return Math.round(totalMinutes / sessions.size() * 10) / 10.0;
    }
}
