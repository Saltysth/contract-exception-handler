package com.contractreview.exception.response;

import com.contractreview.exception.enums.CommonErrorCode;
import com.contractreview.exception.enums.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一API响应格式
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    
    private boolean success;        // 是否成功
    private String code;           // 错误码
    private String message;        // 响应消息
    private T data;               // 响应数据
    private String traceId;       // 链路追踪ID
    private Long timestamp;       // 时间戳
    
    /**
     * 成功响应静态方法
     */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "操作成功");
    }
    
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
            .success(true)
            .code(CommonErrorCode.SUCCESS.getCode())
            .message(message)
            .data(data)
            .traceId(generateTraceId())
            .timestamp(System.currentTimeMillis())
            .build();
    }
    
    /**
     * 失败响应静态方法
     */
    public static <T> ApiResponse<T> error(String code, String message) {
        return ApiResponse.<T>builder()
            .success(false)
            .code(code)
            .message(message)
            .traceId(generateTraceId())
            .timestamp(System.currentTimeMillis())
            .build();
    }
    
    public static <T> ApiResponse<T> error(ErrorCode errorCode) {
        return error(errorCode.getCode(), errorCode.getMessage());
    }
    
    public static <T> ApiResponse<T> error(ErrorCode errorCode, String message) {
        return error(errorCode.getCode(), message);
    }
    
    /**
     * 生成链路追踪ID
     */
    private static String generateTraceId() {
        // 实际项目中应该集成链路追踪工具如Spring Cloud Sleuth
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }
}