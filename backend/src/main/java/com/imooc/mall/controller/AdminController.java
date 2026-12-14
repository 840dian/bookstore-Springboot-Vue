package com.imooc.mall.controller;

import com.imooc.mall.model.Admin;
import com.imooc.mall.model.OperationLog;
import com.imooc.mall.service.AdminService;
import com.imooc.mall.utils.ResultInfo;
import com.imooc.mall.utils.ResultInfoUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Resource
    private AdminService adminService;

    @Resource
    private HttpServletRequest request;

    /** 管理员登录 */
    @PostMapping("/login")
    public ResultInfo<Map<String, Object>> login(@RequestParam String username, @RequestParam String password) {
        try {
            String token = adminService.login(username, password);
            Admin admin = adminService.getAdminByToken(token);
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("admin", admin);
            adminService.saveLog(admin.getId(), admin.getUsername(), "login", "admin",
                    "管理员登录", request.getRemoteAddr());
            return ResultInfoUtil.buildSuccess(request.getServletPath(), data);
        } catch (RuntimeException e) {
            return ResultInfoUtil.buildError(0, e.getMessage(), request.getServletPath());
        }
    }

    /** 管理员退出登录 */
    @PostMapping("/logout")
    public ResultInfo<String> logout(@RequestParam String token) {
        Admin admin = adminService.getAdminByToken(token);
        if (admin != null) {
            adminService.saveLog(admin.getId(), admin.getUsername(), "logout", "admin",
                    "管理员退出", request.getRemoteAddr());
        }
        adminService.logout(token);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), "退出成功");
    }

    /** 获取管理员信息（通过Token） */
    @GetMapping("/info")
    public ResultInfo<Admin> getAdminInfo(@RequestParam String token) {
        Admin admin = adminService.getAdminByToken(token);
        if (admin == null) {
            return ResultInfoUtil.buildError(401, "Token无效或已过期", request.getServletPath());
        }
        return ResultInfoUtil.buildSuccess(request.getServletPath(), admin);
    }

    /** 获取操作日志列表（支持按管理员ID、操作类型筛选及分页） */
    @GetMapping("/logs")
    public ResultInfo<Page<OperationLog>> getLogs(
            @RequestParam(required = false) Long adminId,
            @RequestParam(required = false) String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<OperationLog> logs = adminService.getLogs(adminId, action, page, size);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), logs);
    }
}
