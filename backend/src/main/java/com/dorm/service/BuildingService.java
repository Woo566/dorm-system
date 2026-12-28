package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.Building;

/**
 * 宿舍楼服务接口
 * <p>
 * 提供宿舍楼的分页检索能力，增删改直接复用 IService 的通用方法。
 */
public interface BuildingService extends IService<Building> {
    /**
     * 分页查询
     *
     * @param buildingNo   楼栋号（模糊匹配，可为空）
     * @param buildingName 楼栋名称（模糊匹配，可为空）
     */
    Page<Building> pageQuery(Integer pageNum, Integer pageSize, String buildingNo, String buildingName);
}

