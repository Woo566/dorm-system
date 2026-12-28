package com.dorm.controller;

import com.dorm.common.PageResult;
import com.dorm.common.Result;
import com.dorm.entity.Notice;
import com.dorm.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告控制器
 * <p>
 * 提供公告的分页查询、详情、增删改与发布接口，路径前缀 /notice，供管理端使用。
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public Result<PageResult<Notice>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        return Result.success(PageResult.of(noticeService.pageQuery(pageNum, pageSize, title, type, status)));
    }

    /**
     * 根据ID查询（累加浏览次数）
     */
    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        return Result.success(noticeService.getDetail(id));
    }

    /**
     * 新增
     */
    @PostMapping
    public Result<String> add(@RequestBody Notice notice, @RequestAttribute Long userId) {
        noticeService.saveNotice(notice, userId);
        return Result.success("添加成功");
    }

    /**
     * 修改
     */
    @PutMapping
    public Result<String> update(@RequestBody Notice notice) {
        noticeService.updateById(notice);
        return Result.success("修改成功");
    }

    /**
     * 删除
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        noticeService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 发布
     */
    @PostMapping("/publish/{id}")
    public Result<String> publish(@PathVariable Long id) {
        noticeService.publish(id);
        return Result.success("发布成功");
    }
}
