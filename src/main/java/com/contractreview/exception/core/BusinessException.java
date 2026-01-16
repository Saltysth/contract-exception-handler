package com.contractreview.exception.core;

import com.contractreview.exception.enums.ErrorCode;

/**
 * 业务异常
 */
public class BusinessException extends BaseException {
    
    public BusinessException(ErrorCode errorCode) {
        super(errorCode);
    }
    
    public BusinessException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
    
    public BusinessException(ErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode, cause, args);
    }
}