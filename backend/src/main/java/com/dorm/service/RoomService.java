package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.Room;

import java.util.List;

/**
 * 房间服务接口
 * <p>
 * 除通用 CRUD 外，重点维护 room.available_beds（剩余床位）这一冗余字段的准确性。
 */
public interface RoomService extends IService<Room> {
    /**
     * 分页查询
     *
     * @param buildingId 楼栋ID（精确匹配，可为空）
     * @param roomNo     房间号（模糊匹配，可为空）
     */
    Page<Room> pageQuery(Integer pageNum, Integer pageSize, Long buildingId, String roomNo);

    /**
     * 新增房间（剩余床位按床位总数计算）
     */
    void saveRoom(Room room);

    /**
     * 修改房间（剩余床位按实际入住人数重新计算）
     *
     * @throws RuntimeException 房间ID为空，或床位总数小于已入住人数
     */
    void updateRoom(Room room);

    /**
     * 查询房间列表（可按楼栋过滤）
     *
     * @param buildingId 为 null 时返回全部房间
     */
    List<Room> listRooms(Long buildingId);
}
