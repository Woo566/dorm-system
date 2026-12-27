package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.Building;

/**
 * 宿舍楼服务接口
 */
public interface BuildingService extends IService<Building> {
    /**
     * 分页查询
     */
    Page<Building> pageQuery(Integer pageNum, Integer pageSize, String buildingNo, String buildingName);
}

