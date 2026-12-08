package com.example.redclassic.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.common.PageResult;
import com.example.redclassic.dto.ReservationQueryDTO;
import com.example.redclassic.entity.BookInfo;
import com.example.redclassic.entity.BookCopy;
import com.example.redclassic.entity.Reservation;
import com.example.redclassic.entity.SysConfig;
import com.example.redclassic.entity.SysLog;
import com.example.redclassic.entity.User;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.BookInfoMapper;
import com.example.redclassic.mapper.BookCopyMapper;
import com.example.redclassic.mapper.ReservationMapper;
import com.example.redclassic.mapper.SysConfigMapper;
import com.example.redclassic.mapper.SysLogMapper;
import com.example.redclassic.mapper.UserMapper;
import com.example.redclassic.vo.ReservationView;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预约排队业务。
 *
 * <p>预约只针对“当前没有可借副本”的书目。读者提交后进入该书队列，
 * 管理员按队首顺序把预约标记为“待取书”，读者到馆后由馆员办理借阅并完成预约。
 * 队列使用 reservation.queue_no 保证先到先得，状态变更全部在事务中完成。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationMapper reservationMapper;
    private final BookInfoMapper bookInfoMapper;
    private final BookCopyMapper bookCopyMapper;
    private final BorrowService borrowService;
    private final UserMapper userMapper;
    private final SysLogMapper sysLogMapper;
    private final SysConfigMapper sysConfigMapper;

    /**
     * 管理端预约列表。
     */
    public PageResult<ReservationView> page(ReservationQueryDTO query) {
        expireStale();
        return page(query, null);
    }

    /**
     * 学生“我的预约”列表。
     */
    public PageResult<ReservationView> pageByReader(Long readerId, long pageNum, long pageSize) {
        expireStale();
        ReservationQueryDTO query = new ReservationQueryDTO();
        query.setPageNum(Math.max(1, pageNum));
        query.setPageSize(Math.max(1, Math.min(pageSize, 50)));
        return page(query, readerId);
    }

    private PageResult<ReservationView> page(ReservationQueryDTO query, Long readerId) {
        long pageNum = Math.max(1, query.getPageNum() == null ? 1 : query.getPageNum());
        long pageSize = Math.max(1, Math.min(query.getPageSize() == null ? 10 : query.getPageSize(), 50));
        String keyword = StringUtils.hasText(query.getKeyword()) ? query.getKeyword().trim() : null;
        Page<ReservationView> page = new Page<>(pageNum, pageSize);
        IPage<ReservationView> result = reservationMapper.selectReservationPage(
                page, readerId, keyword, query.getStatus());
        result.getRecords().forEach(this::decorate);
        decorateQueueHeads(result.getRecords());
        return PageResult.of(result);
    }

    /**
     * 只有每本书当前排队号最小的记录才能点“到书通知”，避免管理员误点后面的队列。
     */
    private void decorateQueueHeads(List<ReservationView> records) {
        Map<Long, Integer> heads = new HashMap<>();
        for (ReservationView view : records) {
            if (view.getStatus() != null && view.getStatus() == 1 && view.getQueueNo() != null) {
                heads.merge(view.getBookId(), view.getQueueNo(), Math::min);
            }
        }
        for (ReservationView view : records) {
            if (view.getStatus() != null && view.getStatus() == 1) {
                Integer head = heads.get(view.getBookId());
                view.setCanMarkReady(head != null && head.equals(view.getQueueNo()));
            }
        }
    }

    /**
     * 读者预约一本书。只有当前没有可借副本时才允许进入队列，避免“有书却排队”。
     */
    @Transactional(rollbackFor = Exception.class)
    public Reservation reserve(Long bookId, Long readerId) {
        User reader = requireReader(readerId);
        // 锁定书目行，串行分配 queue_no，避免并发预约拿到相同排队号
        BookInfo book = bookId == null ? null : bookInfoMapper.selectByIdForUpdate(bookId);
        if (book == null) {
            throw new BusinessException(404, "图书不存在或已下架");
        }
        if (book.getStatus() == null || book.getStatus() != 1) {
            throw new BusinessException(400, "该图书已下架，暂不能预约");
        }
        if (book.getAvailableCopies() != null && book.getAvailableCopies() > 0) {
            throw new BusinessException(400, "当前有可借副本，请直接办理借阅");
        }

        Long active = reservationMapper.selectCount(Wrappers.<Reservation>lambdaQuery()
                .eq(Reservation::getReaderId, readerId)
                .eq(Reservation::getBookId, bookId)
                .in(Reservation::getStatus, 1, 2));
        if (active != null && active > 0) {
            throw new BusinessException(400, "你已经预约过这本书，请勿重复提交");
        }

        // 排队号一旦使用就不再回收，避免已完成/已取消记录的 queue_no 被新预约复用
        List<Reservation> queue = reservationMapper.selectList(Wrappers.<Reservation>lambdaQuery()
                .eq(Reservation::getBookId, bookId)
                .orderByDesc(Reservation::getQueueNo)
                .last("LIMIT 1"));
        int queueNo = queue.isEmpty() || queue.get(0).getQueueNo() == null
                ? 1 : queue.get(0).getQueueNo() + 1;

        Reservation reservation = new Reservation();
        reservation.setReaderId(readerId);
        reservation.setBookId(bookId);
        reservation.setReserveTime(LocalDateTime.now());
        // 排队阶段的失效时间给足 30 天，真正到书后再按 reservation.hold.days 重算
        reservation.setExpireTime(LocalDateTime.now().plusDays(30));
        reservation.setQueueNo(queueNo);
        reservation.setStatus(1);
        reservationMapper.insert(reservation);

        writeLog(readerId, "提交预约", "POST /my/reservations",
                "bookId=" + bookId + ", queueNo=" + queueNo);
        log.info("读者预约成功：reader={}, book={}, queueNo={}", reader.getRealName(), book.getTitle(), queueNo);
        return reservation;
    }

    /**
     * 取消预约。学生只能取消自己的记录，管理员可以取消任意记录。
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long reservationId, Long readerId, Long operatorId) {
        Reservation reservation = requireReservation(reservationId);
        if (readerId != null && !readerId.equals(reservation.getReaderId())) {
            throw new BusinessException(403, "只能取消自己的预约");
        }
        if (reservation.getStatus() == null || (reservation.getStatus() != 1 && reservation.getStatus() != 2)) {
            throw new BusinessException(400, "当前状态不可取消");
        }
        Reservation update = new Reservation();
        update.setReservationId(reservationId);
        update.setStatus(5);
        reservationMapper.updateById(update);

        writeLog(operatorId != null ? operatorId : readerId, "取消预约",
                "POST /admin/reservations/" + reservationId + "/cancel",
                "reservationId=" + reservationId);
    }

    /**
     * 管理员把队首预约标记为“待取书”，并设置到书保留天数。
     */
    @Transactional(rollbackFor = Exception.class)
    public void markReady(Long reservationId, Long operatorId) {
        Reservation reservation = requireReservation(reservationId);
        if (reservation.getStatus() == null || reservation.getStatus() != 1) {
            throw new BusinessException(400, "只有排队中的预约可以标记为待取书");
        }
        Reservation head = reservationMapper.selectQueueHead(reservation.getBookId());
        if (head == null || !head.getReservationId().equals(reservationId)) {
            throw new BusinessException(400, "请先处理该书目的队首预约");
        }
        int holdDays = configInt("reservation.hold.days", 7);
        Reservation update = new Reservation();
        update.setReservationId(reservationId);
        update.setStatus(2);
        update.setExpireTime(LocalDateTime.now().plusDays(holdDays));
        reservationMapper.updateById(update);

        writeLog(operatorId, "预约到书通知", "POST /admin/reservations/" + reservationId + "/ready",
                "reservationId=" + reservationId + ", holdDays=" + holdDays);
    }

    /**
     * 读者到馆借阅后，管理员把预约标记为已完成。
     */
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long reservationId, Long operatorId) {
        Reservation reservation = requireReservation(reservationId);
        if (reservation.getStatus() == null || reservation.getStatus() != 2) {
            throw new BusinessException(400, "只有待取书的预约可以完成");
        }
        // 到馆取书时选择一册在架副本，真正生成借阅记录并扣减可借数，
        // 避免“预约完成”和“借阅台账”脱节。
        BookCopy copy = bookCopyMapper.selectOne(Wrappers.<BookCopy>lambdaQuery()
                .eq(BookCopy::getBookId, reservation.getBookId())
                .eq(BookCopy::getStatus, 1)
                .orderByAsc(BookCopy::getCopyId)
                .last("LIMIT 1"));
        if (copy == null) {
            throw new BusinessException(400, "当前没有在架副本，请先归还图书后再完成预约");
        }
        borrowService.borrow(reservation.getReaderId(), copy.getCopyId(), operatorId);

        Reservation update = new Reservation();
        update.setReservationId(reservationId);
        update.setStatus(3);
        reservationMapper.updateById(update);

        writeLog(operatorId, "完成预约并借出", "POST /admin/reservations/" + reservationId + "/complete",
                "reservationId=" + reservationId + ", copyId=" + copy.getCopyId());
    }

    /**
     * 把超过失效时间的排队/待取书记录置为已过期。列表查询前顺带执行，
     * 课程设计规模下这样处理足够，生产环境可改为定时任务。
     */
    @Transactional(rollbackFor = Exception.class)
    public int expireStale() {
        return reservationMapper.update(null, Wrappers.<Reservation>lambdaUpdate()
                .in(Reservation::getStatus, 1, 2)
                .lt(Reservation::getExpireTime, LocalDateTime.now())
                .set(Reservation::getStatus, 4));
    }

    public long countActive(Long readerId) {
        Long count = reservationMapper.selectCount(Wrappers.<Reservation>lambdaQuery()
                .eq(Reservation::getReaderId, readerId)
                .in(Reservation::getStatus, 1, 2));
        return count == null ? 0 : count;
    }

    /**
     * 查询读者对某本书是否已有排队中/待取书的预约，用于详情页按钮状态。
     */
    public Reservation findActive(Long readerId, Long bookId) {
        if (readerId == null || bookId == null) {
            return null;
        }
        return reservationMapper.selectOne(Wrappers.<Reservation>lambdaQuery()
                .eq(Reservation::getReaderId, readerId)
                .eq(Reservation::getBookId, bookId)
                .in(Reservation::getStatus, 1, 2)
                .last("LIMIT 1"));
    }

    private Reservation requireReservation(Long reservationId) {
        Reservation reservation = reservationId == null ? null : reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BusinessException(404, "预约记录不存在");
        }
        return reservation;
    }

    private User requireReader(Long readerId) {
        User reader = readerId == null ? null : userMapper.selectById(readerId);
        if (reader == null) {
            throw new BusinessException(400, "读者不存在");
        }
        if (reader.getUserType() == null || reader.getUserType() != 3) {
            throw new BusinessException(400, "只有学生读者可以预约图书");
        }
        if (reader.getStatus() == null || reader.getStatus() != 1) {
            throw new BusinessException(400, "该读者账号已被禁用");
        }
        return reader;
    }

    private int configInt(String key, int defaultValue) {
        SysConfig config = sysConfigMapper.selectOne(Wrappers.<SysConfig>lambdaQuery()
                .eq(SysConfig::getConfigKey, key).last("LIMIT 1"));
        if (config == null || !StringUtils.hasText(config.getConfigValue())) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(config.getConfigValue().trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private void writeLog(Long userId, String operation, String method, String params) {
        SysLog sysLog = new SysLog();
        sysLog.setUserId(userId);
        sysLog.setOperation(operation);
        sysLog.setMethod(method);
        sysLog.setParams(params);
        sysLog.setStatus(1);
        sysLogMapper.insert(sysLog);
    }

    private void decorate(ReservationView view) {
        int status = view.getStatus() == null ? 0 : view.getStatus();
        view.setStatusText(switch (status) {
            case 1 -> "排队中";
            case 2 -> "待取书";
            case 3 -> "已完成";
            case 4 -> "已过期";
            case 5 -> "已取消";
            default -> "未知";
        });
        view.setStatusClass(switch (status) {
            case 1 -> "status-wait";
            case 2 -> "status-active";
            case 3 -> "status-done";
            case 4 -> "status-overdue";
            default -> "status-cancel";
        });
        view.setCanMarkReady(status == 1);
        view.setCanCancel(status == 1 || status == 2);
        view.setCanComplete(status == 2);
    }
}
