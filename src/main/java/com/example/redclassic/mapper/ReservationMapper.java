package com.example.redclassic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.entity.Reservation;
import com.example.redclassic.vo.ReservationView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 预约记录 Mapper。
 *
 * <p>预约列表需要同时展示读者、书目和当前可借数量，使用关联查询一次完成，
 * 避免模板中逐条查询。动态条件全部使用 #{} 占位符。</p>
 */
@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    @Select("""
            <script>
            SELECT r.reservation_id, r.reader_id, r.book_id, r.reserve_time, r.expire_time,
                   r.queue_no, r.status,
                   u.real_name AS reader_name, u.reader_no AS reader_no,
                   b.title AS book_title, b.isbn AS isbn, b.available_copies AS book_available
            FROM reservation r
            JOIN sys_user u ON u.user_id = r.reader_id
            JOIN book_info b ON b.book_id = r.book_id
            WHERE 1 = 1
            <if test="readerId != null">
                AND r.reader_id = #{readerId}
            </if>
            <if test="status != null">
                AND r.status = #{status}
            </if>
            <if test="keyword != null and keyword != ''">
                AND (u.real_name LIKE CONCAT('%', #{keyword}, '%')
                     OR u.reader_no LIKE CONCAT('%', #{keyword}, '%')
                     OR b.title LIKE CONCAT('%', #{keyword}, '%')
                     OR b.isbn LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            ORDER BY r.book_id ASC, r.queue_no ASC, r.reservation_id ASC
            </script>
            """)
    IPage<ReservationView> selectReservationPage(Page<ReservationView> page,
                                                 @Param("readerId") Long readerId,
                                                 @Param("keyword") String keyword,
                                                 @Param("status") Integer status);

    /**
     * 查询某本书排队中的队首记录，用于保证“先到先得”。
     */
    @Select("""
            SELECT * FROM reservation
            WHERE book_id = #{bookId} AND status = 1
            ORDER BY queue_no ASC, reservation_id ASC
            LIMIT 1
            """)
    Reservation selectQueueHead(@Param("bookId") Long bookId);
}
