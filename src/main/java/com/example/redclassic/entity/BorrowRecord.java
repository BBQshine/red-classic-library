package com.example.redclassic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 借阅记录实体，对应表 {@code borrow_record}。
 *
 * <p>借阅以“副本”为粒度：同一本书有多册副本时，每册都可以独立借还。
 * 状态约定：1 待取书、2 借阅中、3 已归还、4 逾期、5 已取消。</p>
 */
@Data
@TableName("borrow_record")
public class BorrowRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "borrow_id", type = IdType.AUTO)
    private Long borrowId;

    /** 读者 ID，引用 sys_user.user_id */
    @TableField("reader_id")
    private Long readerId;

    /** 副本 ID，引用 book_copy.copy_id */
    @TableField("copy_id")
    private Long copyId;

    /** 借出时间 */
    @TableField("borrow_date")
    private LocalDateTime borrowDate;

    /** 应还时间 */
    @TableField("due_date")
    private LocalDateTime dueDate;

    /** 实际归还时间 */
    @TableField("return_date")
    private LocalDateTime returnDate;

    /** 已续借次数 */
    @TableField("renew_count")
    private Integer renewCount;

    /** 状态：1 待取书，2 借阅中，3 已归还，4 逾期，5 已取消 */
    private Integer status;

    /** 经办管理员 ID，引用 sys_user.user_id */
    @TableField("operator_id")
    private Long operatorId;

    /** 备注 */
    private String remark;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
