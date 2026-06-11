package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.Payment;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.mapper.PaymentMapper;
import com.shopping.communitymanagement.mapper.ResidentMapper;
import com.shopping.communitymanagement.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 缴费记录服务实现
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final ResidentMapper residentMapper;

    public PaymentServiceImpl(PaymentMapper paymentMapper, ResidentMapper residentMapper) {
        this.paymentMapper = paymentMapper;
        this.residentMapper = residentMapper;
    }

    @Override
    public List<Payment> findByResidentId(Integer residentId) {
        return paymentMapper.findByResidentId(residentId);
    }

    @Override
    @Transactional
    public Map<String, Object> sendBill(Integer buildingId, String unit, String room,
                                         Integer year, Integer month,
                                         BigDecimal rent, BigDecimal utilities, BigDecimal propertyFee) {
        List<Resident> residents = residentMapper.findByRoom(buildingId, unit, room);
        if (residents.isEmpty()) {
            throw new RuntimeException("该房间没有住户");
        }

        int count = 0;
        // 同一批次使用相同的创建时间戳，用于区分不同发送批次
        String batchTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        for (Resident r : residents) {
            Payment payment = new Payment();
            payment.setResidentId(r.getResidentId());
            payment.setPayYear(year);
            payment.setPayMonth(month);
            payment.setRent(rent != null ? rent : BigDecimal.ZERO);
            payment.setUtilities(utilities != null ? utilities : BigDecimal.ZERO);
            payment.setPropertyFee(propertyFee != null ? propertyFee : BigDecimal.ZERO);
            payment.setStatus(0);
            payment.setCreateTime(LocalDateTime.parse(batchTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            paymentMapper.insert(payment);
            count++;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        result.put("residents", residents);
        return result;
    }

    @Override
    @Transactional
    public void pay(Integer residentId, Integer paymentId) {
        // 先查出该住户所在房间
        Resident resident = residentMapper.findById(residentId);
        if (resident == null) {
            throw new RuntimeException("住户信息不存在");
        }

        // 查出该条缴费记录的年月
        Payment payment = null;
        List<Payment> payments = paymentMapper.findByResidentId(residentId);
        for (Payment p : payments) {
            if (p.getPaymentId().equals(paymentId)) {
                payment = p;
                break;
            }
        }
        if (payment == null) {
            throw new RuntimeException("缴费记录不存在");
        }

        // 查出同房间所有住户ID
        List<Resident> roomMates = residentMapper.findByRoom(
                resident.getBuildingId(), resident.getUnit(), resident.getRoom());
        List<Integer> residentIds = new ArrayList<>();
        for (Resident r : roomMates) {
            residentIds.add(r.getResidentId());
        }

        // 将该房间所有住户的同一批次账单全部标记为已缴
        String createTimeStr = payment.getCreateTime() != null
                ? payment.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                : "";
        paymentMapper.updateStatusByResidentIds(residentIds, payment.getPayYear(), payment.getPayMonth(), createTimeStr, 1);
    }

    @Override
    public List<Payment> findAllBills() {
        return paymentMapper.findAllBills();
    }
}
