package com.example.aispringboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

import java.time.LocalDateTime;

// 已退出登录的令牌摘要，不保存完整 token
@Data
@TableName("revoked_token")
public class RevokedToken {

    @TableId(type = IdType.INPUT)
    private String tokenHash;

    // 过期时间
    private LocalDateTime expiresAt;
}
