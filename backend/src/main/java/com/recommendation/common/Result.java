package com.recommendation.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    private Integer code;
    private String message;
    private T data;

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> error401(String message) {
        return error(401, message != null ? message : "未认证");
    }

    public static <T> Result<T> error403(String message) {
        return error(403, message != null ? message : "无权限");
    }

    public static <T> Result<T> error500(String message) {
        return error(500, message != null ? message : "服务器错误");
    }
}
