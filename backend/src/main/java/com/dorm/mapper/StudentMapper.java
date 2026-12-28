package com.dorm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dorm.entity.Student;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学生Mapper接口
 * <p>
 * 继承 BaseMapper 直接获得对 student 表的单表 CRUD 能力，条件查询由 Service 层用 LambdaQueryWrapper 组装。
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
}

