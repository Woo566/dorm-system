package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dorm.common.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生实体类
 * <p>
 * 对应数据库 student 表，除基本信息外还记录住宿位置（roomId + bedNo），
 * 两者组合由唯一键约束保证同一床位不会被两名学生占用。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student")
public class Student extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;            // 主键ID
    
    private String studentNo;   // 学号
    @JsonIgnore
    private String password;    // 登录密码（不返回给前端）
    private String name;        // 姓名
    private String gender;      // 性别
    private String className;   // 班级
    private String major;       // 专业
    private String phone;       // 电话
    private Long roomId;        // 房间ID
    private Integer bedNo;      // 床位号
    private String status;      // 状态：在校/离校
}

