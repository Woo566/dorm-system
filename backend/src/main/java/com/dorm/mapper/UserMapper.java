package com.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dorm.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 * <p>
 * 继承 BaseMapper 直接获得对 sys_user 表的单表 CRUD 能力，当前无需自定义 SQL。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}

