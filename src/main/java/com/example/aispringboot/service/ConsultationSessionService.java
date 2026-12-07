package com.example.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.aispringboot.DTO.command.ConsultationSessionCreateDTO;
import com.example.aispringboot.DTO.response.MessageHistoryResponseDTO;
import com.example.aispringboot.DTO.response.SessionSummaryResponseDTO;
import com.example.aispringboot.common.PageQuery;
import com.example.aispringboot.entity.ConsultationMessage;
import com.example.aispringboot.entity.ConsultationSession;
import com.example.aispringboot.exception.BusinessException;
import com.example.aispringboot.mapper.ConsultationMessageMapper;
import com.example.aispringboot.mapper.ConsultationSessionMapper;
import com.example.aispringboot.service.convert.ConsultationMessageConvert;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ConsultationSessionService {

    private final ConsultationSessionMapper consultationSessionMapper;
    private final ConsultationMessageMapper messageMapper;
    private final CurrentUser currentUser;

    public ConsultationSessionService(
            ConsultationSessionMapper consultationSessionMapper,
            ConsultationMessageMapper messageMapper,
            CurrentUser currentUser) {
        this.consultationSessionMapper = consultationSessionMapper;
        this.messageMapper = messageMapper;
        this.currentUser = currentUser;
    }

    // 创建会话，未填写标题时生成默认标题
    public ConsultationSession createSession(Long userId, ConsultationSessionCreateDTO createDTO) {
        String title = createDTO.getSessionTitle();
        if (title == null || title.isBlank()) {
            title = "宁渡AI助手 - " + LocalDateTime.now().toLocalDate();
        }
        ConsultationSession session =
                ConsultationSession.builder()
                        .userId(userId)
                        .sessionTitle(title)
                        .startedAt(LocalDateTime.now())
                        .build();
        consultationSessionMapper.insert(session);
        return session;
    }

    // 兼容纯数字ID和前端使用的 session_ 前缀
    public static long parseId(String value) {
        try {
            if (value == null) {
                throw new NumberFormatException();
            }
            long id = Long.parseLong(value.startsWith("session_") ? value.substring(8) : value);
            if (id < 1) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException ex) {
            throw new BusinessException("会话ID格式不正确");
        }
    }

    // 校验会话是否存在，以及当前用户是否有访问权限
    public ConsultationSession requireAccess(long id, long userId, boolean admin) {
        ConsultationSession session = consultationSessionMapper.selectById(id);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "会话不存在");
        }
        if (!admin && !Objects.equals(session.getUserId(), userId)) {
            throw new AccessDeniedException("无权访问此会话");
        }
        return session;
    }

    // 复杂的会话摘要查询放在Mapper XML，Service负责权限与展示数据
    public Map<String, Object> page(Map<String, String> params) {
        PageQuery pageQuery = PageQuery.from(params);
        String userId = null;
        if (!currentUser.isAdmin()) {
            userId = String.valueOf(currentUser.id());
        } else if (params.get("userId") != null && !params.get("userId").isBlank()) {
            userId = params.get("userId");
        }
        Page<SessionSummaryResponseDTO> page = new Page<>(pageQuery.current(), pageQuery.size());
        consultationSessionMapper.selectSummaryPage(page, userId);
        for (SessionSummaryResponseDTO session : page.getRecords()) {
            long durationMinutes = 0;
            if (session.getStartedAt() != null && session.getLastMessageTime() != null) {
                durationMinutes =
                        Math.max(
                                0,
                                java.time.Duration.between(
                                                session.getStartedAt(),
                                                session.getLastMessageTime())
                                        .toMinutes());
            }
            session.setDurationMinutes(durationMinutes);
        }
        return pageQuery.result(page.getRecords(), page.getTotal());
    }

    // 先校验归属，再按原有ID顺序查询历史消息
    public List<MessageHistoryResponseDTO> messages(long id, long userId, boolean admin) {
        requireAccess(id, userId, admin);
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConsultationMessage::getSessionId, id);
        queryWrapper.orderByAsc(ConsultationMessage::getId);
        List<ConsultationMessage> messages = messageMapper.selectList(queryWrapper);
        List<MessageHistoryResponseDTO> responses = new ArrayList<>();
        for (ConsultationMessage message : messages) {
            responses.add(ConsultationMessageConvert.toResponse(message));
        }
        return responses;
    }

    // 两次删除仍在同一个事务内，后一步失败时前一步也回滚
    @Transactional
    public void delete(long id) {
        requireAccess(id, currentUser.id(), currentUser.isAdmin());
        LambdaQueryWrapper<ConsultationMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ConsultationMessage::getSessionId, id);
        messageMapper.delete(queryWrapper);
        consultationSessionMapper.deleteById(id);
    }
}
