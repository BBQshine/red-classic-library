package com.example.redclassic.vo;

import com.example.redclassic.entity.User;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * 登录成功后返回给前端的用户信息。
 *
 * <p>只包含展示和前端判断权限所需的字段，不包含密码摘要、手机号等敏感信息。</p>
 */
@Data
@Builder
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户 ID */
    private Long userId;

    /** 登录账号 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** 用户类型：1 超级管理员，2 图书管理员，3 学生读者 */
    private Integer userType;

    /** 用户类型的中文名称，便于前端直接展示 */
    private String userTypeName;

    /** 借阅证号，学生读者有值 */
    private String readerNo;

    /**
     * 将用户实体转换为登录视图对象。
     *
     * @param user 数据库查询到的用户
     */
    public static LoginVO from(User user) {
        return LoginVO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .userType(user.getUserType())
                .userTypeName(resolveUserTypeName(user.getUserType()))
                .readerNo(user.getReaderNo())
                .build();
    }

    /**
     * 把数字类型转换为中文名称，未知类型返回“未知角色”。
     */
    private static String resolveUserTypeName(Integer userType) {
        if (userType == null) {
            return "未知角色";
        }
        return switch (userType) {
            case 1 -> "超级管理员";
            case 2 -> "图书管理员";
            case 3 -> "学生读者";
            default -> "未知角色";
        };
    }
}
