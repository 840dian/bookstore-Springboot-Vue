package com.imooc.mall.repository;

import com.imooc.mall.model.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {
    Page<OperationLog> findByAdminId(Long adminId, Pageable pageable);
    Page<OperationLog> findByAction(String action, Pageable pageable);
    Page<OperationLog> findByAdminIdAndAction(Long adminId, String action, Pageable pageable);
}
