package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.Building;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.AdminMapper;
import com.shopping.communitymanagement.service.BuildingService;
import com.shopping.communitymanagement.service.OperateLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 楼栋控制器
 */
@RestController
@RequestMapping("/api/building")
public class BuildingController {

    private final BuildingService buildingService;
    private final OperateLogService operateLogService;
    private final AdminMapper adminMapper;

    public BuildingController(BuildingService buildingService, OperateLogService operateLogService, AdminMapper adminMapper) {
        this.buildingService = buildingService;
        this.operateLogService = operateLogService;
        this.adminMapper = adminMapper;
    }

    /** 查询所有楼栋（公开），支持排序 */
    @GetMapping("/list")
    public Result<List<Building>> list(@RequestParam(defaultValue = "asc") String order) {
        boolean asc = !"desc".equalsIgnoreCase(order);
        return Result.ok(buildingService.findAllActive(asc));
    }

    /** 管理员新增楼栋 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Building building, HttpSession session) {
        checkAdmin(session);
        buildingService.add(building);
        logAction(session, "新增楼栋", "新增楼栋：「" + building.getBuildingName() + "」");
        return Result.ok("新增成功", null);
    }

    /** 管理员编辑楼栋 */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Building building, HttpSession session) {
        checkAdmin(session);
        buildingService.update(building);
        logAction(session, "编辑楼栋", "编辑楼栋ID：" + building.getBuildingId());
        return Result.ok("修改成功", null);
    }

    /** 管理员删除楼栋 */
    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Integer buildingId, HttpSession session) {
        checkAdmin(session);
        buildingService.deleteById(buildingId);
        logAction(session, "删除楼栋", "删除楼栋ID：" + buildingId);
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
