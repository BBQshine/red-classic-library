package com.example.redclassic.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.common.PageResult;
import com.example.redclassic.dto.FineQueryDTO;
import com.example.redclassic.entity.BorrowRecord;
import com.example.redclassic.entity.Fine;
import com.example.redclassic.entity.SysConfig;
import com.example.redclassic.entity.SysLog;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.FineMapper;
import com.example.redclassic.mapper.SysConfigMapper;
import com.example.redclassic.mapper.SysLogMapper;
import com.example.redclassic.vo.FineView;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 罚金业务。
 *
 * <p>核心规则：图书归还时如果超过应还日期，按“逾期天数 × 每日罚金”生成一条未缴罚金；
 * 同一笔借阅只生成一条逾期罚金，避免重复归还或重复点击导致重复计费。
 * 管理员可以办理缴纳或减免，学生只能查看自己的罚金。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FineService {

    private static final int TYPE_OVERDUE = 1;
    private static final int STATUS_UNPAID = 0;
    private static final int STATUS_PAID = 1;
    private static final int STATUS_WAIVED = 2;

    private final FineMapper fineMapper;
    private final SysConfigMapper sysConfigMapper;
    private final SysLogMapper sysLogMapper;

    /**
     * 管理端罚金列表。
     */
    public PageResult<FineView> page(FineQueryDTO query) {
        return page(query, null);
    }

    /**
     * 学生“我的罚金”列表。
     */
    public PageResult<FineView> pageByReader(Long readerId, long pageNum, long pageSize) {
        FineQueryDTO query = new FineQueryDTO();
        query.setPageNum(Math.max(1, pageNum));
        query.setPageSize(Math.max(1, Math.min(pageSize, 50)));
        return page(query, readerId);
    }

    private PageResult<FineView> page(FineQueryDTO query, Long readerId) {
        long pageNum = Math.max(1, query.getPageNum() == null ? 1 : query.getPageNum());
        long pageSize = Math.max(1, Math.min(query.getPageSize() == null ? 10 : query.getPageSize(), 50));
        String keyword = StringUtils.hasText(query.getKeyword()) ? query.getKeyword().trim() : null;
        Page<FineView> page = new Page<>(pageNum, pageSize);
        IPage<FineView> result = fineMapper.selectFinePage(
                page, readerId, keyword, query.getPayStatus());
        result.getRecords().forEach(this::decorate);
        return PageResult.of(result);
    }

    /**
     * 归还图书时调用：逾期则生成罚金，未逾期或已生成过则返回 null/原记录。
     */
    @Transactional(rollbackFor = Exception.class)
    public Fine createOverdueFine(BorrowRecord record, Long operatorId) {
        if (record == null || record.getBorrowId() == null || record.getDueDate() == null) {
            return null;
        }
        LocalDate dueDate = record.getDueDate().toLocalDate();
        long days = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        if (days <= 0) {
            return null;
        }
        Fine existing = fineMapper.selectOne(Wrappers.<Fine>lambdaQuery()
                .eq(Fine::getBorrowId, record.getBorrowId())
                .eq(Fine::getFineType, TYPE_OVERDUE)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }

        BigDecimal rate = configDecimal("fine.per.day", new BigDecimal("0.20"));
        BigDecimal amount = rate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);

        Fine fine = new Fine();
        fine.setBorrowId(record.getBorrowId());
        fine.setFineType(TYPE_OVERDUE);
        fine.setAmount(amount);
        fine.setPayStatus(STATUS_UNPAID);
        fine.setOperatorId(operatorId);
        fine.setRemark("逾期 " + days + " 天，按每日 " + rate.stripTrailingZeros().toPlainString() + " 元计算");
        try {
            fineMapper.insert(fine);
        } catch (DuplicateKeyException ex) {
            // 并发归还时另一个事务已经生成同一借阅单的逾期罚金，直接返回已有记录
            Fine duplicated = fineMapper.selectOne(Wrappers.<Fine>lambdaQuery()
                    .eq(Fine::getBorrowId, record.getBorrowId())
                    .eq(Fine::getFineType, TYPE_OVERDUE)
                    .last("LIMIT 1"));
            if (duplicated != null) {
                return duplicated;
            }
            throw ex;
        }

        writeLog(operatorId, "生成逾期罚金", "RETURN borrow/" + record.getBorrowId(),
                "fineId=" + fine.getFineId() + ", amount=" + amount);
        log.info("生成逾期罚金：borrowId={}, days={}, amount={}", record.getBorrowId(), days, amount);
        return fine;
    }

    /**
     * 管理员确认罚金已缴纳。
     */
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long fineId, Long operatorId) {
        Fine fine = requireFine(fineId);
        if (fine.getPayStatus() == null || fine.getPayStatus() != STATUS_UNPAID) {
            throw new BusinessException(400, "该罚金不是未缴状态，不能重复缴纳");
        }
        Fine update = new Fine();
        update.setFineId(fineId);
        update.setPayStatus(STATUS_PAID);
        update.setPaidAt(LocalDateTime.now());
        update.setOperatorId(operatorId);
        fineMapper.updateById(update);

        writeLog(operatorId, "缴纳罚金", "POST /admin/fines/" + fineId + "/pay",
                "fineId=" + fineId + ", amount=" + fine.getAmount());
    }

    /**
     * 管理员减免罚金，用于损坏赔偿协商等特殊情况。
     */
    @Transactional(rollbackFor = Exception.class)
    public void waive(Long fineId, Long operatorId) {
        Fine fine = requireFine(fineId);
        if (fine.getPayStatus() == null || fine.getPayStatus() != STATUS_UNPAID) {
            throw new BusinessException(400, "只有未缴罚金可以减免");
        }
        Fine update = new Fine();
        update.setFineId(fineId);
        update.setPayStatus(STATUS_WAIVED);
        update.setPaidAt(LocalDateTime.now());
        update.setOperatorId(operatorId);
        update.setRemark(appendRemark(fine.getRemark(), "管理员减免"));
        fineMapper.updateById(update);

        writeLog(operatorId, "减免罚金", "POST /admin/fines/" + fineId + "/waive",
                "fineId=" + fineId + ", amount=" + fine.getAmount());
    }

    public long countUnpaid(Long readerId) {
        Long count = fineMapper.selectCount(Wrappers.<Fine>lambdaQuery()
                .eq(Fine::getPayStatus, STATUS_UNPAID)
                .inSql(Fine::getBorrowId,
                        "SELECT borrow_id FROM borrow_record WHERE reader_id = " + readerId));
        return count == null ? 0 : count;
    }

    private Fine requireFine(Long fineId) {
        Fine fine = fineId == null ? null : fineMapper.selectById(fineId);
        if (fine == null) {
            throw new BusinessException(404, "罚金记录不存在");
        }
        return fine;
    }

    private BigDecimal configDecimal(String key, BigDecimal defaultValue) {
        SysConfig config = sysConfigMapper.selectOne(Wrappers.<SysConfig>lambdaQuery()
                .eq(SysConfig::getConfigKey, key).last("LIMIT 1"));
        if (config == null || !StringUtils.hasText(config.getConfigValue())) {
            return defaultValue;
        }
        try {
            return new BigDecimal(config.getConfigValue().trim());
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

    private String appendRemark(String oldRemark, String append) {
        if (!StringUtils.hasText(oldRemark)) {
            return append;
        }
        return oldRemark + "；" + append;
    }

    private void decorate(FineView view) {
        view.setFineTypeText(switch (view.getFineType() == null ? 0 : view.getFineType()) {
            case 1 -> "逾期罚金";
            case 2 -> "损坏赔偿";
            case 3 -> "遗失赔偿";
            default -> "其他";
        });
        int status = view.getPayStatus() == null ? 0 : view.getPayStatus();
        view.setPayStatusText(switch (status) {
            case 0 -> "未缴";
            case 1 -> "已缴";
            case 2 -> "已减免";
            default -> "未知";
        });
        view.setPayStatusClass(switch (status) {
            case 0 -> "status-overdue";
            case 1 -> "status-done";
            case 2 -> "status-waived";
            default -> "status-cancel";
        });
    }
}
