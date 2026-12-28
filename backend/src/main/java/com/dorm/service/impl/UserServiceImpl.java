package com.dorm.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dorm.entity.User;
import com.dorm.mapper.UserMapper;
import com.dorm.service.UserService;
import com.dorm.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 * <p>
 * 账号密码统一以 MD5 密文入库；登录成功后签发角色为 admin 的 JWT 令牌。
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录：校验账号、密码与启用状态，通过后返回令牌和用户信息
     */
    @Override
    public Map<String, Object> login(String username, String password) {
        // 查询用户
        User user = getByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 验证密码（MD5加密）
        String encryptedPassword = DigestUtil.md5Hex(password);
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 检查用户状态（0 表示禁用）
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 生成Token（管理员角色）并连同用户信息一起返回
        Map<String, Object> data = new HashMap<>();
        data.put("token", jwtUtil.generateToken(user.getId(), user.getUsername()));
        data.put("user", user);
        return data;
    }

    /**
     * 注册管理员账号：用户名查重后加密密码，角色固定 admin、状态默认启用
     */
    @Override
    public void register(User user) {
        if (getByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        user.setStatus(1);
        user.setRole("admin");
        save(user);
    }

    /**
     * 新增账号：用户名查重，密码加密后入库
     */
    @Override
    public void saveUser(User user) {
        if (getByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        save(user);
    }

    /**
     * 修改账号：密码非空则重新 MD5 加密，为空则不动原密码
     */
    @Override
    public void updateUser(User user) {
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        } else {
            // 密码为空表示不修改，置空避免覆盖原密码
            user.setPassword(null);
        }
        updateById(user);
    }

    /**
     * 按用户名精确查询（用户名唯一）
     */
    @Override
    public User getByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return getOne(wrapper);
    }

    /**
     * 分页查询：用户名、姓名支持模糊匹配，按创建时间倒序
     */
    @Override
    public Page<User> pageQuery(Integer pageNum, Integer pageSize, String username, String realName) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 查询条件按需拼接，参数为空时不参与过滤
        if (username != null && !username.isEmpty()) {
            wrapper.like(User::getUsername, username);
        }
        if (realName != null && !realName.isEmpty()) {
            wrapper.like(User::getRealName, realName);
        }
        
        // 最新创建的账号排在前面
        wrapper.orderByDesc(User::getCreateTime);
        return page(page, wrapper);
    }
}

