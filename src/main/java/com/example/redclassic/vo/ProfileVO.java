package com.example.redclassic.vo;

import com.example.redclassic.entity.User;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 个人资料视图对象。
 *
 * <p>比登录信息多出联系方式、学院专业与信用分，供“个人资料”页面展示；
 * 仍然不包含密码摘要。</p>
 */
@Data
@Builder
public class ProfileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String username;
    private String realName;
    private Integer userType;
    private String userTypeName;
    private String readerNo;
    private Integer gender;
    private String college;
    private String major;
    private String className;
    private String phone;
    private String email;
    private Integer creditScore;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;

    public static ProfileVO from(User user) {
        return ProfileVO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .userType(user.getUserType())
                .userTypeName(typeName(user.getUserType()))
                .readerNo(user.getReaderNo())
                .gender(user.getGender())
                .college(user.getCollege())
                .major(user.getMajor())
                .className(user.getClassName())
                .phone(user.getPhone())
                .email(user.getEmail())
                .creditScore(user.getCreditScore())
                .status(user.getStatus())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private static String typeName(Integer userType) {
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
