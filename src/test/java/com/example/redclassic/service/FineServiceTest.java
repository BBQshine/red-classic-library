package com.example.redclassic.service;

import com.example.redclassic.entity.BorrowRecord;
import com.example.redclassic.entity.Fine;
import com.example.redclassic.mapper.FineMapper;
import com.example.redclassic.mapper.SysConfigMapper;
import com.example.redclassic.mapper.SysLogMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FineServiceTest {

    @Mock
    private FineMapper fineMapper;
    @Mock
    private SysConfigMapper sysConfigMapper;
    @Mock
    private SysLogMapper sysLogMapper;

    @InjectMocks
    private FineService fineService;

    @Test
    void existingOverdueFineIsReturnedWithoutInsert() {
        BorrowRecord record = new BorrowRecord();
        record.setBorrowId(9L);
        record.setDueDate(LocalDateTime.now().minusDays(10));

        Fine existing = new Fine();
        existing.setFineId(3L);
        existing.setBorrowId(9L);
        existing.setFineType(1);

        when(fineMapper.selectOne(any())).thenReturn(existing);

        Fine result = fineService.createOverdueFine(record, 1L);

        assertThat(result).isSameAs(existing);
        verify(fineMapper, never()).insert(any(Fine.class));
    }
}
