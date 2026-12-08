package com.example.redclassic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 个人资料修改表单。
 *
 * <p>用户名、借阅证号和角色不允许读者自行修改，避免影响借阅记录与权限判断。</p>
 */
@Data
public class ProfileDTO {

    @NotBlank(message = "请填写真实姓名")
    @Size(max = 50, message = "姓名不能超过 50 个字符")
    private String realName;

    @Min(value = 0, message = "性别参数不正确")
    @Max(value = 2, message = "性别参数不正确")
    private Integer gender = 0;

    @Size(max = 100, message = "学院名称不能超过 100 个字符")
    private String college;

    @Size(max = 100, message = "专业名称不能超过 100 个字符")
    private String major;

    @Size(max = 100, message = "班级名称不能超过 100 个字符")
    private String className;

    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不能超过 100 个字符")
    private String email;
}
