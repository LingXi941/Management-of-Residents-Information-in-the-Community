package com.shopping.communitymanagement.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 缴费记录实体类
 */
public class Payment {
    private Integer paymentId;
    private Integer residentId;
    private Integer payYear;
    private Integer payMonth;
    private BigDecimal rent;
    private BigDecimal utilities;
    private BigDecimal propertyFee;
    private Integer status;
    private LocalDateTime createTime;

    /** 非数据库字段，联表查询 */
    private String residentName;
    private String buildingName;
    private String unit;
    private String room;
    private String payerName;

    public Payment() {}

    public Integer getPaymentId() { return paymentId; }
    public void setPaymentId(Integer paymentId) { this.paymentId = paymentId; }
    public Integer getResidentId() { return residentId; }
    public void setResidentId(Integer residentId) { this.residentId = residentId; }
    public Integer getPayYear() { return payYear; }
    public void setPayYear(Integer payYear) { this.payYear = payYear; }
    public Integer getPayMonth() { return payMonth; }
    public void setPayMonth(Integer payMonth) { this.payMonth = payMonth; }
    public BigDecimal getRent() { return rent; }
    public void setRent(BigDecimal rent) { this.rent = rent; }
    public BigDecimal getUtilities() { return utilities; }
    public void setUtilities(BigDecimal utilities) { this.utilities = utilities; }
    public BigDecimal getPropertyFee() { return propertyFee; }
    public void setPropertyFee(BigDecimal propertyFee) { this.propertyFee = propertyFee; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public String getResidentName() { return residentName; }
    public void setResidentName(String residentName) { this.residentName = residentName; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public String getPayerName() { return payerName; }
    public void setPayerName(String payerName) { this.payerName = payerName; }
}
