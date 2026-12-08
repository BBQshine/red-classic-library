package com.example.redclassic.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.common.PageResult;
import com.example.redclassic.dto.ReaderQueryDTO;
import com.example.redclassic.entity.BorrowRecord;
import com.example.redclassic.entity.User;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.BorrowRecordMapper;
import com.example.redclassic.mapper.UserMapper;
import com.example.redclassic.vo.ReaderView;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 读者管理业务。
 *
 * <p>只管理 user_type = 3 的学生读者。停用账号前会检查是否存在未归还记录，
 * 防止出现“账号已停用但书还在外面”的情况。</p>
 */
@Service
@RequiredArgsConstructor
public class ReaderService {

    private final UserMapper userMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<ReaderView> page(ReaderQueryDTO query) {
        Page<User> page = new Page<>(query.getPageNum(), query.getPageSize());
        String keyword = StringUtils.hasText(query.getKeyword()) ? query.getKeyword().trim() : null;
        var wrapper = Wrappers.<User>lambdaQuery()
                .eq(User::getUserType, 3)
                .eq(query.getStatus() != null, User::getStatus, query.getStatus())
                .and(keyword != null, w -> w.like(User::getRealName, keyword)
                        .or().like(User::getUsername, keyword)
                        .or().like(User::getReaderNo, keyword))
                .orderByDesc(User::getUserId);
        IPage<User> result = userMapper.selectPage(page, wrapper);

        Page<ReaderView> viewPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        viewPage.setRecords(result.getRecords().stream().map(this::toView).toList());
        return PageResult.of(viewPage);
    }

    /**
     * 启用/停用读者账号。
     */
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long userId, Long operatorId) {
        User user = requireStudent(userId);
        int target = user.getStatus() != null && user.getStatus() == 1 ? 0 : 1;
        if (target == 0) {
            Long active = borrowRecordMapper.selectCount(Wrappers.<BorrowRecord>lambdaQuery()
                    .eq(BorrowRecord::getReaderId, userId)
                    .in(BorrowRecord::getStatus, 1, 2, 4));
            if (active != null && active > 0) {
                throw new BusinessException(400, "该读者还有未归还图书，不能停用账号");
            }
        }
        User update = new User();
        update.setUserId(userId);
        update.setStatus(target);
        userMapper.updateById(update);
    }

    /**
     * 重置读者密码为 123456，适用于学生忘记密码的课程演示场景。
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId, Long operatorId) {
        requireStudent(userId);
        User update = new User();
        update.setUserId(userId);
        update.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(update);
    }

    public List<User> listActiveStudents() {
        return userMapper.selectList(Wrappers.<User>lambdaQuery()
                .eq(User::getUserType, 3)
                .eq(User::getStatus, 1)
                .orderByAsc(User::getReaderNo)
                .orderByAsc(User::getUserId));
    }

    private User requireStudent(Long userId) {
        User user = userId == null ? null : userMapper.selectById(userId);
        if (user == null || user.getUserType() == null || user.getUserType() != 3) {
            throw new BusinessException(404, "读者不存在");
        }
        return user;
    }

    private ReaderView toView(User user) {
        ReaderView view = new ReaderView();
        view.setUserId(user.getUserId());
        view.setUsername(user.getUsername());
        view.setRealName(user.getRealName());
        view.setReaderNo(user.getReaderNo());
        view.setCollege(user.getCollege());
        view.setMajor(user.getMajor());
        view.setClassName(user.getClassName());
        view.setPhone(user.getPhone());
        view.setCreditScore(user.getCreditScore());
        view.setStatus(user.getStatus());
        view.setCreatedAt(user.getCreatedAt());
        view.setActiveBorrowCount(count(user.getUserId(), true));
        view.setTotalBorrowCount(count(user.getUserId(), false));
        return view;
    }

    private long count(Long readerId, boolean activeOnly) {
        var wrapper = Wrappers.<BorrowRecord>lambdaQuery().eq(BorrowRecord::getReaderId, readerId);
        if (activeOnly) {
            wrapper.in(BorrowRecord::getStatus, 1, 2, 4);
        }
        Long count = borrowRecordMapper.selectCount(wrapper);
        return count == null ? 0 : count;
    }
}
