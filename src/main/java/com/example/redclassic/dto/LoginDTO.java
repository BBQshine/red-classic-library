package com.example.redclassic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 登录请求参数。
 *
 * <p>与 User 实体分离，避免前端通过登录接口传入 status、userType 等不该由客户端
 * 控制的字段。</p>
 */
@Data
public class LoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 登录账号 */
    @NotBlank(message = "用户名不能为空")
    @Size(max = 50, message = "用户名长度不能超过 50 个字符")
    private String username;

    /** 登录密码明文，仅用于本次校验，不会写入数据库 */
    @NotBlank(message = "密码不能为空")
    @Size(max = 50, message = "密码长度不能超过 50 个字符")
    private String password;
}
