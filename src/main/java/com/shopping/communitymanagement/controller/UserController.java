package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.AdminMapper;
import com.shopping.communitymanagement.service.OperateLogService;
import com.shopping.communitymanagement.service.ResidentService;
import com.shopping.communitymanagement.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final OperateLogService operateLogService;
    private final AdminMapper adminMapper;
    private final ResidentService residentService;

    public UserController(UserService userService, OperateLogService operateLogService,
                          AdminMapper adminMapper, ResidentService residentService) {
        this.userService = userService;
        this.operateLogService = operateLogService;
        this.adminMapper = adminMapper;
        this.residentService = residentService;
    }

    /** 用户注册 */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        userService.register(user);
        return Result.ok("注册成功", null);
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<User> login(@RequestBody User user, HttpSession session) {
        User loginUser = userService.login(user.getUsername(), user.getPwd());
        session.setAttribute("user", loginUser);
        return Result.ok("登录成功", loginUser);
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<?> logout(HttpSession session) {
        session.removeAttribute("user");
        return Result.ok("已退出", null);
    }

    /** 获取当前登录用户 */
    @GetMapping("/current")
    public Result<User> current(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.fail(401, "未登录");
        }
        return Result.ok(user);
    }

    /** 修改密码 */
    @PostMapping("/changePwd")
    public Result<?> changePwd(@RequestParam String oldPwd,
                               @RequestParam String newPwd,
                               HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        userService.changePwd(user.getUserId(), oldPwd, newPwd);
        return Result.ok("密码修改成功", null);
    }

    /** 管理员查询所有住户账号 */
    @GetMapping("/list")
    public Result<List<User>> list(HttpSession session) {
        checkAdmin(session);
        List<User> list = userService.findAllResidents();
        return Result.ok(list);
    }

    /** 管理员启用/禁用账号 */
    @PostMapping("/toggleStatus")
    public Result<?> toggleStatus(@RequestParam Integer userId,
                                  @RequestParam Integer status,
                                  HttpSession session) {
        checkAdmin(session);
        userService.toggleStatus(userId, status);
        logAction(session, "账号管理", (status == 1 ? "启用" : "禁用") + "账号ID：" + userId);
        return Result.ok("操作成功", null);
    }

    /** 管理员修改住户类型（户主/成员） */
    @PostMapping("/changeResidentType")
    public Result<?> changeResidentType(@RequestParam Integer residentId,
                                        @RequestParam Integer residentType,
                                        HttpSession session) {
        checkAdmin(session);
        residentService.changeResidentType(residentId, residentType);
        String typeName = residentType == 1 ? "户主" : "成员";
        logAction(session, "角色定位", "将住户ID" + residentId + "设为" + typeName);
        return Result.ok("已设为" + typeName, null);
    }

    /** 查询待审批的管理员注册 */
    @GetMapping("/pendingAdmins")
    public Result<List<User>> pendingAdmins(HttpSession session) {
        checkAdmin(session);
        List<User> list = userService.findAllAdmins();
        return Result.ok(list);
    }

    /** 审批管理员注册（通过/拒绝） */
    @PostMapping("/approveAdmin")
    public Result<?> approveAdmin(@RequestParam Integer userId,
                                  @RequestParam Integer approvalStatus,
                                  HttpSession session) {
        User admin = checkAdmin(session);
        if (approvalStatus != 1 && approvalStatus != 2) {
            return Result.fail("审批状态非法");
        }
        userService.approveAdmin(userId, approvalStatus, admin.getUserId());
        String action = approvalStatus == 1 ? "通过" : "拒绝";
        logAction(session, "管理员审批", action + "用户ID" + userId + "的管理员注册申请");
        return Result.ok("已" + action, null);
    }

    private User checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) throw new RuntimeException("未登录");
        if (user.getRole() != 1) throw new RuntimeException("无管理员权限");
        return user;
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
