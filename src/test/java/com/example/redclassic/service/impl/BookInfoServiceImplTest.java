package com.example.redclassic.service.impl;

import com.example.redclassic.entity.BookInfo;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.BookInfoMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookInfoServiceImplTest {

    @Mock
    private BookInfoMapper bookInfoMapper;

    @InjectMocks
    private BookInfoServiceImpl bookInfoService;

    @Test
    void duplicateIsbnIsRejected() {
        BookInfo book = new BookInfo();
        book.setIsbn("9787500601593");
        book.setTitle("红岩");
        book.setAuthor("罗广斌");
        book.setTotalCopies(1);
        book.setAvailableCopies(1);
        book.setPrice(BigDecimal.TEN);

        when(bookInfoMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> bookInfoService.create(book))
                .isInstanceOf(BusinessException.class)
                .hasMessage("ISBN 已存在，请勿重复录入");
    }

    @Test
    void availableCopiesCannotExceedTotal() {
        BookInfo existing = new BookInfo();
        existing.setBookId(1L);
        existing.setTotalCopies(2);
        existing.setAvailableCopies(2);
        when(bookInfoMapper.selectById(1L)).thenReturn(existing);

        BookInfo update = new BookInfo();
        update.setTotalCopies(2);
        update.setAvailableCopies(3);

        assertThatThrownBy(() -> bookInfoService.update(1L, update))
                .isInstanceOf(BusinessException.class)
                .hasMessage("可借册数不能大于馆藏总册数");
    }
}
