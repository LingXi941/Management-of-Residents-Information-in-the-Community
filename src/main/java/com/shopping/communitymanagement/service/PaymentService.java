package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.Payment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 缴费记录服务接口
 */
public interface PaymentService {

    /** 查询某住户的所有缴费记录（按年月倒序） */
    List<Payment> findByResidentId(Integer residentId);

    /** 管理员发账单：按房间向所有住户创建缴费记录 */
    Map<String, Object> sendBill(Integer buildingId, String unit, String room,
                                  Integer year, Integer month,
                                  BigDecimal rent, BigDecimal utilities, BigDecimal propertyFee);

    /** 住户缴费：支付后同步更新同房间所有住户的该月账单 */
    void pay(Integer residentId, Integer paymentId);

    /** 管理员查询所有账单（联表带住户+楼栋信息） */
    List<Payment> findAllBills();
}
