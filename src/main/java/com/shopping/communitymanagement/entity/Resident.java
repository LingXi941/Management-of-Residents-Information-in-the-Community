package com.shopping.communitymanagement.entity;

import java.time.LocalDate;

/**
 * 住户信息实体类
 */
public class Resident {
    private Integer residentId;
    private Integer userId;
    private String name;
    private String gender;
    private String idCard;
    private String phone;
    private String emergency;
    private Integer buildingId;
    private String unit;
    private String room;
    private LocalDate checkTime;
    private Integer residentType;
    private String remark;

    /** 非数据库字段，联表查询楼栋名称 */
    private String buildingName;

    /** 非数据库字段，新增住户时设置的登录密码 */
    private String password;

    public Resident() {}

    public Integer getResidentId() { return residentId; }
    public void setResidentId(Integer residentId) { this.residentId = residentId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmergency() { return emergency; }
    public void setEmergency(String emergency) { this.emergency = emergency; }
    public Integer getBuildingId() { return buildingId; }
    public void setBuildingId(Integer buildingId) { this.buildingId = buildingId; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public LocalDate getCheckTime() { return checkTime; }
    public void setCheckTime(LocalDate checkTime) { this.checkTime = checkTime; }
    public Integer getResidentType() { return residentType; }
    public void setResidentType(Integer residentType) { this.residentType = residentType; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
