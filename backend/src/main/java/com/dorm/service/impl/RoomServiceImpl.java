package com.dorm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dorm.entity.Room;
import com.dorm.entity.Student;
import com.dorm.mapper.RoomMapper;
import com.dorm.service.RoomService;
import com.dorm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 房间服务实现类
 * <p>
 * 负责房间的检索与剩余床位的重算：新增时按床位总数初始化，修改时按实际入住学生数修正。
 */
@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements RoomService {

    @Autowired
    private StudentService studentService;

    /**
     * 分页查询：按楼栋、房间号过滤，结果按楼栋-楼层-房间号升序排列
     */
    @Override
    public Page<Room> pageQuery(Integer pageNum, Integer pageSize, Long buildingId, String roomNo) {
        Page<Room> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        
        // 查询条件按需拼接，参数为空时不参与过滤
        if (buildingId != null) {
            wrapper.eq(Room::getBuildingId, buildingId);
        }
        if (roomNo != null && !roomNo.isEmpty()) {
            wrapper.like(Room::getRoomNo, roomNo);
        }
        
        // 按楼栋、楼层、房间号排序，便于前台按物理位置浏览
        wrapper.orderByAsc(Room::getBuildingId, Room::getFloor, Room::getRoomNo);
        return page(page, wrapper);
    }

    /**
     * 新增房间：床位总数默认 4，剩余床位直接等于床位总数
     */
    @Override
    public void saveRoom(Room room) {
        if (room.getBedCount() == null) {
            room.setBedCount(4);
        }
        // 新房间暂无学生入住，剩余床位等于床位总数
        room.setId(null);
        room.setAvailableBeds(room.getBedCount());
        save(room);
    }

    /**
     * 修改房间：忽略前端传入的剩余床位，按实际入住人数重新计算
     */
    @Override
    public void updateRoom(Room room) {
        if (room.getId() == null) {
            throw new RuntimeException("房间ID不能为空");
        }
        // 剩余床位不接受前端值，按实际入住学生数重新计算
        long occupied = studentService.count(new LambdaQueryWrapper<Student>()
                .eq(Student::getRoomId, room.getId()));
        if (room.getBedCount() == null || room.getBedCount() < occupied) {
            throw new RuntimeException("床位总数不能小于当前已入住人数（" + occupied + " 人）");
        }
        room.setAvailableBeds(room.getBedCount() - (int) occupied);
        updateById(room);
    }

    /**
     * 房间列表：buildingId 为空时返回全部，否则只返回该楼栋下的房间
     */
    @Override
    public List<Room> listRooms(Long buildingId) {
        if (buildingId == null) {
            return list();
        }
        return lambdaQuery().eq(Room::getBuildingId, buildingId).list();
    }
}
