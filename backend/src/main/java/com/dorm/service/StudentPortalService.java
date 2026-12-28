package com.dorm.service;

import com.dorm.entity.Building;
import com.dorm.entity.Room;

import java.util.List;
import java.util.Map;

/**
 * 学生端门户服务接口
 * <p>
 * 封装学生自助选房需要的业务能力：按性别过滤楼栋、查询可选房间与床位占用情况，
 * 以及并发安全的选床位操作。
 */
public interface StudentPortalService {

    /**
     * 选择/更换宿舍床位（事务化，保证床位数据一致）
     *
     * @param studentId 学生ID
     * @param roomId    目标房间ID
     * @param bedNo     目标床位号
     * @throws RuntimeException 学生/房间不存在、房间维修中、床位非法、性别不符、床位已满或已被占用
     */
    void selectBed(Long studentId, Long roomId, Integer bedNo);

    /**
     * 查询某房间已被占用的床位号列表
     *
     * @return 已占用的床位号，用于前端渲染可选床位
     */
    List<Integer> listOccupiedBeds(Long roomId);

    /**
     * 当前学生可选的楼栋列表（按性别过滤）
     *
     * @return 与学生性别一致的楼栋；学生信息缺失时返回全部
     */
    List<Building> listBuildingsForStudent(Long studentId);

    /**
     * 可选房间列表（状态正常且仍有剩余床位）
     *
     * @param buildingId 为 null 时查询所有楼栋
     */
    List<Room> listAvailableRooms(Long buildingId);

    /**
     * 房间详情及已占用床位号
     *
     * @return 含 room 与 occupiedBeds 两个键的 Map
     */
    Map<String, Object> roomDetail(Long roomId);
}
