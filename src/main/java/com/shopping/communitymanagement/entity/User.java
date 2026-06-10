package com.shopping.communitymanagement.entity;

import java.time.LocalDateTime;

/**
 * 用户实体类
 */
public class User {
    private Integer userId;
    private String username;
    private String pwd;
    private String realName;
    private String phone;
    private Integer role;
    private Integer status;
    private Integer approvalStatus;
    private Integer approvedBy;
    private LocalDateTime approveTime;
    private LocalDateTime createTime;

    /** 非数据库字段，联表查询审批人姓名 */
    private String approvedByName;

    /** 非数据库字段，联表查询住户类型 */
    private Integer residentType;
    /** 非数据库字段，联表查询住户ID */
    private Integer residentId;
    /** 非数据库字段，注册时传入楼栋ID */
    private Integer buildingId;
    /** 非数据库字段，注册时传入单元号 */
    private String unit;
    /** 非数据库字段，注册时传入房号 */
    private String room;
    /** 非数据库字段，注册时传入性别 */
    private String gender;
    /** 非数据库字段，注册时传入入住时间 */
    private String checkTime;

    public User() {}

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPwd() { return pwd; }
    public void setPwd(String pwd) { this.pwd = pwd; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(Integer approvalStatus) { this.approvalStatus = approvalStatus; }
    public Integer getApprovedBy() { return approvedBy; }
    public void setApprovedBy(Integer approvedBy) { this.approvedBy = approvedBy; }
    public LocalDateTime getApproveTime() { return approveTime; }
    public void setApproveTime(LocalDateTime approveTime) { this.approveTime = approveTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getApprovedByName() { return approvedByName; }
    public void setApprovedByName(String approvedByName) { this.approvedByName = approvedByName; }
    public Integer getResidentType() { return residentType; }
    public void setResidentType(Integer residentType) { this.residentType = residentType; }
    public Integer getResidentId() { return residentId; }
    public void setResidentId(Integer residentId) { this.residentId = residentId; }
    public Integer getBuildingId() { return buildingId; }
    public void setBuildingId(Integer buildingId) { this.buildingId = buildingId; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getCheckTime() { return checkTime; }
    public void setCheckTime(String checkTime) { this.checkTime = checkTime; }
}
