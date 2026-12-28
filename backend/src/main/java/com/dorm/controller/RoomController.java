package com.dorm.controller;

import com.dorm.common.PageResult;
import com.dorm.common.Result;
import com.dorm.entity.Room;
import com.dorm.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 房间控制器
 * <p>
 * 提供房间的分页查询、详情、增删改与按楼栋列表接口，路径前缀 /room。
 */
@RestController
@RequestMapping("/room")
public class RoomController {

    @Autowired
    private RoomService roomService;

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<PageResult<Room>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) String roomNo) {
        return Result.success(PageResult.of(roomService.pageQuery(pageNum, pageSize, buildingId, roomNo)));
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<Room> getById(@PathVariable Long id) {
        return Result.success(roomService.getById(id));
    }

    /**
     * 新增
     */
    @PostMapping
    public Result<String> add(@RequestBody Room room) {
        roomService.saveRoom(room);
        return Result.success("添加成功");
    }

    /**
     * 修改
     */
    @PutMapping
    public Result<String> update(@RequestBody Room room) {
        roomService.updateRoom(room);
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
        return Result.success(roomService.listRooms(buildingId));
    }
}
