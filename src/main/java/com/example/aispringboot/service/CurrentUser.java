package com.example.aispringboot.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {

    // 从认证上下文获取当前用户ID
    public long id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Long id)) {
            throw new AccessDeniedException("请先登录");
        }
        return id;
    }

    // 判断当前用户是否为管理员
    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equals("ROLE_2"));
    }

    // 管理操作统一进行权限校验
    public void requireAdmin() {
        if (!isAdmin()) {
            throw new AccessDeniedException("仅管理员可执行此操作");
        }
    }
}
