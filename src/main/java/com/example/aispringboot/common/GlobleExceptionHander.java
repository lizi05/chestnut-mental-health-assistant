package com.example.aispringboot.common;

import com.example.aispringboot.exception.BusinessException;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobleExceptionHander {

    // 汇总DTO字段校验失败信息
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<?>> validation(MethodArgumentNotValidException exception) {
        String message =
                exception.getBindingResult().getFieldErrors().stream()
                        .map(fieldError -> fieldError.getDefaultMessage())
                        .collect(Collectors.joining("，"));
        return response(400, message);
    }

    // 返回业务校验错误
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<?>> business(BusinessException exception) {
        return response(400, exception.getMessage());
    }

    // 处理无权限访问
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Result<?>> denied(AccessDeniedException exception) {
        return response(403, exception.getMessage());
    }

    // 保留业务主动指定的HTTP状态码
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Result<?>> status(ResponseStatusException exception) {
        return response(exception.getStatusCode().value(), exception.getReason());
    }

    // 处理上传文件超出大小限制
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result<?>> upload(Exception exception) {
        return response(413, "上传文件超过大小限制");
    }

    // 处理参数类型、JSON格式及缺失参数
    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class
    })
    public ResponseEntity<Result<?>> input(Exception exception) {
        return response(400, "请求参数或JSON格式不正确");
    }

    // 处理数据库唯一键冲突
    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Result<?>> duplicate(Exception exception) {
        return response(409, "记录已存在，请勿重复提交");
    }

    // 记录服务端异常，对外返回统一错误信息
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<?>> unexpected(Exception exception) {
        LoggerFactory.getLogger(getClass()).error("API request failed", exception);
        return response(500, "服务处理失败，请稍后重试");
    }

    // 统一HTTP状态与业务响应体
    private ResponseEntity<Result<?>> response(int status, String message) {
        return ResponseEntity.status(status)
                .body(Result.error(message, String.valueOf(status), null));
    }
}
