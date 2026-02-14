package com.ityang.hdcode.dto.response;

import lombok.Data;

@Data
public class ApiResponse<T> {
    private Integer code;
    private String message;
    private T data;
    private Long timestamp;
    private String requestId;

    public static <T> ApiResponse<T> success(T data) {
        return success(data, "success");
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    public static <T> ApiResponse<T> error(Integer code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setCode(code);
        response.setMessage(message);
        response.setTimestamp(System.currentTimeMillis());
        return response;
    }

    // 常用错误类型
    public static ApiResponse<?> badRequest(String message) {
        return error(400, message);
    }

    public static ApiResponse<?> unauthorized(String message) {
        return error(401, message);
    }

    public static ApiResponse<?> forbidden(String message) {
        return error(403, message);
    }

    public static ApiResponse<?> notFound(String message) {
        return error(404, message);
    }

    public static ApiResponse<?> serverError(String message) {
        return error(500, message);
    }

    // 业务相关错误
    public static ApiResponse<?> emotionRecordConflict(String message) {
        return error(409, message);
    }

    public static ApiResponse<?> rateLimitExceeded(String message) {
        return error(429, message);
    }

    public static ApiResponse<?> aiServiceUnavailable(String message) {
        return error(503, message);
    }
}