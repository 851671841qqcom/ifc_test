package com.school.controller;

import com.school.common.PageResult;
import com.school.common.Result;
import com.school.entity.ReportRecord;
import com.school.service.ReportRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private ReportRecordService reportRecordService;

    @GetMapping
    public Result<?> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer workshopId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String workDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<ReportRecord> all = reportRecordService.findAll(keyword, workshopId, status, workDate);
        int total = all.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<ReportRecord> pageList = fromIndex >= total ? new ArrayList<>() : all.subList(fromIndex, toIndex);
        return Result.success(new PageResult<>(pageList, total, page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Integer id) {
        ReportRecord r = reportRecordService.findById(id);
        if (r == null) return Result.error(404, "记录不存在");
        return Result.success(r);
    }

    @PostMapping
    public Result<?> add(@RequestBody ReportRecord r) {
        return Result.success("添加成功", reportRecordService.add(r));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody ReportRecord r) {
        ReportRecord updated = reportRecordService.update(id, r);
        if (updated == null) return Result.error(404, "记录不存在");
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        if (!reportRecordService.delete(id)) return Result.error(404, "记录不存在");
        return Result.success("删除成功", null);
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.success(reportRecordService.getStatistics());
    }
}
