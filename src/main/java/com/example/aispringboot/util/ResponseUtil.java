package com.example.aispringboot.util;

import cn.hutool.json.JSONUtil;
import org.springframework.http.HttpStatus;
import com.example.aispringboot.common.Result;
import com.example.aispringboot.common.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

public class ResponseUtil {
    //处理过滤器中的异常响应
    public static void writeError(HttpServletResponse response, ResultCode resultcode){
        int status = switch(resultcode){
            case UNAUTHORIZED,ACCESS_UNAUTHORIZED,TOKEN_EXPIRED,TOKEN_INVALID,TOKEN_BLOCKED -> HttpStatus.UNAUTHORIZED.value();
            case TOKEN_ACCESS_FORBIDDEN -> HttpStatus.FORBIDDEN.value();
            default -> HttpStatus.BAD_REQUEST.value();
        };
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        try(PrintWriter writer = response.getWriter()){
            String jsonResponse = JSONUtil.toJsonStr(Result.error(resultcode.getMsg(), resultcode.getCode(), null));
            writer.print(jsonResponse);
            writer.flush();
        }catch(IOException e){
            System.out.println("写入响应失败"+e.getMessage());
        }
    }

}
