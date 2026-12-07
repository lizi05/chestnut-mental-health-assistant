package com.example.aispringboot.util;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.example.aispringboot.DTO.response.UserLoginResponseDTO;
import com.example.aispringboot.common.ResultCode;
import com.example.aispringboot.config.SecurityConfig;
import com.example.aispringboot.exception.BusinessException;
import com.example.aispringboot.service.TokenRevocationService;
import com.example.aispringboot.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final UserService userService;
    private final TokenRevocationService tokenRevocationService;

    public JwtAuthenticationFilter(
            UserService userService, TokenRevocationService tokenRevocationService) {
        this.userService = userService;
        this.tokenRevocationService = tokenRevocationService;
    }

    // 公共接口放行；公开查询携带token时仍识别用户身份
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return SecurityConfig.isPublicPath(request.getRequestURI())
                || (SecurityConfig.isPublicRead(request.getMethod(), request.getRequestURI())
                        && JwtTokenUtil.extractTokenFromRequest(request) == null);
    }

    // 校验token、账号状态和退出记录，成功后写入认证上下文
    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = JwtTokenUtil.extractTokenFromRequest(request);
        if (token == null) {
            ResponseUtil.writeError(response, ResultCode.ACCESS_UNAUTHORIZED);
            return;
        }
        try {
            JwtTokenUtil.TokenVerificationResult verificationResult =
                    JwtTokenUtil.validateToken(token);
            if (verificationResult == null || tokenRevocationService.isRevoked(token)) {
                ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
                return;
            }
            UserLoginResponseDTO.UserDetailResponseDTO user =
                    userService.getUserById(verificationResult.getUserId());
            if (!Integer.valueOf(1).equals(user.getStatus())) {
                ResponseUtil.writeError(response, ResultCode.TOKEN_ACCESS_FORBIDDEN);
                return;
            }
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            user.getId(),
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + user.getUserType())));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.setAttribute("token", token);
        } catch (JWTVerificationException | BusinessException | IllegalArgumentException ex) {
            SecurityContextHolder.clearContext();
            ResponseUtil.writeError(response, ResultCode.TOKEN_INVALID);
            return;
        }
        // 让请求继续执行后续过滤器
        chain.doFilter(request, response);
    }
}
