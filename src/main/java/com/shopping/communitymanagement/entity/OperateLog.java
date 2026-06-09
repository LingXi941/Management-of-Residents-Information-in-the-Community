package com.shopping.communitymanagement.entity;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
public class OperateLog {
    private Integer logId;
    private Integer adminId;
    private String operateType;
    private String operateDesc;
    private LocalDateTime operateTime;
    private String ip;

    public OperateLog() {}

    public Integer getLogId() { return logId; }
    public void setLogId(Integer logId) { this.logId = logId; }
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getOperateType() { return operateType; }
    public void setOperateType(String operateType) { this.operateType = operateType; }
    public String getOperateDesc() { return operateDesc; }
    public void setOperateDesc(String operateDesc) { this.operateDesc = operateDesc; }
    public LocalDateTime getOperateTime() { return operateTime; }
    public void setOperateTime(LocalDateTime operateTime) { this.operateTime = operateTime; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
}
