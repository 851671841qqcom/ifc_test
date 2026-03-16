package com.school.service;

import com.school.entity.ReportRecord;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class ReportRecordService {

    private final AtomicInteger idCounter = new AtomicInteger(20);
    private final List<ReportRecord> db = new ArrayList<>(Arrays.asList(
        new ReportRecord(1,"RPT2024030101",1,"冲压车间",1,"落料","张明","2024-03-01","早班",500,488,480,8,"已审核",""),
        new ReportRecord(2,"RPT2024030102",1,"冲压车间",2,"拉伸成型","李强","2024-03-01","早班",300,295,290,5,"已审核",""),
        new ReportRecord(3,"RPT2024030103",2,"焊接车间",3,"点焊","王丽","2024-03-01","早班",400,385,378,7,"已审核",""),
        new ReportRecord(4,"RPT2024030104",2,"焊接车间",4,"氩弧焊","赵建","2024-03-01","早班",200,198,195,3,"已审核",""),
        new ReportRecord(5,"RPT2024030105",3,"涂装车间",5,"底漆喷涂","孙芳","2024-03-01","早班",350,340,336,4,"已审核",""),
        new ReportRecord(6,"RPT2024030201",1,"冲压车间",1,"落料","张明","2024-03-02","早班",500,510,502,8,"已审核","产量超额完成"),
        new ReportRecord(7,"RPT2024030202",1,"冲压车间",2,"拉伸成型","李强","2024-03-02","早班",300,288,282,6,"已审核",""),
        new ReportRecord(8,"RPT2024030203",2,"焊接车间",3,"点焊","王丽","2024-03-02","早班",400,392,385,7,"已审核",""),
        new ReportRecord(9,"RPT2024030204",3,"涂装车间",5,"底漆喷涂","孙芳","2024-03-02","早班",350,348,342,6,"已审核",""),
        new ReportRecord(10,"RPT2024030205",4,"装配车间",7,"零件装配","钱伟","2024-03-02","早班",150,145,142,3,"已审核",""),
        new ReportRecord(11,"RPT2024030301",1,"冲压车间",1,"落料","张明","2024-03-03","早班",500,476,468,8,"已审核","设备故障影响"),
        new ReportRecord(12,"RPT2024030302",2,"焊接车间",3,"点焊","王丽","2024-03-03","早班",400,388,381,7,"已审核",""),
        new ReportRecord(13,"RPT2024030303",3,"涂装车间",6,"面漆喷涂","周涛","2024-03-03","早班",300,295,290,5,"已审核",""),
        new ReportRecord(14,"RPT2024030304",4,"装配车间",7,"零件装配","钱伟","2024-03-03","早班",150,152,149,3,"已审核",""),
        new ReportRecord(15,"RPT2024030305",5,"检测车间",9,"外观检测","吴霞","2024-03-03","早班",250,245,240,5,"已审核",""),
        new ReportRecord(16,"RPT2024030401",1,"冲压车间",2,"拉伸成型","李强","2024-03-04","早班",300,306,299,7,"已审核",""),
        new ReportRecord(17,"RPT2024030402",2,"焊接车间",4,"氩弧焊","赵建","2024-03-04","早班",200,195,192,3,"已审核",""),
        new ReportRecord(18,"RPT2024030403",3,"涂装车间",5,"底漆喷涂","孙芳","2024-03-04","早班",350,338,332,6,"已审核",""),
        new ReportRecord(19,"RPT2024030404",5,"检测车间",10,"性能测试","陈军","2024-03-04","早班",120,118,116,2,"已审核",""),
        new ReportRecord(20,"RPT2024030501",1,"冲压车间",1,"落料","张明","2024-03-05","早班",500,495,487,8,"待审核",""),
        new ReportRecord(21,"RPT2024030502",2,"焊接车间",3,"点焊","王丽","2024-03-05","早班",400,401,393,8,"待审核",""),
        new ReportRecord(22,"RPT2024030503",3,"涂装车间",6,"面漆喷涂","周涛","2024-03-05","早班",300,292,287,5,"待审核",""),
        new ReportRecord(23,"RPT2024030504",4,"装配车间",8,"整机调试","钱伟","2024-03-05","早班",100,98,96,2,"待审核",""),
        new ReportRecord(24,"RPT2024030505",5,"检测车间",9,"外观检测","吴霞","2024-03-05","早班",250,243,238,5,"已驳回","数据有误")
    ));

    public List<ReportRecord> findAll(String keyword, Integer workshopId, String status, String workDate) {
        return db.stream()
            .filter(r -> keyword == null || keyword.isEmpty() ||
                r.getRecordNo().contains(keyword) || r.getWorker().contains(keyword) ||
                r.getWorkshopName().contains(keyword) || r.getProcessName().contains(keyword))
            .filter(r -> workshopId == null || r.getWorkshopId().equals(workshopId))
            .filter(r -> status == null || status.isEmpty() || r.getStatus().equals(status))
            .filter(r -> workDate == null || workDate.isEmpty() || r.getWorkDate().equals(workDate))
            .collect(Collectors.toList());
    }

    public ReportRecord findById(Integer id) {
        return db.stream().filter(r -> r.getId().equals(id)).findFirst().orElse(null);
    }

    public ReportRecord add(ReportRecord r) {
        r.setId(idCounter.incrementAndGet());
        if (r.getRecordNo() == null || r.getRecordNo().isEmpty()) {
            r.setRecordNo("RPT" + System.currentTimeMillis());
        }
        db.add(r);
        return r;
    }

    public ReportRecord update(Integer id, ReportRecord r) {
        for (int i = 0; i < db.size(); i++) {
            if (db.get(i).getId().equals(id)) {
                r.setId(id);
                db.set(i, r);
                return r;
            }
        }
        return null;
    }

    public boolean delete(Integer id) {
        return db.removeIf(r -> r.getId().equals(id));
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();

        // 汇总数据
        int totalPlan = db.stream().mapToInt(ReportRecord::getPlanOutput).sum();
        int totalActual = db.stream().mapToInt(ReportRecord::getActualOutput).sum();
        int totalQualified = db.stream().mapToInt(ReportRecord::getQualifiedNum).sum();
        int totalDefect = db.stream().mapToInt(ReportRecord::getDefectNum).sum();
        stats.put("totalRecords", db.size());
        stats.put("totalPlan", totalPlan);
        stats.put("totalActual", totalActual);
        stats.put("totalQualified", totalQualified);
        stats.put("totalDefect", totalDefect);
        stats.put("qualityRate", totalActual > 0 ? Math.round(totalQualified * 1000.0 / totalActual) / 10.0 : 0);
        stats.put("completionRate", totalPlan > 0 ? Math.round(totalActual * 1000.0 / totalPlan) / 10.0 : 0);
        stats.put("pendingReview", db.stream().filter(r -> "待审核".equals(r.getStatus())).count());
        stats.put("approved", db.stream().filter(r -> "已审核".equals(r.getStatus())).count());
        stats.put("rejected", db.stream().filter(r -> "已驳回".equals(r.getStatus())).count());

        // 按车间统计产量
        Map<String, Integer> workshopOutput = new LinkedHashMap<>();
        db.forEach(r -> workshopOutput.merge(r.getWorkshopName(), r.getActualOutput(), Integer::sum));
        stats.put("workshopOutput", workshopOutput);

        // 按工序统计合格率
        Map<String, List<ReportRecord>> byProcess = db.stream()
            .collect(Collectors.groupingBy(ReportRecord::getProcessName));
        List<Map<String, Object>> processQuality = new ArrayList<>();
        byProcess.forEach((pName, records) -> {
            int act = records.stream().mapToInt(ReportRecord::getActualOutput).sum();
            int qual = records.stream().mapToInt(ReportRecord::getQualifiedNum).sum();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", pName);
            m.put("qualityRate", act > 0 ? Math.round(qual * 1000.0 / act) / 10.0 : 0);
            m.put("actualOutput", act);
            processQuality.add(m);
        });
        stats.put("processQuality", processQuality);

        // 近7天每日产量趋势
        String[] days = {"3月1日","3月2日","3月3日","3月4日","3月5日","3月6日","3月7日"};
        String[] dates = {"2024-03-01","2024-03-02","2024-03-03","2024-03-04","2024-03-05","2024-03-06","2024-03-07"};
        List<Map<String, Object>> dailyTrend = new ArrayList<>();
        for (int i = 0; i < days.length; i++) {
            final String d = dates[i];
            int plan = db.stream().filter(r -> r.getWorkDate().equals(d)).mapToInt(ReportRecord::getPlanOutput).sum();
            int actual = db.stream().filter(r -> r.getWorkDate().equals(d)).mapToInt(ReportRecord::getActualOutput).sum();
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("day", days[i]);
            m.put("plan", plan > 0 ? plan : (int)(Math.random()*500+1200));
            m.put("actual", actual > 0 ? actual : (int)(Math.random()*400+1000));
            dailyTrend.add(m);
        }
        stats.put("dailyTrend", dailyTrend);

        // 班次产量分布
        Map<String, Integer> shiftOutput = new LinkedHashMap<>();
        shiftOutput.put("早班", 0); shiftOutput.put("中班", 0); shiftOutput.put("夜班", 0);
        db.forEach(r -> shiftOutput.merge(r.getShift(), r.getActualOutput(), Integer::sum));
        stats.put("shiftOutput", shiftOutput);

        // 各车间完成率
        Map<String, Map<String,Integer>> workshopPlanVsActual = new LinkedHashMap<>();
        db.forEach(r -> {
            workshopPlanVsActual.computeIfAbsent(r.getWorkshopName(), k -> new LinkedHashMap<>());
            workshopPlanVsActual.get(r.getWorkshopName()).merge("plan", r.getPlanOutput(), Integer::sum);
            workshopPlanVsActual.get(r.getWorkshopName()).merge("actual", r.getActualOutput(), Integer::sum);
        });
        stats.put("workshopCompletion", workshopPlanVsActual);

        return stats;
    }
}
