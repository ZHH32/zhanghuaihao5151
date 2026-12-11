package com.campusmeal.exception;

import com.campusmeal.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

/**
 * 全局异常处理器：无论哪种异常，HTTP 状态码一律 200，
 * 成败看响应体 Result.code。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：直接使用异常里带的错误码 */
    @ExceptionHandler(BusinessException.class)
    public Result<Object> handleBusiness(BusinessException e) {
        log.warn("业务异常：code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /** Bean Validation 校验失败（@RequestBody 参数） */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Object> handleValid(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError == null ? "参数校验失败" : fieldError.getDefaultMessage();
        return Result.error(400, message);
    }

    /** Bean Validation 校验失败（表单/查询参数绑定） */
    @ExceptionHandler(BindException.class)
    public Result<Object> handleBind(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError == null ? "参数校验失败" : fieldError.getDefaultMessage();
        return Result.error(400, message);
    }

    /** 请求体不是合法 JSON、类型不匹配等请求不合法场景 */
    @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class})
    public Result<Object> handleBadRequest(Exception e) {
        return Result.error(400, "请求不合法");
    }

    /** 上传文件超过 spring.servlet.multipart 限制 */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Object> handleMaxUpload(MaxUploadSizeExceededException e) {
        return Result.error(400, "仅支持 PNG/JPG 格式，且不超过 2MB");
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public Result<Object> handleNotFound(NoHandlerFoundException e) {
        return Result.error(404, "资源不存在");
    }

    /** 浏览器请求不存在的静态资源（如 favicon.ico）：安静返回 404，不刷异常堆栈 */
    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public Result<Object> handleNoResource(org.springframework.web.servlet.resource.NoResourceFoundException e) {
        log.debug("静态资源不存在：{}", e.getResourcePath());
        return Result.error(404, "资源不存在");
    }

    /** 未捕获的系统异常 */
    @ExceptionHandler(Exception.class)
    public Result<Object> handleOther(Exception e) {
        log.error("系统异常：", e);
        return Result.error(500, "系统异常，请稍后重试");
    }
}
