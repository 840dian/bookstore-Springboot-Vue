package com.imooc.mall.model;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    
    @Column(nullable = false)
    private Integer stock;
    
    @Column(name = "category_id")
    private Long categoryId;
    
    @Column(name = "category_name", length = 100)
    private String categoryName;
    
    @Column(length = 500)
    private String image;

    @Column(columnDefinition = "TEXT")
    private String images; // JSON格式存储图片列表
    
    @Column(nullable = false)
    private Integer status = 1; // 0-下架 1-上架 2-待补货
    
    @Column(nullable = false)
    private Integer sales = 0; // 销量
    
    @Column(precision = 3, scale = 1)
    private BigDecimal rating = BigDecimal.ZERO; // 评分（5星制，0-5，保留1位小数）
    
    @Column(columnDefinition = "TEXT")
    private String specifications; // JSON格式存储规格参数
    
    @Column(name = "create_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createTime;
    
    @Column(name = "update_time")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateTime;
}
