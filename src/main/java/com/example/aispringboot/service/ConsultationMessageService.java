package com.example.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aispringboot.DTO.response.ConsultationMessageResponseDTO;
import com.example.aispringboot.entity.ConsultationMessage;
import com.example.aispringboot.mapper.ConsultationMessageMapper;

import jakarta.annotation.Resource;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ConsultationMessageService {
    @Resource private ConsultationMessageMapper consultationMessageMapper;

    public ConsultationMessage saveUserMessage(Long sessionId, String content, String emotion_Tag) {
        // 构建用户消息对象
        ConsultationMessage userMessage =
                ConsultationMessage.builder()
                        .sessionId(sessionId)
                        .senderType(1)
                        .messageType(1)
                        .content(content)
                        .emotionTag(emotion_Tag)
                        .createdAt(LocalDateTime.now())
                        .build();
        // 保存用户消息
        consultationMessageMapper.insert(userMessage);
        return userMessage;
    }

    public Integer getMessageCountBySessionId(Long sessionId) {
        // 构建查询条件
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConsultationMessage::getSessionId, sessionId);
        // 执行查询并返回结果
        Long count = consultationMessageMapper.selectCount(queryWrapper);
        return count.intValue();
    }

    // 获取最后一条消息
    public ConsultationMessageResponseDTO getLastMessage(Long sessionId) {
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(ConsultationMessage::getSessionId, sessionId)
                .orderByDesc(ConsultationMessage::getId);
        Page<ConsultationMessage> page = new Page<>(1, 1, false);
        consultationMessageMapper.selectPage(page, queryWrapper);
        ConsultationMessage lastMessage =
                page.getRecords().isEmpty() ? null : page.getRecords().get(0);
        return lastMessage != null ? convertToResponseDTO(lastMessage) : null;
    }

    private ConsultationMessageResponseDTO convertToResponseDTO(ConsultationMessage message) {
        if (message == null) {
            return null;
        }

        // 手动逐字段赋值，确保转换的准确性和可控性
        ConsultationMessageResponseDTO responseDTO = new ConsultationMessageResponseDTO();
        responseDTO.setId(message.getId());
        responseDTO.setSessionId(message.getSessionId());
        responseDTO.setSenderType(message.getSenderType());
        responseDTO.setMessageType(message.getMessageType());
        responseDTO.setContent(message.getContent());
        responseDTO.setEmotionTag(message.getEmotionTag());
        responseDTO.setAiModel(message.getAiModel());
        responseDTO.setCreatedAt(message.getCreatedAt());

        // 设置描述字段（通过实体方法获取）
        responseDTO.setSenderTypeDesc(message.getSenderTypeDesc());
        responseDTO.setMessageTypeDesc(message.getMessageTypeDesc());

        // 计算消息长度
        responseDTO.calculateContentLength();

        return responseDTO;
    }

    public ConsultationMessage saveAiMessage(Long sessionId, String content, String aiModel) {
        ConsultationMessage message =
                ConsultationMessage.builder()
                        .sessionId(sessionId)
                        .senderType(2)
                        .messageType(1)
                        .content(content)
                        .aiModel(aiModel)
                        .createdAt(LocalDateTime.now())
                        .build();

        consultationMessageMapper.insert(message);
        return message;
    }
}
