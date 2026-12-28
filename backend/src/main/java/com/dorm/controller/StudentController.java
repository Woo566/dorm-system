package com.dorm.controller;

import com.dorm.common.PageResult;
import com.dorm.common.Result;
import com.dorm.entity.Student;
import com.dorm.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生控制器
 * <p>
 * 提供学生信息的分页查询、详情、增删改与批量删除接口，路径前缀 /student，
 * 仅供管理端使用（学生自助接口见 StudentPortalController）。
 */
@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentService studentService;

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<PageResult<Student>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String studentNo,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String className) {
        return Result.success(PageResult.of(studentService.pageQuery(pageNum, pageSize, studentNo, name, className)));
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        Student student = studentService.getById(id);
        return Result.success(student);
    }

    /**
     * 新增
     */
    @PostMapping
    public Result<String> add(@RequestBody Student student) {
        studentService.save(student);
        return Result.success("添加成功");
    }

    /**
     * 修改
     */
    @PutMapping
    public Result<String> update(@RequestBody Student student) {
        studentService.updateById(student);
        return Result.success("修改成功");
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        studentService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 批量删除（@TableLogic 逻辑删除，记录仍保留在库中）
     */
    @DeleteMapping("/batch")
    public Result<String> deleteBatch(@RequestBody List<Long> ids) {
        studentService.removeByIds(ids);
        return Result.success("批量删除成功");
    }

    /**
     * 查询所有
     */
    @GetMapping("/list")
    public Result<List<Student>> list() {
        List<Student> list = studentService.list();
        return Result.success(list);
    }
}

