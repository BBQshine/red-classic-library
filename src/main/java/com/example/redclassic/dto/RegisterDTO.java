package com.example.redclassic.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 读者注册表单。
 *
 * <p>注册只面向学生读者，因此不接收 userType、status、creditScore 等管理字段，
 * 这些值统一由服务端设置，防止通过篡改表单把自己注册成管理员。</p>
 */
@Data
public class RegisterDTO {

    /** 登录账号：4-20 位字母、数字或下划线 */
    @NotBlank(message = "请填写登录账号")
    @Pattern(regexp = "^[A-Za-z0-9_]{4,20}$", message = "账号需为 4-20 位字母、数字或下划线")
    private String username;

    /** 登录密码，至少 6 位 */
    @NotBlank(message = "请填写登录密码")
    @Size(min = 6, max = 32, message = "密码长度需为 6-32 位")
    private String password;

    /** 确认密码，仅用于表单校验，不写入数据库 */
    @NotBlank(message = "请再次输入密码")
    private String confirmPassword;

    /** 真实姓名 */
    @NotBlank(message = "请填写真实姓名")
    @Size(max = 50, message = "姓名不能超过 50 个字符")
    private String realName;

    /** 借阅证号/学号 */
    @NotBlank(message = "请填写借阅证号")
    @Pattern(regexp = "^[0-9A-Za-z]{6,20}$", message = "借阅证号需为 6-20 位字母或数字")
    private String readerNo;

    /** 性别：0 未知，1 男，2 女 */
    @Min(value = 0, message = "性别参数不正确")
    @Max(value = 2, message = "性别参数不正确")
    private Integer gender = 0;

    /** 所属学院 */
    @Size(max = 100, message = "学院名称不能超过 100 个字符")
    private String college;

    /** 专业 */
    @Size(max = 100, message = "专业名称不能超过 100 个字符")
    private String major;

    /** 班级 */
    @Size(max = 100, message = "班级名称不能超过 100 个字符")
    private String className;

    /** 手机号，可为空 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 电子邮箱，可为空 */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱不能超过 100 个字符")
    private String email;
}
