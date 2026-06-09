package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.OperateLog;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.service.OperateLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    /** 管理员查询操作日志 */
    @GetMapping("/list")
    public Result<List<OperateLog>> list(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != 1) {
            return Result.fail(403, "无权限");
        }
        return Result.ok(operateLogService.findAll());
    }
}
