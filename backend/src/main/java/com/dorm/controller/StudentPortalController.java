package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.Building;
import com.dorm.entity.Notice;
import com.dorm.entity.Room;
import com.dorm.entity.Student;
import com.dorm.service.NoticeService;
import com.dorm.service.StudentPortalService;
import com.dorm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 学生端门户控制器（角色校验由 JwtInterceptor 统一完成）
 * <p>
 * 路径前缀 /student-portal，仅角色为 student 的令牌可访问；
 * 所有接口通过请求属性 userId 取当前登录学生，避免前端伪造学生身份。
 */
@RestController
@RequestMapping("/student-portal")
public class StudentPortalController {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentPortalService studentPortalService;

    @Autowired
    private NoticeService noticeService;

    /**
     * 当前登录学生信息
     */
    @GetMapping("/info")
    public Result<Student> info(@RequestAttribute("userId") Long studentId) {
        return Result.success(studentService.getById(studentId));
    }

    /**
     * 楼栋列表（仅返回与当前学生性别一致的楼栋）
     */
    @GetMapping("/buildings")
    public Result<List<Building>> buildings(@RequestAttribute("userId") Long studentId) {
        return Result.success(studentPortalService.listBuildingsForStudent(studentId));
    }

    /**
     * 可选房间列表（仅正常状态且仍有剩余床位的房间）
     */
    @GetMapping("/rooms")
    public Result<List<Room>> rooms(@RequestParam(required = false) Long buildingId) {
        return Result.success(studentPortalService.listAvailableRooms(buildingId));
    }

    /**
     * 房间详情及已占用床位号
     */
    @GetMapping("/rooms/{id}")
    public Result<Map<String, Object>> roomDetail(@PathVariable Long id) {
        return Result.success(studentPortalService.roomDetail(id));
    }

    /**
     * 选择/更换床位
     */
    @PostMapping("/select-bed")
    public Result<String> selectBed(@RequestAttribute("userId") Long studentId,
                                    @RequestBody Map<String, Object> body) {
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
                                         @RequestBody Map<String, String> body) {
        studentService.changePassword(studentId, body.get("oldPassword"), body.get("newPassword"));
        return Result.success("密码修改成功");
    }

    /**
     * 已发布公告列表
     */
    @GetMapping("/notices")
    public Result<List<Notice>> notices() {
        return Result.success(noticeService.listPublished());
    }

    /**
     * 公告详情（仅已发布可查看，同时累加浏览次数）
     */
    @GetMapping("/notices/{id}")
    public Result<Notice> noticeDetail(@PathVariable Long id) {
        return Result.success(noticeService.getPublishedDetail(id));
    }
}
