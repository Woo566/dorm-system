package com.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.dorm.entity.Building;
import com.dorm.entity.Room;
import com.dorm.entity.Student;
import com.dorm.service.BuildingService;
import com.dorm.service.RoomService;
import com.dorm.service.StudentPortalService;
import com.dorm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学生端门户服务实现
 * <p>
 * 实现学生自助选床位的完整流程（校验 → 释放旧床位 → 扣减新床位 → 绑定学生），
 * 并在楼栋查询中按学生性别做过滤。
 */
@Service
public class StudentPortalServiceImpl implements StudentPortalService {

    @Autowired
    private StudentService studentService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private BuildingService buildingService;

    /**
     * 选床位整体放在一个事务内：释放旧床位、扣减新床位、绑定学生床位，任一步失败全部回滚
     * <p>
     * 事务开始前先完成学生、房间、床位号与性别的合法性校验。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void selectBed(Long studentId, Long roomId, Integer bedNo) {
        Student student = studentService.getById(studentId);
        if (student == null) {
            throw new RuntimeException("学生信息不存在，请重新登录");
        }

        Room targetRoom = roomService.getById(roomId);
        if (targetRoom == null) {
            throw new RuntimeException("所选房间不存在");
        }
        // 维修中的房间不开放选房
        if (!"正常".equals(targetRoom.getStatus())) {
            throw new RuntimeException("该房间维修中，暂不可选");
        }
        // 床位号必须落在 1 ~ 床位总数 区间内
        if (bedNo == null || bedNo < 1 || bedNo > targetRoom.getBedCount()) {
            throw new RuntimeException("床位号不合法");
        }

        // 性别校验：楼栋类型（男生宿舍/女生宿舍）必须与学生性别一致
        Building building = buildingService.getById(targetRoom.getBuildingId());
        if (building != null && building.getType() != null) {
            if (building.getType().contains("男") && "女".equals(student.getGender())) {
                throw new RuntimeException("该楼栋为男生宿舍，女生不可选择");
            }
            if (building.getType().contains("女") && "男".equals(student.getGender())) {
                throw new RuntimeException("该楼栋为女生宿舍，男生不可选择");
            }
        }

        Long oldRoomId = student.getRoomId();
        if (oldRoomId != null && oldRoomId.equals(roomId) && bedNo.equals(student.getBedNo())) {
            throw new RuntimeException("该床位已是你的当前床位");
        }

        // 1. 已入住则先释放原房间床位
        if (oldRoomId != null) {
            boolean released = roomService.update(new LambdaUpdateWrapper<Room>()
                    .eq(Room::getId, oldRoomId)
                    .setSql("available_beds = available_beds + 1"));
            if (!released) {
                throw new RuntimeException("释放原床位失败，请重试");
            }
        }

        // 2. 条件扣减目标房间床位：仅当剩余床位大于0时才更新成功，防止并发超卖
        boolean occupied = roomService.update(new LambdaUpdateWrapper<Room>()
                .eq(Room::getId, roomId)
                .gt(Room::getAvailableBeds, 0)
                .setSql("available_beds = available_beds - 1"));
        if (!occupied) {
            throw new RuntimeException("该房间床位已满，请选择其他房间");
        }

        // 3. 绑定学生房间与床位号；uk_room_bed 唯一键兜底防止两人抢到同一床位
        student.setRoomId(roomId);
        student.setBedNo(bedNo);
        try {
            boolean bound = studentService.updateById(student);
            if (!bound) {
                throw new RuntimeException("床位绑定失败，请重试");
            }
        } catch (DuplicateKeyException e) {
            throw new RuntimeException("该床位已被其他同学选择，请重新选择");
        }
    }

    /**
     * 查询房间已占用床位：取该房间下所有已分配床位号的学生
     */
    @Override
    public List<Integer> listOccupiedBeds(Long roomId) {
        List<Student> students = studentService.lambdaQuery()
                .eq(Student::getRoomId, roomId)
                .isNotNull(Student::getBedNo)
                .list();
        return students.stream()
                .map(Student::getBedNo)
                .collect(Collectors.toList());
    }

    /**
     * 可选楼栋：在学生性别已知时剔除异性楼栋，性别缺失则不做过滤
     */
    @Override
    public List<Building> listBuildingsForStudent(Long studentId) {
        List<Building> all = buildingService.list();
        Student student = studentService.getById(studentId);
        if (student == null || student.getGender() == null) {
            return all;
        }
        // 男生看不到女生宿舍，女生看不到男生宿舍
        all.removeIf(b -> b.getType() != null
                && ((b.getType().contains("男") && "女".equals(student.getGender()))
                    || (b.getType().contains("女") && "男".equals(student.getGender()))));
        return all;
    }

    /**
     * 可选房间：仅状态正常且剩余床位大于 0，按楼层与房间号升序
     */
    @Override
    public List<Room> listAvailableRooms(Long buildingId) {
        return roomService.lambdaQuery()
                .eq(buildingId != null, Room::getBuildingId, buildingId)
                .eq(Room::getStatus, "正常")
                .gt(Room::getAvailableBeds, 0)
                .orderByAsc(Room::getFloor)
                .orderByAsc(Room::getRoomNo)
                .list();
    }

    /**
     * 房间详情：同时返回房间信息与已占用床位号，供前端渲染床位图
     */
    @Override
    public Map<String, Object> roomDetail(Long roomId) {
        Map<String, Object> data = new HashMap<>();
        data.put("room", roomService.getById(roomId));
        data.put("occupiedBeds", listOccupiedBeds(roomId));
        return data;
    }
}
