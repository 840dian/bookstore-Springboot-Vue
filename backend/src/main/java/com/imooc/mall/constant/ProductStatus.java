package com.imooc.mall.constant;

/**
 * 书籍状态常量
 */
public class ProductStatus {
    
    /**
     * 下架
     */
    public static final int OFF_SHELF = 0;
    
    /**
     * 上架
     */
    public static final int ON_SHELF = 1;
    
    /**
     * 待补货
     */
    public static final int RESTOCKING = 2;
    
    /**
     * 获取状态描述
     */
    public static String getStatusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case OFF_SHELF:
                return "下架";
            case ON_SHELF:
                return "上架";
            case RESTOCKING:
                return "待补货";
            default:
                return "未知";
        }
    }
}

