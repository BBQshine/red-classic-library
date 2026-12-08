package com.example.redclassic.service;

import com.example.redclassic.entity.BookCategory;

import java.util.List;
import java.util.Map;

/**
 * 图书分类业务接口。
 */
public interface BookCategoryService {

    /**
     * 查询所有启用的分类，按显示顺序排列。
     */
    List<BookCategory> listEnabled();

    /**
     * 管理端查询全部分类（含停用）。
     */
    List<BookCategory> listAll();

    /**
     * 按 ID 查询分类。
     */
    BookCategory getById(Long categoryId);

    /**
     * 新增分类。
     */
    BookCategory create(BookCategory category);

    /**
     * 修改分类。
     */
    BookCategory update(Long categoryId, BookCategory category);

    /**
     * 删除分类，存在图书引用时拒绝。
     */
    void delete(Long categoryId);

    /**
     * 统计分类下的图书数量。
     */
    long countBooks(Long categoryId);

    /**
     * 构建“分类 ID -> 分类名称”的映射，便于页面展示。
     */
    Map<Long, String> nameMap();
}
