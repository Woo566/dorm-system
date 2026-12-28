package com.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dorm.entity.Room;
import org.apache.ibatis.annotations.Mapper;

/**
 * 宿舍房间Mapper接口
 * <p>
 * 继承 BaseMapper 直接获得对 room 表的单表 CRUD 能力，床位扣减使用 LambdaUpdateWrapper 的 setSql 完成。
 */
@Mapper
public interface RoomMapper extends BaseMapper<Room> {
}

