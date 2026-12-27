package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.Room;

/**
 * 房间服务接口
 */
public interface RoomService extends IService<Room> {
    /**
     * 分页查询
     */
    Page<Room> pageQuery(Integer pageNum, Integer pageSize, Long buildingId, String roomNo);
}

