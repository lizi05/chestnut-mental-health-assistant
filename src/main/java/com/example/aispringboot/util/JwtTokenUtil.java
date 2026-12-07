package com.example.aispringboot.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.aispringboot.config.JwtConfig;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.xml.crypto.Data;
import java.util.Date;
@Component
public class JwtTokenUtil implements ApplicationContextAware {
    private static final String ISSUER = "mental-health-assistant";
    private static ApplicationContext applicationContext;
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        JwtTokenUtil.applicationContext = applicationContext;
    }

    private static JwtConfig getJwtConfig() {
        return applicationContext.getBean(JwtConfig.class);
    }

    //生成token的方法
    public static String generateToken(Long userId, String username, Integer roleType) {
        try {
            //获取jwt配置
            JwtConfig jwtConfig = getJwtConfig();
            //生成签名的算法
            Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
            //生成过期时间
            Date expiration = new Date(System.currentTimeMillis() + jwtConfig.getExpiration());
            //生成token

            String token = JWT.create()
                    .withClaim("userId", userId)
                    .withClaim("username", username)
                    .withClaim("roleType", roleType)
                    .withExpiresAt(expiration)
                    .withIssuedAt(new Date())
                    .withIssuer(ISSUER)
                    .sign(algorithm);
            return token;
        } catch (Exception e) {
            throw new RuntimeException("生成token失败:" +e);
        }
    }
    //提取token(从请求头)
    public static String extractTokenFromRequest(HttpServletRequest request) {
        if(request == null){
            return null;
        }
        JwtConfig config = getJwtConfig();
        String configured = request.getHeader(config.getHeader());
        if (StringUtils.hasText(configured)) {
            String prefix = config.getTokenPrefix();
            return prefix != null && configured.startsWith(prefix) ? configured.substring(prefix.length()).trim() : configured.trim();
        }
        String tokenHeader = request.getHeader("token");
        if(StringUtils.hasText(tokenHeader) ){
            return tokenHeader;
        }
        return null;
    }
    public static String getCurrentToken(){
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if(attributes != null){
            HttpServletRequest request = attributes.getRequest();
            String token = (String) request.getAttribute("token");
            if (token != null) {
                return token;
            }
            //备用方案，从请求头中提取token
            String headerToken = extractTokenFromRequest(request);
            return headerToken;
        }
        return null;
    }
    //验证token
    public static TokenVerificationResult validateToken(String token) {
        DecodedJWT decodedJWT = verifyToken(token);
        Long userId = decodedJWT.getClaim("userId").asLong();
        String username = decodedJWT.getClaim("username").asString();
        Integer roleType = null;
        try{
            roleType = decodedJWT.getClaim("roleType").asInt();
        }catch(Exception e){
            String roleTypeStr = decodedJWT.getClaim("roleType").asString();
            if(StringUtils.hasText(roleTypeStr)){
                roleType = Integer.valueOf(roleTypeStr);
            }
        }
        if(userId != null && StringUtils.hasText(username) && roleType != null){
            return new TokenVerificationResult(userId, username, roleType, true);
        }
        return null;
    }

    //验证token有效性
    public static DecodedJWT verifyToken(String token) {
        if(!StringUtils.hasText(token)){
            throw new JWTVerificationException("Token is empty");
        }
        //解码
        JwtConfig jwtConfig = getJwtConfig();
        Algorithm algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(ISSUER)
                .build();
        return verifier.verify(token);
    }


    //token 验证结果封装类
    @Getter
    public static class TokenVerificationResult {
        private final Long userId;
        private final String username;
        private final Integer roleType;
        private final boolean isValid;

        public TokenVerificationResult(Long userId, String username, Integer roleType, boolean isValid) {
            this.userId = userId;
            this.username = username;
            this.roleType = roleType;
            this.isValid = isValid;
        }
    }
}
