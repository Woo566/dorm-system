package com.dorm.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dorm.common.PageResult;
import com.dorm.common.Result;
import com.dorm.entity.Room;
import com.dorm.entity.Student;
import com.dorm.service.RoomService;
import com.dorm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 房间控制器
 */
@RestController
@RequestMapping("/room")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @Autowired
    private StudentService studentService;

    /**
     * 按实际入住学生数计算剩余床位，管理员无法手工指定
     */
    private void recalcAvailableBeds(Room room) {
        long occupied = studentService.count(new LambdaQueryWrapper<Student>()
                .eq(Student::getRoomId, room.getId()));
        if (room.getBedCount() == null || room.getBedCount() < occupied) {
            throw new RuntimeException("床位总数不能小于当前已入住人数（" + occupied + " 人）");
        }
        room.setAvailableBeds(room.getBedCount() - (int) occupied);
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<PageResult<Room>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) String roomNo) {
        
        Page<Room> page = roomService.pageQuery(pageNum, pageSize, buildingId, roomNo);
        PageResult<Room> result = new PageResult<>(
                page.getRecords(),
                page.getTotal(),
                page.getCurrent(),
                page.getSize()
        );
        return Result.success(result);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<Room> getById(@PathVariable Long id) {
        Room room = roomService.getById(id);
        return Result.success(room);
    }

    /**
     * 新增（新房间暂无学生入住，剩余床位由后端按床位总数计算）
     */
    @PostMapping
    public Result<String> add(@RequestBody Room room) {
        if (room.getBedCount() == null) {
            room.setBedCount(4);
        }
        // 忽略前端可能传入的剩余床位，新房间无学生，剩余床位=床位总数
        room.setId(null);
        room.setAvailableBeds(room.getBedCount());
        roomService.save(room);
        return Result.success("添加成功");
    }

    /**
     * 修改（剩余床位不接受前端值，按实际入住学生数重新计算）
     */
    @PutMapping
    public Result<String> update(@RequestBody Room room) {
        if (room.getId() == null) {
            throw new RuntimeException("房间ID不能为空");
        }
        recalcAvailableBeds(room);
        roomService.updateById(room);
        return Result.success("修改成功");
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        roomService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 查询所有
     */
    @GetMapping("/list")
    public Result<List<Room>> list(@RequestParam(required = false) Long buildingId) {
        List<Room> list;
        if (buildingId != null) {
            list = roomService.lambdaQuery()
                    .eq(Room::getBuildingId, buildingId)
                    .list();
        } else {
            list = roomService.list();
        }
        return Result.success(list);
    }
}

