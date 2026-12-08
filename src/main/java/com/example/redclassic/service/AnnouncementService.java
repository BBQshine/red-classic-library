package com.example.redclassic.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.redclassic.common.PageResult;
import com.example.redclassic.entity.Announcement;
import com.example.redclassic.exception.BusinessException;
import com.example.redclassic.mapper.AnnouncementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 公告资讯业务。
 *
 * <p>公告有“草稿、已发布、已下线”三个状态。前台只展示已发布内容，
 * 管理端可以新建、编辑、上下线和删除。</p>
 */
@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementMapper announcementMapper;

    public PageResult<Announcement> page(String keyword, Integer type, Integer status,
                                         long pageNum, long pageSize) {
        Page<Announcement> page = new Page<>(Math.max(1, pageNum), Math.max(1, Math.min(pageSize, 50)));
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
        IPage<Announcement> result = announcementMapper.selectPage(page,
                Wrappers.<Announcement>lambdaQuery()
                        .like(kw != null, Announcement::getTitle, kw)
                        .eq(type != null, Announcement::getType, type)
                        .eq(status != null, Announcement::getStatus, status)
                        .orderByDesc(Announcement::getPublishTime)
                        .orderByDesc(Announcement::getAnnouncementId));
        return PageResult.of(result);
    }

    public List<Announcement> latestPublished(int limit) {
        Page<Announcement> page = new Page<>(1, Math.max(1, Math.min(limit, 10)));
        return announcementMapper.selectPage(page, Wrappers.<Announcement>lambdaQuery()
                .eq(Announcement::getStatus, 1)
                .orderByDesc(Announcement::getPublishTime)
                .orderByDesc(Announcement::getAnnouncementId)).getRecords();
    }

    public Announcement getById(Long id) {
        Announcement announcement = id == null ? null : announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(404, "公告不存在");
        }
        return announcement;
    }

    @Transactional(rollbackFor = Exception.class)
    public Announcement save(Announcement announcement, Long publisherId) {
        normalize(announcement);
        announcement.setAnnouncementId(null);
        announcement.setPublisherId(publisherId);
        if (announcement.getPublishTime() == null) {
            announcement.setPublishTime(LocalDateTime.now());
        }
        if (announcement.getStatus() == null) {
            announcement.setStatus(1);
        }
        announcementMapper.insert(announcement);
        return announcementMapper.selectById(announcement.getAnnouncementId());
    }

    @Transactional(rollbackFor = Exception.class)
    public Announcement update(Long id, Announcement form, Long publisherId) {
        Announcement existing = getById(id);
        normalize(form);
        form.setAnnouncementId(id);
        form.setPublisherId(existing.getPublisherId() == null ? publisherId : existing.getPublisherId());
        if (form.getPublishTime() == null) {
            form.setPublishTime(existing.getPublishTime());
        }
        if (form.getStatus() == null) {
            form.setStatus(existing.getStatus());
        }
        form.setCreatedAt(existing.getCreatedAt());
        form.setUpdatedAt(null);
        announcementMapper.updateById(form);
        return getById(id);
    }

    /**
     * 发布/下线切换：草稿或已下线 -> 已发布；已发布 -> 已下线。
     */
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id) {
        Announcement existing = getById(id);
        Announcement update = new Announcement();
        update.setAnnouncementId(id);
        update.setStatus(existing.getStatus() != null && existing.getStatus() == 1 ? 2 : 1);
        if (update.getStatus() == 1) {
            update.setPublishTime(LocalDateTime.now());
        }
        announcementMapper.updateById(update);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = announcementMapper.deleteById(id);
        if (rows == 0) {
            throw new BusinessException(404, "公告不存在");
        }
    }

    private void normalize(Announcement announcement) {
        if (announcement == null) {
            throw new BusinessException(400, "公告不能为空");
        }
        announcement.setTitle(StringUtils.hasText(announcement.getTitle()) ? announcement.getTitle().trim() : null);
        announcement.setContent(StringUtils.hasText(announcement.getContent()) ? announcement.getContent().trim() : null);
        if (!StringUtils.hasText(announcement.getTitle())) {
            throw new BusinessException(400, "公告标题不能为空");
        }
        if (!StringUtils.hasText(announcement.getContent())) {
            throw new BusinessException(400, "公告正文不能为空");
        }
        if (announcement.getType() == null || announcement.getType() < 1 || announcement.getType() > 3) {
            throw new BusinessException(400, "公告类型不合法");
        }
        if (announcement.getStatus() != null && (announcement.getStatus() < 0 || announcement.getStatus() > 2)) {
            throw new BusinessException(400, "公告状态不合法");
        }
    }
}
