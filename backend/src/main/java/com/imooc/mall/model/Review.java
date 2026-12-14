package com.imooc.mall.model;

import lombok.Data;
import javax.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "user_name", length = 100)
    private String userName;
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "product_name", length = 200)
    private String productName;
    
    @Column(name = "product_image", length = 500)
    private String productImage;
    
    @Column(nullable = false)
    private Integer rating; // 1-5星
    
    @Column(columnDefinition = "TEXT")
    private String content;
    
    @Column(columnDefinition = "TEXT")
    private String images; // JSON格式存储图片列表
    
    @Column(length = 20)
    private String sentiment; // 情感倾向 positive-积极 neutral-中性 negative-消极
    
    @Column(name = "sentiment_score", precision = 5, scale = 2)
    private Double sentimentScore; // 情感得分
    
    @Column(nullable = false)
    private Integer status = 1; // 0-隐藏 1-显示
    
    @Column(name = "create_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createTime;
    
    @Column(name = "update_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateTime;
}

