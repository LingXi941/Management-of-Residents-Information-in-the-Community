package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.service.OperateLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/api/log")
public class LogController {

    private final OperateLogService operateLogService;

    public LogController(OperateLogService operateLogService) {
        this.operateLogService = operateLogService;
    }

    /** 管理员分页查询操作日志 */
    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != 1) {
            return Result.fail(403, "无权限");
        }
        return Result.ok(operateLogService.selectPage(page, size));
    }
}
