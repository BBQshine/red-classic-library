package com.example.redclassic.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 读者管理的页面展示对象。
 */
@Data
public class ReaderView {

    private Long userId;
    private String username;
    private String realName;
    private String readerNo;
    private String college;
    private String major;
    private String className;
    private String phone;
    private Integer creditScore;
    private Integer status;
    private long activeBorrowCount;
    private long totalBorrowCount;
    private LocalDateTime createdAt;
}
