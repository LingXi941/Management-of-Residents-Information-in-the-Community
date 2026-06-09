package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.AdminMapper;
import com.shopping.communitymanagement.service.OperateLogService;
import com.shopping.communitymanagement.service.ResidentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 住户信息控制器
 */
@RestController
@RequestMapping("/api/resident")
public class ResidentController {

    private final ResidentService residentService;
    private final OperateLogService operateLogService;
    private final AdminMapper adminMapper;

    public ResidentController(ResidentService residentService, OperateLogService operateLogService, AdminMapper adminMapper) {
        this.residentService = residentService;
        this.operateLogService = operateLogService;
        this.adminMapper = adminMapper;
    }

    /** 分页查询 */
    @GetMapping("/page")
    public Result<Map<String, Object>> page(@RequestParam(required = false) String name,
                                            @RequestParam(required = false) Integer buildingId,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> result = residentService.selectPage(name, buildingId, page, size);
        return Result.ok(result);
    }

    /** 查询住户详情 */
    @GetMapping("/detail")
    public Result<Resident> detail(@RequestParam Integer residentId) {
        return Result.ok(residentService.findById(residentId));
    }

    /** 当前登录用户查看自己的住户信息 */
    @GetMapping("/myInfo")
    public Result<Resident> myInfo(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        Resident resident = residentService.findByUserId(user.getUserId());
        return Result.ok(resident);
    }

    /** 管理员新增住户 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Resident resident, HttpSession session) {
        checkAdmin(session);
        residentService.add(resident);
        logAction(session, "新增住户", "新增住户：「" + resident.getName() + "」");
        return Result.ok("新增成功", null);
    }

    /** 管理员编辑住户 */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Resident resident, HttpSession session) {
        checkAdmin(session);
        residentService.updateByAdmin(resident);
        logAction(session, "编辑住户", "编辑住户ID：" + resident.getResidentId());
        return Result.ok("修改成功", null);
    }

    /** 普通住户编辑个人信息 */
    @PostMapping("/updateMyInfo")
    public Result<?> updateMyInfo(@RequestBody Resident resident, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        Resident myInfo = residentService.findByUserId(user.getUserId());
        if (myInfo == null) return Result.fail("未找到住户信息");
        resident.setResidentId(myInfo.getResidentId());
        residentService.updateByUser(resident);
        return Result.ok("修改成功", null);
    }

    /** 管理员删除住户 */
    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Integer residentId, HttpSession session) {
        checkAdmin(session);
        residentService.deleteById(residentId);
        logAction(session, "删除住户", "删除住户ID：" + residentId);
        return Result.ok("删除成功", null);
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
