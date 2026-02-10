package com.MrPal.anomaly.repository;

import com.MrPal.anomaly.enums.MetricType;
import com.MrPal.anomaly.model.AlertThreshold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertThresholdRepository extends JpaRepository<AlertThreshold, Long> {
    
    List<AlertThreshold> findByTargetId(Long targetId);
    
    Optional<AlertThreshold> findByTargetIdAndMetricType(Long targetId, MetricType metricType);
}
