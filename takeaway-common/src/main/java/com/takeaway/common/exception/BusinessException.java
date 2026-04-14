package com.takeaway.common.exception;

import com.takeaway.common.result.Result;
import lombok.Getter;

/**
 * 统一业务异常。
 * 业务校验失败时直接抛出该异常，由全局异常处理器统一转换为 Result。
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(String message) {
        this(Result.ERROR_CODE, message);
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
