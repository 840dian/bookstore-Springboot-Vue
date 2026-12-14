package com.imooc.mall.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.imooc.mall.model.Order;
import com.imooc.mall.model.OrderItem;
import com.imooc.mall.model.User;
import com.imooc.mall.model.request.ChangePasswordRequest;
import com.imooc.mall.service.OrderService;
import com.imooc.mall.utils.JsonUtil;
import com.imooc.mall.utils.ResultInfo;
import com.imooc.mall.utils.ResultInfoUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class OrderController {

    @Resource
    private OrderService orderService;

    @Resource
    private HttpServletRequest request;

    /** 获取订单列表（支持按用户ID、关键词、状态筛选及分页） */
    @GetMapping("/orders")
    public ResultInfo<Page<Order>> getOrders(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Order> orders;
        if (userId != null) {
            orders = orderService.getUserOrders(userId, status, page, size);
        } else {
            orders = orderService.getAllOrders(keyword, status, page, size);
        }
        return ResultInfoUtil.buildSuccess(request.getServletPath(), orders);
    }

    /** 根据订单ID查询订单详情 */
    @GetMapping("/orders/{id}")
    public ResultInfo<Order> getOrder(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), order);
    }

    /** 创建订单（含订单项解析和库存扣减） */
    @PostMapping("/orders")
    public ResultInfo<Order> createOrder(@RequestBody Map<String, Object> orderData) {
        try {
            Order order = new Order();
            order.setUserId(Long.parseLong(orderData.get("userId").toString()));
            order.setUserName((String) orderData.get("userName"));
            
            // 解析订单项
            List<OrderItem> items = JsonUtil.fromJson(
                JsonUtil.toJson(orderData.get("items")), 
                new TypeReference<List<OrderItem>>() {}
            );
            
            Order saved = orderService.createOrder(order, items);
            return ResultInfoUtil.buildSuccess(request.getServletPath(), saved);
        } catch (RuntimeException e) {
            return ResultInfoUtil.buildError(0, e.getMessage(), request.getServletPath());
        }
    }

    /** 更新订单状态 */
    @PutMapping("/orders/{id}/status")
    public ResultInfo<Order> updateOrderStatus(@PathVariable Long id, @RequestParam Integer status) {
        Order order = orderService.updateOrderStatus(id, status);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), order);
    }

    /** 订单支付（将状态改为已支付） */
    @PutMapping("/orders/{id}/pay")
    public ResultInfo<Order> payOrder(@PathVariable Long id) {
        Order order = orderService.updateOrderStatus(id, 1);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), order);
    }

    /** 取消订单（恢复库存） */
    @PutMapping("/orders/{id}/cancel")
    public ResultInfo<Order> cancelOrder(@PathVariable Long id) {
        Order order = orderService.updateOrderStatus(id, 4);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), order);
    }

    /** 删除订单 */
    @DeleteMapping("/orders/{id}")
    public ResultInfo<String> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), "删除成功");
    }

    /** 用户登录 */
    @PostMapping("/user/login")
    public ResultInfo<Map<String, Object>> login(@RequestParam String mobile, @RequestParam String password) {
        try {
            String token = orderService.login(mobile, password);
            User user = orderService.getUserByMobile(mobile);
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);
            return ResultInfoUtil.buildSuccess(request.getServletPath(), data);
        } catch (RuntimeException e) {
            return ResultInfoUtil.buildError(0, e.getMessage(), request.getServletPath());
        }
    }

    /** 用户注册 */
    @PostMapping("/user/register")
    public ResultInfo<Map<String, Object>> register(@RequestParam String mobile, @RequestParam String password,
                                                     @RequestParam(required = false) String username) {
        try {
            User user = orderService.register(mobile, password, username);
            String token = orderService.login(mobile, password);
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);
            return ResultInfoUtil.buildSuccess(request.getServletPath(), data);
        } catch (RuntimeException e) {
            return ResultInfoUtil.buildError(0, e.getMessage(), request.getServletPath());
        }
    }

    /** 用户退出登录 */
    @PostMapping("/user/logout")
    public ResultInfo<String> logout(@RequestParam String token) {
        orderService.logout(token);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), "退出成功");
    }

    /** 修改密码 */
    @PutMapping("/user/password")
    public ResultInfo<String> changePassword(@RequestBody ChangePasswordRequest requestBody) {
        try {
            String mobile = requestBody.getMobile();
            String oldPassword = requestBody.getOldPassword();
            String newPassword = requestBody.getNewPassword();
            
            orderService.changePassword(mobile, oldPassword, newPassword);
            return ResultInfoUtil.buildSuccess(request.getServletPath(), "密码修改成功");
        } catch (RuntimeException e) {
            return ResultInfoUtil.buildError(0, e.getMessage(), request.getServletPath());
        }
    }

    /** 获取用户信息（通过Token） */
    @GetMapping("/user/info")
    public ResultInfo<User> getUserInfo(@RequestParam String token) {
        User user = orderService.getUserByToken(token);
        if (user == null) {
            return ResultInfoUtil.buildError(401, "Token无效或已过期", request.getServletPath());
        }
        return ResultInfoUtil.buildSuccess(request.getServletPath(), user);
    }

    /** 更新用户信息 */
    @PutMapping("/user/info")
    public ResultInfo<User> updateUserInfo(@RequestBody User user) {
        User updated = orderService.updateUser(user);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), updated);
    }

    /** 获取用户列表（支持按状态、关键词筛选及分页） */
    @GetMapping("/users")
    public ResultInfo<Page<User>> getUsers(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<User> users = orderService.getAllUsers(status, keyword, page, size);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), users);
    }

    /** 根据用户ID查询用户详情 */
    @GetMapping("/users/{id}")
    public ResultInfo<User> getUser(@PathVariable Long id) {
        User user = orderService.getUserById(id);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), user);
    }

    /** 创建用户 */
    @PostMapping("/users")
    public ResultInfo<User> createUser(@RequestBody User user) {
        User saved = orderService.saveUser(user);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), saved);
    }

    /** 更新用户状态 */
    @PutMapping("/users/{id}/status")
    public ResultInfo<User> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = orderService.updateUserStatus(id, status);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), user);
    }

    /** 获取统计数据（用户数、订单数、销售额等） */
    @GetMapping("/statistics")
    public ResultInfo<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = orderService.getStatistics();
        return ResultInfoUtil.buildSuccess(request.getServletPath(), stats);
    }
}
