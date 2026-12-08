package com.example.redclassic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统用户实体，对应表 {@code sys_user}。
 *
 * <p>超级管理员、图书管理员、学生读者统一存放在一张表中，通过 {@code userType}
 * 区分身份：1 超级管理员、2 图书管理员、3 学生读者。这样登录逻辑只需查一张表，
 * 后续增加教师读者等角色时也不必新建账号体系。</p>
 */
@Data
@TableName("sys_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户 ID，数据库自增主键 */
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    /** 登录账号，唯一索引 */
    private String username;

    /**
     * BCrypt 密码摘要。
     *
     * <p>加上 @JsonIgnore，防止实体被误返回给前端时泄露密码字段。</p>
     */
    @JsonIgnore
    private String password;

    /** 真实姓名 */
    @TableField("real_name")
    private String realName;

    /** 用户类型：1 超级管理员，2 图书管理员，3 学生读者 */
    @TableField("user_type")
    private Integer userType;

    /** 借阅证号，学生读者必填 */
    @TableField("reader_no")
    private String readerNo;

    /** 性别：0 未知，1 男，2 女 */
    private Integer gender;

    /** 所属学院 */
    private String college;

    /** 专业 */
    private String major;

    /** 班级 */
    @TableField("class_name")
    private String className;

    /** 手机号 */
    private String phone;

    /** 电子邮箱 */
    private String email;

    /** 信用分，初始 100 分 */
    @TableField("credit_score")
    private Integer creditScore;

    /** 状态：1 正常，0 禁用 */
    private Integer status;

    /** 最后登录时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("last_login_at")
    private LocalDateTime lastLoginAt;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
