package com.MrPal.anomaly.repository;

import com.MrPal.anomaly.model.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    
    List<Alert> findByTargetId(Long targetId);
    
    Page<Alert> findByTargetUserId(Long userId, Pageable pageable);
    
    List<Alert> findByTargetUserIdAndIsReadFalse(Long userId);
    
    @Query("SELECT a FROM Alert a WHERE a.target.user.id = :userId ORDER BY a.createdAt DESC")
    Page<Alert> findAllByUserId(@Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.target.user.id = :userId AND a.isRead = false")
    Long countUnreadByUserId(@Param("userId") Long userId);
}
