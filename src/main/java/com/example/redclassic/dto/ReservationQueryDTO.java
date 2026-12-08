package com.example.redclassic.dto;

import lombok.Data;

/**
 * 预约列表查询参数。
 */
@Data
public class ReservationQueryDTO {

    private Long pageNum = 1L;

    private Long pageSize = 10L;

    /** 读者姓名、借阅证号或书名关键字 */
    private String keyword;

    /** 状态：1 排队中，2 待取书，3 已完成，4 已过期，5 已取消 */
    private Integer status;
}
