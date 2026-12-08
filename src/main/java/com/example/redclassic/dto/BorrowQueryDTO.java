package com.example.redclassic.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 借阅记录查询条件。
 */
@Data
public class BorrowQueryDTO {

    @Min(value = 1, message = "页码不能小于 1")
    private long pageNum = 1;

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 50, message = "每页最多 50 条")
    private long pageSize = 10;

    /** 读者姓名、借阅证号或书名关键字 */
    private String keyword;

    /** 状态：1 待取书，2 借阅中，3 已归还，4 逾期，5 已取消 */
    private Integer status;

    /** 只看逾期 */
    private Boolean overdue;
}
