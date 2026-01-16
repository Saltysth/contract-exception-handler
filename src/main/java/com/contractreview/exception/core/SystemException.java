package com.contractreview.exception.core;

import com.contractreview.exception.enums.ErrorCode;

/**
 * 系统异常
 */
public class SystemException extends BaseException {
    
    public SystemException(ErrorCode errorCode) {
        super(errorCode);
    }
    
    public SystemException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
    
    public SystemException(ErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode, cause, args);
    }
}