package com.example.redclassic.exception;

import lombok.Getter;

/**
 * 业务异常。
 *
 * <p>Service 层校验失败时抛出该异常，由 {@link GlobalExceptionHandler} 统一转换为
 * {@code Result}，避免在每个 Controller 中重复写 try-catch。</p>
 */
@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 业务状态码，默认 500 */
    private final Integer code;

    public BusinessException(String message) {
        this(500, message);
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
