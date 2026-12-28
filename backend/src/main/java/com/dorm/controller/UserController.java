package com.dorm.controller;

import com.dorm.common.PageResult;
import com.dorm.common.Result;
import com.dorm.entity.User;
import com.dorm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * <p>
 * 提供后台管理员账号的分页查询与增删改接口，路径前缀 /user。
 * userId 由 JWT 拦截器解析后通过请求属性注入。
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<PageResult<User>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName) {
        return Result.success(PageResult.of(userService.pageQuery(pageNum, pageSize, username, realName)));
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    /**
     * 新增
     */
    @PostMapping
    public Result<String> add(@RequestBody User user) {
        userService.saveUser(user);
        return Result.success("添加成功");
    }

    /**
     * 修改
     */
    @PutMapping
    public Result<String> update(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success("修改成功");
    }

    /**
     * 删除（@TableLogic 逻辑删除，实际执行 UPDATE deleted=1）
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success("删除成功");
    }
}
