package com.MrPal.anomaly.repository;

import com.MrPal.anomaly.enums.MetricType;
import com.MrPal.anomaly.model.Metric;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MetricRepository extends JpaRepository<Metric, Long> {
    
    List<Metric> findByTargetId(Long targetId);
    
    Page<Metric> findByTargetId(Long targetId, Pageable pageable);
    
    List<Metric> findByTargetIdAndMetricType(Long targetId, MetricType metricType);
    
    @Query("SELECT m FROM Metric m WHERE m.target.id = :targetId AND m.timestamp >= :startTime ORDER BY m.timestamp DESC")
    List<Metric> findRecentMetrics(@Param("targetId") Long targetId, @Param("startTime") LocalDateTime startTime);
    
    @Query("SELECT m FROM Metric m WHERE m.target.id = :targetId ORDER BY m.timestamp DESC LIMIT :limit")
    List<Metric> findLatestMetrics(@Param("targetId") Long targetId, @Param("limit") int limit);
    
    List<Metric> findByTargetIdAndIsAnomalyTrue(Long targetId);
    
    @Query("SELECT m FROM Metric m WHERE m.target.id = :targetId AND m.metricType = :metricType ORDER BY m.timestamp DESC LIMIT :limit")
    List<Metric> findLatestByType(@Param("targetId") Long targetId, @Param("metricType") MetricType metricType, @Param("limit") int limit);
}
