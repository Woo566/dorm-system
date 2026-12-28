package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.Student;
import com.dorm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 学生端认证控制器
 * <p>
 * 处理学生以学号 + 密码登录并签发学生令牌，路径前缀 /student-auth，登录接口免鉴权。
 */
@RestController
@RequestMapping("/student-auth")
public class StudentAuthController {

    @Autowired
    private StudentService studentService;

    /**
     * 学生登录（使用学号 + 密码）
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String studentNo = params.get("studentNo");
        String password = params.get("password");

        String token = studentService.login(studentNo, password);
        Student student = studentService.getByStudentNo(studentNo);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("student", student);

        return Result.success(data);
    }

    /**
     * 退出登录（令牌由前端清除，服务端仅返回成功）
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success("退出成功");
    }
}
