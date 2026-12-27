package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.Building;
import com.dorm.entity.Notice;
import com.dorm.entity.Room;
import com.dorm.entity.Student;
import com.dorm.service.BuildingService;
import com.dorm.service.NoticeService;
import com.dorm.service.RoomService;
import com.dorm.service.StudentPortalService;
import com.dorm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端门户控制器
 */
@RestController
@RequestMapping("/student-portal")
public class StudentPortalController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private BuildingService buildingService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private StudentPortalService studentPortalService;

    @Autowired
    private NoticeService noticeService;

    /**
     * 校验当前令牌必须是学生身份
     */
    private void checkStudentRole(String role) {
        if (!"student".equals(role)) {
            throw new RuntimeException("当前入口仅对学生开放");
        }
    }

    /**
     * 当前登录学生信息
     */
    @GetMapping("/info")
    public Result<Student> info(@RequestAttribute("userId") Long studentId,
                                @RequestAttribute("role") String role) {
        checkStudentRole(role);
        return Result.success(studentService.getById(studentId));
    }

    /**
     * 楼栋列表（仅返回与当前学生性别一致的楼栋，男生看不到女生宿舍）
     */
    @GetMapping("/buildings")
    public Result<List<Building>> buildings(@RequestAttribute("userId") Long studentId,
                                            @RequestAttribute("role") String role) {
        checkStudentRole(role);
        Student student = studentService.getById(studentId);
        List<Building> all = buildingService.list();
        if (student == null || student.getGender() == null) {
            return Result.success(all);
        }
        all.removeIf(b -> b.getType() != null
                && ((b.getType().contains("男") && "女".equals(student.getGender()))
                    || (b.getType().contains("女") && "男".equals(student.getGender()))));
        return Result.success(all);
    }

    /**
     * 可选房间列表（仅正常状态且仍有剩余床位的房间）
     */
    @GetMapping("/rooms")
    public Result<List<Room>> rooms(@RequestAttribute("role") String userRole,
                                    @RequestParam(required = false) Long buildingId) {
        checkStudentRole(userRole);
        List<Room> rooms = roomService.lambdaQuery()
                .eq(buildingId != null, Room::getBuildingId, buildingId)
                .eq(Room::getStatus, "正常")
                .gt(Room::getAvailableBeds, 0)
                .orderByAsc(Room::getFloor)
                .orderByAsc(Room::getRoomNo)
                .list();
        return Result.success(rooms);
    }

    /**
     * 房间详情及已占用床位号
     */
    @GetMapping("/rooms/{id}")
    public Result<Map<String, Object>> roomDetail(@RequestAttribute("role") String role,
                                                  @PathVariable Long id) {
        checkStudentRole(role);
        Map<String, Object> data = new HashMap<>();
        data.put("room", roomService.getById(id));
        data.put("occupiedBeds", studentPortalService.listOccupiedBeds(id));
        return Result.success(data);
    }

    /**
     * 选择/更换床位
     */
    @PostMapping("/select-bed")
    public Result<String> selectBed(@RequestAttribute("userId") Long studentId,
                                    @RequestAttribute("role") String role,
                                    @RequestBody Map<String, Object> body) {
        checkStudentRole(role);
        Long roomId = Long.valueOf(body.get("roomId").toString());
        Integer bedNo = Integer.valueOf(body.get("bedNo").toString());
        studentPortalService.selectBed(studentId, roomId, bedNo);
        return Result.success("床位选择成功");
    }

    /**
     * 修改登录密码
     */
    @PostMapping("/password")
    public Result<String> changePassword(@RequestAttribute("userId") Long studentId,
                                         @RequestAttribute("role") String role,
                                         @RequestBody Map<String, String> body) {
        checkStudentRole(role);
        studentService.changePassword(studentId, body.get("oldPassword"), body.get("newPassword"));
        return Result.success("密码修改成功");
    }

    /**
     * 已发布公告列表（学生只能看到已发布的公告）
     */
    @GetMapping("/notices")
    public Result<List<Notice>> notices(@RequestAttribute("role") String role) {
        checkStudentRole(role);
        List<Notice> list = noticeService.lambdaQuery()
                .eq(Notice::getStatus, 1)
                .orderByDesc(Notice::getCreateTime)
                .list();
        return Result.success(list);
    }

    /**
     * 公告详情（仅已发布可查看，同时累加浏览次数）
     */
    @GetMapping("/notices/{id}")
    public Result<Notice> noticeDetail(@RequestAttribute("role") String role,
                                       @PathVariable Long id) {
        checkStudentRole(role);
        Notice notice = noticeService.getById(id);
        if (notice == null || notice.getStatus() == null || notice.getStatus() != 1) {
            throw new RuntimeException("公告不存在或尚未发布");
        }
        notice.setViewCount(notice.getViewCount() == null ? 1 : notice.getViewCount() + 1);
        noticeService.updateById(notice);
        return Result.success(notice);
    }
}
