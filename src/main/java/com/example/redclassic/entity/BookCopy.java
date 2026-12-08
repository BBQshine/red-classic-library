package com.example.redclassic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 图书副本实体，对应表 {@code book_copy}。
 *
 * <p>副本是真正可以借出的物理册，条码唯一。状态约定：
 * 1 在架、2 借出、3 预约锁定、4 维修、5 遗失。</p>
 */
@Data
@TableName("book_copy")
public class BookCopy implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "copy_id", type = IdType.AUTO)
    private Long copyId;

    /** 所属书目 ID，引用 book_info.book_id */
    @TableField("book_id")
    private Long bookId;

    /** 副本条码，唯一 */
    private String barcode;

    /** 馆藏位置 */
    private String location;

    /** 状态：1 在架，2 借出，3 预约锁定，4 维修，5 遗失 */
    private Integer status;

    /** 备注 */
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
