package com.imooc.mall.utils;

import com.imooc.mall.model.Order;
import com.imooc.mall.model.OrderItem;
import com.imooc.mall.model.Review;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 智能推荐引擎
 * 基于多维度评价因素的实时推荐算法
 * 
 * 评价因素：
 * 1. 近期订单（最近30天权重最高）
 * 2. 我的近期评价（最近评价影响分类偏好）
 * 3. 订单书籍分类（分类偏好分析）
 * 4. 大家对该书的评价（书籍质量评分）
 */
public class RecommendationEngine {
    
    // 时间权重配置
    private static final int RECENT_DAYS = 30;           // 近期定义：30天
    private static final double TIME_DECAY_FACTOR = 0.5; // 时间衰减系数
    
    /**
     * 书籍评分信息
     */
    public static class BookScore {
        private Long productId;
        private double averageRating;      // 平均评分（1-5星）
        private int reviewCount;           // 评论数量
        private double positiveRatio;      // 好评率
        private double qualityScore;       // 综合质量分数
        
        public BookScore(Long productId) {
            this.productId = productId;
        }
        
        public void calculate(List<Review> reviews) {
            if (reviews.isEmpty()) {
                this.qualityScore = 0.0;
                return;
            }
            
            // 平均评分
            this.averageRating = reviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0.0);
            
            // 评论数量
            this.reviewCount = reviews.size();
            
            // 好评率（4-5星为好评）
            long positiveCount = reviews.stream()
                    .filter(r -> r.getRating() >= 4)
                    .count();
            this.positiveRatio = (double) positiveCount / reviewCount;
            
            // 综合质量分数 = 平均评分(60%) + 好评率(30%) + 评论数量权重(10%)
            double ratingScore = averageRating / 5.0;
            double reviewCountScore = Math.min(1.0, Math.log(reviewCount + 1) / Math.log(100));
            this.qualityScore = ratingScore * 0.6 + positiveRatio * 0.3 + reviewCountScore * 0.1;
        }
        
        public double getQualityScore() {
            return qualityScore;
        }
        
        public double getAverageRating() {
            return averageRating;
        }
        
        public double getPositiveRatio() {
            return positiveRatio;
        }
    }
    
    /**
     * 用户画像
     */
    public static class UserProfile {
        private Long userId;
        private Map<Long, Double> categoryScores;          // 分类偏好分数
        private Map<Long, Date> recentPurchases;           // 近期购买（产品ID -> 购买时间）
        private Map<Long, Double> recentReviewImpact;      // 近期评价影响（分类ID -> 影响分数）
        private Set<Long> purchasedProducts;               // 已购买产品
        
        public UserProfile(Long userId) {
            this.userId = userId;
            this.categoryScores = new HashMap<>();
            this.recentPurchases = new HashMap<>();
            this.recentReviewImpact = new HashMap<>();
            this.purchasedProducts = new HashSet<>();
        }
        
        public Long getUserId() {
            return userId;
        }
        
        public Map<Long, Double> getCategoryScores() {
            return categoryScores;
        }
        
        public Set<Long> getPurchasedProducts() {
            return purchasedProducts;
        }
        
        public void addCategoryScore(Long categoryId, double score) {
            categoryScores.put(categoryId, 
                    categoryScores.getOrDefault(categoryId, 0.0) + score);
        }
        
        public void addRecentPurchase(Long productId, Date purchaseTime) {
            recentPurchases.put(productId, purchaseTime);
            purchasedProducts.add(productId);
        }
        
        public void addReviewImpact(Long categoryId, double impact) {
            recentReviewImpact.put(categoryId, 
                    recentReviewImpact.getOrDefault(categoryId, 0.0) + impact);
        }
        
        public Map<Long, Double> getRecentReviewImpact() {
            return recentReviewImpact;
        }
    }
    
    /**
     * 计算时间权重
     * 近期行为权重更高，使用指数衰减
     */
    private static double calculateTimeWeight(Date actionTime) {
        if (actionTime == null) {
            return 0.3; // 默认权重
        }
        
        long currentTime = System.currentTimeMillis();
        long actionTimeMillis = actionTime.getTime();
        long daysDiff = TimeUnit.MILLISECONDS.toDays(currentTime - actionTimeMillis);
        
        if (daysDiff <= RECENT_DAYS) {
            // 近期行为：使用线性衰减，保持较高权重
            return 1.0 - (daysDiff / (double) RECENT_DAYS) * TIME_DECAY_FACTOR;
        } else {
            // 历史行为：使用指数衰减
            return TIME_DECAY_FACTOR * Math.exp(-(daysDiff - RECENT_DAYS) / 60.0);
        }
    }
    
    /**
     * 构建用户画像
     * 
     * @param userId 用户ID
     * @param orders 用户订单列表
     * @param reviews 用户评论列表
     * @param productCategoryMap 产品分类映射
     * @return 用户画像
     */
    public static UserProfile buildUserProfile(Long userId,
                                               List<Order> orders,
                                               List<Review> reviews,
                                               Map<Long, Long> productCategoryMap) {
        UserProfile profile = new UserProfile(userId);
        
        // 按时间排序（最近的在前）
        orders.sort((o1, o2) -> {
            Date t1 = o1.getPayTime() != null ? o1.getPayTime() : o1.getCreateTime();
            Date t2 = o2.getPayTime() != null ? o2.getPayTime() : o2.getCreateTime();
            return t2.compareTo(t1);
        });
        
        // 1. 分析近期订单
        System.out.println("[用户画像] 用户" + userId + "订单数: " + orders.size());
        
        for (Order order : orders) {
            Date orderTime = order.getPayTime() != null ? order.getPayTime() : order.getCreateTime();
            double timeWeight = calculateTimeWeight(orderTime);
            
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    Long productId = item.getProductId();
                    Long categoryId = productCategoryMap.get(productId);
                    
                    // 记录购买
                    profile.addRecentPurchase(productId, orderTime);
                    
                    // 分类偏好分数 = 购买数量 × 时间权重
                    if (categoryId != null) {
                        double score = item.getQuantity() * timeWeight;
                        profile.addCategoryScore(categoryId, score);
                    }
                }
            }
        }
        
        // 按时间排序评论（最近的在前）
        reviews.sort((r1, r2) -> r2.getCreateTime().compareTo(r1.getCreateTime()));
        
        // 2. 分析我的近期评价
        System.out.println("[用户画像] 用户" + userId + "评论数: " + reviews.size());
        
        for (Review review : reviews) {
            Date reviewTime = review.getCreateTime();
            double timeWeight = calculateTimeWeight(reviewTime);
            
            Long productId = review.getProductId();
            Long categoryId = productCategoryMap.get(productId);
            
            if (categoryId != null) {
                // 评价影响 = (评分/5 - 0.5) × 2 × 时间权重
                // 5星: +1.0, 4星: +0.6, 3星: +0.2, 2星: -0.2, 1星: -0.6
                double ratingImpact = ((review.getRating() / 5.0) - 0.5) * 2 * timeWeight;
                
                // 情感分析影响
                double sentimentImpact = 0.0;
                if (review.getSentimentScore() != null) {
                    sentimentImpact = (review.getSentimentScore() / 100.0) * timeWeight;
                }
                
                // 综合影响 = 评分影响(70%) + 情感影响(30%)
                double totalImpact = ratingImpact * 0.7 + sentimentImpact * 0.3;
                
                // 更新分类偏好
                profile.addCategoryScore(categoryId, totalImpact);
                profile.addReviewImpact(categoryId, totalImpact);
            }
        }
        
        System.out.println("[用户画像] 分类偏好: " + profile.getCategoryScores());
        System.out.println("[用户画像] 评价影响: " + profile.getRecentReviewImpact());
        
        return profile;
    }
    
    /**
     * 计算所有书籍的质量分数
     * 
     * @param allReviews 所有评论
     * @return 书籍质量分数映射
     */
    public static Map<Long, BookScore> calculateBookScores(List<Review> allReviews) {
        Map<Long, List<Review>> productReviews = allReviews.stream()
                .collect(Collectors.groupingBy(Review::getProductId));
        
        Map<Long, BookScore> bookScores = new HashMap<>();
        
        for (Map.Entry<Long, List<Review>> entry : productReviews.entrySet()) {
            Long productId = entry.getKey();
            List<Review> reviews = entry.getValue();
            
            BookScore score = new BookScore(productId);
            score.calculate(reviews);
            bookScores.put(productId, score);
        }
        
        System.out.println("[书籍评分] 共计算" + bookScores.size() + "本书的质量分数");
        
        return bookScores;
    }
    
    /**
     * 智能推荐算法
     * 
     * @param userProfile 用户画像
     * @param bookScores 书籍质量分数
     * @param productCategoryMap 产品分类映射
     * @param productSales 产品销量
     * @param allProducts 所有产品ID
     * @param topN 推荐数量
     * @return 推荐的产品ID列表
     */
    public static List<Long> recommend(UserProfile userProfile,
                                       Map<Long, BookScore> bookScores,
                                       Map<Long, Long> productCategoryMap,
                                       Map<Long, Integer> productSales,
                                       Set<Long> allProducts,
                                       int topN) {
        
        Map<Long, Double> categoryScores = userProfile.getCategoryScores();
        Set<Long> purchasedProducts = userProfile.getPurchasedProducts();
        
        if (categoryScores.isEmpty()) {
            System.out.println("[推荐算法] 用户无购买历史");
            return new ArrayList<>();
        }
        
        // 找出用户最喜欢的分类
        double maxCategoryScore = categoryScores.values().stream()
                .max(Double::compare)
                .orElse(1.0);
        
        System.out.println("[推荐算法] 最高分类分数: " + maxCategoryScore);
        
        // 为每个产品计算推荐分数
        Map<Long, Double> recommendScores = new HashMap<>();
        
        for (Long productId : allProducts) {
            // 排除已购买的产品
            if (purchasedProducts.contains(productId)) {
                continue;
            }
            
            Long categoryId = productCategoryMap.get(productId);
            if (categoryId == null) {
                continue;
            }
            
            // 1. 分类匹配分数（40%）
            double categoryScore = categoryScores.getOrDefault(categoryId, 0.0);
            double categoryMatchScore = (categoryScore / maxCategoryScore) * 0.4;
            
            // 2. 书籍质量分数（40%）
            BookScore bookScore = bookScores.get(productId);
            double qualityScore = 0.0;
            if (bookScore != null) {
                qualityScore = bookScore.getQualityScore() * 0.4;
            }
            
            // 3. 热度分数（20%）
            int sales = productSales.getOrDefault(productId, 0);
            double popularityScore = Math.min(1.0, Math.log(sales + 1) / Math.log(1000)) * 0.2;
            
            // 综合推荐分数
            double finalScore = categoryMatchScore + qualityScore + popularityScore;
            
            // 如果用户近期对该分类有积极评价，额外加成
            Map<Long, Double> reviewImpact = userProfile.getRecentReviewImpact();
            if (reviewImpact.containsKey(categoryId) && reviewImpact.get(categoryId) > 0) {
                finalScore *= 1.2; // 20%加成
            }
            
            recommendScores.put(productId, finalScore);
        }
        
        System.out.println("[推荐算法] 计算出" + recommendScores.size() + "个候选产品");
        
        // 按分数排序，返回Top N
        List<Long> result = recommendScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 输出推荐详情
        System.out.println("[推荐算法] Top " + Math.min(5, result.size()) + " 推荐:");
        result.stream().limit(5).forEach(productId -> {
            double score = recommendScores.get(productId);
            Long categoryId = productCategoryMap.get(productId);
            BookScore bookScore = bookScores.get(productId);
            System.out.println("  产品" + productId + 
                             " 分类" + categoryId + 
                             " 分数:" + String.format("%.3f", score) +
                             (bookScore != null ? 
                                     " 评分:" + String.format("%.1f", bookScore.getAverageRating()) +
                                     " 好评率:" + String.format("%.0f%%", bookScore.getPositiveRatio() * 100) : ""));
        });
        
        return result;
    }
    
    /**
     * 过滤高质量书籍
     * 
     * @param bookScores 书籍质量分数
     * @param minQualityScore 最低质量分数
     * @return 高质量书籍ID集合
     */
    public static Set<Long> filterHighQualityBooks(Map<Long, BookScore> bookScores, 
                                                   double minQualityScore) {
        return bookScores.entrySet().stream()
                .filter(e -> e.getValue().getQualityScore() >= minQualityScore)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }
}
