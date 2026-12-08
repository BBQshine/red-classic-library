package com.example.redclassic.exception;

import com.example.redclassic.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 *
 * <p>统一把异常转换为 {@link Result}，让前端始终收到固定的 JSON 结构，
 * 同时避免把数据库异常、堆栈信息直接暴露给客户端。</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务层主动抛出的异常，例如“图书不存在”“ISBN 已存在”。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException ex) {
        log.warn("业务异常：code={}, message={}", ex.getCode(), ex.getMessage());
        return Result.error(ex.getCode(), ex.getMessage());
    }

    /**
     * 处理 @Valid / @Validated 校验失败。
     *
     * <p>MethodArgumentNotValidException 与 BindException 都继承自 BindException，
     * 因此一个方法即可覆盖请求体和查询参数的校验异常。</p>
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException ex) {
        FieldError fieldError = ex.getBindingResult().getFieldError();
        String message = fieldError == null
                ? "请求参数不合法"
                : fieldError.getField() + "：" + fieldError.getDefaultMessage();
        log.warn("参数校验失败：{}", message);
        return Result.error(400, message);
    }

    /**
     * 处理 JSON 格式错误、字段类型不匹配等请求体解析异常。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("请求体解析失败：{}", ex.getMessage());
        return Result.error(400, "请求体格式错误，请检查 JSON 字段与类型");
    }

    /**
     * 处理数据库唯一约束、外键约束等完整性异常。
     *
     * <p>Service 层已经提前校验 ISBN 和馆藏数量，这里主要兜底分类 ID 不存在、
     * 并发插入重复 ISBN 等情况。数据库约束名不直接返回给前端。</p>
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Void> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        log.warn("数据完整性约束异常：{}", ex.getMostSpecificCause().getMessage());
        return Result.error(400, "数据不符合完整性约束，请检查分类、ISBN 等字段");
    }

    /**
     * 兜底异常处理，记录完整堆栈，但只向前端返回通用提示。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("系统异常", ex);
        return Result.error(500, "系统繁忙，请稍后重试");
    }
}
