package com.contractreview.exception.core;

import com.contractreview.exception.enums.ErrorCode;
import lombok.Getter;

/**
 * 基础异常类
 */
@Getter
public abstract class BaseException extends RuntimeException {
    
    private final ErrorCode errorCode;
    private final Object[] args;
    private final String traceId;
    
    public BaseException(ErrorCode errorCode) {
        this(errorCode, (Object[]) null);
    }
    
    public BaseException(ErrorCode errorCode, Object... args) {
        this(errorCode, null, args);
    }
    
    public BaseException(ErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.args = args;
        this.traceId = generateTraceId();
    }
    
    @Override
    public String getMessage() {
        return errorCode.getMessage();
    }
    
    /**
     * 生成链路追踪ID
     */
    private String generateTraceId() {
        // 实际项目中应该集成链路追踪工具如Spring Cloud Sleuth
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }
}