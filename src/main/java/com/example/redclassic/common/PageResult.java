package com.example.redclassic.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装。
 *
 * <p>不直接把 MyBatis-Plus 的 {@link IPage} 暴露给前端，避免前端依赖持久层框架的字段结构。
 * 该对象只保留分页展示真正需要的五个属性。</p>
 *
 * @param <T> 每页记录的类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页数据 */
    private List<T> records;

    /** 满足条件的总记录数 */
    private long total;

    /** 当前页码，从 1 开始 */
    private long pageNum;

    /** 每页条数 */
    private long pageSize;

    /** 总页数 */
    private long pages;

    /**
     * 将 MyBatis-Plus 的分页对象转换为前端友好的结构。
     *
     * @param page MyBatis-Plus 分页查询结果
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize(),
                page.getPages()
        );
    }

    /**
     * 页码条起始页：始终显示当前页附近的 5 个页码。
     */
    public long getStartPage() {
        if (pages <= 0) {
            return 0;
        }
        long start = Math.max(1, pageNum - 2);
        long end = Math.min(pages, start + 4);
        return Math.max(1, end - 4);
    }

    /**
     * 页码条结束页。
     */
    public long getEndPage() {
        if (pages <= 0) {
            return 0;
        }
        return Math.min(pages, getStartPage() + 4);
    }
}
