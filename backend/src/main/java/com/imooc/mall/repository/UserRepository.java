package com.imooc.mall.repository;

import com.imooc.mall.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByMobile(String mobile);
    Page<User> findByStatus(Integer status, Pageable pageable);
    Page<User> findByUsernameContaining(String keyword, Pageable pageable);
    long countByStatus(Integer status);
}
