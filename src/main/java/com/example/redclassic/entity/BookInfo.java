package com.example.redclassic.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 图书信息实体，对应表 {@code book_info}。
 *
 * <p>该表只保存书目的公共元数据，不保存具体某一本物理副本。副本信息在
 * {@code book_copy} 表中维护，借阅记录关联的是副本而不是书目，因此同一本书的
 * 多册副本可以独立借还、独立追踪。</p>
 *
 * <p>字段上的 Jakarta Validation 注解会在 Controller 的 {@code @Valid} 处生效，
 * 用于拦截空书名、负价格、非法状态等明显错误。</p>
 */
@Data
@TableName("book_info")
public class BookInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 图书 ID，数据库自增主键 */
    @TableId(value = "book_id", type = IdType.AUTO)
    private Long bookId;

    /** 国际标准书号，唯一索引 */
    @NotBlank(message = "ISBN 不能为空")
    @Size(max = 20, message = "ISBN 长度不能超过 20 个字符")
    private String isbn;

    /** 书名 */
    @NotBlank(message = "书名不能为空")
    @Size(max = 200, message = "书名长度不能超过 200 个字符")
    private String title;

    /** 作者 */
    @NotBlank(message = "作者不能为空")
    @Size(max = 100, message = "作者长度不能超过 100 个字符")
    private String author;

    /** 出版社 */
    @Size(max = 100, message = "出版社长度不能超过 100 个字符")
    private String publisher;

    /** 出版日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate publishDate;

    /** 所属分类 ID，外键引用 book_category.category_id */
    @NotNull(message = "图书分类不能为空")
    private Long categoryId;

    /** 定价，不能为负数 */
    @DecimalMin(value = "0.00", message = "定价不能为负数")
    @Digits(integer = 8, fraction = 2, message = "定价最多 8 位整数、2 位小数")
    private BigDecimal price;

    /** 馆藏总册数，不能为负数 */
    @Min(value = 0, message = "馆藏总册数不能为负数")
    private Integer totalCopies;

    /** 当前可借册数，不能为负数，且不能大于馆藏总册数 */
    @Min(value = 0, message = "可借册数不能为负数")
    private Integer availableCopies;

    /**
     * 是否红色经典：1 是，0 否。
     *
     * <p>这是红色经典筛选的关键字段，前端首页推荐、专题筛选和统计报表都会使用。</p>
     */
    @TableField("is_red_classic")
    @Min(value = 0, message = "红色经典标识只能为 0 或 1")
    @Max(value = 1, message = "红色经典标识只能为 0 或 1")
    private Integer isRedClassic;

    /** 红色主题标签，如“革命历史”“英雄人物”“红色家书” */
    @Size(max = 100, message = "红色主题长度不能超过 100 个字符")
    private String redTheme;

    /** 内容简介 */
    private String summary;

    /** 封面图片地址 */
    @Size(max = 255, message = "封面地址长度不能超过 255 个字符")
    private String coverUrl;

    /** 默认馆藏位置 */
    @Size(max = 100, message = "馆藏位置长度不能超过 100 个字符")
    private String location;

    /** 状态：1 上架，0 下架 */
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("created_at")
    private LocalDateTime createdAt;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
