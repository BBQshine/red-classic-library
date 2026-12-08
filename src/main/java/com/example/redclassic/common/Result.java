package com.example.redclassic.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一 API 返回结果。
 *
 * <p>所有 Controller 接口均返回该对象，前端只需判断 {@code code} 即可区分成功与失败，
 * 避免每个接口返回不同结构的 JSON。约定：</p>
 * <ul>
 *     <li>200：操作成功；</li>
 *     <li>400：请求参数错误；</li>
 *     <li>401：未登录或登录已过期；</li>
 *     <li>403：无权限或账号被禁用；</li>
 *     <li>404：资源不存在；</li>
 *     <li>500：服务器内部错误。</li>
 * </ul>
 *
 * @param <T> 业务数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 业务状态码，200 表示成功 */
    private Integer code;

    /** 提示信息，前端可直接展示 */
    private String msg;

    /** 业务数据，失败时通常为 null */
    private T data;

    /**
     * 无数据的成功响应。
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 带数据的成功响应。
     *
     * @param data 返回给前端的数据
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 自定义提示信息的成功响应。
     *
     * @param msg  提示信息
     * @param data 返回给前端的数据
     */
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    /**
     * 默认 500 错误响应。
     *
     * @param msg 错误提示
     */
    public static <T> Result<T> error(String msg) {
        return new Result<>(500, msg, null);
    }

    /**
     * 指定状态码的错误响应。
     *
     * @param code 业务状态码
     * @param msg  错误提示
     */
    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }

    /**
     * 未登录或会话过期时的快捷响应。
     *
     * @param msg 提示信息
     */
    public static <T> Result<T> unauthorized(String msg) {
        return new Result<>(401, msg, null);
    }
}
