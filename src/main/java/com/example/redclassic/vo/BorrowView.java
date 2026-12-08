package com.example.redclassic.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 借阅记录的页面展示对象。
 *
 * <p>借阅表只保存 reader_id、copy_id 等外键，页面需要展示姓名、书名和条码，
 * 因此在 Service 层批量查出关联对象后组装成该对象，避免模板里写复杂关联逻辑。</p>
 */
@Data
public class BorrowView {

    private Long borrowId;
    private Long readerId;
    private String readerName;
    private String readerNo;
    private Long copyId;
    private String barcode;
    private String location;
    private Long bookId;
    private String bookTitle;
    private LocalDateTime borrowDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private Integer renewCount;
    private Integer status;
    private String statusText;
    private String statusClass;
    private boolean overdue;
    private String operatorName;
    private String remark;
}
