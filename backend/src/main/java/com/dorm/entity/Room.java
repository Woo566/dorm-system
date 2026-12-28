package com.dorm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dorm.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍房间实体类
 * <p>
 * 对应数据库 room 表。availableBeds 为冗余字段，需在新增、修改房间以及学生选床位时
 * 与 bedCount、实际入住人数保持一致，不能直接信任前端传值。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("room")
public class Room extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;                // 主键ID
    
    private Long buildingId;        // 楼栋ID
    private String roomNo;          // 房间号
    private Integer floor;          // 楼层
    private Integer bedCount;       // 床位总数
    private Integer availableBeds;  // 剩余床位
    private String type;            // 房间类型
    private String status;          // 状态：正常/维修中
    private String description;     // 描述
}

