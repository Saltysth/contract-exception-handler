package com.contractreview.exception.core;

import com.contractreview.exception.enums.ErrorCode;
import lombok.Getter;

import java.util.Map;

/**
 * 参数校验异常
 */
@Getter
public class ValidationException extends BaseException {
    
    private final Map<String, String> fieldErrors;
    
    public ValidationException(ErrorCode errorCode) {
        super(errorCode);
        this.fieldErrors = null;
    }
    
    public ValidationException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
        this.fieldErrors = null;
    }
    
    public ValidationException(ErrorCode errorCode, Map<String, String> fieldErrors) {
        super(errorCode);
        this.fieldErrors = fieldErrors;
    }
    
    public ValidationException(ErrorCode errorCode, Map<String, String> fieldErrors, Object... args) {
        super(errorCode, args);
        this.fieldErrors = fieldErrors;
    }
}