package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.Payment;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.service.PaymentService;
import com.shopping.communitymanagement.service.ResidentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 缴费记录控制器
 */
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final ResidentService residentService;

    public PaymentController(PaymentService paymentService, ResidentService residentService) {
        this.paymentService = paymentService;
        this.residentService = residentService;
    }

    /** 当前登录住户查看自己的缴费记录 */
    @GetMapping("/myList")
    public Result<List<Payment>> myList(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        Resident resident = residentService.findByUserId(user.getUserId());
        if (resident == null) return Result.fail("未找到住户信息");
        return Result.ok(paymentService.findByResidentId(resident.getResidentId()));
    }
}
