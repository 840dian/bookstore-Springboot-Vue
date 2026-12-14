package com.imooc.mall.service;

import com.imooc.mall.model.Order;
import com.imooc.mall.model.OrderItem;
import com.imooc.mall.model.Product;
import com.imooc.mall.model.Review;
import com.imooc.mall.repository.OrderRepository;
import com.imooc.mall.repository.ProductRepository;
import com.imooc.mall.repository.ReviewRepository;
import com.imooc.mall.utils.CollaborativeFilteringEngine;
import com.imooc.mall.utils.HybridRecommendationEngine;
import com.imooc.mall.utils.RecommendationEngine;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能推荐服务
 * 实时计算，准确推荐
 * 
 * 评价因素：
 * 1. 近期订单（最近30天权重最高）
 * 2. 我的近期评价（影响分类偏好）
 * 3. 订单书籍分类（分类偏好分析）
 * 4. 大家对该书的评价（书籍质量评分）
 */
@Service
public class RecommendationService {

    @Resource
    private OrderRepository orderRepository;

    @Resource
    private ReviewRepository reviewRepository;

    @Resource
    private ProductRepository productRepository;

    /**
     * 为用户推荐书籍（实时计算）
     * 
     * 推荐流程：
     * 1. 构建用户画像（分析近期订单和评价）
     * 2. 计算所有书籍的质量分数（大家的评价）
     * 3. 综合计算推荐分数
     * 4. 返回高质量推荐结果
     * 
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的书籍列表
     */
    public List<Product> recommendForUser(Long userId, int limit) {
        System.out.println("\n========== 智能推荐系统 - 用户" + userId + " ==========");
        long startTime = System.currentTimeMillis();
        
        // 1. 加载数据
        System.out.println("\n[步骤1] 加载数据");
        List<Order> allOrders = orderRepository.findByStatusIn(Arrays.asList(1, 2, 3));
        List<Review> allReviews = reviewRepository.findAll();
        List<Product> allProducts = productRepository.findByStatus(1);
        
        System.out.println("  - 订单数: " + allOrders.size());
        System.out.println("  - 评论数: " + allReviews.size());
        System.out.println("  - 在售产品数: " + allProducts.size());
        
        // 2. 构建映射关系
        Map<Long, Long> productCategoryMap = allProducts.stream()
                .filter(p -> p.getCategoryId() != null)
                .collect(Collectors.toMap(Product::getId, Product::getCategoryId));
        
        Map<Long, Integer> productSales = allProducts.stream()
                .collect(Collectors.toMap(Product::getId, Product::getSales));
        
        Set<Long> allProductIds = allProducts.stream()
                .map(Product::getId)
                .collect(Collectors.toSet());
        
        // 3. 按用户分组
        Map<Long, List<Order>> userOrders = allOrders.stream()
                .collect(Collectors.groupingBy(Order::getUserId));
        
        Map<Long, List<Review>> userReviews = allReviews.stream()
                .collect(Collectors.groupingBy(Review::getUserId));
        
        // 4. 构建用户画像
        System.out.println("\n[步骤2] 构建用户画像");
        List<Order> myOrders = userOrders.getOrDefault(userId, new ArrayList<>());
        List<Review> myReviews = userReviews.getOrDefault(userId, new ArrayList<>());
        
        if (myOrders.isEmpty()) {
            System.out.println("  - 新用户，返回热门书籍");
            return getHotProducts(limit);
        }
        
        RecommendationEngine.UserProfile userProfile = RecommendationEngine.buildUserProfile(
                userId, myOrders, myReviews, productCategoryMap);
        
        // 5. 计算书籍质量分数（大家的评价）
        System.out.println("\n[步骤3] 计算书籍质量分数（基于大家的评价）");
        Map<Long, RecommendationEngine.BookScore> bookScores = 
                RecommendationEngine.calculateBookScores(allReviews);
        
        // 6. 智能推荐
        System.out.println("\n[步骤4] 智能推荐算法");
        List<Long> recommendedProductIds = RecommendationEngine.recommend(
                userProfile, bookScores, productCategoryMap, productSales, 
                allProductIds, limit * 2);
        
        // 7. 优先推荐高质量书籍
        System.out.println("\n[步骤5] 筛选高质量书籍");
        Set<Long> highQualityBooks = RecommendationEngine.filterHighQualityBooks(bookScores, 0.6);
        System.out.println("  - 高质量书籍数: " + highQualityBooks.size());
        
        List<Long> finalRecommendations = new ArrayList<>();
        
        // 优先添加高质量推荐
        for (Long productId : recommendedProductIds) {
            if (highQualityBooks.contains(productId)) {
                finalRecommendations.add(productId);
                if (finalRecommendations.size() >= limit) {
                    break;
                }
            }
        }
        
        // 如果不够，添加其他推荐
        if (finalRecommendations.size() < limit) {
            for (Long productId : recommendedProductIds) {
                if (!finalRecommendations.contains(productId)) {
                    finalRecommendations.add(productId);
                    if (finalRecommendations.size() >= limit) {
                        break;
                    }
                }
            }
        }
        
        // 如果还不够，补充热门书籍
        if (finalRecommendations.size() < limit) {
            System.out.println("\n[步骤6] 补充热门书籍");
            List<Product> hotProducts = productRepository.findTop10ByStatusOrderBySalesDesc(1);
            for (Product product : hotProducts) {
                if (!userProfile.getPurchasedProducts().contains(product.getId()) &&
                    !finalRecommendations.contains(product.getId())) {
                    finalRecommendations.add(product.getId());
                    if (finalRecommendations.size() >= limit) {
                        break;
                    }
                }
            }
        }
        
        // 8. 获取产品详情
        System.out.println("\n[步骤7] 生成推荐结果");
        List<Product> recommendedProducts = new ArrayList<>();
        Map<String, Integer> categoryDistribution = new HashMap<>();
        Map<String, Double> categoryAvgRating = new HashMap<>();
        
        for (Long productId : finalRecommendations) {
            productRepository.findById(productId).ifPresent(product -> {
                recommendedProducts.add(product);
                
                String categoryName = product.getCategoryName() != null ? 
                        product.getCategoryName() : "未分类";
                categoryDistribution.put(categoryName, 
                        categoryDistribution.getOrDefault(categoryName, 0) + 1);
                
                // 统计平均评分
                RecommendationEngine.BookScore bookScore = bookScores.get(productId);
                if (bookScore != null) {
                    categoryAvgRating.put(categoryName, bookScore.getAverageRating());
                }
            });
        }
        
        // 9. 输出推荐结果
        System.out.println("\n========== 推荐结果 ==========");
        System.out.println("推荐数量: " + recommendedProducts.size() + "本");
        System.out.println("分类分布: " + categoryDistribution);
        System.out.println("\n推荐书籍:");
        
        for (int i = 0; i < recommendedProducts.size(); i++) {
            Product product = recommendedProducts.get(i);
            RecommendationEngine.BookScore bookScore = bookScores.get(product.getId());
            
            String scoreInfo = "";
            if (bookScore != null) {
                scoreInfo = String.format(" [评分:%.1f 好评率:%.0f%%]", 
                        bookScore.getAverageRating(), 
                        bookScore.getPositiveRatio() * 100);
            }
            
            System.out.println("  " + (i + 1) + ". " + product.getName() + 
                             " (" + product.getCategoryName() + ")" + scoreInfo);
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("\n计算耗时: " + (endTime - startTime) + "ms");
        System.out.println("========================================\n");
        
        return recommendedProducts;
    }
    
    /**
     * 获取热门书籍
     */
    private List<Product> getHotProducts(int limit) {
        List<Product> hotProducts = productRepository.findTop10ByStatusOrderBySalesDesc(1);
        return hotProducts.stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取用户推荐统计信息
     */
    public Map<String, Object> getRecommendationStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取用户订单
        List<Order> userOrders = orderRepository.findByStatusIn(Arrays.asList(1, 2, 3))
                .stream()
                .filter(o -> o.getUserId().equals(userId))
                .collect(Collectors.toList());
        
        // 获取用户评论
        List<Review> userReviews = reviewRepository.findAll()
                .stream()
                .filter(r -> r.getUserId().equals(userId))
                .collect(Collectors.toList());
        
        // 统计购买数量
        long purchasedCount = userOrders.stream()
                .filter(o -> o.getItems() != null)
                .mapToLong(o -> o.getItems().size())
                .sum();
        
        // 统计评论数量
        long reviewCount = userReviews.size();
        
        // 统计积极评论数量
        long positiveCount = userReviews.stream()
                .filter(r -> r.getRating() >= 4)
                .count();
        
        // 统计分类偏好
        Map<String, Integer> categoryPreferences = new HashMap<>();
        for (Order order : userOrders) {
            if (order.getItems() != null) {
                for (com.imooc.mall.model.OrderItem item : order.getItems()) {
                    productRepository.findById(item.getProductId()).ifPresent(product -> {
                        if (product.getCategoryName() != null) {
                            categoryPreferences.put(
                                    product.getCategoryName(),
                                    categoryPreferences.getOrDefault(product.getCategoryName(), 0) + 1
                            );
                        }
                    });
                }
            }
        }
        
        // 找出最喜欢的分类
        String favoriteCategory = categoryPreferences.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("暂无");
        
        // 计算平均评分
        double avgRating = userReviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        
        stats.put("purchasedCount", purchasedCount);
        stats.put("reviewCount", reviewCount);
        stats.put("positiveCount", positiveCount);
        stats.put("avgRating", avgRating);
        stats.put("categoryPreferences", categoryPreferences);
        stats.put("favoriteCategory", favoriteCategory);
        
        return stats;
    }
    
    /**
     * 使用基于用户的协同过滤推荐
     * 
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的书籍列表
     */
    public List<Product> recommendByUserBasedCF(Long userId, int limit) {
        System.out.println("\n========== 用户协同过滤推荐 - 用户" + userId + " ==========");
        
        // 加载数据
        List<Order> allOrders = orderRepository.findByStatusIn(Arrays.asList(1, 2, 3));
        List<Product> allProducts = productRepository.findByStatus(1);
        
        // 获取用户已购买的商品
        Set<Long> purchasedProducts = new HashSet<>();
        List<Order> userOrders = allOrders.stream()
                .filter(o -> o.getUserId().equals(userId))
                .collect(Collectors.toList());
        
        for (Order order : userOrders) {
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    purchasedProducts.add(item.getProductId());
                }
            }
        }
        
        // 使用基于用户的协同过滤
        List<Long> recommendedIds = CollaborativeFilteringEngine.userBasedRecommend(
                userId, allOrders, purchasedProducts, limit, 10);
        
        // 获取产品详情
        List<Product> recommendedProducts = new ArrayList<>();
        for (Long productId : recommendedIds) {
            productRepository.findById(productId).ifPresent(recommendedProducts::add);
        }
        
        return recommendedProducts;
    }
    
    /**
     * 使用混合推荐算法
     * 结合规则推荐和用户协同过滤，权重比例默认 0.7:0.3
     * 
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的书籍列表
     */
    public List<Product> recommendByHybrid(Long userId, int limit) {
        System.out.println("\n========== 混合推荐 - 用户" + userId + " ==========");
        long startTime = System.currentTimeMillis();
        
        // 1. 加载数据
        List<Order> allOrders = orderRepository.findByStatusIn(Arrays.asList(1, 2, 3));
        List<Review> allReviews = reviewRepository.findAll();
        List<Product> allProducts = productRepository.findByStatus(1);
        
        // 2. 构建映射关系
        Map<Long, Long> productCategoryMap = allProducts.stream()
                .filter(p -> p.getCategoryId() != null)
                .collect(Collectors.toMap(Product::getId, Product::getCategoryId));
        
        Map<Long, Integer> productSales = allProducts.stream()
                .collect(Collectors.toMap(Product::getId, Product::getSales));
        
        // 3. 计算用户购买次数（用于选择配置）
        int purchaseCount = 0;
        List<Order> userOrders = allOrders.stream()
                .filter(o -> o.getUserId().equals(userId))
                .collect(Collectors.toList());
        
        for (Order order : userOrders) {
            if (order.getItems() != null) {
                purchaseCount += order.getItems().size();
            }
        }
        
        // 4. 构建用户画像
        List<Review> userReviews = allReviews.stream()
                .filter(r -> r.getUserId().equals(userId))
                .collect(Collectors.toList());
        
        RecommendationEngine.UserProfile userProfile = RecommendationEngine.buildUserProfile(
                userId, userOrders, userReviews, productCategoryMap);
        
        // 如果是新用户，返回热门推荐
        if (userProfile.getPurchasedProducts().isEmpty()) {
            System.out.println("  - 新用户，返回热门书籍");
            return getHotProducts(limit);
        }
        
        // 5. 计算书籍质量分数
        Map<Long, RecommendationEngine.BookScore> bookScores = 
                RecommendationEngine.calculateBookScores(allReviews);
        
        // 6. 获取默认配置（统一使用规则推荐）
        HybridRecommendationEngine.HybridConfig config = 
                HybridRecommendationEngine.getDefaultConfig();
        
        System.out.println("[混合推荐] 配置权重 - 规则推荐: " + config.getContentBasedWeight() + 
                         ", 用户CF: " + config.getUserBasedCfWeight());
        
        // 7. 执行混合推荐
        List<Long> recommendedIds = HybridRecommendationEngine.hybridRecommend(
                userId, allOrders, allReviews, allProducts,
                userProfile, bookScores, productCategoryMap, productSales,
                limit * 2, config);
        
        // 8. 直接使用混合推荐结果（按综合分数排序）
        List<Long> finalRecommendations = recommendedIds.stream()
                .limit(limit)
                .collect(Collectors.toList());
        
        // 9. 获取产品详情
        List<Product> recommendedProducts = new ArrayList<>();
        for (Long productId : finalRecommendations) {
            productRepository.findById(productId).ifPresent(recommendedProducts::add);
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("\n混合推荐结果数量: " + recommendedProducts.size());
        System.out.println("计算耗时: " + (endTime - startTime) + "ms");
        
        return recommendedProducts;
    }
}
