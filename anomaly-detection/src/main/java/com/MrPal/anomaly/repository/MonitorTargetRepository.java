package com.MrPal.anomaly.repository;

import com.MrPal.anomaly.model.MonitorTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MonitorTargetRepository extends JpaRepository<MonitorTarget, Long> {
    List<MonitorTarget> findByUserId(Long userId);
    List<MonitorTarget> findByUserIdAndIsActiveTrue(Long userId);
}
