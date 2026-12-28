package com.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dorm.entity.Notice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 公告Mapper接口
 * <p>
 * 继承 BaseMapper 直接获得对 notice 表的单表 CRUD 能力。
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {
}

