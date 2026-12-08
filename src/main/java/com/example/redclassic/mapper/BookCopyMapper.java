package com.example.redclassic.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.redclassic.entity.BookCopy;
import org.apache.ibatis.annotations.Mapper;

/**
 * 图书副本 Mapper。
 */
@Mapper
public interface BookCopyMapper extends BaseMapper<BookCopy> {
}
