package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.Student;

/**
 * 学生服务接口
 */
public interface StudentService extends IService<Student> {
    /**
     * 分页查询
     */
    Page<Student> pageQuery(Integer pageNum, Integer pageSize, String studentNo, String name, String className);

    /**
     * 学生登录，返回JWT令牌
     */
    String login(String studentNo, String password);

    /**
     * 按学号查询学生
     */
    Student getByStudentNo(String studentNo);

    /**
     * 修改学生登录密码
     */
    void changePassword(Long studentId, String oldPassword, String newPassword);
}

