package com.example.redclassic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 罚金记录实体，对应表 {@code fine}。
 *
 * <p>罚金由借阅逾期、损坏或遗失产生，这里主要实现逾期罚金。
 * 缴纳状态：0 未缴、1 已缴、2 减免。</p>
 */
@Data
@TableName("fine")
public class Fine implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "fine_id", type = IdType.AUTO)
    private Long fineId;

    /** 关联借阅记录 ID，引用 borrow_record.borrow_id */
    @TableField("borrow_id")
    private Long borrowId;

    /** 类型：1 逾期、2 损坏、3 遗失 */
    @TableField("fine_type")
    private Integer fineType;

    /** 罚金金额 */
    private BigDecimal amount;

    /** 缴纳状态：0 未缴、1 已缴、2 减免 */
    @TableField("pay_status")
    private Integer payStatus;

    /** 缴纳时间 */
    @TableField("paid_at")
    private LocalDateTime paidAt;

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
