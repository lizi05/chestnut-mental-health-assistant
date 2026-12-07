package com.example.aispringboot.DTO.response;

import lombok.Data;

import java.time.LocalDateTime;

// 统计查询结果，用于业务层计算平均会话时长
@Data
public class SessionDurationDTO {

    // 保留主键，时间字段都为空时MyBatis也能识别这条会话记录
    private Long sessionId;

    private LocalDateTime startedAt;

    private LocalDateTime lastMessageTime;
}
