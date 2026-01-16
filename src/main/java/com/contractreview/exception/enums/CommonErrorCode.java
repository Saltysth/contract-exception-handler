package com.contractreview.exception.enums;

import lombok.Getter;

/**
 * 通用错误码
 */
@Getter
public enum CommonErrorCode implements ErrorCode {
    
    // 系统级错误 (SYS001-SYS999)
    SYSTEM_ERROR("SYS001", "系统内部错误", "SYSTEM"),
    PARAM_INVALID("SYS002", "参数校验失败", "SYSTEM"),
    UNAUTHORIZED("SYS003", "未授权访问", "SYSTEM"),
    FORBIDDEN("SYS004", "禁止访问", "SYSTEM"),
    NOT_FOUND("SYS005", "资源不存在", "SYSTEM"),
    METHOD_NOT_ALLOWED("SYS006", "请求方法不支持", "SYSTEM"),
    TOO_MANY_REQUESTS("SYS007", "请求过于频繁", "SYSTEM"),
    
    // 网络通信错误 (NET001-NET999)
    NETWORK_TIMEOUT("NET001", "网络超时", "NETWORK"),
    SERVICE_UNAVAILABLE("NET002", "服务不可用", "NETWORK"),
    FEIGN_CLIENT_ERROR("NET003", "服务调用失败", "NETWORK"),
    
    // 数据处理错误 (DATA001-DATA999)
    DATA_NOT_FOUND("DATA001", "数据不存在", "DATA"),
    DATA_INTEGRITY_VIOLATION("DATA002", "数据完整性约束违反", "DATA"),
    DUPLICATE_KEY("DATA003", "数据重复", "DATA"),
    OPTIMISTIC_LOCK_FAILURE("DATA004", "乐观锁冲突", "DATA"),
    
    // 成功状态码
    SUCCESS("SUCCESS", "操作成功", "SUCCESS");
    
    private final String code;
    private final String message;
    private final String category;
    
    CommonErrorCode(String code, String message, String category) {
        this.code = code;
        this.message = message;
        this.category = category;
    }
}