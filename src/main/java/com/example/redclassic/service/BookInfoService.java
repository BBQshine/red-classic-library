package com.example.redclassic.service;

import com.example.redclassic.common.PageResult;
import com.example.redclassic.dto.BookQueryDTO;
import com.example.redclassic.entity.BookInfo;

import java.util.List;

/**
 * 图书业务接口。
 *
 * <p>分页查询、详情、新增、修改、删除都放在 Service 层完成参数校验和默认值处理，
 * Controller 只负责接收请求与返回统一结果。</p>
 */
public interface BookInfoService {

    /**
     * 分页条件查询图书。
     *
     * @param query 查询条件，书名和作者支持模糊匹配
     * @return 分页结果
     */
    PageResult<BookInfo> page(BookQueryDTO query);

    /**
     * 根据主键查询图书详情。
     *
     * @param bookId 图书 ID
     * @return 图书信息
     */
    BookInfo getById(Long bookId);

    /**
     * 新增图书。
     *
     * @param bookInfo 图书信息
     * @return 新增后的图书（包含数据库生成的主键）
     */
    BookInfo create(BookInfo bookInfo);

    /**
     * 修改图书。
     *
     * @param bookId   图书 ID
     * @param bookInfo 新的图书信息
     * @return 修改后的图书
     */
    BookInfo update(Long bookId, BookInfo bookInfo);

    /**
     * 删除图书。
     *
     * @param bookId 图书 ID
     */
    void delete(Long bookId);

    /**
     * 统计全部图书数量。
     */
    long countAll();

    /**
     * 统计红色经典图书数量。
     */
    long countRedClassic();

    /**
     * 统计馆藏总册数。
     */
    long sumTotalCopies();

    /**
     * 统计当前可借总册数。
     */
    long sumAvailableCopies();

    /**
     * 查询最近入库的若干本图书，用于首页和管理看板。
     *
     * @param limit 最多返回条数
     */
    List<BookInfo> recent(int limit);
}
