package com.imooc.mall.repository;

import com.imooc.mall.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Order findByOrderNo(String orderNo);
    Page<Order> findByUserId(Long userId, Pageable pageable);
    Page<Order> findByUserIdAndStatus(Long userId, Integer status, Pageable pageable);
    Page<Order> findByStatus(Integer status, Pageable pageable);
    List<Order> findByStatusIn(List<Integer> statuses);
    long countByStatus(Integer status);
    Page<Order> findByUserIdAndStatusIn(Long userId, List<Integer> statuses, Pageable pageable);
    Page<Order> findByOrderNoContaining(String orderNo, Pageable pageable);
    Page<Order> findByOrderNoContainingAndStatus(String orderNo, Integer status, Pageable pageable);
    
    @Query("SELECT o FROM Order o WHERE o.orderNo LIKE %:keyword% OR o.userName LIKE %:keyword%")
    Page<Order> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT o FROM Order o WHERE (o.orderNo LIKE %:keyword% OR o.userName LIKE %:keyword%) AND o.status = :status")
    Page<Order> searchByKeywordAndStatus(@Param("keyword") String keyword, @Param("status") Integer status, Pageable pageable);
}
