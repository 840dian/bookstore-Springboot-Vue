package com.imooc.mall.service;

import com.imooc.mall.model.Order;
import com.imooc.mall.model.OrderItem;
import com.imooc.mall.model.Product;
import com.imooc.mall.model.User;
import com.imooc.mall.repository.OrderRepository;
import com.imooc.mall.repository.ProductRepository;
import com.imooc.mall.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class OrderService {

    @Resource
    private OrderRepository orderRepository;

    @Resource
    private UserRepository userRepository;

    @Resource
    private ProductRepository productRepository;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String USER_TOKEN_KEY = "user:token:";

    /** 创建订单（含库存扣减） */
    @Transactional
    public Order createOrder(Order order, List<OrderItem> itemList) {
        if (itemList != null && !itemList.isEmpty()) {
            for (OrderItem item : itemList) {
                Product product = productRepository.findById(item.getProductId()).orElse(null);
                if (product == null) {
                    throw new RuntimeException("书籍不存在: " + item.getProductName());
                }
                if (product.getStock() < item.getQuantity()) {
                    throw new RuntimeException("书籍库存不足: " + item.getProductName());
                }
            }
        }

        order.setOrderNo(System.currentTimeMillis() + "");
        order.setStatus(0);
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());
        
        BigDecimal total = BigDecimal.ZERO;
        if (itemList != null && !itemList.isEmpty()) {
            for (OrderItem item : itemList) {
                item.setSubtotal(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
                total = total.add(item.getSubtotal());

                // 扣减库存
                Product product = productRepository.findById(item.getProductId()).orElse(null);
                if (product != null) {
                    product.setStock(product.getStock() - item.getQuantity());
                    product.setSales(product.getSales() + item.getQuantity());
                    product.setUpdateTime(new Date());
                    
                    // 如果库存为0且当前状态为上架，则改为待补货
                    if (product.getStock() == 0 && product.getStatus() == 1) {
                        product.setStatus(2); // 待补货
                    }
                    
                    productRepository.save(product);
                }
            }
            // 将订单项转为JSON存储
            order.setItems(itemList);
        }
        
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    /** 根据订单ID查询订单 */
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    /** 根据订单号查询订单 */
    public Order getOrderByOrderNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo);
    }

    /** 获取用户订单列表（支持状态筛选及分页） */
    public Page<Order> getUserOrders(Long userId, Integer status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        if (status != null) {
            return orderRepository.findByUserIdAndStatus(userId, status, pageable);
        }
        return orderRepository.findByUserId(userId, pageable);
    }

    /** 获取所有订单（支持关键词、状态筛选及分页） */
    public Page<Order> getAllOrders(String keyword, Integer status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        if (keyword != null && !keyword.isEmpty() && status != null) {
            // 同时按订单号和用户名模糊查询，并按状态筛选
            return orderRepository.searchByKeywordAndStatus(keyword, status, pageable);
        } else if (keyword != null && !keyword.isEmpty()) {
            // 按订单号或用户名模糊查询
            return orderRepository.searchByKeyword(keyword, pageable);
        } else if (status != null) {
            return orderRepository.findByStatus(status, pageable);
        }
        return orderRepository.findAll(pageable);
    }

    /** 更新订单状态（取消时恢复库存） */
    @Transactional
    public Order updateOrderStatus(Long id, Integer status) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        // 取消订单时恢复库存
        if (status == 4 && order.getStatus() == 0 && order.getItems() != null) {
            List<OrderItem> items = order.getItems();
            for (OrderItem item : items) {
                Product product = productRepository.findById(item.getProductId()).orElse(null);
                if (product != null) {
                    product.setStock(product.getStock() + item.getQuantity());
                    product.setSales(product.getSales() - item.getQuantity());
                    product.setUpdateTime(new Date());
                    
                    // 如果库存大于0且当前状态为待补货，则改为上架
                    if (product.getStock() > 0 && product.getStatus() == 2) {
                        product.setStatus(1); // 上架
                    }
                    
                    productRepository.save(product);
                }
            }
        }

        order.setStatus(status);
        order.setUpdateTime(new Date());
        if (status == 1) {
            order.setPayTime(new Date());
        }
        return orderRepository.save(order);
    }

    /** 删除订单 */
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    /** 保存用户 */
    public User saveUser(User user) {
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getRole() == null) {
            user.setRole(0);
        }
        return userRepository.save(user);
    }

    /** 根据用户ID查询用户 */
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    /** 根据手机号查询用户 */
    public User getUserByMobile(String mobile) {
        return userRepository.findByMobile(mobile);
    }

    /** 获取所有用户（支持状态、关键词筛选及分页） */
    public Page<User> getAllUsers(Integer status, String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        if (keyword != null && !keyword.isEmpty()) {
            return userRepository.findByUsernameContaining(keyword, pageable);
        }
        if (status != null) {
            return userRepository.findByStatus(status, pageable);
        }
        return userRepository.findAll(pageable);
    }

    @Transactional
    /** 更新用户状态 */
    public User updateUserStatus(Long id, Integer status) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setStatus(status);
            user.setUpdateTime(new Date());
            return userRepository.save(user);
        }
        return null;
    }

    /** 更新用户信息 */
    public User updateUser(User user) {
        user.setUpdateTime(new Date());
        return userRepository.save(user);
    }

    /** 用户注册 */
    public User register(String mobile, String password, String username) {
        User existUser = userRepository.findByMobile(mobile);
        if (existUser != null) {
            throw new RuntimeException("该手机号已注册");
        }
        User user = new User();
        user.setMobile(mobile);
        user.setPassword(password);
        user.setUsername(username != null ? username : "用户" + mobile.substring(mobile.length() - 4));
        user.setStatus(1);
        user.setRole(0);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        return userRepository.save(user);
    }

    /** 用户登录 */
    public String login(String mobile, String password) {
        User user = userRepository.findByMobile(mobile);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }
        if (!password.equals(user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        String tokenKey = USER_TOKEN_KEY + token;
        redisTemplate.opsForValue().set(tokenKey, user.getId().toString(), 2, TimeUnit.HOURS);
        user.setLastLoginTime(new Date());
        userRepository.save(user);
        return token;
    }

    /** 根据token获取用户 */
    public User getUserByToken(String token) {
        String tokenKey = USER_TOKEN_KEY + token;
        String userId = (String) redisTemplate.opsForValue().get(tokenKey);
        if (userId == null) {
            return null;
        }
        return userRepository.findById(Long.parseLong(userId)).orElse(null);
    }

    /** 用户退出登录 */
    public void logout(String token) {
        String tokenKey = USER_TOKEN_KEY + token;
        redisTemplate.delete(tokenKey);
    }

    /** 修改密码（通过手机号+原密码验证） */
    public void changePassword(String mobile, String oldPassword, String newPassword) {
        User user = userRepository.findByMobile(mobile);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!oldPassword.equals(user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        if (oldPassword.equals(newPassword)) {
            throw new RuntimeException("新密码不能与原密码相同");
        }
        user.setPassword(newPassword);
        user.setUpdateTime(new Date());
        userRepository.save(user);
    }

    /** 获取统计数据 */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.countByStatus(1));
        stats.put("totalOrders", orderRepository.count());
        stats.put("pendingOrders", orderRepository.countByStatus(0));
        stats.put("completedOrders", orderRepository.countByStatus(3));

        List<Order> paidOrders = orderRepository.findByStatusIn(Arrays.asList(1, 2, 3));
        BigDecimal totalSales = paidOrders.stream()
                .map(Order::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalSales", totalSales);

        return stats;
    }
}
