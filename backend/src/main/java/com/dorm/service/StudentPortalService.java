package com.dorm.service;

import java.util.List;

/**
 * 学生端门户服务接口
 */
public interface StudentPortalService {

    /**
     * 选择/更换宿舍床位（事务化，保证床位数据一致）
     *
     * @param studentId 学生ID
     * @param roomId    目标房间ID
     * @param bedNo     目标床位号
     */
    void selectBed(Long studentId, Long roomId, Integer bedNo);

    /**
     * 查询某房间已被占用的床位号列表
     */
    List<Integer> listOccupiedBeds(Long roomId);
}
