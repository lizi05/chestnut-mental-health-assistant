package com.example.aispringboot.config;

import com.example.aispringboot.common.ResultCode;
import com.example.aispringboot.service.TokenRevocationService;
import com.example.aispringboot.service.UserService;
import com.example.aispringboot.util.JwtAuthenticationFilter;
import com.example.aispringboot.util.ResponseUtil;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // 不需要登录的注册、登录和测试接口
    public static boolean isPublicPath(String path) {
        return path.equals("/api/test")
                || path.equals("/api/user/login")
                || path.equals("/api/user/add");
    }

    // 游客可以读取知识库和公开图片
    public static boolean isPublicRead(String method, String path) {
        return method.equals("GET")
                && (path.startsWith("/api/knowledge/") || path.startsWith("/api/file/content/"));
    }

    // 配置无状态认证、接口访问权限和JWT过滤器
    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            UserService userService,
            TokenRevocationService tokenRevocationService)
            throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        authorize ->
                                authorize
                                        .dispatcherTypeMatchers(
                                                DispatcherType.ASYNC, DispatcherType.ERROR)
                                        .permitAll()
                                        .requestMatchers(
                                                "/api/test", "/api/user/login", "/api/user/add")
                                        .permitAll()
                                        .requestMatchers(
                                                HttpMethod.GET,
                                                "/api/knowledge/**",
                                                "/api/file/content/**")
                                        .permitAll()
                                        .requestMatchers(
                                                "/api/emotion-diary/admin/**",
                                                "/api/data-analytics/**",
                                                "/api/file/upload")
                                        .hasRole("2")
                                        .requestMatchers(HttpMethod.POST, "/api/knowledge/**")
                                        .hasRole("2")
                                        .requestMatchers(HttpMethod.PUT, "/api/knowledge/**")
                                        .hasRole("2")
                                        .requestMatchers(HttpMethod.DELETE, "/api/knowledge/**")
                                        .hasRole("2")
                                        .anyRequest()
                                        .authenticated())
                .exceptionHandling(
                        exceptionHandling ->
                                exceptionHandling
                                        .authenticationEntryPoint(
                                                (request, response, exception) ->
                                                        ResponseUtil.writeError(
                                                                response,
                                                                ResultCode.ACCESS_UNAUTHORIZED))
                                        .accessDeniedHandler(
                                                (request, response, exception) ->
                                                        ResponseUtil.writeError(
                                                                response,
                                                                ResultCode.TOKEN_ACCESS_FORBIDDEN)))
                .addFilterBefore(
                        new JwtAuthenticationFilter(userService, tokenRevocationService),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
