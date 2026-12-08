package com.example.redclassic.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 图书分页查询参数。
 *
 * <p>所有字段都是可选的，仅当字段有值时才参与 WHERE 条件拼接。
 * 书名和作者采用模糊匹配，分类和红色经典标识采用精确匹配。</p>
 */
@Data
public class BookQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，从 1 开始 */
    @Min(value = 1, message = "页码必须大于等于 1")
    private long pageNum = 1;

    /** 每页条数，限制最大 100，防止一次查询过多数据 */
    @Min(value = 1, message = "每页条数必须大于等于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    private long pageSize = 10;

    /** 书名关键字，支持模糊查询 */
    @Size(max = 200, message = "书名关键字过长")
    private String title;

    /** 作者关键字，支持模糊查询 */
    @Size(max = 100, message = "作者关键字过长")
    private String author;

    /** 分类 ID，精确匹配 */
    private Long categoryId;

    /** 是否红色经典：1 是，0 否；不传表示不过滤 */
    @Min(value = 0, message = "红色经典标识只能为 0 或 1")
    @Max(value = 1, message = "红色经典标识只能为 0 或 1")
    private Integer isRedClassic;
}
