package com.imooc.mall.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItem {
    private Long productId;
    private String productName;
    private String productImage;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal subtotal;
}
