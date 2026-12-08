package com.example.redclassic.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约记录的页面展示对象，包含关联读者与书目信息。
 */
@Data
public class ReservationView {

    private Long reservationId;
    private Long readerId;
    private String readerName;
    private String readerNo;
    private Long bookId;
    private String bookTitle;
    private String isbn;
    private LocalDateTime reserveTime;
    private LocalDateTime expireTime;
    private Integer queueNo;
    private Integer status;
    private String statusText;
    private String statusClass;
    private Integer bookAvailable;
    private boolean canMarkReady;
    private boolean canCancel;
    private boolean canComplete;
}
