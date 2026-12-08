package com.example.redclassic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 图书分类实体，对应表 {@code book_category}。
 *
 * <p>分类采用父子结构，前台下拉框当前展示一级分类；如需树形展示，
 * 可按 {@code parentId} 递归组装。</p>
 */
@Data
@TableName("book_category")
public class BookCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类 ID */
    @TableId(value = "category_id", type = IdType.AUTO)
    private Long categoryId;

    /** 父分类 ID，顶级分类为 null */
    private Long parentId;

    /** 分类编码，如 RED、LIT、HIS */
    private String categoryCode;

    /** 分类名称 */
    private String categoryName;

    /** 显示顺序 */
    private Integer sortNo;

    /** 状态：1 启用，0 停用 */
    private Integer status;
}
