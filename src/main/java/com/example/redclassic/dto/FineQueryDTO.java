package com.example.redclassic.dto;

import lombok.Data;

/**
 * 罚金列表查询参数。
 */
@Data
public class FineQueryDTO {

    private Long pageNum = 1L;

    private Long pageSize = 10L;

    /** 读者姓名、借阅证号或书名关键字 */
    private String keyword;

    /** 缴纳状态：0 未缴、1 已缴、2 减免 */
    private Integer payStatus;
}
