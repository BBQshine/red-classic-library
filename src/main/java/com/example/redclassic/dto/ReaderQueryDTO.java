package com.example.redclassic.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 读者查询条件。
 */
@Data
public class ReaderQueryDTO {

    @Min(value = 1, message = "页码不能小于 1")
    private long pageNum = 1;

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 50, message = "每页最多 50 条")
    private long pageSize = 10;

    /** 姓名、账号或借阅证号关键字 */
    private String keyword;

    /** 状态：1 正常，0 禁用 */
    private Integer status;
}
