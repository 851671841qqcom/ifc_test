package com.school.service;

import com.school.entity.Workshop;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class WorkshopService {

    private final AtomicInteger idCounter = new AtomicInteger(5);
    private final List<Workshop> db = new ArrayList<>(Arrays.asList(
        new Workshop(1, "冲压车间", "WS001", "张明", "13800001001", "正常", "负责金属冲压成型工序"),
        new Workshop(2, "焊接车间", "WS002", "李强", "13800001002", "正常", "负责零件焊接组装"),
        new Workshop(3, "涂装车间", "WS003", "王丽", "13800001003", "正常", "负责表面喷涂处理"),
        new Workshop(4, "装配车间", "WS004", "赵建", "13800001004", "正常", "负责最终产品装配"),
        new Workshop(5, "检测车间", "WS005", "孙芳", "13800001005", "正常", "负责产品质量检测")
    ));

    public List<Workshop> findAll(String keyword, String status) {
        return db.stream()
            .filter(w -> keyword == null || keyword.isEmpty() ||
                w.getName().contains(keyword) || w.getCode().contains(keyword) || w.getManager().contains(keyword))
            .filter(w -> status == null || status.isEmpty() || w.getStatus().equals(status))
            .collect(Collectors.toList());
    }

    public Workshop findById(Integer id) {
        return db.stream().filter(w -> w.getId().equals(id)).findFirst().orElse(null);
    }

    public Workshop add(Workshop w) {
        w.setId(idCounter.incrementAndGet());
        db.add(w);
        return w;
    }

    public Workshop update(Integer id, Workshop w) {
        for (int i = 0; i < db.size(); i++) {
            if (db.get(i).getId().equals(id)) {
                w.setId(id);
                db.set(i, w);
                return w;
            }
        }
        return null;
    }

    public boolean delete(Integer id) {
        return db.removeIf(w -> w.getId().equals(id));
    }

    public List<Workshop> findAllActive() {
        return db.stream().filter(w -> "正常".equals(w.getStatus())).collect(Collectors.toList());
    }
}
