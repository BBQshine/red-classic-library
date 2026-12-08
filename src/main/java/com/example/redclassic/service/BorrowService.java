package com.example.redclassic.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.common.PageResult;
import com.example.redclassic.dto.BorrowQueryDTO;
import com.example.redclassic.entity.BookCopy;
import com.example.redclassic.entity.BookInfo;
import com.example.redclassic.entity.BorrowRecord;
import com.example.redclassic.entity.SysConfig;
import com.example.redclassic.entity.SysLog;
import com.example.redclassic.entity.User;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.BookCopyMapper;
import com.example.redclassic.mapper.BookInfoMapper;
import com.example.redclassic.mapper.BorrowRecordMapper;
import com.example.redclassic.mapper.SysConfigMapper;
import com.example.redclassic.mapper.SysLogMapper;
import com.example.redclassic.mapper.UserMapper;
import com.example.redclassic.vo.BorrowView;
import com.example.redclassic.vo.CopyOption;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 借阅业务。
 *
 * <p>借阅以副本为粒度：办理借阅时锁定一册在架副本，归还时释放该副本，
 * 同时维护 book_info.available_copies 这个汇总字段。借阅、还书、续借
 * 都放在事务中，保证副本状态与汇总数量一致。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookCopyMapper bookCopyMapper;
    private final BookInfoMapper bookInfoMapper;
    private final UserMapper userMapper;
    private final SysConfigMapper sysConfigMapper;
    private final SysLogMapper sysLogMapper;
    private final FineService fineService;

    /**
     * 管理端借阅列表，支持读者/书名/条码关键字、状态和逾期筛选。
     */
    public PageResult<BorrowView> page(BorrowQueryDTO query) {
        return page(query, null);
    }

    /**
     * 读者“我的借阅”列表。
     */
    public PageResult<BorrowView> pageByReader(Long readerId, long pageNum, long pageSize) {
        BorrowQueryDTO query = new BorrowQueryDTO();
        query.setPageNum(Math.max(1, pageNum));
        query.setPageSize(Math.max(1, Math.min(pageSize, 50)));
        return page(query, readerId);
    }

    private PageResult<BorrowView> page(BorrowQueryDTO query, Long readerId) {
        Page<BorrowView> page = new Page<>(query.getPageNum(), query.getPageSize());
        String keyword = StringUtils.hasText(query.getKeyword()) ? query.getKeyword().trim() : null;
        IPage<BorrowView> result = borrowRecordMapper.selectBorrowPage(
                page, readerId, keyword, query.getStatus(), Boolean.TRUE.equals(query.getOverdue()));
        result.getRecords().forEach(this::decorate);
        return PageResult.of(result);
    }

    /**
     * 可借副本下拉项，按书名和条码排序，便于馆员按条码找到实体书。
     */
    public List<CopyOption> availableCopyOptions() {
        List<BookCopy> copies = bookCopyMapper.selectList(Wrappers.<BookCopy>lambdaQuery()
                .eq(BookCopy::getStatus, 1)
                .orderByAsc(BookCopy::getBookId)
                .orderByAsc(BookCopy::getBarcode)
                .last("LIMIT 200"));
        if (copies.isEmpty()) {
            return List.of();
        }
        List<Long> bookIds = copies.stream().map(BookCopy::getBookId).distinct().toList();
        Map<Long, BookInfo> books = bookInfoMapper.selectBatchIds(bookIds).stream()
                .collect(Collectors.toMap(BookInfo::getBookId, Function.identity()));
        List<CopyOption> options = new ArrayList<>();
        for (BookCopy copy : copies) {
            BookInfo book = books.get(copy.getBookId());
            String title = book == null ? "未知图书" : book.getTitle();
            options.add(new CopyOption(copy.getCopyId(),
                    title + " / " + copy.getBarcode() + " / " + (copy.getLocation() == null ? "未设位置" : copy.getLocation())));
        }
        return options;
    }

    /**
     * 办理借阅：校验读者、副本、在借上限和可借数量，然后锁定副本。
     */
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord borrow(Long readerId, Long copyId, Long operatorId) {
        User reader = requireReader(readerId);
        BookCopy copy = bookCopyMapper.selectById(copyId);
        if (copy == null) {
            throw new BusinessException(400, "副本不存在");
        }
        if (copy.getStatus() == null || copy.getStatus() != 1) {
            throw new BusinessException(400, "该副本当前不可借，请选择在架副本");
        }
        BookInfo book = bookInfoMapper.selectById(copy.getBookId());
        if (book == null) {
            throw new BusinessException(400, "副本对应的图书不存在");
        }
        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            throw new BusinessException(400, "该图书已无可借副本");
        }
        long active = countActive(readerId);
        int max = configInt("borrow.max", 5);
        if (active >= max) {
            throw new BusinessException(400, "该读者在借数量已达上限（" + max + " 册）");
        }

        int days = configInt("borrow.days", 30);
        BorrowRecord record = new BorrowRecord();
        record.setReaderId(readerId);
        record.setCopyId(copyId);
        record.setBorrowDate(LocalDateTime.now());
        record.setDueDate(LocalDateTime.now().plusDays(days));
        record.setRenewCount(0);
        record.setStatus(2);
        record.setOperatorId(operatorId);
        record.setRemark("馆员办理借阅");
        borrowRecordMapper.insert(record);

        BookCopy updateCopy = new BookCopy();
        updateCopy.setCopyId(copyId);
        updateCopy.setStatus(2);
        updateCopy.setRemark("借阅中");
        bookCopyMapper.updateById(updateCopy);

        int rows = bookInfoMapper.update(null, Wrappers.<BookInfo>lambdaUpdate()
                .eq(BookInfo::getBookId, book.getBookId())
                .gt(BookInfo::getAvailableCopies, 0)
                .setSql("available_copies = available_copies - 1"));
        if (rows == 0) {
            throw new BusinessException(400, "可借数量已变化，请刷新后重试");
        }
        writeLog(operatorId, "办理借阅", "POST /admin/borrows/save",
                "readerId=" + readerId + ", copyId=" + copyId);
        log.info("办理借阅：reader={}, copy={}, operator={}", reader.getRealName(), copy.getBarcode(), operatorId);
        return record;
    }

    /**
     * 归还：借阅中或逾期的记录可以归还，副本恢复在架，可借数量加一。
     */
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long borrowId, Long operatorId) {
        BorrowRecord record = requireBorrow(borrowId);
        if (record.getStatus() == null || (record.getStatus() != 2 && record.getStatus() != 4)) {
            throw new BusinessException(400, "只有借阅中或逾期的记录可以归还");
        }
        BorrowRecord update = new BorrowRecord();
        update.setBorrowId(borrowId);
        update.setStatus(3);
        update.setReturnDate(LocalDateTime.now());
        update.setOperatorId(operatorId);
        borrowRecordMapper.updateById(update);

        BookCopy copy = new BookCopy();
        copy.setCopyId(record.getCopyId());
        copy.setStatus(1);
        copy.setRemark("在架");
        bookCopyMapper.updateById(copy);

        BookCopy original = bookCopyMapper.selectById(record.getCopyId());
        if (original != null) {
            bookInfoMapper.update(null, Wrappers.<BookInfo>lambdaUpdate()
                    .eq(BookInfo::getBookId, original.getBookId())
                    .setSql("available_copies = LEAST(available_copies + 1, total_copies)"));
        }
        // 归还时自动结算逾期罚金；同一笔借阅只会生成一条，重复归还不会重复计费。
        fineService.createOverdueFine(record, operatorId);
        writeLog(operatorId, "归还图书", "POST /admin/borrows/" + borrowId + "/return",
                "borrowId=" + borrowId);
    }

    /**
     * 续借：只允许借阅中、未逾期且续借次数小于 2 的记录。
     */
    @Transactional(rollbackFor = Exception.class)
    public void renew(Long borrowId, Long operatorId) {
        BorrowRecord record = requireBorrow(borrowId);
        if (record.getStatus() == null || record.getStatus() != 2) {
            throw new BusinessException(400, "只有借阅中的记录可以续借");
        }
        if (record.getDueDate() != null && record.getDueDate().isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "记录已逾期，请先归还");
        }
        int renewCount = record.getRenewCount() == null ? 0 : record.getRenewCount();
        if (renewCount >= 2) {
            throw new BusinessException(400, "最多续借 2 次");
        }
        int days = configInt("borrow.renew.days", 15);
        BorrowRecord update = new BorrowRecord();
        update.setBorrowId(borrowId);
        update.setRenewCount(renewCount + 1);
        update.setDueDate(record.getDueDate().plusDays(days));
        update.setOperatorId(operatorId);
        borrowRecordMapper.updateById(update);
        writeLog(operatorId, "续借图书", "POST /admin/borrows/" + borrowId + "/renew",
                "borrowId=" + borrowId);
    }

    public long countActive(Long readerId) {
        Long count = borrowRecordMapper.selectCount(Wrappers.<BorrowRecord>lambdaQuery()
                .eq(BorrowRecord::getReaderId, readerId)
                .in(BorrowRecord::getStatus, 1, 2, 4));
        return count == null ? 0 : count;
    }

    public long countTotal(Long readerId) {
        Long count = borrowRecordMapper.selectCount(Wrappers.<BorrowRecord>lambdaQuery()
                .eq(BorrowRecord::getReaderId, readerId));
        return count == null ? 0 : count;
    }

    private User requireReader(Long readerId) {
        User reader = readerId == null ? null : userMapper.selectById(readerId);
        if (reader == null) {
            throw new BusinessException(400, "读者不存在");
        }
        if (reader.getUserType() == null || reader.getUserType() != 3) {
            throw new BusinessException(400, "只有学生读者可以办理借阅");
        }
        if (reader.getStatus() == null || reader.getStatus() != 1) {
            throw new BusinessException(400, "该读者账号已被禁用");
        }
        return reader;
    }

    private BorrowRecord requireBorrow(Long borrowId) {
        BorrowRecord record = borrowId == null ? null : borrowRecordMapper.selectById(borrowId);
        if (record == null) {
            throw new BusinessException(404, "借阅记录不存在");
        }
        return record;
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

    private void decorate(BorrowView view) {
        int status = view.getStatus() == null ? 0 : view.getStatus();
        view.setStatusText(switch (status) {
            case 1 -> "待取书";
            case 2 -> "借阅中";
            case 3 -> "已归还";
            case 4 -> "逾期";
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
        view.setOverdue((status == 2 || status == 4)
                && view.getDueDate() != null
                && view.getDueDate().isBefore(LocalDateTime.now()));
    }
}
