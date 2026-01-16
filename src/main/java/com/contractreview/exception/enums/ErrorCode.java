package com.contractreview.exception.enums;

/**
 * 错误码接口
 */
public interface ErrorCode {
    
    /**
     * 获取错误码
     */
    String getCode();
    
    /**
     * 获取错误消息
     */
    String getMessage();
    
    /**
     * 获取错误分类
     */
    String getCategory();
}