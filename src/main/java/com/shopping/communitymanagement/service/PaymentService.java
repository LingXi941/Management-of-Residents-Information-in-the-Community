package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.Payment;

import java.util.List;

/**
 * 缴费记录服务接口
 */
public interface PaymentService {

    /** 查询某住户的所有缴费记录（按年月倒序） */
    List<Payment> findByResidentId(Integer residentId);
}
