package com.imooc.mall.model;

import com.imooc.mall.config.OrderItemListConverter;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_no", nullable = false, unique = true, length = 50)
    private String orderNo;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "user_name", length = 100)
    private String userName;
    
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    @Column(nullable = false)
    private Integer status = 0; // 0-待支付 1-已支付 2-已发货 3-已完成 4-已取消
    
    @Column(name = "order_type", nullable = false)
    private Integer orderType = 0; // 0-普通订单 1-抢购订单
    
    @Column(name = "seckill_id")
    private Long seckillId; // 抢购活动ID
    
    @Column(name = "payment_method")
    private Integer paymentMethod; // 0-微信 1-支付宝
    
    @Convert(converter = OrderItemListConverter.class)
    @Column(columnDefinition = "json")
    private List<OrderItem> items; // 订单项列表
    
    @Column(name = "create_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createTime;
    
    @Column(name = "update_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateTime;
    
    @Column(name = "pay_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date payTime;
    
}
