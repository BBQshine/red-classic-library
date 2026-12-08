package com.example.redclassic.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.redclassic.entity.BookCategory;
import com.example.redclassic.entity.BookInfo;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.BookCategoryMapper;
import com.example.redclassic.mapper.BookInfoMapper;
import com.example.redclassic.service.BookCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书分类业务实现。
 */
@Service
@RequiredArgsConstructor
public class BookCategoryServiceImpl implements BookCategoryService {

    private final BookCategoryMapper bookCategoryMapper;
    private final BookInfoMapper bookInfoMapper;

    @Override
    public List<BookCategory> listEnabled() {
        return bookCategoryMapper.selectList(Wrappers.<BookCategory>lambdaQuery()
                .eq(BookCategory::getStatus, 1)
                .orderByAsc(BookCategory::getSortNo)
                .orderByAsc(BookCategory::getCategoryId));
    }

    @Override
    public List<BookCategory> listAll() {
        return bookCategoryMapper.selectList(Wrappers.<BookCategory>lambdaQuery()
                .orderByAsc(BookCategory::getSortNo)
                .orderByAsc(BookCategory::getCategoryId));
    }

    @Override
    public BookCategory getById(Long categoryId) {
        BookCategory category = categoryId == null ? null : bookCategoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        return category;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BookCategory create(BookCategory category) {
        normalize(category);
        checkCodeUnique(category.getCategoryCode(), null);
        category.setCategoryId(null);
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        if (category.getSortNo() == null) {
            category.setSortNo(0);
        }
        bookCategoryMapper.insert(category);
        return getById(category.getCategoryId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BookCategory update(Long categoryId, BookCategory category) {
        BookCategory existing = getById(categoryId);
        normalize(category);
        checkCodeUnique(category.getCategoryCode(), categoryId);
        category.setCategoryId(categoryId);
        if (category.getStatus() == null) {
            category.setStatus(existing.getStatus());
        }
        if (category.getSortNo() == null) {
            category.setSortNo(existing.getSortNo());
        }
        bookCategoryMapper.updateById(category);
        return getById(categoryId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long categoryId) {
        getById(categoryId);
        if (countBooks(categoryId) > 0) {
            throw new BusinessException(400, "该分类下仍有图书，不能删除");
        }
        bookCategoryMapper.deleteById(categoryId);
    }

    @Override
    public long countBooks(Long categoryId) {
        Long count = bookInfoMapper.selectCount(Wrappers.<BookInfo>lambdaQuery()
                .eq(BookInfo::getCategoryId, categoryId));
        return count == null ? 0 : count;
    }

    @Override
    public Map<Long, String> nameMap() {
        Map<Long, String> map = new LinkedHashMap<>();
        for (BookCategory category : listAll()) {
            map.put(category.getCategoryId(), category.getCategoryName());
        }
        return map;
    }

    private void normalize(BookCategory category) {
        if (category == null) {
            throw new BusinessException(400, "分类信息不能为空");
        }
        category.setCategoryCode(StringUtils.hasText(category.getCategoryCode())
                ? category.getCategoryCode().trim().toUpperCase() : null);
        category.setCategoryName(StringUtils.hasText(category.getCategoryName())
                ? category.getCategoryName().trim() : null);
        if (!StringUtils.hasText(category.getCategoryCode())) {
            throw new BusinessException(400, "分类编码不能为空");
        }
        if (!StringUtils.hasText(category.getCategoryName())) {
            throw new BusinessException(400, "分类名称不能为空");
        }
        if (category.getCategoryCode().length() > 50 || category.getCategoryName().length() > 100) {
            throw new BusinessException(400, "分类编码或名称过长");
        }
        if (category.getStatus() != null && category.getStatus() != 0 && category.getStatus() != 1) {
            throw new BusinessException(400, "分类状态只能为启用或停用");
        }
    }

    private void checkCodeUnique(String code, Long excludeId) {
        var wrapper = Wrappers.<BookCategory>lambdaQuery().eq(BookCategory::getCategoryCode, code);
        if (excludeId != null) {
            wrapper.ne(BookCategory::getCategoryId, excludeId);
        }
        Long count = bookCategoryMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(400, "分类编码已存在");
        }
    }
}
