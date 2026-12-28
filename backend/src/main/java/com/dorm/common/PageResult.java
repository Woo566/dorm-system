package com.dorm.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回结果类
 * <p>
 * 用于向前端返回分页数据，屏蔽 MyBatis-Plus 分页对象的内部字段。
 *
 * @param <T> 列表元素类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<T> records;    // 数据列表
    private Long total;         // 总记录数
    private Long pageNum;       // 当前页码
    private Long pageSize;      // 每页条数
    private Long pages;         // 总页数

    /**
     * 手动组装分页结果，总页数由总记录数向上取整得出
     */
    public PageResult(List<T> records, Long total, Long pageNum, Long pageSize) {
        this.records = records;
        this.total = total;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.pages = (total + pageSize - 1) / pageSize;
    }

    /**
     * 由 MyBatis-Plus 分页对象转换
     *
     * @param page MyBatis-Plus 分页查询结果
     */
    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}

