package com.example.redclassic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.entity.Fine;
import com.example.redclassic.vo.FineView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 罚金记录 Mapper。
 *
 * <p>罚金列表需要展示读者、书目、借阅时间和经办人，使用关联查询完成。</p>
 */
@Mapper
public interface FineMapper extends BaseMapper<Fine> {

    @Select("""
            <script>
            SELECT f.fine_id, f.borrow_id, f.fine_type, f.amount, f.pay_status, f.paid_at,
                   f.operator_id, f.remark, f.created_at,
                   br.reader_id, br.borrow_date, br.due_date, br.return_date,
                   u.real_name AS reader_name, u.reader_no AS reader_no,
                   b.book_id, b.title AS book_title, bc.barcode AS barcode,
                   op.real_name AS operator_name
            FROM fine f
            JOIN borrow_record br ON br.borrow_id = f.borrow_id
            JOIN sys_user u ON u.user_id = br.reader_id
            JOIN book_copy bc ON bc.copy_id = br.copy_id
            JOIN book_info b ON b.book_id = bc.book_id
            LEFT JOIN sys_user op ON op.user_id = f.operator_id
            WHERE 1 = 1
            <if test="readerId != null">
                AND br.reader_id = #{readerId}
            </if>
            <if test="payStatus != null">
                AND f.pay_status = #{payStatus}
            </if>
            <if test="keyword != null and keyword != ''">
                AND (u.real_name LIKE CONCAT('%', #{keyword}, '%')
                     OR u.reader_no LIKE CONCAT('%', #{keyword}, '%')
                     OR b.title LIKE CONCAT('%', #{keyword}, '%')
                     OR bc.barcode LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            ORDER BY f.pay_status ASC, f.created_at DESC
            </script>
            """)
    IPage<FineView> selectFinePage(Page<FineView> page,
                                   @Param("readerId") Long readerId,
                                   @Param("keyword") String keyword,
                                   @Param("payStatus") Integer payStatus);
}
