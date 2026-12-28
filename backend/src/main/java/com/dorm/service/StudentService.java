package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.Student;

/**
 * 学生服务接口
 * <p>
 * 负责学生登录鉴权、分页查询以及学生端登录密码的修改。
 */
public interface StudentService extends IService<Student> {
    /**
     * 分页查询
     *
     * @param studentNo 学号（模糊匹配，可为空）
     * @param name      姓名（模糊匹配，可为空）
     * @param className 班级（模糊匹配，可为空）
     */
    Page<Student> pageQuery(Integer pageNum, Integer pageSize, String studentNo, String name, String className);

    /**
     * 学生登录，返回JWT令牌
     *
     * @return 角色为 student 的 JWT 令牌
     * @throws RuntimeException 学号/密码错误或学生已离校
     */
    String login(String studentNo, String password);

    /**
     * 按学号查询学生
     *
     * @return 匹配的学生，不存在时返回 null
     */
    Student getByStudentNo(String studentNo);

    /**
     * 修改学生登录密码
     *
     * @throws RuntimeException 学生不存在、原密码错误、新密码不符合规则
     */
    void changePassword(Long studentId, String oldPassword, String newPassword);
}

