package com.imooc.mall.service;

import com.imooc.mall.model.Admin;
import com.imooc.mall.model.OperationLog;
import com.imooc.mall.repository.AdminRepository;
import com.imooc.mall.repository.OperationLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class AdminService {

    @Resource
    private AdminRepository adminRepository;

    @Resource
    private OperationLogRepository operationLogRepository;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String ADMIN_TOKEN_KEY = "admin:token:";

    /** 管理员登录 */
    public String login(String username, String password) {
        Admin admin = adminRepository.findByUsername(username);
        if (admin == null) {
            throw new RuntimeException("管理员不存在");
        }
        if (admin.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        if (!password.equals(admin.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        String tokenKey = ADMIN_TOKEN_KEY + token;
        redisTemplate.opsForValue().set(tokenKey, admin.getId().toString(), 8, TimeUnit.HOURS);
        admin.setLastLoginTime(new Date());
        adminRepository.save(admin);
        return token;
    }

    /** 根据token获取管理员 */
    public Admin getAdminByToken(String token) {
        String tokenKey = ADMIN_TOKEN_KEY + token;
        String adminId = (String) redisTemplate.opsForValue().get(tokenKey);
        if (adminId == null) {
            return null;
        }
        return adminRepository.findById(Long.parseLong(adminId)).orElse(null);
    }

    /** 管理员退出登录 */
    public void logout(String token) {
        String tokenKey = ADMIN_TOKEN_KEY + token;
        redisTemplate.delete(tokenKey);
    }

    /** 保存操作日志 */
    public void saveLog(Long adminId, String adminName, String action, String module, String description, String ip) {
        OperationLog log = new OperationLog();
        log.setAdminId(adminId);
        log.setAdminName(adminName);
        log.setAction(action);
        log.setModule(module);
        log.setDescription(description);
        log.setIp(ip);
        log.setCreateTime(new Date());
        operationLogRepository.save(log);
    }

    /** 获取操作日志列表（支持管理员ID、操作类型筛选及分页） */
    public Page<OperationLog> getLogs(Long adminId, String action, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        if (adminId != null && action != null && !action.isEmpty()) {
            return operationLogRepository.findByAdminIdAndAction(adminId, action, pageable);
        }
        if (adminId != null) {
            return operationLogRepository.findByAdminId(adminId, pageable);
        }
        if (action != null && !action.isEmpty()) {
            return operationLogRepository.findByAction(action, pageable);
        }
        return operationLogRepository.findAll(pageable);
    }

    @PostConstruct
    public void initAdmin() {
        Admin admin = adminRepository.findByUsername("admin");
        if (admin == null) {
            admin = new Admin();
            admin.setUsername("admin");
            admin.setPassword("123456");
            admin.setRealName("超级管理员");
            admin.setRole(1);
            admin.setStatus(1);
            admin.setCreateTime(new Date());
            admin.setUpdateTime(new Date());
            adminRepository.save(admin);
        }
    }
}
