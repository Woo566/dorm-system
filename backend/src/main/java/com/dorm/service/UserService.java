package com.dorm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dorm.entity.User;

import java.util.Map;

/**
 * 用户服务接口
 * <p>
 * 负责后台管理员账号的登录鉴权、分页查询以及账号的增改（含密码 MD5 加密与用户名查重）。
 */
public interface UserService extends IService<User> {
    /**
     * 用户登录，返回令牌与用户信息
     *
     * @param username 登录用户名
     * @param password 明文密码
     * @return 包含 token 与 user 的 Map
     * @throws RuntimeException 用户名/密码错误或账号被禁用
     */
    Map<String, Object> login(String username, String password);

    /**
     * 根据用户名查询用户
     *
     * @return 匹配的用户，不存在时返回 null
     */
    User getByUsername(String username);

    /**
     * 分页查询
     *
     * @param username 用户名（模糊匹配，可为空）
     * @param realName 真实姓名（模糊匹配，可为空）
     */
    Page<User> pageQuery(Integer pageNum, Integer pageSize, String username, String realName);

    /**
     * 注册管理员账号（角色固定为 admin，状态默认启用）
     *
     * @throws RuntimeException 用户名已存在
     */
    void register(User user);

    /**
     * 新增账号（密码加密、用户名查重）
     *
     * @throws RuntimeException 用户名已存在
     */
    void saveUser(User user);

    /**
     * 修改账号（密码有值则重新加密，为空则保持原密码）
     */
    void updateUser(User user);
}
