package com.contractreview.exception.util;

import com.contractreview.exception.core.BaseException;
import com.contractreview.exception.core.BusinessException;
import com.contractreview.exception.core.SystemException;
import com.contractreview.exception.core.ValidationException;
import com.contractreview.exception.enums.ErrorCode;
import com.contractreview.exception.enums.CommonErrorCode;

import java.util.Map;

/**
 * 异常工具类
 */
public class ExceptionUtils {
    
    private ExceptionUtils() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * 创建业务异常
     */
    public static BusinessException business(ErrorCode errorCode) {
        return new BusinessException(errorCode);
    }
    
    /**
     * 创建业务异常（带参数）
     */
    public static BusinessException business(ErrorCode errorCode, Object... args) {
        return new BusinessException(errorCode, args);
    }
    
    /**
     * 创建业务异常（带消息）
     */
    public static BusinessException business(ErrorCode errorCode, String message) {
        return new BusinessException(errorCode, message);
    }
    
    /**
     * 创建系统异常
     */
    public static SystemException system(ErrorCode errorCode) {
        return new SystemException(errorCode);
    }
    
    /**
     * 创建系统异常（带参数）
     */
    public static SystemException system(ErrorCode errorCode, Object... args) {
        return new SystemException(errorCode, args);
    }
    
    /**
     * 创建系统异常（带消息）
     */
    public static SystemException system(ErrorCode errorCode, String message) {
        return new SystemException(errorCode, message);
    }
    
    /**
     * 创建参数校验异常
     */
    public static ValidationException validation(ErrorCode errorCode, Map<String, String> fieldErrors) {
        return new ValidationException(errorCode, fieldErrors);
    }
    
    /**
     * 创建参数校验异常（带消息）
     */
    public static ValidationException validation(ErrorCode errorCode, String message, Map<String, String> fieldErrors) {
        return new ValidationException(errorCode, message, fieldErrors);
    }
    
    /**
     * 检查条件，如果为false则抛出业务异常
     */
    public static void checkBusiness(boolean condition, ErrorCode errorCode) {
        if (!condition) {
            throw business(errorCode);
        }
    }
    
    /**
     * 检查条件，如果为false则抛出业务异常（带参数）
     */
    public static void checkBusiness(boolean condition, ErrorCode errorCode, Object... args) {
        if (!condition) {
            throw business(errorCode, args);
        }
    }
    
    /**
     * 检查对象不为空，否则抛出业务异常
     */
    public static <T> T requireNonNull(T obj, ErrorCode errorCode) {
        if (obj == null) {
            throw business(errorCode);
        }
        return obj;
    }
    
    /**
     * 检查字符串不为空，否则抛出业务异常
     */
    public static String requireNonEmpty(String str, ErrorCode errorCode) {
        if (str == null || str.trim().isEmpty()) {
            throw business(errorCode);
        }
        return str;
    }
    
    /**
     * 包装异常为系统异常
     */
    public static SystemException wrapSystem(Exception e, ErrorCode errorCode) {
        return new SystemException(errorCode, e);
    }
    
    /**
     * 包装异常为系统异常（带消息）
     */
    public static SystemException wrapSystem(Exception e, ErrorCode errorCode, String message) {
        return new SystemException(errorCode, message, e);
    }
    
    /**
     * 快速创建参数错误异常
     */
    public static BusinessException paramError(String message) {
        return new BusinessException(CommonErrorCode.PARAM_INVALID, message);
    }
    
    /**
     * 快速创建系统错误异常
     */
    public static SystemException systemError(String message) {
        return new SystemException(CommonErrorCode.SYSTEM_ERROR, message);
    }
    
    /**
     * 快速创建数据不存在异常
     */
    public static BusinessException notFound(String resourceName) {
        return new BusinessException(CommonErrorCode.DATA_NOT_FOUND, resourceName);
    }
}