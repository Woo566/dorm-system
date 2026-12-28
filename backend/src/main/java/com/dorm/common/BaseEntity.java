package com.dorm.common;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体基类
 * <p>
 * 抽取所有业务表共有的公共字段：创建时间、更新时间与逻辑删除标记，
 * 由 MyBatis-Plus 的自动填充与逻辑删除机制统一处理，业务代码无需手工赋值。
 */
@Data
public class BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;   // 创建时间（插入时自动填充）

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;   // 更新时间（插入与更新时自动填充）

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;            // 逻辑删除标记：0-未删除 1-已删除
}

