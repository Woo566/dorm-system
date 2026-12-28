package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.Notice;

import java.util.List;

/**
 * 公告服务接口
 * <p>
 * 管理端可查看草稿与已发布公告，学生端只能读取已发布公告；详情查询会累加浏览次数。
 */
public interface NoticeService extends IService<Notice> {
    /**
     * 分页查询
     *
     * @param title  标题（模糊匹配，可为空）
     * @param type   公告类型（精确匹配，可为空）
     * @param status 状态 0-草稿 1-已发布（可为空）
     */
    Page<Notice> pageQuery(Integer pageNum, Integer pageSize, String title, String type, Integer status);

    /**
     * 管理端公告详情（累加浏览次数）
     *
     * @return 公告；不存在时返回 null
     */
    Notice getDetail(Long id);

    /**
     * 新增公告：记录发布人，浏览次数初始化为 0
     */
    void saveNotice(Notice notice, Long publisherId);

    /**
     * 发布公告（状态置为已发布）
     *
     * @throws RuntimeException 公告不存在
     */
    void publish(Long id);

    /**
     * 已发布公告列表（学生端），按创建时间倒序
     */
    List<Notice> listPublished();

    /**
     * 已发布公告详情（学生端，累加浏览次数）
     *
     * @throws RuntimeException 公告不存在或尚未发布
     */
    Notice getPublishedDetail(Long id);
}
