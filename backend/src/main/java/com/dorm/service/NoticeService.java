package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.Notice;

/**
 * 公告服务接口
 */
public interface NoticeService extends IService<Notice> {
    /**
     * 分页查询
     */
    Page<Notice> pageQuery(Integer pageNum, Integer pageSize, String title, String type, Integer status);
}

