package com.imooc.mall.repository;

import com.imooc.mall.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByStatus(Integer status, Pageable pageable);
    List<Product> findByStatus(Integer status);
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);
    Page<Product> findByStatusAndCategoryId(Integer status, Long categoryId, Pageable pageable);
    Page<Product> findByNameContaining(String keyword, Pageable pageable);
    Page<Product> findByCategoryIdAndNameContaining(Long categoryId, String keyword, Pageable pageable);
    Page<Product> findByStatusAndNameContaining(Integer status, String keyword, Pageable pageable);
    Page<Product> findByStatusAndCategoryIdAndNameContaining(Integer status, Long categoryId, String keyword, Pageable pageable);
    List<Product> findTop10ByStatusOrderBySalesDesc(Integer status);
    long countByStatus(Integer status);
}
