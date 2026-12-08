package com.example.redclassic.controller;

import com.example.redclassic.common.PageResult;
import com.example.redclassic.common.Result;
import com.example.redclassic.dto.BookQueryDTO;
import com.example.redclassic.entity.BookInfo;
import com.example.redclassic.service.BookInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 图书接口。
 *
 * <p>提供分页条件查询、详情、新增、修改、删除五类操作。
 * 路径统一以 {@code /api/books} 开头，方便后续接入前端或接口测试工具。</p>
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookInfoController {

    private final BookInfoService bookInfoService;

    /**
     * 分页条件查询图书。
     *
     * <p>请求示例：</p>
     * <pre>
     * GET /api/books/page?pageNum=1&amp;pageSize=10&amp;title=红&amp;author=杨&amp;isRedClassic=1
     * </pre>
     *
     * <p>所有条件均可省略；书名、作者为模糊匹配，分类和红色经典标识为精确匹配。</p>
     */
    @GetMapping("/page")
    public Result<PageResult<BookInfo>> page(@Valid BookQueryDTO query) {
        return Result.success(bookInfoService.page(query));
    }

    /**
     * 根据 ID 查询图书详情。
     */
    @GetMapping("/{bookId}")
    public Result<BookInfo> detail(@PathVariable Long bookId) {
        return Result.success(bookInfoService.getById(bookId));
    }

    /**
     * 新增图书。
     *
     * <p>请求体示例：</p>
     * <pre>
     * {
     *   "isbn": "9787500601593",
     *   "title": "红岩",
     *   "author": "罗广斌、杨益言",
     *   "publisher": "中国青年出版社",
     *   "publishDate": "2009-01-01",
     *   "categoryId": 1,
     *   "price": 36.00,
     *   "totalCopies": 5,
     *   "availableCopies": 5,
     *   "isRedClassic": 1,
     *   "redTheme": "革命历史",
     *   "summary": "以重庆解放前夕地下斗争为背景……",
     *   "location": "三楼A区-01-01",
     *   "status": 1
     * }
     * </pre>
     */
    @PostMapping
    public Result<BookInfo> create(@Valid @RequestBody BookInfo bookInfo) {
        return Result.success("新增图书成功", bookInfoService.create(bookInfo));
    }

    /**
     * 修改图书。
     *
     * <p>采用整体更新语义：请求中未传的字段保留数据库原值，
     * 因此前端可以只提交发生变化的字段。</p>
     */
    @PutMapping("/{bookId}")
    public Result<BookInfo> update(@PathVariable Long bookId,
                                   @RequestBody BookInfo bookInfo) {
        return Result.success("修改图书成功", bookInfoService.update(bookId, bookInfo));
    }

    /**
     * 删除图书。
     */
    @DeleteMapping("/{bookId}")
    public Result<Void> delete(@PathVariable Long bookId) {
        bookInfoService.delete(bookId);
        return Result.success("删除图书成功", null);
    }
}
