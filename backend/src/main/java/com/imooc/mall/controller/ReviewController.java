package com.imooc.mall.controller;

import com.imooc.mall.model.Review;
import com.imooc.mall.service.ReviewService;
import com.imooc.mall.utils.ResultInfo;
import com.imooc.mall.utils.ResultInfoUtil;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReviewController {

    @Resource
    private ReviewService reviewService;

    @Resource
    private HttpServletRequest request;

    /** 创建评论 */
    @PostMapping("/reviews")
    public ResultInfo<Review> createReview(@RequestBody Review review) {
        try {
            Review saved = reviewService.createReview(review);
            return ResultInfoUtil.buildSuccess(request.getServletPath(), saved);
        } catch (RuntimeException e) {
            return ResultInfoUtil.buildError(0, e.getMessage(), request.getServletPath());
        }
    }

    /** 根据评论ID查询评论详情 */
    @GetMapping("/reviews/{id}")
    public ResultInfo<Review> getReview(@PathVariable Long id) {
        Review review = reviewService.getReviewById(id);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), review);
    }

    /** 根据订单ID查询评论 */
    @GetMapping("/reviews/order/{orderId}")
    public ResultInfo<Review> getReviewByOrderId(@PathVariable Long orderId) {
        Review review = reviewService.getReviewByOrderId(orderId);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), review);
    }

    /** 获取用户评论列表 */
    @GetMapping("/reviews/user/{userId}")
    public ResultInfo<Page<Review>> getUserReviews(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Review> reviews = reviewService.getUserReviews(userId, page, size);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), reviews);
    }

    /** 获取书籍评论列表（支持按状态筛选及分页） */
    @GetMapping("/reviews/product/{productId}")
    public ResultInfo<Page<Review>> getProductReviews(
            @PathVariable Long productId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Review> reviews = reviewService.getProductReviews(productId, status, page, size);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), reviews);
    }

    /** 获取所有评论（支持按状态筛选及分页） */
    @GetMapping("/reviews")
    public ResultInfo<Page<Review>> getAllReviews(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Review> reviews = reviewService.getAllReviews(status, page, size);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), reviews);
    }

    /** 更新评论 */
    @PutMapping("/reviews/{id}")
    public ResultInfo<Review> updateReview(@PathVariable Long id, @RequestBody Review review) {
        try {
            review.setId(id);
            Review updated = reviewService.updateReview(review);
            return ResultInfoUtil.buildSuccess(request.getServletPath(), updated);
        } catch (RuntimeException e) {
            return ResultInfoUtil.buildError(0, e.getMessage(), request.getServletPath());
        }
    }

    /** 删除评论 */
    @DeleteMapping("/reviews/{id}")
    public ResultInfo<String> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), "删除成功");
    }

    /** 获取书籍评论统计数据 */
    @GetMapping("/reviews/product/{productId}/statistics")
    public ResultInfo<Map<String, Object>> getProductReviewStatistics(@PathVariable Long productId) {
        Map<String, Object> stats = reviewService.getProductReviewStatistics(productId);
        return ResultInfoUtil.buildSuccess(request.getServletPath(), stats);
    }
}

