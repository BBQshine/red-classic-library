package com.example.redclassic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.redclassic.entity.BookInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 图书信息表数据访问接口。
 *
 * <p>分页和条件查询由 Service 层的 LambdaQueryWrapper 组合，
 * 当前没有复杂多表 SQL，所以不需要额外的 Mapper XML。</p>
 */
public interface BookInfoMapper extends BaseMapper<BookInfo> {

    /**
     * 统计馆藏总册数。COALESCE 保证空表时返回 0 而不是 null。
     */
    @Select("SELECT COALESCE(SUM(total_copies), 0) FROM book_info")
    Long sumTotalCopies();

    /**
     * 统计当前可借总册数。
     */
    @Select("SELECT COALESCE(SUM(available_copies), 0) FROM book_info")
    Long sumAvailableCopies();

    /**
     * 预约入队前锁定书目行，保证同一本书的 queue_no 分配串行执行。
     * 必须在事务中调用，否则 FOR UPDATE 的锁会在语句结束后释放。
     */
    @Select("SELECT * FROM book_info WHERE book_id = #{bookId} FOR UPDATE")
    BookInfo selectByIdForUpdate(@Param("bookId") Long bookId);
}
