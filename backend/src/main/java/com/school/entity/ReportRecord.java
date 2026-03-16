package com.school.entity;

public class ReportRecord {
    private Integer id;
    private String recordNo;       // 报工单号
    private Integer workshopId;    // 车间ID
    private String workshopName;   // 车间名称
    private Integer processId;     // 工序ID
    private String processName;    // 工序名称
    private String worker;         // 操作工
    private String workDate;       // 报工日期 yyyy-MM-dd
    private String shift;          // 班次：早班/中班/夜班
    private Integer planOutput;    // 计划产量
    private Integer actualOutput;  // 实际产量
    private Integer qualifiedNum;  // 合格数
    private Integer defectNum;     // 不良数
    private String status;         // 状态：待审核/已审核/已驳回
    private String remark;

    public ReportRecord() {}

    public ReportRecord(Integer id, String recordNo, Integer workshopId, String workshopName,
                        Integer processId, String processName, String worker, String workDate,
                        String shift, Integer planOutput, Integer actualOutput,
                        Integer qualifiedNum, Integer defectNum, String status, String remark) {
        this.id = id;
        this.recordNo = recordNo;
        this.workshopId = workshopId;
        this.workshopName = workshopName;
        this.processId = processId;
        this.processName = processName;
        this.worker = worker;
        this.workDate = workDate;
        this.shift = shift;
        this.planOutput = planOutput;
        this.actualOutput = actualOutput;
        this.qualifiedNum = qualifiedNum;
        this.defectNum = defectNum;
        this.status = status;
        this.remark = remark;
    }

    public Double getQualityRate() {
        if (actualOutput == null || actualOutput == 0) return 0.0;
        return Math.round(qualifiedNum * 1000.0 / actualOutput) / 10.0;
    }

    public Double getCompletionRate() {
        if (planOutput == null || planOutput == 0) return 0.0;
        return Math.round(actualOutput * 1000.0 / planOutput) / 10.0;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getRecordNo() { return recordNo; }
    public void setRecordNo(String recordNo) { this.recordNo = recordNo; }
    public Integer getWorkshopId() { return workshopId; }
    public void setWorkshopId(Integer workshopId) { this.workshopId = workshopId; }
    public String getWorkshopName() { return workshopName; }
    public void setWorkshopName(String workshopName) { this.workshopName = workshopName; }
    public Integer getProcessId() { return processId; }
    public void setProcessId(Integer processId) { this.processId = processId; }
    public String getProcessName() { return processName; }
    public void setProcessName(String processName) { this.processName = processName; }
    public String getWorker() { return worker; }
    public void setWorker(String worker) { this.worker = worker; }
    public String getWorkDate() { return workDate; }
    public void setWorkDate(String workDate) { this.workDate = workDate; }
    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }
    public Integer getPlanOutput() { return planOutput; }
    public void setPlanOutput(Integer planOutput) { this.planOutput = planOutput; }
    public Integer getActualOutput() { return actualOutput; }
    public void setActualOutput(Integer actualOutput) { this.actualOutput = actualOutput; }
    public Integer getQualifiedNum() { return qualifiedNum; }
    public void setQualifiedNum(Integer qualifiedNum) { this.qualifiedNum = qualifiedNum; }
    public Integer getDefectNum() { return defectNum; }
    public void setDefectNum(Integer defectNum) { this.defectNum = defectNum; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
