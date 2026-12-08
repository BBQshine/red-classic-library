package com.example.redclassic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约记录实体，对应表 {@code reservation}。
 *
 * <p>预约以“书目”为粒度：当某本书暂时没有可借副本时，读者可以预约并进入该书的队列。
 * 状态约定：1 排队中、2 待取书、3 已完成、4 已过期、5 已取消。</p>
 */
@Data
@TableName("reservation")
public class Reservation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "reservation_id", type = IdType.AUTO)
    private Long reservationId;

    /** 预约读者 ID，引用 sys_user.user_id */
    @TableField("reader_id")
    private Long readerId;

    /** 预约书目 ID，引用 book_info.book_id */
    @TableField("book_id")
    private Long bookId;

    /** 预约时间 */
    @TableField("reserve_time")
    private LocalDateTime reserveTime;

    /** 预约失效时间，超过该时间未取书则自动过期 */
    @TableField("expire_time")
    private LocalDateTime expireTime;

    /** 同一书目下的排队序号，从 1 开始 */
    @TableField("queue_no")
    private Integer queueNo;

    /** 状态：1 排队中，2 待取书，3 已完成，4 已过期，5 已取消 */
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
