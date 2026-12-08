package com.example.redclassic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 公告资讯实体，对应表 {@code announcement}。
 *
 * <p>类型：1 通知公告、2 阅读活动、3 思政资讯；
 * 状态：1 已发布、0 草稿、2 已下线。</p>
 */
@Data
@TableName("announcement")
public class Announcement implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "announcement_id", type = IdType.AUTO)
    private Long announcementId;

    private String title;

    private String content;

    /** 类型：1 通知公告，2 阅读活动，3 思政资讯 */
    private Integer type;

    /** 发布人 ID */
    @TableField("publisher_id")
    private Long publisherId;

    /** 发布时间 */
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @TableField("publish_time")
    private LocalDateTime publishTime;

    /** 状态：1 已发布，0 草稿，2 已下线 */
    private Integer status;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
