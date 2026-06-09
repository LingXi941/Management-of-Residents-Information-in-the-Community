package com.shopping.communitymanagement.entity;

import java.time.LocalDateTime;

/**
 * 管理员实体类
 */
public class Admin {
    private Integer adminId;
    private Integer userId;
    private String name;
    private String phone;
    private LocalDateTime createTime;

    public Admin() {}

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
