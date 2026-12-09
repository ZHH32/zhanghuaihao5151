package com.campusmeal.exception;

import lombok.Getter;

/**
 * 业务异常：携带统一错误码，由全局异常处理器转成统一 Result 返回。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
