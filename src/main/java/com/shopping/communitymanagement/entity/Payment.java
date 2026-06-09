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
}
