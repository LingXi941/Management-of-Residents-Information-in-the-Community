package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.Payment;
import com.shopping.communitymanagement.mapper.PaymentMapper;
import com.shopping.communitymanagement.service.PaymentService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 缴费记录服务实现
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;

    public PaymentServiceImpl(PaymentMapper paymentMapper) {
        this.paymentMapper = paymentMapper;
    }

    @Override
    public List<Payment> findByResidentId(Integer residentId) {
        return paymentMapper.findByResidentId(residentId);
    }
}
