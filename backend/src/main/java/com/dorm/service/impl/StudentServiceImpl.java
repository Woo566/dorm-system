package com.dorm.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dorm.entity.Student;
import com.dorm.mapper.StudentMapper;
import com.dorm.service.StudentService;
import com.dorm.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 学生服务实现类
 */
@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public String login(String studentNo, String password) {
        // 按学号查询
        Student student = getByStudentNo(studentNo);
        if (student == null) {
            throw new RuntimeException("学号或密码错误");
        }

        // 校验密码（MD5）
        String encryptedPassword = DigestUtil.md5Hex(password);
        if (!encryptedPassword.equals(student.getPassword())) {
            throw new RuntimeException("学号或密码错误");
        }

        // 校验在校状态
        if ("离校".equals(student.getStatus())) {
            throw new RuntimeException("该学生已离校，无法登录");
        }

        // 生成带 student 角色的令牌
        return jwtUtil.generateToken(student.getId(), student.getStudentNo(), "student");
    }

    @Override
    public Student getByStudentNo(String studentNo) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, studentNo);
        return getOne(wrapper);
    }

    @Override
    public Page<Student> pageQuery(Integer pageNum, Integer pageSize, String studentNo, String name, String className) {
        Page<Student> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        if (studentNo != null && !studentNo.isEmpty()) {
            wrapper.like(Student::getStudentNo, studentNo);
        }
        if (name != null && !name.isEmpty()) {
            wrapper.like(Student::getName, name);
        }
        if (className != null && !className.isEmpty()) {
            wrapper.like(Student::getClassName, className);
        }
        
        wrapper.orderByDesc(Student::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    public void changePassword(Long studentId, String oldPassword, String newPassword) {
        Student student = getById(studentId);
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }
        if (oldPassword == null || !DigestUtil.md5Hex(oldPassword).equals(student.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new RuntimeException("新密码不能少于6位");
        }
        String encrypted = DigestUtil.md5Hex(newPassword);
        if (encrypted.equals(student.getPassword())) {
            throw new RuntimeException("新密码不能与原密码相同");
        }
        Student update = new Student();
        update.setId(studentId);
        update.setPassword(encrypted);
        updateById(update);
    }
}

