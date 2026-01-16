package com.contractreview.exception.handler;

import com.contractreview.exception.core.BaseException;
import com.contractreview.exception.core.BusinessException;
import com.contractreview.exception.core.SystemException;
import com.contractreview.exception.core.ValidationException;
import com.contractreview.exception.enums.CommonErrorCode;
import com.contractreview.exception.response.ApiResponse;
// The following imports are from internal modules that have been removed for open source release
// Uncomment and implement these exception classes if you need this functionality
// import com.contract.management.domain.exception.ClauseExtractionException;
// import com.contract.management.domain.exception.ContractNotFoundException;
// import com.contract.management.domain.exception.FileProcessingException;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 整合了contract-management、contract-exception-handler和ruoyi框架的异常处理
 */
@RestControllerAdvice
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    @Autowired
    private MessageSource messageSource;

    // =============== contract-exception-handler 模块的异常处理 ===============

    /**
     * 业务异常处理
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}, traceId={}",
            e.getErrorCode().getCode(), e.getMessage(), e.getTraceId());

        String localizedMessage = getLocalizedMessage(e);
        return ResponseEntity.badRequest()
            .body(ApiResponse.error(e.getErrorCode().getCode(), localizedMessage));
    }

    /**
     * 系统异常处理
     */
    @ExceptionHandler(SystemException.class)
    public ResponseEntity<ApiResponse<Void>> handleSystemException(SystemException e) {
        log.error("系统异常: code={}, message={}, traceId={}",
            e.getErrorCode().getCode(), e.getMessage(), e.getTraceId(), e);

        String localizedMessage = getLocalizedMessage(e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error(e.getErrorCode().getCode(), localizedMessage));
    }

    /**
     * 验证异常处理
     */
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(ValidationException e) {
        log.warn("验证异常: code={}, message={}, traceId={}",
            e.getErrorCode().getCode(), e.getMessage(), e.getTraceId());

        String localizedMessage = getLocalizedMessage(e);
        return ResponseEntity.badRequest()
            .body(ApiResponse.error(e.getErrorCode().getCode(), localizedMessage));
    }

    /**
     * 基础异常处理
     */
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ApiResponse<Void>> handleBaseException(BaseException e) {
        log.warn("基础异常: code={}, message={}, traceId={}",
            e.getErrorCode().getCode(), e.getMessage(), e.getTraceId());

        String localizedMessage = getLocalizedMessage(e);
        return ResponseEntity.badRequest()
            .body(ApiResponse.error(e.getErrorCode().getCode(), localizedMessage));
    }

    /**
     * Feign异常处理
     */
    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiResponse<Void>> handleFeignException(FeignException e) {
        log.error("Feign调用异常: message={}", e.getMessage(), e);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error(CommonErrorCode.SERVICE_UNAVAILABLE.getCode(), "服务不可用"));
    }

    /**
     * 获取本地化消息
     */
    private String getLocalizedMessage(BaseException e) {
        try {
            Locale locale = LocaleContextHolder.getLocale();
            return messageSource.getMessage(e.getErrorCode().getCode(),
                new Object[]{e.getMessage()}, e.getMessage(), locale);
        } catch (Exception ex) {
            return e.getMessage();
        }
    }

    // =============== contract-management 模块的异常处理 ===============

    /**
     * 处理参数验证异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("参数验证失败: {}", errors);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error("参数验证失败")
            .message("请求参数不符合要求")
            .details(errors)
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * 处理绑定异常
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(BindException ex) {
        Map<String, Object> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("参数绑定失败: {}", errors);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error("参数绑定失败")
            .message("请求参数格式错误")
            .details(errors)
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * 处理约束违反异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException ex) {
        Map<String, Object> errors = ex.getConstraintViolations().stream()
            .collect(Collectors.toMap(
                violation -> violation.getPropertyPath().toString(),
                ConstraintViolation::getMessage
            ));

        log.warn("约束验证失败: {}", errors);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error("约束验证失败")
            .message("请求参数违反约束条件")
            .details(errors)
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("非法参数异常: {}", ex.getMessage());

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error("非法参数")
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.badRequest().body(response);
    }

    // ========================================================================
    // The following exception handlers are for internal modules that have been
    // removed for open source release. Uncomment and implement the corresponding
    // exception classes if you need this functionality.
    // ========================================================================

    /**
     * 处理合同未找到异常
     * NOTE: Commented out for open source release - requires ContractNotFoundException
    @ExceptionHandler(ContractNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleContractNotFoundException(ContractNotFoundException ex) {
        log.warn("合同未找到: {}", ex.getMessage());

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.NOT_FOUND.value())
            .error("合同不存在")
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    */

    /**
     * 处理文件处理异常
     * NOTE: Commented out for open source release - requires FileProcessingException
    @ExceptionHandler(FileProcessingException.class)
    public ResponseEntity<ErrorResponse> handleFileProcessingException(FileProcessingException ex) {
        log.error("文件处理异常: {}", ex.getMessage(), ex);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .error("文件处理失败")
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    */

    /**
     * 处理条款抽取异常
     * NOTE: Commented out for open source release - requires ClauseExtractionException
    @ExceptionHandler(ClauseExtractionException.class)
    public ResponseEntity<ErrorResponse> handleClauseExtractionException(ClauseExtractionException ex) {
        log.error("条款抽取异常: {}", ex.getMessage(), ex);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error("条款抽取失败")
            .message(ex.getMessage())
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.badRequest().body(response);
    }
    */

    /**
     * 处理JSON反序列化异常
     */
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonDeserializationException(
            org.springframework.http.converter.HttpMessageNotReadableException ex) {
        String message = "请求体格式错误";
        if (ex.getCause() instanceof com.fasterxml.jackson.core.JsonProcessingException) {
            message = "JSON格式错误: " + ex.getCause().getMessage();
        }

        log.warn("JSON反序列化失败: {}", message);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error("JSON解析错误")
            .message(message)
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.badRequest().body(response);
    }

    // =============== ruoyi框架的异常处理 ===============

    /**
     * 权限校验异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',权限校验失败'{}'", requestURI, e.getMessage());

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.FORBIDDEN.value())
            .error("权限不足")
            .message("没有权限，请联系管理员授权")
            .timestamp(LocalDateTime.now())
            .path(requestURI)
            .build();

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
            HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',不支持'{}'请求", requestURI, e.getMethod());

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.METHOD_NOT_ALLOWED.value())
            .error("请求方法不支持")
            .message(e.getMessage())
            .timestamp(LocalDateTime.now())
            .path(requestURI)
            .build();

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }

    /**
     * 请求路径中缺少必需的路径变量
     */
    @ExceptionHandler(MissingPathVariableException.class)
    public ResponseEntity<ErrorResponse> handleMissingPathVariableException(MissingPathVariableException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求路径中缺少必需的路径变量'{}',发生系统异常.", requestURI, e);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error("缺少路径变量")
            .message(String.format("请求路径中缺少必需的路径变量[%s]", e.getVariableName()))
            .timestamp(LocalDateTime.now())
            .path(requestURI)
            .build();

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * 请求参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求参数类型不匹配'{}',发生系统异常.", requestURI, e);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .error("参数类型错误")
            .message(String.format("请求参数类型不匹配，参数[%s]要求类型为：'%s'", e.getName(), e.getRequiredType().getName()))
            .timestamp(LocalDateTime.now())
            .path(requestURI)
            .build();

        return ResponseEntity.badRequest().body(response);
    }

    // =============== 通用异常处理 ===============

    /**
     * 处理其他未捕获的异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("未处理的异常: {}", ex.getMessage(), ex);

        ErrorResponse response = ErrorResponse.builder()
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .error("系统内部错误")
            .message("系统处理过程中发生错误，请稍后重试")
            .timestamp(LocalDateTime.now())
            .path(getCurrentPath())
            .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * 获取当前请求路径（简化实现）
     */
    private String getCurrentPath() {
        // 在实际项目中，可以通过HttpServletRequest获取请求路径
        return "/unknown";
    }

    /**
     * 统一错误响应DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ErrorResponse {
        /**
         * HTTP状态码
         */
        private Integer status;

        /**
         * 错误类型
         */
        private String error;

        /**
         * 错误消息
         */
        private String message;

        /**
         * 详细错误信息
         */
        private Map<String, Object> details;

        /**
         * 错误发生时间
         */
        private LocalDateTime timestamp;

        /**
         * 请求路径
         */
        private String path;
    }
}