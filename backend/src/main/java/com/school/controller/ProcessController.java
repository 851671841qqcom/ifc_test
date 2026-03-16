package com.school.controller;

import com.school.common.PageResult;
import com.school.common.Result;
import com.school.entity.Process;
import com.school.service.ProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/processes")
public class ProcessController {

    @Autowired
    private ProcessService processService;

    @GetMapping
    public Result<?> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer workshopId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Process> all = processService.findAll(keyword, workshopId, status);
        int total = all.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<Process> pageList = fromIndex >= total ? new ArrayList<>() : all.subList(fromIndex, toIndex);
        return Result.success(new PageResult<>(pageList, total, page, pageSize));
    }

    @GetMapping("/byWorkshop/{workshopId}")
    public Result<?> listByWorkshop(@PathVariable Integer workshopId) {
        return Result.success(processService.findByWorkshopId(workshopId));
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Integer id) {
        Process p = processService.findById(id);
        if (p == null) return Result.error(404, "工序不存在");
        return Result.success(p);
    }

    @PostMapping
    public Result<?> add(@RequestBody Process p) {
        return Result.success("添加成功", processService.add(p));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Process p) {
        Process updated = processService.update(id, p);
        if (updated == null) return Result.error(404, "工序不存在");
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        if (!processService.delete(id)) return Result.error(404, "工序不存在");
        return Result.success("删除成功", null);
    }
}
