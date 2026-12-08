package com.example.redclassic.service;

import com.example.redclassic.entity.BookInfo;
import com.example.redclassic.entity.User;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.BookCopyMapper;
import com.example.redclassic.mapper.BookInfoMapper;
import com.example.redclassic.mapper.ReservationMapper;
import com.example.redclassic.mapper.SysConfigMapper;
import com.example.redclassic.mapper.SysLogMapper;
import com.example.redclassic.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationMapper reservationMapper;
    @Mock
    private BookInfoMapper bookInfoMapper;
    @Mock
    private BookCopyMapper bookCopyMapper;
    @Mock
    private BorrowService borrowService;
    @Mock
    private UserMapper userMapper;
    @Mock
    private SysLogMapper sysLogMapper;
    @Mock
    private SysConfigMapper sysConfigMapper;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void duplicateActiveReservationIsRejected() {
        User reader = new User();
        reader.setUserId(3L);
        reader.setUserType(3);
        reader.setStatus(1);
        when(userMapper.selectById(3L)).thenReturn(reader);

        BookInfo book = new BookInfo();
        book.setBookId(3L);
        book.setStatus(1);
        book.setAvailableCopies(0);
        when(bookInfoMapper.selectByIdForUpdate(3L)).thenReturn(book);

        when(reservationMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> reservationService.reserve(3L, 3L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("你已经预约过这本书，请勿重复提交");
    }
}
