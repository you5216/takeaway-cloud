package com.takeaway.common.exception;

/**
 * 兼容早期命名的业务异常。
 * 新代码建议优先使用 BusinessException。
 */
public class CustomException extends BusinessException {

    public CustomException(String message) {
        super(message);
    }

    public CustomException(Integer code, String message) {
        super(code, message);
    }
}
