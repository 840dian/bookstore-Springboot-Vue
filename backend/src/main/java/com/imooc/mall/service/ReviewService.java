package com.imooc.mall.service;

import com.imooc.mall.model.Order;
import com.imooc.mall.model.Product;
import com.imooc.mall.model.Review;
import com.imooc.mall.repository.OrderRepository;
import com.imooc.mall.repository.ProductRepository;
import com.imooc.mall.repository.ReviewRepository;
import com.imooc.mall.utils.SentimentAnalyzer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class ReviewService {

    @Resource
    private ReviewRepository reviewRepository;

    @Resource
    private OrderRepository orderRepository;
    
    @Resource
    private ProductRepository productRepository;

    @Transactional
    public Review createReview(Review review) {
        // 检查订单是否存在且已完成
        Order order = orderRepository.findById(review.getOrderId()).orElse(null);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() != 3) {
            throw new RuntimeException("只能对已完成的订单进行评论");
        }
        
        // 检查是否已经评论过
        Review existReview = reviewRepository.findByOrderId(review.getOrderId());
        if (existReview != null) {
            throw new RuntimeException("该订单已评论过");
        }
        
        // 验证评分范围
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new RuntimeException("评分必须在1-5之间");
        }
        
        // 进行情感分析
        if (review.getContent() != null && !review.getContent().trim().isEmpty()) {
            SentimentAnalyzer.SentimentResult result = SentimentAnalyzer.analyze(review.getContent());
            review.setSentiment(result.getSentiment());
            review.setSentimentScore(result.getScore());
        } else {
            review.setSentiment("neutral");
            review.setSentimentScore(0.0);
        }
        
        review.setCreateTime(new Date());
        review.setUpdateTime(new Date());
        review.setStatus(1);
        
        Review savedReview = reviewRepository.save(review);
        
        // 更新书籍评分
        updateProductRating(review.getProductId());
        
        return savedReview;
    }

    public Review getReviewById(Long id) {
        return reviewRepository.findById(id).orElse(null);
    }

    public Review getReviewByOrderId(Long orderId) {
        return reviewRepository.findByOrderId(orderId);
    }

    public Page<Review> getUserReviews(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        return reviewRepository.findByUserId(userId, pageable);
    }

    public Page<Review> getProductReviews(Long productId, Integer status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        if (status != null) {
            return reviewRepository.findByProductIdAndStatus(productId, status, pageable);
        }
        return reviewRepository.findByProductId(productId, pageable);
    }

    public Page<Review> getAllReviews(Integer status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        if (status != null) {
            return reviewRepository.findByStatus(status, pageable);
        }
        return reviewRepository.findAll(pageable);
    }

    @Transactional
    public Review updateReview(Review review) {
        Review existReview = reviewRepository.findById(review.getId()).orElse(null);
        if (existReview == null) {
            throw new RuntimeException("评论不存在");
        }
        
        boolean ratingChanged = false;
        
        if (review.getRating() != null) {
            if (review.getRating() < 1 || review.getRating() > 5) {
                throw new RuntimeException("评分必须在1-5之间");
            }
            if (!review.getRating().equals(existReview.getRating())) {
                ratingChanged = true;
            }
            existReview.setRating(review.getRating());
        }
        if (review.getContent() != null) {
            existReview.setContent(review.getContent());
            // 重新进行情感分析
            if (!review.getContent().trim().isEmpty()) {
                SentimentAnalyzer.SentimentResult result = SentimentAnalyzer.analyze(review.getContent());
                existReview.setSentiment(result.getSentiment());
                existReview.setSentimentScore(result.getScore());
            }
        }
        if (review.getImages() != null) {
            existReview.setImages(review.getImages());
        }
        if (review.getStatus() != null) {
            if (!review.getStatus().equals(existReview.getStatus())) {
                ratingChanged = true;
            }
            existReview.setStatus(review.getStatus());
        }
        
        existReview.setUpdateTime(new Date());
        Review savedReview = reviewRepository.save(existReview);
        
        // 如果评分或状态改变，更新书籍评分
        if (ratingChanged) {
            updateProductRating(existReview.getProductId());
        }
        
        return savedReview;
    }

    @Transactional
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id).orElse(null);
        if (review != null) {
            Long productId = review.getProductId();
            reviewRepository.deleteById(id);
            // 删除评论后更新书籍评分
            updateProductRating(productId);
        }
    }
    
    /**
     * 更新书籍评分
     * 计算该书籍所有显示状态评论的平均评分（星级转百分制）
     */
    @Transactional
    public void updateProductRating(Long productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            return;
        }
        
        Double avgRating = reviewRepository.calculateAverageRating(productId);
        if (avgRating != null) {
            product.setRating(BigDecimal.valueOf(avgRating).setScale(1, RoundingMode.HALF_UP));
        } else {
            product.setRating(BigDecimal.ZERO);
        }
        
        productRepository.save(product);
    }

    public Map<String, Object> getProductReviewStatistics(Long productId) {
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = reviewRepository.countByProductIdAndStatus(productId, 1);
        stats.put("totalCount", totalCount);
        
        Double avgRating = reviewRepository.calculateAverageRating(productId);
        stats.put("averageRating", avgRating != null ? avgRating : 0.0);
        
        return stats;
    }
}

