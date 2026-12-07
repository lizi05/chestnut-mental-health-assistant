package com.example.aispringboot.service;

import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aispringboot.AiService.EmotionAnalysisService;
import com.example.aispringboot.entity.ConsultationMessage;
import com.example.aispringboot.entity.ConsultationSession;
import com.example.aispringboot.mapper.ConsultationMessageMapper;
import com.example.aispringboot.mapper.ConsultationSessionMapper;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ConsultationEmotionService {

    private final ConsultationSessionService sessionService;
    private final ConsultationSessionMapper sessionMapper;
    private final ConsultationMessageMapper messageMapper;
    private final EmotionAnalysisService emotionAnalysisService;

    public ConsultationEmotionService(
            ConsultationSessionService sessionService,
            ConsultationSessionMapper sessionMapper,
            ConsultationMessageMapper messageMapper,
            EmotionAnalysisService emotionAnalysisService) {
        this.sessionService = sessionService;
        this.sessionMapper = sessionMapper;
        this.messageMapper = messageMapper;
        this.emotionAnalysisService = emotionAnalysisService;
    }

    // 查询、缓存判断和更新都在业务层完成，Controller只负责接收请求
    public Map<String, Object> analyze(long sessionId, long userId, boolean admin) {
        ConsultationSession session = sessionService.requireAccess(sessionId, userId, admin);
        LocalDateTime lastMessageTime = findLastMessageTime(sessionId);
        if (session.getLastEmotionAnalysis() != null
                && session.getLastEmotionUpdatedAt() != null
                && (lastMessageTime == null
                        || !session.getLastEmotionUpdatedAt().isBefore(lastMessageTime))) {
            return JSONUtil.toBean(session.getLastEmotionAnalysis(), Map.class);
        }

        List<String> userMessages = findRecentUserMessages(sessionId);
        Map<String, Object> result =
                emotionAnalysisService.analyze(String.join("\n", userMessages));

        // 记录分析开始前的消息时间，期间产生的新消息会让缓存自然失效
        LambdaUpdateWrapper<ConsultationSession> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ConsultationSession::getId, sessionId);
        updateWrapper.set(ConsultationSession::getLastEmotionAnalysis, JSONUtil.toJsonStr(result));
        updateWrapper.set(ConsultationSession::getLastEmotionUpdatedAt, lastMessageTime);
        sessionMapper.update(null, updateWrapper);
        return result;
    }

    private LocalDateTime findLastMessageTime(long sessionId) {
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConsultationMessage::getSessionId, sessionId);
        queryWrapper.orderByDesc(ConsultationMessage::getCreatedAt, ConsultationMessage::getId);
        Page<ConsultationMessage> page = new Page<>(1, 1, false);
        messageMapper.selectPage(page, queryWrapper);
        return page.getRecords().isEmpty() ? null : page.getRecords().get(0).getCreatedAt();
    }

    private List<String> findRecentUserMessages(long sessionId) {
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConsultationMessage::getSessionId, sessionId);
        queryWrapper.eq(ConsultationMessage::getSenderType, 1);
        queryWrapper.orderByDesc(ConsultationMessage::getId);
        Page<ConsultationMessage> page = new Page<>(1, 15, false);
        messageMapper.selectPage(page, queryWrapper);

        List<String> messages = new ArrayList<>();
        for (ConsultationMessage message : page.getRecords()) {
            messages.add(message.getContent());
        }
        Collections.reverse(messages);
        return messages;
    }
}
