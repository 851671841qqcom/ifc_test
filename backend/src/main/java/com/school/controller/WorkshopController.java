package com.school.controller;

import com.school.common.PageResult;
import com.school.common.Result;
import com.school.entity.Workshop;
import com.school.service.WorkshopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/workshops")
public class WorkshopController {

    @Autowired
    private WorkshopService workshopService;

    @GetMapping
    public Result<?> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Workshop> all = workshopService.findAll(keyword, status);
        int total = all.size();
        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<Workshop> pageList = fromIndex >= total ? new ArrayList<>() : all.subList(fromIndex, toIndex);
        return Result.success(new PageResult<>(pageList, total, page, pageSize));
    }

    @GetMapping("/all")
    public Result<?> listAll() {
        return Result.success(workshopService.findAllActive());
    }

    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Integer id) {
        Workshop w = workshopService.findById(id);
        if (w == null) return Result.error(404, "车间不存在");
        return Result.success(w);
    }

    @PostMapping
    public Result<?> add(@RequestBody Workshop w) {
        return Result.success("添加成功", workshopService.add(w));
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Integer id, @RequestBody Workshop w) {
        Workshop updated = workshopService.update(id, w);
        if (updated == null) return Result.error(404, "车间不存在");
        return Result.success("更新成功", updated);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Integer id) {
        if (!workshopService.delete(id)) return Result.error(404, "车间不存在");
        return Result.success("删除成功", null);
    }
}
