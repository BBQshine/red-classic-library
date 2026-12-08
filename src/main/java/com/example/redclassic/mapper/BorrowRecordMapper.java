package com.example.redclassic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.entity.BorrowRecord;
import com.example.redclassic.vo.BorrowView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 借阅记录 Mapper。
 *
 * <p>列表页需要同时展示读者、书目和副本信息，使用一条关联查询完成，
 * 避免在模板中逐条查询造成 N+1 问题。动态条件写在 &lt;script&gt; 中，
 * 参数全部使用 #{} 占位符，防止 SQL 注入。</p>
 */
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    @Select("""
            <script>
            SELECT br.borrow_id, br.reader_id, br.copy_id, br.borrow_date, br.due_date,
                   br.return_date, br.renew_count, br.status, br.remark,
                   u.real_name AS reader_name, u.reader_no AS reader_no,
                   bc.barcode AS barcode, bc.location AS location,
                   b.book_id AS book_id, b.title AS book_title,
                   op.real_name AS operator_name
            FROM borrow_record br
            JOIN sys_user u ON u.user_id = br.reader_id
            JOIN book_copy bc ON bc.copy_id = br.copy_id
            JOIN book_info b ON b.book_id = bc.book_id
            LEFT JOIN sys_user op ON op.user_id = br.operator_id
            WHERE 1 = 1
            <if test="readerId != null">
                AND br.reader_id = #{readerId}
            </if>
            <if test="status != null">
                AND br.status = #{status}
            </if>
            <if test="overdue != null and overdue">
                AND br.status IN (2, 4) AND br.due_date &lt; NOW()
            </if>
            <if test="keyword != null and keyword != ''">
                AND (u.real_name LIKE CONCAT('%', #{keyword}, '%')
                     OR u.reader_no LIKE CONCAT('%', #{keyword}, '%')
                     OR b.title LIKE CONCAT('%', #{keyword}, '%')
                     OR bc.barcode LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            ORDER BY br.borrow_id DESC
            </script>
            """)
    IPage<BorrowView> selectBorrowPage(Page<BorrowView> page,
                                       @Param("readerId") Long readerId,
                                       @Param("keyword") String keyword,
                                       @Param("status") Integer status,
                                       @Param("overdue") Boolean overdue);
}
