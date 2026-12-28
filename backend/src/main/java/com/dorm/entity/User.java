package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dorm.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员实体类
 * <p>
 * 对应数据库 sys_user 表，存放后台管理账号及其基本信息。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class User extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;            // 主键ID
    
    private String username;    // 登录用户名
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;    // 登录密码（MD5 密文，只允许写入不返回前端）
    private String realName;    // 真实姓名
    private String phone;       // 联系电话
    private String avatar;      // 头像地址
    private Integer status;  // 0-禁用 1-启用
    private String role;     // admin-管理员 user-普通用户
}

