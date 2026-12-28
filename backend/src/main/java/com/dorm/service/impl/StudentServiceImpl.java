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
 * <p>
 * 学生登录使用学号 + 密码，密码以 MD5 密文比对，登录成功后签发角色为 student 的令牌。
 */
@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 学生登录：校验学号、密码与在校状态，通过后签发学生令牌
     */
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

        // 校验在校状态（离校学生不允许登录）
        if ("离校".equals(student.getStatus())) {
            throw new RuntimeException("该学生已离校，无法登录");
        }

        // 生成带 student 角色的令牌
        return jwtUtil.generateToken(student.getId(), student.getStudentNo(), "student");
    }

    /**
     * 按学号精确查询（学号唯一）
     */
    @Override
    public Student getByStudentNo(String studentNo) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, studentNo);
        return getOne(wrapper);
    }

    /**
     * 分页查询：学号、姓名、班级支持模糊匹配，按创建时间倒序
     */
    @Override
    public Page<Student> pageQuery(Integer pageNum, Integer pageSize, String studentNo, String name, String className) {
        Page<Student> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        // 查询条件按需拼接，参数为空时不参与过滤
        if (studentNo != null && !studentNo.isEmpty()) {
            wrapper.like(Student::getStudentNo, studentNo);
        }
        if (name != null && !name.isEmpty()) {
            wrapper.like(Student::getName, name);
        }
        if (className != null && !className.isEmpty()) {
            wrapper.like(Student::getClassName, className);
        }
        
        // 最新录入的学生排在前面
        wrapper.orderByDesc(Student::getCreateTime);
        return page(page, wrapper);
    }

    /**
     * 修改登录密码：先校验原密码，再校验新密码长度与是否与原密码重复
     */
    @Override
    public void changePassword(Long studentId, String oldPassword, String newPassword) {
        Student student = getById(studentId);
        if (student == null) {
            throw new RuntimeException("学生信息不存在");
        }
        // 原密码按 MD5 加密后与库中密文比对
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
        // 只更新密码字段，避免把其它字段覆盖为空
        Student update = new Student();
        update.setId(studentId);
        update.setPassword(encrypted);
        updateById(update);
    }
}

