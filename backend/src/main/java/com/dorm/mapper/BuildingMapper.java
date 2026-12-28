package com.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dorm.entity.Building;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宿舍楼Mapper接口
 * <p>
 * 继承 BaseMapper 直接获得对 building 表的单表 CRUD 能力。
 */
@Mapper
public interface BuildingMapper extends BaseMapper<Building> {
}

