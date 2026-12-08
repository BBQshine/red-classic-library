package com.example.redclassic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.common.PageResult;
import com.example.redclassic.dto.BookQueryDTO;
import com.example.redclassic.entity.BookInfo;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.BookInfoMapper;
import com.example.redclassic.service.BookInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 图书业务实现。
 *
 * <p>本类承担三件事：条件拼接、业务校验、默认值补全。
 * Controller 不直接操作 Mapper，便于后续增加借阅校验、操作日志等逻辑。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookInfoServiceImpl implements BookInfoService {

    private final BookInfoMapper bookInfoMapper;

    /**
     * 分页条件查询。
     *
     * <p>动态条件使用 MyBatis-Plus 的 LambdaQueryWrapper：只有当参数有值时才拼接
     * 对应 SQL，既避免手写大量 if 判断，也避免 SQL 注入。</p>
     */
    @Override
    public PageResult<BookInfo> page(BookQueryDTO query) {
        Page<BookInfo> page = new Page<>(query.getPageNum(), query.getPageSize());

        String title = trimToNull(query.getTitle());
        String author = trimToNull(query.getAuthor());

        LambdaQueryWrapper<BookInfo> wrapper = Wrappers.<BookInfo>lambdaQuery()
                // 书名模糊查询，例如“红”可以匹配“红岩”“红旗谱”
                .like(title != null, BookInfo::getTitle, title)
                // 作者模糊查询，例如“杨”可以匹配“杨沫”“杨益言”
                .like(author != null, BookInfo::getAuthor, author)
                // 分类精确匹配
                .eq(query.getCategoryId() != null, BookInfo::getCategoryId, query.getCategoryId())
                // 红色经典标识精确匹配：1 只查红色经典，0 只查非红色经典
                .eq(query.getIsRedClassic() != null, BookInfo::getIsRedClassic, query.getIsRedClassic())
                // 新入库的图书优先展示，同一时间按主键倒序保证分页稳定
                .orderByDesc(BookInfo::getCreatedAt)
                .orderByDesc(BookInfo::getBookId);

        IPage<BookInfo> result = bookInfoMapper.selectPage(page, wrapper);
        log.debug("图书分页查询：pageNum={}, pageSize={}, total={}",
                result.getCurrent(), result.getSize(), result.getTotal());
        return PageResult.of(result);
    }

    /**
     * 查询图书详情，不存在时抛出 404 业务异常。
     */
    @Override
    public BookInfo getById(Long bookId) {
        if (bookId == null) {
            throw new BusinessException(400, "图书 ID 不能为空");
        }
        BookInfo bookInfo = bookInfoMapper.selectById(bookId);
        if (bookInfo == null) {
            throw new BusinessException(404, "图书不存在或已被删除");
        }
        return bookInfo;
    }

    /**
     * 新增图书。
     *
     * <p>先校验 ISBN 唯一性，再补全默认值，最后插入并重新查询，
     * 这样返回给前端的对象包含数据库生成的创建时间等字段。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BookInfo create(BookInfo bookInfo) {
        normalize(bookInfo);
        checkIsbnUnique(bookInfo.getIsbn(), null);
        applyCreateDefaults(bookInfo);

        // 主键、创建时间、更新时间交给数据库生成，防止前端伪造
        bookInfo.setBookId(null);
        bookInfo.setCreatedAt(null);
        bookInfo.setUpdatedAt(null);

        bookInfoMapper.insert(bookInfo);
        log.info("新增图书成功：bookId={}, isbn={}, title={}",
                bookInfo.getBookId(), bookInfo.getIsbn(), bookInfo.getTitle());
        return bookInfoMapper.selectById(bookInfo.getBookId());
    }

    /**
     * 修改图书。
     *
     * <p>采用 PUT 语义做整体更新：请求中未传的字段保留数据库原值，
     * 避免前端只改一个字段时把其他字段清空。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BookInfo update(Long bookId, BookInfo bookInfo) {
        BookInfo existing = getById(bookId);
        normalize(bookInfo);
        mergeRequiredFields(bookInfo, existing, bookId);
        applyUpdateDefaults(bookInfo, existing);
        validateUpdateFields(bookInfo);
        validateCopies(bookInfo);

        bookInfo.setBookId(bookId);
        bookInfo.setCreatedAt(existing.getCreatedAt());
        // 更新时间由数据库 ON UPDATE CURRENT_TIMESTAMP 自动维护
        bookInfo.setUpdatedAt(null);

        int rows = bookInfoMapper.updateById(bookInfo);
        if (rows == 0) {
            throw new BusinessException(404, "图书不存在或已被删除");
        }
        log.info("修改图书成功：bookId={}, title={}", bookId, bookInfo.getTitle());
        return getById(bookId);
    }

    /**
     * 删除图书。
     *
     * <p>当前采用物理删除。若后续需要保留历史借阅记录，可改为逻辑删除，
     * 并在 book_info 表增加 deleted 字段。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long bookId) {
        int rows = bookInfoMapper.deleteById(bookId);
        if (rows == 0) {
            throw new BusinessException(404, "图书不存在或已被删除");
        }
        log.info("删除图书成功：bookId={}", bookId);
    }

    /**
     * 去掉字符串首尾空格，避免“ 红岩 ”这样的输入影响模糊查询和唯一性判断。
     */
    private void normalize(BookInfo bookInfo) {
        if (bookInfo == null) {
            throw new BusinessException(400, "图书信息不能为空");
        }
        bookInfo.setIsbn(trimToNull(bookInfo.getIsbn()));
        bookInfo.setTitle(trimToNull(bookInfo.getTitle()));
        bookInfo.setAuthor(trimToNull(bookInfo.getAuthor()));
        bookInfo.setPublisher(trimToNull(bookInfo.getPublisher()));
        bookInfo.setRedTheme(trimToNull(bookInfo.getRedTheme()));
        bookInfo.setCoverUrl(trimToNull(bookInfo.getCoverUrl()));
        bookInfo.setLocation(trimToNull(bookInfo.getLocation()));
    }

    /**
     * 修改时合并必填字段：请求未传的字段沿用数据库原值。
     *
     * <p>PUT 接口不做 @Valid 全量校验，因此 ISBN、书名、作者、分类这些必填项
     * 需要在这里单独合并和校验，既支持“只改价格”这类局部更新，
     * 又不会把缺失字段写成 null。</p>
     */
    private void mergeRequiredFields(BookInfo bookInfo, BookInfo existing, Long bookId) {
        String isbn = trimToNull(bookInfo.getIsbn());
        if (isbn == null) {
            bookInfo.setIsbn(existing.getIsbn());
        } else {
            bookInfo.setIsbn(isbn);
            checkIsbnUnique(isbn, bookId);
        }

        String title = trimToNull(bookInfo.getTitle());
        bookInfo.setTitle(title == null ? existing.getTitle() : title);

        String author = trimToNull(bookInfo.getAuthor());
        bookInfo.setAuthor(author == null ? existing.getAuthor() : author);

        if (bookInfo.getCategoryId() == null) {
            bookInfo.setCategoryId(existing.getCategoryId());
        }
    }

    /**
     * 修改时对可选的数值字段做边界校验。
     */
    private void validateUpdateFields(BookInfo bookInfo) {
        if (bookInfo.getPrice() != null && bookInfo.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(400, "定价不能为负数");
        }
        if (bookInfo.getStatus() != null && bookInfo.getStatus() != 0 && bookInfo.getStatus() != 1) {
            throw new BusinessException(400, "状态只能为 0（下架）或 1（上架）");
        }
        if (bookInfo.getIsRedClassic() != null
                && bookInfo.getIsRedClassic() != 0
                && bookInfo.getIsRedClassic() != 1) {
            throw new BusinessException(400, "红色经典标识只能为 0 或 1");
        }
    }

    /**
     * 新增时的默认值：定价 0、馆藏 0、可借册数等于馆藏总数、上架、非红色经典。
     */
    private void applyCreateDefaults(BookInfo bookInfo) {
        if (bookInfo.getPrice() == null) {
            bookInfo.setPrice(BigDecimal.ZERO);
        }
        if (bookInfo.getTotalCopies() == null) {
            bookInfo.setTotalCopies(0);
        }
        if (bookInfo.getAvailableCopies() == null) {
            bookInfo.setAvailableCopies(bookInfo.getTotalCopies());
        }
        if (bookInfo.getIsRedClassic() == null) {
            bookInfo.setIsRedClassic(0);
        }
        if (bookInfo.getStatus() == null) {
            bookInfo.setStatus(1);
        }
        validateCopies(bookInfo);
    }

    /**
     * 修改时的默认值：未传字段沿用数据库原值，避免 PUT 请求把字段置空。
     */
    private void applyUpdateDefaults(BookInfo bookInfo, BookInfo existing) {
        if (bookInfo.getPrice() == null) {
            bookInfo.setPrice(existing.getPrice());
        }
        if (bookInfo.getTotalCopies() == null) {
            bookInfo.setTotalCopies(existing.getTotalCopies());
        }
        if (bookInfo.getAvailableCopies() == null) {
            bookInfo.setAvailableCopies(existing.getAvailableCopies());
        }
        if (bookInfo.getIsRedClassic() == null) {
            bookInfo.setIsRedClassic(existing.getIsRedClassic());
        }
        if (bookInfo.getStatus() == null) {
            bookInfo.setStatus(existing.getStatus());
        }
    }

    /**
     * 校验馆藏数量关系：可借册数不能超过馆藏总册数。
     */
    private void validateCopies(BookInfo bookInfo) {
        int total = bookInfo.getTotalCopies() == null ? 0 : bookInfo.getTotalCopies();
        int available = bookInfo.getAvailableCopies() == null ? 0 : bookInfo.getAvailableCopies();
        if (total < 0 || available < 0) {
            throw new BusinessException(400, "馆藏数量和可借数量不能为负数");
        }
        if (available > total) {
            throw new BusinessException(400, "可借册数不能大于馆藏总册数");
        }
    }

    /**
     * 校验 ISBN 唯一性。
     *
     * @param isbn      待校验的 ISBN
     * @param excludeId 修改时排除当前图书自身；新增时传 null
     */
    private void checkIsbnUnique(String isbn, Long excludeId) {
        if (!StringUtils.hasText(isbn)) {
            throw new BusinessException(400, "ISBN 不能为空");
        }
        LambdaQueryWrapper<BookInfo> wrapper = Wrappers.<BookInfo>lambdaQuery()
                .eq(BookInfo::getIsbn, isbn);
        if (excludeId != null) {
            wrapper.ne(BookInfo::getBookId, excludeId);
        }
        Long count = bookInfoMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(400, "ISBN 已存在，请勿重复录入");
        }
    }

    /**
     * 把空白字符串转换为 null，便于 Wrapper 用 hasText 判断是否拼接条件。
     */
    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    @Override
    public long countAll() {
        Long count = bookInfoMapper.selectCount(Wrappers.<BookInfo>lambdaQuery());
        return count == null ? 0 : count;
    }

    @Override
    public long countRedClassic() {
        Long count = bookInfoMapper.selectCount(Wrappers.<BookInfo>lambdaQuery()
                .eq(BookInfo::getIsRedClassic, 1));
        return count == null ? 0 : count;
    }

    @Override
    public long sumTotalCopies() {
        Long total = bookInfoMapper.sumTotalCopies();
        return total == null ? 0 : total;
    }

    @Override
    public long sumAvailableCopies() {
        Long available = bookInfoMapper.sumAvailableCopies();
        return available == null ? 0 : available;
    }

    @Override
    public List<BookInfo> recent(int limit) {
        int size = Math.max(1, Math.min(limit, 20));
        Page<BookInfo> page = new Page<>(1, size);
        return bookInfoMapper.selectPage(page, Wrappers.<BookInfo>lambdaQuery()
                .orderByDesc(BookInfo::getCreatedAt)
                .orderByDesc(BookInfo::getBookId)).getRecords();
    }
}
