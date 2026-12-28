package com.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dorm.entity.Notice;
import com.dorm.mapper.NoticeMapper;
import com.dorm.service.NoticeService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告服务实现类
 * <p>
 * 管理端与学生端共用同一张表，通过 status 字段隔离草稿与已发布内容，
 * 详情查询时统一调用 increaseViewCount 累加浏览量。
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    /**
     * 分页查询：标题模糊匹配，类型与状态精确匹配，按创建时间倒序
     */
    @Override
    public Page<Notice> pageQuery(Integer pageNum, Integer pageSize, String title, String type, Integer status) {
        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        
        // 查询条件按需拼接，参数为空时不参与过滤
        if (title != null && !title.isEmpty()) {
            wrapper.like(Notice::getTitle, title);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Notice::getType, type);
        }
        if (status != null) {
            wrapper.eq(Notice::getStatus, status);
        }
        
        // 最新发布的公告排在前面
        wrapper.orderByDesc(Notice::getCreateTime);
        return page(page, wrapper);
    }

    /**
     * 管理端详情：不限制状态，查询到即累加浏览量
     */
    @Override
    public Notice getDetail(Long id) {
        Notice notice = getById(id);
        if (notice != null) {
            increaseViewCount(notice);
        }
        return notice;
    }

    /**
     * 新增公告：绑定发布人并清零浏览量（草稿状态由前端传入）
     */
    @Override
    public void saveNotice(Notice notice, Long publisherId) {
        notice.setPublisherId(publisherId);
        notice.setViewCount(0);
        save(notice);
    }

    /**
     * 发布公告：仅把状态改为 1（已发布），其余字段保持不变
     */
    @Override
    public void publish(Long id) {
        Notice notice = getById(id);
        if (notice == null) {
            throw new RuntimeException("公告不存在");
        }
        notice.setStatus(1);
        updateById(notice);
    }

    /**
     * 学生端列表：只返回已发布公告，按创建时间倒序
     */
    @Override
    public List<Notice> listPublished() {
        return lambdaQuery()
                .eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getCreateTime)
                .list();
    }

    /**
     * 学生端详情：未发布或已删除的公告一律视为不存在
     */
    @Override
    public Notice getPublishedDetail(Long id) {
        Notice notice = getById(id);
        if (notice == null || notice.getStatus() == null || notice.getStatus() != 1) {
            throw new RuntimeException("公告不存在或尚未发布");
        }
        increaseViewCount(notice);
        return notice;
    }

    /**
     * 浏览次数加一（浏览量可能为 null，视为 0 起算）
     */
    private void increaseViewCount(Notice notice) {
        notice.setViewCount(notice.getViewCount() == null ? 1 : notice.getViewCount() + 1);
        updateById(notice);
    }
}
