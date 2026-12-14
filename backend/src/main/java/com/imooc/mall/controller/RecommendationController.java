package com.imooc.mall.controller;

import com.imooc.mall.model.Product;
import com.imooc.mall.service.RecommendationService;
import com.imooc.mall.utils.ResultInfo;
import com.imooc.mall.utils.ResultInfoUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 推荐控制器
 * 基于余弦相似度的协同过滤推荐系统
 * 每次请求实时计算，不使用缓存
 */
@RestController
@RequestMapping("/api")
public class RecommendationController {

    @Resource
    private RecommendationService recommendationService;

    @Resource
    private HttpServletRequest request;

    /**
     * 为用户推荐书籍（实时计算）
     * 
     * 算法说明：
     * 1. 使用混合推荐算法（规则推荐为主）
     * 2. 综合考虑购买行为、分类偏好和情感分析结果
     * 3. 优先推荐高质量书籍（评分>=4.0，积极评论>=60%）
     * 4. 新用户返回热门书籍兜底
     * 
     * @param userId 用户ID
     * @param limit 推荐数量，默认10本
     * @return 推荐的书籍列表
     */
    @GetMapping("/recommendations/{userId}")
    public ResultInfo<List<Product>> getRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
        // 使用混合推荐算法（统一使用规则推荐）
        List<Product> recommendations = recommendationService.recommendByHybrid(userId, limit);
        
        return ResultInfoUtil.buildSuccess(request.getServletPath(), recommendations);
    }

    /**
     * 获取推荐统计信息
     * 
     * @param userId 用户ID
     * @return 统计信息（购买数量、评论数量、分类偏好等）
     */
    @GetMapping("/recommendations/{userId}/stats")
    public ResultInfo<Map<String, Object>> getRecommendationStats(@PathVariable Long userId) {
        Map<String, Object> stats = recommendationService.getRecommendationStats(userId);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), stats);
    }
    
    /**
     * 使用基于用户的协同过滤推荐
     * 
     * 算法说明：
     * 1. 构建用户-物品评分矩阵
     * 2. 使用余弦相似度计算用户相似度
     * 3. 找到相似用户购买过但当前用户未购买的商品
     * 
     * @param userId 用户ID
     * @param limit 推荐数量，默认10本
     * @return 推荐的书籍列表
     */
    @GetMapping("/recommendations/{userId}/user-based-cf")
    public ResultInfo<List<Product>> getUserBasedCfRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Product> recommendations = recommendationService.recommendByUserBasedCF(userId, limit);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), recommendations);
    }
    
    /**
     * 使用混合推荐算法
     * 
     * 算法说明：
     * 1. 结合规则推荐和用户协同过滤
     * 2. 默认权重比例：规则推荐 0.7 : 用户协同过滤 0.3
     * 3. 根据用户类型动态调整权重配置
     * 4. 新用户：侧重规则推荐 (0.8:0.2)
     * 5. 活跃用户：适当增加协同过滤权重 (0.6:0.4)
     * 
     * @param userId 用户ID
     * @param limit 推荐数量，默认10本
     * @return 推荐的书籍列表
     */
    @GetMapping("/recommendations/{userId}/hybrid")
    public ResultInfo<List<Product>> getHybridRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        
        List<Product> recommendations = recommendationService.recommendByHybrid(userId, limit);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), recommendations);
    }
}

