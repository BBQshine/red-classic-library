package com.example.redclassic.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 罚金记录的页面展示对象，包含读者、书目与借阅时间信息。
 */
@Data
public class FineView {

    private Long fineId;
    private Long borrowId;
    private Long readerId;
    private String readerName;
    private String readerNo;
    private Long bookId;
    private String bookTitle;
    private String barcode;
    private LocalDateTime borrowDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private Integer fineType;
    private String fineTypeText;
    private BigDecimal amount;
    private Integer payStatus;
    private String payStatusText;
    private String payStatusClass;
    private LocalDateTime paidAt;
    private String operatorName;
    private String remark;
    private LocalDateTime createdAt;
}
