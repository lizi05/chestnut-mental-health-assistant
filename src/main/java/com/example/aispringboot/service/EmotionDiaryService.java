package com.example.aispringboot.service;

import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aispringboot.AiService.EmotionAnalysisService;
import com.example.aispringboot.DTO.command.EmotionDiaryCommand;
import com.example.aispringboot.DTO.response.EmotionDiaryResponseDTO;
import com.example.aispringboot.common.PageQuery;
import com.example.aispringboot.entity.EmotionDiary;
import com.example.aispringboot.entity.User;
import com.example.aispringboot.exception.BusinessException;
import com.example.aispringboot.mapper.EmotionDiaryMapper;
import com.example.aispringboot.mapper.UserMapper;
import com.example.aispringboot.service.convert.EmotionDiaryConvert;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class EmotionDiaryService {

    private final EmotionDiaryMapper diaryMapper;
    private final UserMapper userMapper;
    private final CurrentUser currentUser;
    private final EmotionAnalysisService emotionAnalysisService;

    // 构造函数注入，相当于告诉 Spring：
    //要创建我，需要先给我这些协作者。
    public EmotionDiaryService(
            EmotionDiaryMapper diaryMapper,
            UserMapper userMapper,
            CurrentUser currentUser,
            EmotionAnalysisService emotionAnalysisService) {
        this.diaryMapper = diaryMapper;
        this.userMapper = userMapper;
        this.currentUser = currentUser;
        this.emotionAnalysisService = emotionAnalysisService;
    }

    // 日记先独立保存，模型调用失败不回滚已经保存的日记
    public Map<String, Object> create(EmotionDiaryCommand commandDTO) {
        long diaryId = saveDiary(currentUser.id(), commandDTO);
        try {
            String analysisText =
                    "情绪评分(1-10)："
                            + commandDTO.moodScore()
                            + "；主要情绪："
                            + commandDTO.dominantEmotion()
                            + "；触发因素："
                            + commandDTO.emotionTriggers()
                            + "；日记："
                            + commandDTO.diaryContent();
            Map<String, Object> analysisResult = emotionAnalysisService.analyze(analysisText);
            LocalDateTime now = LocalDateTime.now();
            LambdaUpdateWrapper<EmotionDiary> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(EmotionDiary::getId, diaryId);
            updateWrapper.set(
                    EmotionDiary::getAiEmotionAnalysis, JSONUtil.toJsonStr(analysisResult));
            updateWrapper.set(EmotionDiary::getAiAnalysisUpdatedAt, now);
            updateWrapper.set(EmotionDiary::getUpdatedAt, now);
            diaryMapper.update(null, updateWrapper);
            return Map.of("id", diaryId, "analysisStatus", "COMPLETED");
        } catch (ResponseStatusException exception) {
            return Map.of(
                    "id",
                    diaryId,
                    "analysisStatus",
                    "FAILED",
                    "analysisMessage",
                    "日记已保存，AI分析暂时不可用");
        }
    }

    // 普通用户固定查询本人，管理员可以按用户和评分范围筛选
    public Map<String, Object> page(Map<String, String> params, boolean admin) {
        if (admin) {
            currentUser.requireAdmin();
        }
        PageQuery pageQuery = PageQuery.from(params);
        LambdaQueryWrapper<EmotionDiary> queryWrapper = new LambdaQueryWrapper<>();
        if (!admin) {
            queryWrapper.eq(EmotionDiary::getUserId, currentUser.id());
        } else if (params.get("userId") != null && !params.get("userId").isBlank()) {
            queryWrapper.eq(EmotionDiary::getUserId, params.get("userId"));
        }
        // 继续兼容旧前端的 moodScreRange 拼写
        String scoreRange = params.getOrDefault("moodScoreRange", params.get("moodScreRange"));
        if (scoreRange != null && !scoreRange.isBlank()) {
            if (!Set.of("1-3", "4-6", "7-10").contains(scoreRange)) {
                throw new BusinessException("评分范围无效");
            }
            String[] bounds = scoreRange.split("-");
            queryWrapper.between(
                    EmotionDiary::getMoodScore,
                    Integer.parseInt(bounds[0]),
                    Integer.parseInt(bounds[1]));
        }
        queryWrapper.orderByDesc(EmotionDiary::getDiaryDate, EmotionDiary::getId);
        Page<EmotionDiary> page = new Page<>(pageQuery.current(), pageQuery.size());
        diaryMapper.selectPage(page, queryWrapper);
        return pageQuery.result(toResponses(page.getRecords()), page.getTotal());
    }

    public void delete(long id) {
        currentUser.requireAdmin();
        if (diaryMapper.deleteById(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "日记不存在");
        }
    }

    // 插入后MyBatis-Plus会把数据库自增ID回填到实体中
    private long saveDiary(long userId, EmotionDiaryCommand commandDTO) {
        LocalDateTime now = LocalDateTime.now();
        EmotionDiary diary = new EmotionDiary();
        diary.setUserId(userId);
        diary.setDiaryDate(commandDTO.diaryDate());
        diary.setMoodScore(commandDTO.moodScore());
        diary.setDominantEmotion(commandDTO.dominantEmotion());
        diary.setEmotionTriggers(commandDTO.emotionTriggers());
        diary.setDiaryContent(commandDTO.diaryContent());
        diary.setSleepQuality(commandDTO.sleepQuality());
        diary.setStressLevel(commandDTO.stressLevel());
        diary.setCreatedAt(now);
        diary.setUpdatedAt(now);
        diaryMapper.insert(diary);
        return diary.getId();
    }

    // 批量补充用户信息，不向接口暴露密码等用户实体字段
    private List<EmotionDiaryResponseDTO> toResponses(List<EmotionDiary> diaries) {
        if (diaries.isEmpty()) {
            return List.of();
        }
        Set<Long> userIds = new HashSet<>();
        for (EmotionDiary diary : diaries) {
            userIds.add(diary.getUserId());
        }
        Map<Long, User> users = new LinkedHashMap<>();
        for (User user : userMapper.selectByIds(userIds)) {
            users.put(user.getId(), user);
        }
        List<EmotionDiaryResponseDTO> responses = new ArrayList<>();
        for (EmotionDiary diary : diaries) {
            EmotionDiaryResponseDTO response = EmotionDiaryConvert.toResponse(diary);
            User user = users.get(diary.getUserId());
            if (user != null) {
                response.setUsername(user.getUsername());
                response.setNickname(user.getNickname());
            }
            response.setAnalysisStatus(
                    diary.getAiEmotionAnalysis() == null ? "UNAVAILABLE" : "COMPLETED");
            responses.add(response);
        }
        return responses;
    }
}
