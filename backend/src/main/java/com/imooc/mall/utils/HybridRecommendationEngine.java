package com.imooc.mall.utils;

import com.imooc.mall.model.Order;
import com.imooc.mall.model.Product;
import com.imooc.mall.model.Review;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 混合推荐引擎
 * 结合多种推荐算法，提供更精准的推荐结果
 * 
 * 算法组合：
 * 1. 基于内容的推荐（Content-Based）- 规则推荐
 * 2. 用户协同过滤（User-Based CF）
 * 
 * 采用加权融合策略，默认权重比例：规则推荐 0.7 : 协同过滤 0.3
 */
public class HybridRecommendationEngine {
    
    /**
     * 混合推荐结果
     */
    public static class HybridRecommendation {
        private Long productId;
        private double contentBasedScore;      // 基于内容的分数（规则推荐）
        private double userBasedCfScore;       // 用户协同过滤分数
        private double finalScore;             // 最终综合分数
        
        public HybridRecommendation(Long productId) {
            this.productId = productId;
        }
        
        public Long getProductId() {
            return productId;
        }
        
        public void setContentBasedScore(double contentBasedScore) {
            this.contentBasedScore = contentBasedScore;
        }
        
        public void setUserBasedCfScore(double userBasedCfScore) {
            this.userBasedCfScore = userBasedCfScore;
        }
        
        public void setFinalScore(double finalScore) {
            this.finalScore = finalScore;
        }
        
        public double getFinalScore() {
            return finalScore;
        }
    }
    
    /**
     * 混合推荐配置
     */
    public static class HybridConfig {
        private double contentBasedWeight;    // 基于内容的权重（规则推荐）
        private double userBasedCfWeight;     // 用户协同过滤权重
        
        public HybridConfig() {
            // 默认权重配置：规则推荐 0.7: 协同过滤 0.3
            // 完全使用协同过滤推荐
            this.contentBasedWeight = 0.7;    // 规则推荐
            this.userBasedCfWeight = 0.3;     // 协同过滤
        }
        
        public HybridConfig(double contentBasedWeight, double userBasedCfWeight) {
            this.contentBasedWeight = contentBasedWeight;
            this.userBasedCfWeight = userBasedCfWeight;
        }
        
        public double getContentBasedWeight() { return contentBasedWeight; }
        public double getUserBasedCfWeight() { return userBasedCfWeight; }
    }
    
    /**
     * 执行混合推荐
     * 
     * @param userId 用户ID
     * @param orders 所有订单
     * @param reviews 所有评论
     * @param products 所有产品
     * @param userProfile 用户画像
     * @param bookScores 书籍质量分数
     * @param productCategoryMap 产品分类映射
     * @param productSales 产品销量
     * @param topN 推荐数量
     * @param config 混合配置
     * @return 推荐的产品ID列表
     */
    public static List<Long> hybridRecommend(Long userId,
                                             List<Order> orders,
                                             List<Review> reviews,
                                             List<Product> products,
                                             RecommendationEngine.UserProfile userProfile,
                                             Map<Long, RecommendationEngine.BookScore> bookScores,
                                             Map<Long, Long> productCategoryMap,
                                             Map<Long, Integer> productSales,
                                             int topN,
                                             HybridConfig config) {
        
        System.out.println("\n========== 混合推荐引擎 - 用户" + userId + " ==========");
        long startTime = System.currentTimeMillis();
        
        Set<Long> purchasedProducts = userProfile.getPurchasedProducts();
        Set<Long> allProductIds = products.stream()
                .map(Product::getId)
                .collect(Collectors.toSet());
        
        // 1. 获取基于内容的推荐（规则推荐）
        System.out.println("\n[混合推荐] 获取基于内容的推荐（规则推荐）");
        List<Long> contentBasedRecs = RecommendationEngine.recommend(
                userProfile, bookScores, productCategoryMap, 
                productSales, allProductIds, topN * 3);
        
        // 2. 获取基于用户的协同过滤推荐
        System.out.println("\n[混合推荐] 获取基于用户的协同过滤推荐");
        List<Long> userBasedCfRecs = CollaborativeFilteringEngine.userBasedRecommend(
                userId, orders, purchasedProducts, topN * 3, 10);
        
        // 3. 构建推荐分数映射
        Map<Long, HybridRecommendation> recommendationMap = new HashMap<>();
        
        // 为每个推荐列表分配分数（基于排名的衰减）
        assignScores(recommendationMap, contentBasedRecs, "contentBased");
        assignScores(recommendationMap, userBasedCfRecs, "userBasedCf");
        
        // 4. 计算最终综合分数
        List<HybridRecommendation> finalRecommendations = new ArrayList<>();
        for (Map.Entry<Long, HybridRecommendation> entry : recommendationMap.entrySet()) {
            HybridRecommendation rec = entry.getValue();
            
            // 计算最终分数（加权求和）
            double finalScore = 
                    rec.contentBasedScore * config.getContentBasedWeight() +
                    rec.userBasedCfScore * config.getUserBasedCfWeight();
            
            rec.setFinalScore(finalScore);
            
            // 排除已购买的商品
            if (!purchasedProducts.contains(entry.getKey())) {
                finalRecommendations.add(rec);
            }
        }
        
        // 5. 按最终分数排序
        finalRecommendations.sort((r1, r2) -> Double.compare(r2.getFinalScore(), r1.getFinalScore()));
        
        // 6. 输出详细信息
        System.out.println("\n[混合推荐] 推荐详情（Top 10）:");
        finalRecommendations.stream().limit(10).forEach(rec -> {
            System.out.println(String.format("  产品ID:%d | 综合分数:%.4f | 规则推荐:%.4f | 用户CF:%.4f",
                    rec.getProductId(),
                    rec.getFinalScore(),
                    rec.contentBasedScore,
                    rec.userBasedCfScore));
        });
        
        // 7. 返回Top N
        List<Long> result = finalRecommendations.stream()
                .limit(topN)
                .map(HybridRecommendation::getProductId)
                .collect(Collectors.toList());
        
        long endTime = System.currentTimeMillis();
        System.out.println("\n[混合推荐] 推荐完成，推荐数量: " + result.size() + 
                         ", 耗时: " + (endTime - startTime) + "ms");
        System.out.println("========================================\n");
        
        return result;
    }
    
    /**
     * 根据排名为推荐结果分配分数
     */
    private static void assignScores(Map<Long, HybridRecommendation> recommendationMap,
                                     List<Long> recommendations,
                                     String scoreType) {
        double decayFactor = 0.95; // 排名衰减系数
        
        for (int i = 0; i < recommendations.size(); i++) {
            Long productId = recommendations.get(i);
            
            // 计算分数：排名越高分数越高，指数衰减
            double score = Math.pow(decayFactor, i);
            
            // 获取或创建推荐对象
            HybridRecommendation rec = recommendationMap.computeIfAbsent(
                    productId, HybridRecommendation::new);
            
            // 根据类型设置分数
            switch (scoreType) {
                case "contentBased":
                    rec.setContentBasedScore(score);
                    break;
                case "userBasedCf":
                    rec.setUserBasedCfScore(score);
                    break;
            }
        }
    }
    
    /**
     * 获取默认混合配置
     * 统一使用协同过滤推荐，权重为1.0
     */
    public static HybridConfig getDefaultConfig() {
        return new HybridConfig();
    }
}