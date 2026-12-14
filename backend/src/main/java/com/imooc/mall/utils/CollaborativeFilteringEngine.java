package com.imooc.mall.utils;

import com.imooc.mall.model.Order;
import com.imooc.mall.model.OrderItem;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 协同过滤推荐引擎
 * 基于用户行为的相似性进行推荐
 * 
 * 算法类型：
 * 1. User-Based CF（基于用户的协同过滤）
 * 2. Item-Based CF（基于物品的协同过滤）
 */
public class CollaborativeFilteringEngine {
    
    /**
     * 用户-物品评分矩阵
     * 这里使用购买行为作为隐式评分
     */
    public static class UserItemMatrix {
        private Map<Long, Map<Long, Double>> matrix; // userId -> productId -> score
        private Set<Long> allUsers;
        private Set<Long> allProducts;
        
        public UserItemMatrix() {
            this.matrix = new HashMap<>();
            this.allUsers = new HashSet<>();
            this.allProducts = new HashSet<>();
        }
        
        public void addRating(Long userId, Long productId, double score) {
            matrix.computeIfAbsent(userId, k -> new HashMap<>()).put(productId, score);
            allUsers.add(userId);
            allProducts.add(productId);
        }
        
        public Map<Long, Double> getUserRatings(Long userId) {
            return matrix.getOrDefault(userId, new HashMap<>());
        }
        
        public Set<Long> getAllUsers() {
            return allUsers;
        }
        
        public Set<Long> getAllProducts() {
            return allProducts;
        }
    }
    
    /**
     * 基于用户的协同过滤推荐
     * 找到相似用户购买过但当前用户未购买的商品
     * 
     * @param userId 当前用户ID
     * @param orders 所有订单数据
     * @param purchasedProducts 当前用户已购买的商品
     * @param topN 推荐数量
     * @param similarUserCount 考虑的相似用户数量
     * @return 推荐的产品ID列表
     */
    public static List<Long> userBasedRecommend(Long userId, 
                                                List<Order> orders,
                                                Set<Long> purchasedProducts,
                                                int topN,
                                                int similarUserCount) {
        System.out.println("[协同过滤] 开始基于用户的推荐，用户ID: " + userId);
        
        // 1. 构建用户-物品评分矩阵
        UserItemMatrix matrix = buildUserItemMatrix(orders);
        
        if (matrix.getAllUsers().size() < 2) {
            System.out.println("[协同过滤] 用户数量不足，无法进行基于用户的推荐");
            return new ArrayList<>();
        }
        
        // 2. 获取当前用户的评分向量
        Map<Long, Double> currentUserRatings = matrix.getUserRatings(userId);
        
        if (currentUserRatings.isEmpty()) {
            System.out.println("[协同过滤] 用户无购买记录");
            return new ArrayList<>();
        }
        
        // 3. 计算与其他用户的相似度（余弦相似度）
        Map<Long, Double> userSimilarities = new HashMap<>();
        for (Long otherUserId : matrix.getAllUsers()) {
            if (otherUserId.equals(userId)) {
                continue;
            }
            
            Map<Long, Double> otherUserRatings = matrix.getUserRatings(otherUserId);
            double similarity = cosineSimilarity(currentUserRatings, otherUserRatings);
            
            if (similarity > 0) {
                userSimilarities.put(otherUserId, similarity);
            }
        }
        
        System.out.println("[协同过滤] 找到 " + userSimilarities.size() + " 个相似用户");
        
        // 4. 按相似度排序，取前N个相似用户
        List<Long> similarUsers = userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(similarUserCount)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 5. 收集相似用户购买过但当前用户未购买的商品
        Map<Long, Double> candidateScores = new HashMap<>();
        for (Long similarUserId : similarUsers) {
            double similarity = userSimilarities.get(similarUserId);
            Map<Long, Double> similarUserRatings = matrix.getUserRatings(similarUserId);
            
            for (Map.Entry<Long, Double> entry : similarUserRatings.entrySet()) {
                Long productId = entry.getKey();
                double rating = entry.getValue();
                
                // 排除已购买的商品
                if (!purchasedProducts.contains(productId)) {
                    // 评分 = 相似度 × 购买评分
                    candidateScores.put(productId, 
                            candidateScores.getOrDefault(productId, 0.0) + similarity * rating);
                }
            }
        }
        
        // 6. 按评分排序，返回Top N
        List<Long> recommendations = candidateScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        System.out.println("[协同过滤] 基于用户的推荐完成，推荐数量: " + recommendations.size());
        
        return recommendations;
    }
    







    
    /**
     * 基于物品的协同过滤推荐
     * 找到与用户购买过的商品相似的商品
     * 
     * @param userId 当前用户ID
     * @param orders 所有订单数据
     * @param purchasedProducts 当前用户已购买的商品
     * @param topN 推荐数量
     * @param similarItemCount 每个商品考虑的相似商品数量
     * @return 推荐的产品ID列表
     */
    public static List<Long> itemBasedRecommend(Long userId,
                                                List<Order> orders,
                                                Set<Long> purchasedProducts,
                                                int topN,
                                                int similarItemCount) {
        System.out.println("[协同过滤] 开始基于物品的推荐，用户ID: " + userId);
        
        // 1. 构建用户-物品评分矩阵
        UserItemMatrix matrix = buildUserItemMatrix(orders);
        
        if (matrix.getAllProducts().size() < 2) {
            System.out.println("[协同过滤] 商品数量不足，无法进行基于物品的推荐");
            return new ArrayList<>();
        }
        
        if (purchasedProducts.isEmpty()) {
            System.out.println("[协同过滤] 用户无购买记录");
            return new ArrayList<>();
        }
        
        // 2. 计算物品之间的相似度矩阵
        Map<Long, Map<Long, Double>> itemSimilarityMatrix = buildItemSimilarityMatrix(matrix);
        
        System.out.println("[协同过滤] 物品相似度矩阵构建完成");
        
        // 3. 为用户购买的每个商品找到相似商品
        Map<Long, Double> candidateScores = new HashMap<>();
        
        for (Long purchasedProductId : purchasedProducts) {
            Map<Long, Double> similarItems = itemSimilarityMatrix.getOrDefault(purchasedProductId, new HashMap<>());
            
            // 按相似度排序，取前N个相似商品
            List<Map.Entry<Long, Double>> sortedSimilarItems = similarItems.entrySet().stream()
                    .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                    .limit(similarItemCount)
                    .collect(Collectors.toList());
            
            for (Map.Entry<Long, Double> entry : sortedSimilarItems) {
                Long similarProductId = entry.getKey();
                double similarity = entry.getValue();
                
                // 排除已购买的商品
                if (!purchasedProducts.contains(similarProductId)) {
                    candidateScores.put(similarProductId,
                            candidateScores.getOrDefault(similarProductId, 0.0) + similarity);
                }
            }
        }
        
        // 4. 按评分排序，返回Top N
        List<Long> recommendations = candidateScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        System.out.println("[协同过滤] 基于物品的推荐完成，推荐数量: " + recommendations.size());
        
        return recommendations;
    }
    
    /**
     * 构建用户-物品评分矩阵
     */
    private static UserItemMatrix buildUserItemMatrix(List<Order> orders) {
        UserItemMatrix matrix = new UserItemMatrix();
        
        for (Order order : orders) {
            Long userId = order.getUserId();
            
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    Long productId = item.getProductId();
                    // 使用购买数量作为评分
                    double rating = item.getQuantity() * 1.0;
                    matrix.addRating(userId, productId, rating);
                }
            }
        }
        
        System.out.println("[协同过滤] 用户-物品矩阵构建完成，用户数: " + 
                matrix.getAllUsers().size() + ", 商品数: " + matrix.getAllProducts().size());
        
        return matrix;
    }
    
    /**
     * 构建物品相似度矩阵
     */
    private static Map<Long, Map<Long, Double>> buildItemSimilarityMatrix(UserItemMatrix matrix) {
        Map<Long, Map<Long, Double>> itemSimilarityMatrix = new HashMap<>();
        Set<Long> allProducts = matrix.getAllProducts();
        List<Long> productList = new ArrayList<>(allProducts);
        
        // 计算每对物品之间的相似度
        for (int i = 0; i < productList.size(); i++) {
            Long productId1 = productList.get(i);
            
            // 获取购买过productId1的用户
            Set<Long> users1 = getUsersWhoBoughtProduct(matrix, productId1);
            
            for (int j = i + 1; j < productList.size(); j++) {
                Long productId2 = productList.get(j);
                
                // 获取购买过productId2的用户
                Set<Long> users2 = getUsersWhoBoughtProduct(matrix, productId2);
                
                // 计算余弦相似度
                double similarity = calculateItemSimilarity(users1, users2);
                
                // 双向存储
                itemSimilarityMatrix.computeIfAbsent(productId1, k -> new HashMap<>()).put(productId2, similarity);
                itemSimilarityMatrix.computeIfAbsent(productId2, k -> new HashMap<>()).put(productId1, similarity);
            }
        }
        
        return itemSimilarityMatrix;
    }
    
    /**
     * 获取购买过指定商品的用户集合
     */
    private static Set<Long> getUsersWhoBoughtProduct(UserItemMatrix matrix, Long productId) {
        Set<Long> users = new HashSet<>();
        
        for (Long userId : matrix.getAllUsers()) {
            Map<Long, Double> ratings = matrix.getUserRatings(userId);
            if (ratings.containsKey(productId)) {
                users.add(userId);
            }
        }
        
        return users;
    }
    
    /**
     * 计算两个用户集合之间的相似度（基于共同购买行为）
     */
    private static double calculateItemSimilarity(Set<Long> users1, Set<Long> users2) {
        if (users1.isEmpty() || users2.isEmpty()) {
            return 0.0;
        }
        
        // 计算交集大小
        int intersection = 0;
        for (Long userId : users1) {
            if (users2.contains(userId)) {
                intersection++;
            }
        }
        
        // 余弦相似度
        double denominator = Math.sqrt(users1.size()) * Math.sqrt(users2.size());
        if (denominator == 0) {
            return 0.0;
        }
        
        return intersection / denominator;
    }
    
    /**
     * 计算两个用户评分向量之间的余弦相似度
     */
    private static double cosineSimilarity(Map<Long, Double> ratings1, Map<Long, Double> ratings2) {
        if (ratings1.isEmpty() || ratings2.isEmpty()) {
            return 0.0;
        }
        
        // 找到共同评分的物品
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;
        
        for (Map.Entry<Long, Double> entry : ratings1.entrySet()) {
            Long productId = entry.getKey();
            double rating1 = entry.getValue();
            
            norm1 += rating1 * rating1;
            
            if (ratings2.containsKey(productId)) {
                double rating2 = ratings2.get(productId);
                dotProduct += rating1 * rating2;
            }
        }
        
        for (Double rating2 : ratings2.values()) {
            norm2 += rating2 * rating2;
        }
        
        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        if (denominator == 0) {
            return 0.0;
        }
        
        return dotProduct / denominator;
    }
    
    /**
     * 混合协同过滤推荐
     * 结合基于用户和基于物品的协同过滤
     * 
     * @param userId 当前用户ID
     * @param orders 所有订单数据
     * @param purchasedProducts 当前用户已购买的商品
     * @param topN 推荐数量
     * @param userBasedWeight 基于用户的权重
     * @param itemBasedWeight 基于物品的权重
     * @return 推荐的产品ID列表
     */
    public static List<Long> hybridCfRecommend(Long userId,
                                               List<Order> orders,
                                               Set<Long> purchasedProducts,
                                               int topN,
                                               double userBasedWeight,
                                               double itemBasedWeight) {
        System.out.println("[协同过滤] 开始混合协同过滤推荐，用户ID: " + userId);
        
        // 获取基于用户的推荐
        List<Long> userBasedRecs = userBasedRecommend(userId, orders, purchasedProducts, topN * 2, 10);
        
        // 获取基于物品的推荐
        List<Long> itemBasedRecs = itemBasedRecommend(userId, orders, purchasedProducts, topN * 2, 5);
        
        // 合并推荐结果
        Map<Long, Double> combinedScores = new HashMap<>();
        
        // 添加基于用户的推荐分数
        for (int i = 0; i < userBasedRecs.size(); i++) {
            Long productId = userBasedRecs.get(i);
            // 排名越高分数越高（衰减）
            double score = userBasedWeight * Math.pow(0.95, i);
            combinedScores.put(productId, combinedScores.getOrDefault(productId, 0.0) + score);
        }
        
        // 添加基于物品的推荐分数
        for (int i = 0; i < itemBasedRecs.size(); i++) {
            Long productId = itemBasedRecs.get(i);
            double score = itemBasedWeight * Math.pow(0.95, i);
            combinedScores.put(productId, combinedScores.getOrDefault(productId, 0.0) + score);
        }
        
        // 按综合分数排序
        List<Long> recommendations = combinedScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        System.out.println("[协同过滤] 混合协同过滤推荐完成，推荐数量: " + recommendations.size());
        
        return recommendations;
    }
}