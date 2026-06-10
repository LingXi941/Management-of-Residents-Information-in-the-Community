package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.Building;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.AdminMapper;
import com.shopping.communitymanagement.mapper.BuildingMapper;
import com.shopping.communitymanagement.service.OperateLogService;
import com.shopping.communitymanagement.service.ResidentService;
import com.shopping.communitymanagement.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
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
    private final BuildingMapper buildingMapper;
    private final UserService userService;

    public ResidentController(ResidentService residentService, OperateLogService operateLogService,
                              AdminMapper adminMapper, BuildingMapper buildingMapper, UserService userService) {
        this.residentService = residentService;
        this.operateLogService = operateLogService;
        this.adminMapper = adminMapper;
        this.buildingMapper = buildingMapper;
        this.userService = userService;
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

    /** 当前登录用户查看自己的个人信息（账号信息 + 住户信息） */
    @GetMapping("/myInfo")
    public Result<Map<String, Object>> myInfo(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        Resident resident = residentService.findByUserId(user.getUserId());

        Map<String, Object> data = new HashMap<>();
        // 账号信息
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("phone", user.getPhone());
        data.put("createTime", user.getCreateTime());

        // 住户信息
        if (resident != null) {
            data.put("residentId", resident.getResidentId());
            data.put("name", resident.getName());
            data.put("gender", resident.getGender());
            data.put("idCard", resident.getIdCard());
            if (resident.getPhone() != null) data.put("phone", resident.getPhone());
            data.put("emergency", resident.getEmergency());
            data.put("buildingId", resident.getBuildingId());
            data.put("unit", resident.getUnit());
            data.put("room", resident.getRoom());
            data.put("residentType", resident.getResidentType());
            Building building = buildingMapper.findById(resident.getBuildingId());
            data.put("buildingName", building != null ? building.getBuildingName() : "");
        }

        return Result.ok(data);
    }

    /** 管理员新增住户 */
    @PostMapping("/add")
    public Result<Map<String, String>> add(@RequestBody Resident resident, HttpSession session) {
        checkAdmin(session);
        Map<String, Object> result = residentService.add(resident);
        // 返回自动创建的账号信息（含可能被修改的实际用户名）
        Map<String, String> info = new HashMap<>();
        info.put("username", (String) result.get("username"));
        info.put("residentId", String.valueOf(((Resident) result.get("resident")).getResidentId()));
        logAction(session, "新增住户", "新增住户：「" + resident.getName() + "」");
        return Result.ok("新增成功", info);
    }

    /** 管理员编辑住户 */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Resident resident, HttpSession session) {
        checkAdmin(session);
        residentService.updateByAdmin(resident);
        logAction(session, "编辑住户", "编辑住户ID：" + resident.getResidentId());
        return Result.ok("修改成功", null);
    }

    /** 普通住户编辑个人信息（账号 + 住户） */
    @PostMapping("/updateMyInfo")
    public Result<?> updateMyInfo(@RequestBody Map<String, String> params, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        Resident old = residentService.findByUserId(user.getUserId());
        if (old == null) return Result.fail("未找到住户信息");

        String realName = params.get("realName");
        String phone = params.get("phone");
        String gender = params.get("gender");
        String idCard = params.get("idCard");
        String emergency = params.get("emergency");

        // 更新 user 表：真实姓名、手机号
        if (realName != null || phone != null) {
            userService.updateProfile(user.getUserId(),
                    realName != null ? realName : user.getRealName(),
                    phone != null ? phone : user.getPhone());
            // 同步更新 session
            if (realName != null) user.setRealName(realName);
            if (phone != null) user.setPhone(phone);
            session.setAttribute("user", user);
        }

        // 更新 resident 表：姓名、性别、身份证、手机号、紧急联系人
        Resident resident = new Resident();
        resident.setResidentId(old.getResidentId());
        resident.setName(realName != null ? realName : old.getName());
        resident.setGender(gender != null ? gender : old.getGender());
        resident.setIdCard(idCard != null ? idCard : old.getIdCard());
        resident.setPhone(phone != null ? phone : old.getPhone());
        resident.setEmergency(emergency != null ? emergency : old.getEmergency());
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
