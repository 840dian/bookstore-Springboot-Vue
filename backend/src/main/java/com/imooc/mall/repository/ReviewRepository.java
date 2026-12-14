package com.imooc.mall.repository;

import com.imooc.mall.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    // 根据订单ID查询评论
    Review findByOrderId(Long orderId);
    
    // 根据用户ID查询评论列表
    Page<Review> findByUserId(Long userId, Pageable pageable);
    
    // 根据书籍ID查询评论列表
    Page<Review> findByProductId(Long productId, Pageable pageable);
    
    // 根据书籍ID和状态查询评论列表
    Page<Review> findByProductIdAndStatus(Long productId, Integer status, Pageable pageable);
    
    // 根据状态查询评论列表
    Page<Review> findByStatus(Integer status, Pageable pageable);
    
    // 统计书籍的评论数量
    long countByProductId(Long productId);
    
    // 统计书籍的显示评论数量
    long countByProductIdAndStatus(Long productId, Integer status);
    
    // 计算书籍的平均评分（5星制）
    @Query("SELECT AVG(r.rating * 1.0) FROM Review r WHERE r.productId = :productId AND r.status = 1")
    Double calculateAverageRating(@Param("productId") Long productId);
}

