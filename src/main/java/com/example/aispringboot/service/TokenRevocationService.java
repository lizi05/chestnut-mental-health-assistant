package com.example.aispringboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.aispringboot.entity.RevokedToken;
import com.example.aispringboot.mapper.RevokedTokenMapper;
import com.example.aispringboot.util.JwtTokenUtil;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HexFormat;

@Service
public class TokenRevocationService {

    private final RevokedTokenMapper revokedTokenMapper;

    public TokenRevocationService(RevokedTokenMapper revokedTokenMapper) {
        this.revokedTokenMapper = revokedTokenMapper;
    }

    // 只保存token摘要，避免在数据库保存完整凭证
    private String hash(String token) {
        try {
            return HexFormat.of()
                    .formatHex(
                            MessageDigest.getInstance("SHA-256")
                                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    // 检查token是否已退出登录且仍在有效期内
    public boolean isRevoked(String token) {
        LambdaQueryWrapper<RevokedToken> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RevokedToken::getTokenHash, hash(token));
        queryWrapper.gt(RevokedToken::getExpiresAt, LocalDateTime.now());
        return revokedTokenMapper.selectCount(queryWrapper) > 0;
    }

    // 记录token失效时间，并清理已过期记录
    public void revoke(String token) {
        LambdaQueryWrapper<RevokedToken> expiredTokens = new LambdaQueryWrapper<>();
        expiredTokens.lt(RevokedToken::getExpiresAt, LocalDateTime.now());
        revokedTokenMapper.delete(expiredTokens);

        RevokedToken revokedToken = new RevokedToken();
        revokedToken.setTokenHash(hash(token));
        revokedToken.setExpiresAt(
                JwtTokenUtil.verifyToken(token)
                        .getExpiresAt()
                        .toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime());
        try {
            revokedTokenMapper.insert(revokedToken);
        } catch (org.springframework.dao.DuplicateKeyException ignored) {
            // 同一token重复退出登录时，已有失效记录继续生效
        }
    }
}
