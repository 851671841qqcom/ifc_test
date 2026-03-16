package com.school.entity;

public class Workshop {
    private Integer id;
    private String name;       // 车间名称
    private String code;       // 车间编号
    private String manager;    // 负责人
    private String phone;      // 联系电话
    private String status;     // 状态：正常/停产
    private String remark;     // 备注

    public Workshop() {}

    public Workshop(Integer id, String name, String code, String manager, String phone, String status, String remark) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.manager = manager;
        this.phone = phone;
        this.status = status;
        this.remark = remark;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getManager() { return manager; }
    public void setManager(String manager) { this.manager = manager; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
