package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.Payment;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.AdminMapper;
import com.shopping.communitymanagement.service.OperateLogService;
import com.shopping.communitymanagement.service.PaymentService;
import com.shopping.communitymanagement.service.ResidentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 缴费记录控制器
 */
@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final ResidentService residentService;
    private final OperateLogService operateLogService;
    private final AdminMapper adminMapper;

    public PaymentController(PaymentService paymentService, ResidentService residentService,
                             OperateLogService operateLogService, AdminMapper adminMapper) {
        this.paymentService = paymentService;
        this.residentService = residentService;
        this.operateLogService = operateLogService;
        this.adminMapper = adminMapper;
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

    /** 管理员发送账单 */
    @PostMapping("/sendBill")
    public Result<?> sendBill(@RequestParam Integer buildingId,
                              @RequestParam String unit,
                              @RequestParam String room,
                              @RequestParam Integer year,
                              @RequestParam Integer month,
                              @RequestParam(required = false) BigDecimal rent,
                              @RequestParam(required = false) BigDecimal utilities,
                              @RequestParam(required = false) BigDecimal propertyFee,
                              HttpSession session) {
        checkAdmin(session);
        Map<String, Object> result = paymentService.sendBill(buildingId, unit, room,
                year, month, rent, utilities, propertyFee);
        logAction(session, "发送账单", "向" + buildingId + "栋" + unit + "单元" + room
                + "室发送" + year + "年" + month + "月账单，共" + result.get("count") + "人");
        return Result.ok("发送成功，共" + result.get("count") + "位住户", result);
    }

    /** 管理员查询所有账单（联表带住户+楼栋） */
    @GetMapping("/allBills")
    public Result<List<Payment>> allBills(HttpSession session) {
        checkAdmin(session);
        return Result.ok(paymentService.findAllBills());
    }

    /** 住户缴费（一人缴费，同房间同步） */
    @PostMapping("/pay")
    public Result<?> pay(@RequestParam Integer paymentId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        Resident resident = residentService.findByUserId(user.getUserId());
        if (resident == null) return Result.fail("未找到住户信息");
        paymentService.pay(resident.getResidentId(), paymentId);
        return Result.ok("缴费成功", null);
    }

    private void checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) throw new RuntimeException("未登录");
        if (user.getRole() != 1) throw new RuntimeException("无管理员权限");
    }

    private void logAction(HttpSession session, String type, String desc) {
        try {
            User user = (User) session.getAttribute("user");
            if (user == null) return;
            var admin = adminMapper.findByUserId(user.getUserId());
            int adminId = admin != null ? admin.getAdminId() : 0;
            operateLogService.log(adminId, type, desc, "127.0.0.1");
        } catch (Exception ignored) {}
    }
}
