package com.school.service;

import com.school.entity.Process;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class ProcessService {

    private final AtomicInteger idCounter = new AtomicInteger(10);
    private final List<Process> db = new ArrayList<>(Arrays.asList(
        new Process(1, "落料", "PC001", 1, "冲压车间", 500.0, "件", "启用", "金属板材落料"),
        new Process(2, "拉伸成型", "PC002", 1, "冲压车间", 300.0, "件", "启用", "拉伸成型工序"),
        new Process(3, "点焊", "PC003", 2, "焊接车间", 400.0, "件", "启用", "零件点焊连接"),
        new Process(4, "氩弧焊", "PC004", 2, "焊接车间", 200.0, "件", "启用", "氩弧焊接工序"),
        new Process(5, "底漆喷涂", "PC005", 3, "涂装车间", 350.0, "件", "启用", "底漆喷涂处理"),
        new Process(6, "面漆喷涂", "PC006", 3, "涂装车间", 300.0, "件", "启用", "面漆喷涂处理"),
        new Process(7, "零件装配", "PC007", 4, "装配车间", 150.0, "台", "启用", "零件总装"),
        new Process(8, "整机调试", "PC008", 4, "装配车间", 100.0, "台", "启用", "整机调试"),
        new Process(9, "外观检测", "PC009", 5, "检测车间", 250.0, "件", "启用", "外观质量检测"),
        new Process(10, "性能测试", "PC010", 5, "检测车间", 120.0, "台", "启用", "性能参数测试")
    ));

    public List<Process> findAll(String keyword, Integer workshopId, String status) {
        return db.stream()
            .filter(p -> keyword == null || keyword.isEmpty() ||
                p.getName().contains(keyword) || p.getCode().contains(keyword))
            .filter(p -> workshopId == null || p.getWorkshopId().equals(workshopId))
            .filter(p -> status == null || status.isEmpty() || p.getStatus().equals(status))
            .collect(Collectors.toList());
    }

    public Process findById(Integer id) {
        return db.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
    }

    public Process add(Process p) {
        p.setId(idCounter.incrementAndGet());
        db.add(p);
        return p;
    }

    public Process update(Integer id, Process p) {
        for (int i = 0; i < db.size(); i++) {
            if (db.get(i).getId().equals(id)) {
                p.setId(id);
                db.set(i, p);
                return p;
            }
        }
        return null;
    }

    public boolean delete(Integer id) {
        return db.removeIf(p -> p.getId().equals(id));
    }

    public List<Process> findByWorkshopId(Integer workshopId) {
        return db.stream().filter(p -> p.getWorkshopId().equals(workshopId) && "启用".equals(p.getStatus()))
            .collect(Collectors.toList());
    }
}
