-- ============================================================
-- 基于 Spring Boot 的“红色经典”图书资源管理系统
-- 数据库：MySQL 8.0
-- 字符集：utf8mb4 / utf8mb4_unicode_ci
-- 说明：本脚本包含完整建表语句与测试数据，可直接在 MySQL 8.0 中执行
-- 默认测试密码：123456（password 字段保存 BCrypt 摘要）
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS `red_classic_library`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE `red_classic_library`;

DROP TABLE IF EXISTS `sys_log`;
DROP TABLE IF EXISTS `sys_config`;
DROP TABLE IF EXISTS `announcement`;
DROP TABLE IF EXISTS `favorite`;
DROP TABLE IF EXISTS `book_review`;
DROP TABLE IF EXISTS `fine`;
DROP TABLE IF EXISTS `reservation`;
DROP TABLE IF EXISTS `borrow_record`;
DROP TABLE IF EXISTS `booklist_item`;
DROP TABLE IF EXISTS `booklist`;
DROP TABLE IF EXISTS `book_theme`;
DROP TABLE IF EXISTS `red_theme`;
DROP TABLE IF EXISTS `book_copy`;
DROP TABLE IF EXISTS `book_info`;
DROP TABLE IF EXISTS `book_category`;
DROP TABLE IF EXISTS `sys_user_role`;
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `sys_role`;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- 1. 角色表
-- ------------------------------------------------------------
CREATE TABLE `sys_role` (
    `role_id`     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_code`   VARCHAR(50)     NOT NULL COMMENT '角色编码，如 ROLE_SUPER_ADMIN',
    `role_name`   VARCHAR(50)     NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255)    NULL     COMMENT '角色说明',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`role_id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_role_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '角色表';

-- ------------------------------------------------------------
-- 2. 用户表（超级管理员、图书管理员、学生读者统一存放）
-- ------------------------------------------------------------
CREATE TABLE `sys_user` (
    `user_id`      BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`     VARCHAR(50)     NOT NULL COMMENT '登录账号',
    `password`     VARCHAR(100)    NOT NULL COMMENT '密码摘要（BCrypt）',
    `real_name`    VARCHAR(50)     NOT NULL COMMENT '真实姓名',
    `user_type`    TINYINT         NOT NULL COMMENT '用户类型：1超级管理员，2图书管理员，3学生读者',
    `reader_no`    VARCHAR(30)     NULL     COMMENT '借阅证号，学生读者必填',
    `gender`       TINYINT         NOT NULL DEFAULT 0 COMMENT '性别：0未知，1男，2女',
    `college`      VARCHAR(100)    NULL     COMMENT '所属学院',
    `major`        VARCHAR(100)    NULL     COMMENT '专业',
    `class_name`   VARCHAR(100)    NULL     COMMENT '班级',
    `phone`        VARCHAR(20)     NULL     COMMENT '手机号',
    `email`        VARCHAR(100)    NULL     COMMENT '电子邮箱',
    `credit_score` INT             NOT NULL DEFAULT 100 COMMENT '信用分，初始100分',
    `status`       TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1正常，0禁用',
    `last_login_at` DATETIME       NULL     COMMENT '最后登录时间',
    `created_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_user_username` (`username`),
    UNIQUE KEY `uk_user_reader_no` (`reader_no`),
    KEY `idx_user_type` (`user_type`),
    KEY `idx_user_status` (`status`),
    KEY `idx_user_real_name` (`real_name`),
    CONSTRAINT `chk_user_type` CHECK (`user_type` IN (1, 2, 3)),
    CONSTRAINT `chk_user_credit` CHECK (`credit_score` BETWEEN 0 AND 100)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表';

-- ------------------------------------------------------------
-- 3. 用户角色关联表
-- ------------------------------------------------------------
CREATE TABLE `sys_user_role` (
    `user_id`    BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `role_id`    BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '授权时间',
    PRIMARY KEY (`user_id`, `role_id`),
    KEY `idx_user_role_role` (`role_id`),
    CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色关联表';

-- ------------------------------------------------------------
-- 4. 图书分类表
-- ------------------------------------------------------------
CREATE TABLE `book_category` (
    `category_id`   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `parent_id`     BIGINT UNSIGNED NULL     COMMENT '父分类ID，顶级分类为NULL',
    `category_code` VARCHAR(50)     NOT NULL COMMENT '分类编码，如 RED、LIT',
    `category_name` VARCHAR(100)    NOT NULL COMMENT '分类名称',
    `sort_no`       INT             NOT NULL DEFAULT 0 COMMENT '显示顺序',
    `status`        TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
    `created_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`category_id`),
    UNIQUE KEY `uk_category_code` (`category_code`),
    KEY `idx_category_parent` (`parent_id`),
    KEY `idx_category_status` (`status`),
    CONSTRAINT `fk_category_parent` FOREIGN KEY (`parent_id`) REFERENCES `book_category` (`category_id`)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '图书分类表';

-- ------------------------------------------------------------
-- 5. 图书信息表
-- ------------------------------------------------------------
CREATE TABLE `book_info` (
    `book_id`          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '图书ID',
    `isbn`             VARCHAR(20)     NOT NULL COMMENT 'ISBN',
    `title`            VARCHAR(200)    NOT NULL COMMENT '书名',
    `author`           VARCHAR(100)    NOT NULL COMMENT '作者',
    `publisher`        VARCHAR(100)    NULL     COMMENT '出版社',
    `publish_date`     DATE            NULL     COMMENT '出版日期',
    `category_id`      BIGINT UNSIGNED NOT NULL COMMENT '分类ID',
    `price`            DECIMAL(10, 2)  NOT NULL DEFAULT 0.00 COMMENT '定价',
    `total_copies`     INT             NOT NULL DEFAULT 0 COMMENT '馆藏总册数',
    `available_copies` INT             NOT NULL DEFAULT 0 COMMENT '当前可借册数',
    `is_red_classic`   TINYINT         NOT NULL DEFAULT 0 COMMENT '是否红色经典：1是，0否',
    `red_theme`        VARCHAR(100)    NULL     COMMENT '红色主题标签，如革命历史、英雄人物、红色家书',
    `summary`          TEXT            NULL     COMMENT '内容简介',
    `cover_url`        VARCHAR(255)    NULL     COMMENT '封面地址',
    `location`         VARCHAR(100)    NULL     COMMENT '默认馆藏位置',
    `status`           TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1上架，0下架',
    `created_at`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`book_id`),
    UNIQUE KEY `uk_book_isbn` (`isbn`),
    KEY `idx_book_title` (`title`),
    KEY `idx_book_author` (`author`),
    KEY `idx_book_category` (`category_id`),
    KEY `idx_book_red` (`is_red_classic`),
    KEY `idx_book_status` (`status`),
    KEY `idx_book_title_red` (`title`, `is_red_classic`),
    CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `book_category` (`category_id`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `chk_book_copies` CHECK (`total_copies` >= 0 AND `available_copies` >= 0 AND `available_copies` <= `total_copies`),
    CONSTRAINT `chk_book_price` CHECK (`price` >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '图书信息表';

-- ------------------------------------------------------------
-- 6. 图书副本表
-- ------------------------------------------------------------
CREATE TABLE `book_copy` (
    `copy_id`    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '副本ID',
    `book_id`    BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
    `barcode`    VARCHAR(32)     NOT NULL COMMENT '副本条码',
    `location`   VARCHAR(100)    NULL     COMMENT '馆藏位置',
    `status`     TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1在架，2借出，3预约锁定，4维修，5遗失',
    `remark`     VARCHAR(255)    NULL     COMMENT '备注',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`copy_id`),
    UNIQUE KEY `uk_copy_barcode` (`barcode`),
    KEY `idx_copy_book` (`book_id`),
    KEY `idx_copy_status` (`status`),
    CONSTRAINT `fk_copy_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`book_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `chk_copy_status` CHECK (`status` IN (1, 2, 3, 4, 5))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '图书副本表';

-- ------------------------------------------------------------
-- 7. 红色主题表
-- ------------------------------------------------------------
CREATE TABLE `red_theme` (
    `theme_id`    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主题ID',
    `theme_name`  VARCHAR(50)     NOT NULL COMMENT '主题名称',
    `description` VARCHAR(255)    NULL     COMMENT '主题说明',
    `sort_no`     INT             NOT NULL DEFAULT 0 COMMENT '显示顺序',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1启用，0停用',
    `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`theme_id`),
    UNIQUE KEY `uk_theme_name` (`theme_name`),
    KEY `idx_theme_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '红色主题表';

-- ------------------------------------------------------------
-- 8. 图书主题关联表
-- ------------------------------------------------------------
CREATE TABLE `book_theme` (
    `book_id`    BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
    `theme_id`   BIGINT UNSIGNED NOT NULL COMMENT '主题ID',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
    PRIMARY KEY (`book_id`, `theme_id`),
    KEY `idx_book_theme_theme` (`theme_id`),
    CONSTRAINT `fk_book_theme_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`book_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_book_theme_theme` FOREIGN KEY (`theme_id`) REFERENCES `red_theme` (`theme_id`)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '图书主题关联表';

-- ------------------------------------------------------------
-- 9. 专题书单表
-- ------------------------------------------------------------
CREATE TABLE `booklist` (
    `list_id`     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '书单ID',
    `list_name`   VARCHAR(100)    NOT NULL COMMENT '书单名称',
    `theme_id`    BIGINT UNSIGNED NULL     COMMENT '所属红色主题ID',
    `description` VARCHAR(500)    NULL     COMMENT '书单简介',
    `cover_url`   VARCHAR(255)    NULL     COMMENT '封面地址',
    `status`      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1发布，0草稿',
    `creator_id`  BIGINT UNSIGNED NULL     COMMENT '创建人ID',
    `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`list_id`),
    KEY `idx_booklist_theme` (`theme_id`),
    KEY `idx_booklist_status` (`status`),
    CONSTRAINT `fk_booklist_theme` FOREIGN KEY (`theme_id`) REFERENCES `red_theme` (`theme_id`)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT `fk_booklist_creator` FOREIGN KEY (`creator_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '专题书单表';

-- ------------------------------------------------------------
-- 10. 书单明细表
-- ------------------------------------------------------------
CREATE TABLE `booklist_item` (
    `list_id`        BIGINT UNSIGNED NOT NULL COMMENT '书单ID',
    `book_id`        BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
    `sort_no`        INT             NOT NULL DEFAULT 0 COMMENT '书单内排序',
    `recommendation` VARCHAR(255)    NULL     COMMENT '推荐语',
    PRIMARY KEY (`list_id`, `book_id`),
    KEY `idx_booklist_item_book` (`book_id`),
    CONSTRAINT `fk_booklist_item_list` FOREIGN KEY (`list_id`) REFERENCES `booklist` (`list_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_booklist_item_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`book_id`)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '书单明细表';

-- ------------------------------------------------------------
-- 11. 借阅记录表
-- ------------------------------------------------------------
CREATE TABLE `borrow_record` (
    `borrow_id`    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '借阅记录ID',
    `reader_id`    BIGINT UNSIGNED NOT NULL COMMENT '读者ID',
    `copy_id`      BIGINT UNSIGNED NOT NULL COMMENT '副本ID',
    `borrow_date`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借出时间',
    `due_date`     DATETIME        NOT NULL COMMENT '应还时间',
    `return_date`  DATETIME        NULL     COMMENT '实际归还时间',
    `renew_count`  INT             NOT NULL DEFAULT 0 COMMENT '续借次数',
    `status`       TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1待取书，2借阅中，3已归还，4逾期，5已取消',
    `operator_id`  BIGINT UNSIGNED NULL     COMMENT '经办管理员ID',
    `remark`       VARCHAR(255)    NULL     COMMENT '备注',
    `created_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`borrow_id`),
    KEY `idx_borrow_reader_status` (`reader_id`, `status`),
    KEY `idx_borrow_copy_status` (`copy_id`, `status`),
    KEY `idx_borrow_due_date` (`due_date`),
    KEY `idx_borrow_borrow_date` (`borrow_date`),
    KEY `idx_borrow_operator` (`operator_id`),
    CONSTRAINT `fk_borrow_reader` FOREIGN KEY (`reader_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_borrow_copy` FOREIGN KEY (`copy_id`) REFERENCES `book_copy` (`copy_id`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT `fk_borrow_operator` FOREIGN KEY (`operator_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT `chk_borrow_status` CHECK (`status` IN (1, 2, 3, 4, 5)),
    CONSTRAINT `chk_borrow_renew` CHECK (`renew_count` >= 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '借阅记录表';

-- ------------------------------------------------------------
-- 12. 预约记录表
-- ------------------------------------------------------------
CREATE TABLE `reservation` (
    `reservation_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '预约ID',
    `reader_id`      BIGINT UNSIGNED NOT NULL COMMENT '读者ID',
    `book_id`        BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
    `reserve_time`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    `expire_time`    DATETIME        NOT NULL COMMENT '预约失效时间',
    `queue_no`       INT             NOT NULL DEFAULT 1 COMMENT '排队序号',
    `status`         TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1排队中，2待取书，3已完成，4已过期，5已取消',
    `created_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`reservation_id`),
    UNIQUE KEY `uk_reservation_book_queue` (`book_id`, `queue_no`),
    KEY `idx_reservation_reader_status` (`reader_id`, `status`),
    KEY `idx_reservation_book_status` (`book_id`, `status`),
    KEY `idx_reservation_expire` (`expire_time`),
    CONSTRAINT `fk_reservation_reader` FOREIGN KEY (`reader_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_reservation_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`book_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `chk_reservation_status` CHECK (`status` IN (1, 2, 3, 4, 5)),
    CONSTRAINT `chk_reservation_queue` CHECK (`queue_no` > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '预约记录表';

-- ------------------------------------------------------------
-- 13. 罚金记录表
-- ------------------------------------------------------------
CREATE TABLE `fine` (
    `fine_id`     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '罚金ID',
    `borrow_id`   BIGINT UNSIGNED NOT NULL COMMENT '借阅记录ID',
    `fine_type`   TINYINT         NOT NULL DEFAULT 1 COMMENT '类型：1逾期，2损坏，3遗失',
    `amount`      DECIMAL(10, 2)  NOT NULL DEFAULT 0.00 COMMENT '罚金金额',
    `pay_status`  TINYINT         NOT NULL DEFAULT 0 COMMENT '缴纳状态：0未缴，1已缴，2减免',
    `paid_at`     DATETIME        NULL     COMMENT '缴纳时间',
    `operator_id` BIGINT UNSIGNED NULL     COMMENT '经办管理员ID',
    `remark`      VARCHAR(255)    NULL     COMMENT '备注',
    `created_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`fine_id`),
    UNIQUE KEY `uk_fine_borrow_type` (`borrow_id`, `fine_type`),
    KEY `idx_fine_borrow` (`borrow_id`),
    KEY `idx_fine_pay_status` (`pay_status`),
    KEY `idx_fine_operator` (`operator_id`),
    CONSTRAINT `fk_fine_borrow` FOREIGN KEY (`borrow_id`) REFERENCES `borrow_record` (`borrow_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_fine_operator` FOREIGN KEY (`operator_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT `chk_fine_type` CHECK (`fine_type` IN (1, 2, 3)),
    CONSTRAINT `chk_fine_amount` CHECK (`amount` >= 0),
    CONSTRAINT `chk_fine_pay` CHECK (`pay_status` IN (0, 1, 2))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '罚金记录表';

-- ------------------------------------------------------------
-- 14. 书评表
-- ------------------------------------------------------------
CREATE TABLE `book_review` (
    `review_id`    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '书评ID',
    `user_id`      BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `book_id`      BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
    `rating`       TINYINT         NOT NULL COMMENT '评分：1-5星',
    `content`      VARCHAR(1000)   NOT NULL COMMENT '书评/阅读心得内容',
    `audit_status` TINYINT         NOT NULL DEFAULT 0 COMMENT '审核状态：0待审核，1通过，2驳回',
    `created_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `updated_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`review_id`),
    UNIQUE KEY `uk_review_user_book` (`user_id`, `book_id`),
    KEY `idx_review_book_audit` (`book_id`, `audit_status`),
    KEY `idx_review_created` (`created_at`),
    CONSTRAINT `fk_review_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_review_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`book_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `chk_review_rating` CHECK (`rating` BETWEEN 1 AND 5),
    CONSTRAINT `chk_review_audit` CHECK (`audit_status` IN (0, 1, 2))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '书评表';

-- ------------------------------------------------------------
-- 15. 收藏表
-- ------------------------------------------------------------
CREATE TABLE `favorite` (
    `user_id`    BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `book_id`    BIGINT UNSIGNED NOT NULL COMMENT '图书ID',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`user_id`, `book_id`),
    KEY `idx_favorite_book` (`book_id`),
    CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT `fk_favorite_book` FOREIGN KEY (`book_id`) REFERENCES `book_info` (`book_id`)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '收藏表';

-- ------------------------------------------------------------
-- 16. 公告资讯表
-- ------------------------------------------------------------
CREATE TABLE `announcement` (
    `announcement_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    `title`           VARCHAR(200)    NOT NULL COMMENT '标题',
    `content`         TEXT            NOT NULL COMMENT '正文',
    `type`            TINYINT         NOT NULL DEFAULT 1 COMMENT '类型：1通知公告，2阅读活动，3思政资讯',
    `publisher_id`    BIGINT UNSIGNED NULL     COMMENT '发布人ID',
    `publish_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：1已发布，0草稿，2已下线',
    `created_at`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`announcement_id`),
    KEY `idx_announcement_type_status` (`type`, `status`),
    KEY `idx_announcement_publish_time` (`publish_time`),
    CONSTRAINT `fk_announcement_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT `chk_announcement_type` CHECK (`type` IN (1, 2, 3))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '公告资讯表';

-- ------------------------------------------------------------
-- 17. 系统参数表
-- ------------------------------------------------------------
CREATE TABLE `sys_config` (
    `config_id`    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '参数ID',
    `config_key`   VARCHAR(100)    NOT NULL COMMENT '参数键',
    `config_value` VARCHAR(500)    NOT NULL COMMENT '参数值',
    `description`  VARCHAR(255)    NULL     COMMENT '参数说明',
    `updated_at`   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`config_id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统参数表';

-- ------------------------------------------------------------
-- 18. 操作日志表
-- ------------------------------------------------------------
CREATE TABLE `sys_log` (
    `log_id`     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id`    BIGINT UNSIGNED NULL     COMMENT '操作用户ID',
    `operation`  VARCHAR(100)    NOT NULL COMMENT '操作名称',
    `method`     VARCHAR(200)    NULL     COMMENT '请求方法或接口',
    `params`     TEXT            NULL     COMMENT '请求参数',
    `ip`         VARCHAR(50)     NULL     COMMENT '客户端IP',
    `status`     TINYINT         NOT NULL DEFAULT 1 COMMENT '结果：1成功，0失败',
    `created_at` DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`log_id`),
    KEY `idx_log_user_time` (`user_id`, `created_at`),
    KEY `idx_log_created` (`created_at`),
    CONSTRAINT `fk_log_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '操作日志表';

-- ============================================================
-- 测试数据
-- ============================================================

-- 角色
INSERT INTO `sys_role` (`role_id`, `role_code`, `role_name`, `description`) VALUES
(1, 'ROLE_SUPER_ADMIN', '超级管理员', '拥有系统全部权限，负责账号、角色、参数和审计'),
(2, 'ROLE_LIBRARIAN', '图书管理员', '负责馆藏、借阅、预约、罚金和阅读推广'),
(3, 'ROLE_STUDENT', '学生读者', '可检索、借阅、预约、收藏和发表书评');

-- 用户（密码均为 123456 的 BCrypt 摘要）
INSERT INTO `sys_user`
(`user_id`, `username`, `password`, `real_name`, `user_type`, `reader_no`, `gender`, `college`, `major`, `class_name`, `phone`, `email`, `credit_score`, `status`) VALUES
(1, 'admin', '$2b$10$8jOeeID40zsVD6CXRpaBR.5JiRxSp8GAtAAV1tiybXsYCFD0iBVqq', '系统管理员', 1, NULL, 1, NULL, NULL, NULL, '13800000001', 'admin@example.edu.cn', 100, 1),
(2, 'librarian01', '$2b$10$8jOeeID40zsVD6CXRpaBR.5JiRxSp8GAtAAV1tiybXsYCFD0iBVqq', '李馆员', 2, NULL, 2, NULL, NULL, NULL, '13800000002', 'librarian01@example.edu.cn', 100, 1),
(3, 'student01', '$2b$10$8jOeeID40zsVD6CXRpaBR.5JiRxSp8GAtAAV1tiybXsYCFD0iBVqq', '张三', 3, '20250001', 1, '人工智能学院', '计算机科学与技术', '2025级专升本3班', '13800000003', 'student01@example.edu.cn', 100, 1),
(4, 'student02', '$2b$10$8jOeeID40zsVD6CXRpaBR.5JiRxSp8GAtAAV1tiybXsYCFD0iBVqq', '李四', 3, '20250002', 2, '人工智能学院', '计算机科学与技术', '2025级专升本3班', '13800000004', 'student02@example.edu.cn', 96, 1);

-- 用户角色
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 3);

-- 图书分类
INSERT INTO `book_category` (`category_id`, `parent_id`, `category_code`, `category_name`, `sort_no`, `status`) VALUES
(1, NULL, 'RED', '红色经典', 1, 1),
(2, NULL, 'LIT', '中国文学', 2, 1),
(3, NULL, 'HIS', '历史地理', 3, 1),
(4, NULL, 'CS', '计算机技术', 4, 1);

-- 红色主题
INSERT INTO `red_theme` (`theme_id`, `theme_name`, `description`, `sort_no`, `status`) VALUES
(1, '革命历史', '反映革命斗争历程与重大历史事件的作品', 1, 1),
(2, '英雄人物', '塑造革命英雄、先进模范形象的作品', 2, 1),
(3, '红色家书', '革命先辈书信、手稿与家国情怀作品', 3, 1),
(4, '理想信念', '阐释理想信念、初心使命与奋斗精神的作品', 4, 1);

-- 图书信息（前5本为红色经典）
INSERT INTO `book_info`
(`book_id`, `isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `price`, `total_copies`, `available_copies`, `is_red_classic`, `red_theme`, `summary`, `location`, `status`) VALUES
(1, '9787500601593', '红岩', '罗广斌、杨益言', '中国青年出版社', '2009-01-01', 1, 36.00, 5, 4, 1, '革命历史', '以重庆解放前夕地下斗争为背景，塑造江姐、许云峰等革命者形象。', '三楼A区-01-01', 1),
(2, '9787506344564', '青春之歌', '杨沫', '作家出版社', '2018-05-01', 1, 45.00, 4, 4, 1, '英雄人物', '描写青年知识分子林道静在革命洪流中成长的故事。', '三楼A区-01-02', 1),
(3, '9787020041234', '林海雪原', '曲波', '人民文学出版社', '2018-08-01', 1, 39.00, 3, 2, 1, '革命历史', '讲述东北民主联军小分队剿匪的战斗历程。', '三楼A区-01-03', 1),
(4, '9787532751237', '钢铁是怎样炼成的', '尼·奥斯特洛夫斯基', '上海译文出版社', '2018-03-01', 1, 42.00, 3, 3, 1, '理想信念', '以保尔·柯察金的成长展现坚定的革命理想信念。', '三楼A区-01-04', 1),
(5, '9787020045678', '可爱的中国', '方志敏', '人民文学出版社', '2019-06-01', 1, 28.00, 2, 2, 1, '红色家书', '方志敏在狱中写下的爱国篇章，展现赤诚的家国情怀。', '三楼A区-01-05', 1),
(6, '9787115401234', 'Spring Boot实战', 'Craig Walls', '人民邮电出版社', '2016-01-01', 4, 79.00, 3, 3, 0, NULL, 'Spring Boot 应用开发实践指南。', '四楼B区-02-01', 1);

-- 图书副本
INSERT INTO `book_copy` (`copy_id`, `book_id`, `barcode`, `location`, `status`, `remark`) VALUES
(1, 1, 'BC1001', '三楼A区-01-01', 2, '借阅中'),
(2, 1, 'BC1002', '三楼A区-01-01', 1, NULL),
(3, 1, 'BC1003', '三楼A区-01-01', 1, NULL),
(4, 1, 'BC1004', '三楼A区-01-01', 1, NULL),
(5, 1, 'BC1005', '三楼A区-01-01', 1, NULL),
(6, 2, 'BC2001', '三楼A区-01-02', 1, NULL),
(7, 2, 'BC2002', '三楼A区-01-02', 1, '曾借阅已归还'),
(8, 2, 'BC2003', '三楼A区-01-02', 1, NULL),
(9, 2, 'BC2004', '三楼A区-01-02', 1, NULL),
(10, 3, 'BC3001', '三楼A区-01-03', 2, '逾期未还'),
(11, 3, 'BC3002', '三楼A区-01-03', 1, NULL),
(12, 3, 'BC3003', '三楼A区-01-03', 1, NULL),
(13, 4, 'BC4001', '三楼A区-01-04', 1, NULL),
(14, 4, 'BC4002', '三楼A区-01-04', 1, NULL),
(15, 4, 'BC4003', '三楼A区-01-04', 1, NULL),
(16, 5, 'BC5001', '三楼A区-01-05', 1, NULL),
(17, 5, 'BC5002', '三楼A区-01-05', 1, NULL),
(18, 6, 'BC6001', '四楼B区-02-01', 1, NULL),
(19, 6, 'BC6002', '四楼B区-02-01', 1, NULL),
(20, 6, 'BC6003', '四楼B区-02-01', 1, NULL);

-- 图书与红色主题关联
INSERT INTO `book_theme` (`book_id`, `theme_id`) VALUES
(1, 1), (1, 2),
(2, 2),
(3, 1),
(4, 4),
(5, 3);

-- 专题书单
INSERT INTO `booklist` (`list_id`, `list_name`, `theme_id`, `description`, `status`, `creator_id`) VALUES
(1, '红色经典·初心书单', 1, '围绕革命历史与英雄人物精选的红色经典阅读书单', 1, 2);

INSERT INTO `booklist_item` (`list_id`, `book_id`, `sort_no`, `recommendation`) VALUES
(1, 1, 1, '红岩精神，永放光芒'),
(1, 2, 2, '在青春中寻找信仰的力量'),
(1, 3, 3, '林海雪原上的英雄赞歌');

-- 借阅记录：1条借阅中、1条已归还、1条逾期
INSERT INTO `borrow_record`
(`borrow_id`, `reader_id`, `copy_id`, `borrow_date`, `due_date`, `return_date`, `renew_count`, `status`, `operator_id`, `remark`) VALUES
(1, 3, 1, '2026-11-01 10:00:00', '2026-12-01 23:59:59', NULL, 0, 2, 2, '正常借阅'),
(2, 4, 7, '2026-09-01 09:30:00', '2026-10-01 23:59:59', '2026-09-28 16:20:00', 0, 3, 2, '按期归还'),
(3, 3, 10, '2026-08-01 14:00:00', '2026-09-01 23:59:59', NULL, 0, 4, 2, '逾期未还');

-- 预约记录
INSERT INTO `reservation`
(`reservation_id`, `reader_id`, `book_id`, `reserve_time`, `expire_time`, `queue_no`, `status`) VALUES
(1, 4, 3, '2026-11-20 09:00:00', '2026-11-27 23:59:59', 1, 1);

-- 罚金记录（对应逾期借阅）
INSERT INTO `fine`
(`fine_id`, `borrow_id`, `fine_type`, `amount`, `pay_status`, `paid_at`, `operator_id`, `remark`) VALUES
(1, 3, 1, 16.20, 0, NULL, NULL, '逾期81天，按每日0.20元计算');

-- 书评
INSERT INTO `book_review` (`review_id`, `user_id`, `book_id`, `rating`, `content`, `audit_status`) VALUES
(1, 4, 2, 5, '林道静的成长让人看到青年与时代的关系，值得反复阅读。', 1),
(2, 3, 1, 5, '江姐的形象非常震撼，建议配合红色主题书单一起读。', 0);

-- 收藏
INSERT INTO `favorite` (`user_id`, `book_id`) VALUES
(3, 1),
(4, 2);

-- 公告
INSERT INTO `announcement`
(`announcement_id`, `title`, `content`, `type`, `publisher_id`, `publish_time`, `status`) VALUES
(1, '红色经典读书月活动通知', '图书馆将于本月开展“红色经典读书月”活动，欢迎广大师生参加。', 2, 1, '2026-11-15 09:00:00', 1);

-- 系统参数
INSERT INTO `sys_config` (`config_key`, `config_value`, `description`) VALUES
('borrow.days', '30', '默认借阅天数'),
('borrow.max', '5', '学生读者最大在借数量'),
('borrow.renew.days', '15', '每次续借天数'),
('fine.per.day', '0.20', '逾期罚金标准（元/天）'),
('reservation.hold.days', '7', '预约到书后保留天数');

-- 操作日志
INSERT INTO `sys_log` (`user_id`, `operation`, `method`, `params`, `ip`, `status`) VALUES
(1, '登录系统', 'POST /login', '{"username":"admin"}', '127.0.0.1', 1);

-- ============================================================
-- 常用校验查询
-- ============================================================
-- 查看红色经典图书及可借数量
SELECT b.book_id, b.title, b.author, b.is_red_classic, b.red_theme, b.available_copies
FROM book_info b
WHERE b.is_red_classic = 1
ORDER BY b.book_id;

-- 查看当前借阅中的记录
SELECT br.borrow_id, u.real_name AS reader_name, b.title, br.borrow_date, br.due_date, br.status
FROM borrow_record br
JOIN sys_user u ON u.user_id = br.reader_id
JOIN book_copy bc ON bc.copy_id = br.copy_id
JOIN book_info b ON b.book_id = bc.book_id
WHERE br.status IN (2, 4)
ORDER BY br.due_date;
