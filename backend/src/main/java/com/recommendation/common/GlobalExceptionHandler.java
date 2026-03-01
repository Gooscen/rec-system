package com.recommendation.common;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public Result<?> handleAuth(AuthenticationException e, HttpServletRequest request) {
        log.warn("Unauthorized: {} {}", request.getRequestURI(), e.getMessage());
        return Result.error401("未认证或登录已过期");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Result<?> handleAccessDenied(AccessDeniedException e, HttpServletRequest request) {
        log.warn("Forbidden: {} {}", request.getRequestURI(), e.getMessage());
        return Result.error403("无权限");
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleOther(Exception e, HttpServletRequest request) {
        log.error("Error: {} {}", request.getRequestURI(), e.getMessage(), e);
        return Result.error500(e.getMessage());
    }
}
