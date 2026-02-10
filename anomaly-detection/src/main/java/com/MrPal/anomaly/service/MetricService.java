package com.MrPal.anomaly.service;

import com.MrPal.anomaly.dto.MetricDto;
import com.MrPal.anomaly.enums.MetricType;
import com.MrPal.anomaly.model.Metric;
import com.MrPal.anomaly.model.MonitorTarget;
import com.MrPal.anomaly.model.User;
import com.MrPal.anomaly.repository.MetricRepository;
import com.MrPal.anomaly.repository.MonitorTargetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MetricService {

    private final MetricRepository metricRepository;
    private final MonitorTargetRepository targetRepository;
    private final UserService userService;

    public Page<MetricDto> getMetricsByTargetId(Long targetId, Pageable pageable) {
        validateTargetAccess(targetId);
        return metricRepository.findByTargetId(targetId, pageable)
                .map(this::toDto);
    }

    public List<MetricDto> getRecentMetrics(Long targetId, int hours) {
        validateTargetAccess(targetId);
        LocalDateTime startTime = LocalDateTime.now().minusHours(hours);
        return metricRepository.findRecentMetrics(targetId, startTime)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<MetricDto> getLatestMetrics(Long targetId, int limit) {
        validateTargetAccess(targetId);
        return metricRepository.findLatestMetrics(targetId, limit)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<MetricDto> getMetricsByType(Long targetId, MetricType metricType) {
        validateTargetAccess(targetId);
        return metricRepository.findByTargetIdAndMetricType(targetId, metricType)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<MetricDto> getAnomalies(Long targetId) {
        validateTargetAccess(targetId);
        return metricRepository.findByTargetIdAndIsAnomalyTrue(targetId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public MetricDto submitMetric(MetricDto dto) {
        MonitorTarget target = targetRepository.findById(dto.getTargetId())
                .orElseThrow(() -> new RuntimeException("Target not found: " + dto.getTargetId()));

        // Validate user access
        User user = userService.getCurrentUser();
        if (!target.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied to target: " + dto.getTargetId());
        }

        Metric metric = Metric.builder()
                .target(target)
                .metricType(dto.getMetricType())
                .value(dto.getValue())
                .unit(dto.getUnit())
                .isAnomaly(dto.getIsAnomaly() != null ? dto.getIsAnomaly() : false)
                .build();

        metric = metricRepository.save(metric);
        return toDto(metric);
    }

    @Transactional
    public List<MetricDto> submitMetrics(List<MetricDto> metrics) {
        return metrics.stream()
                .map(this::submitMetric)
                .collect(Collectors.toList());
    }

    private void validateTargetAccess(Long targetId) {
        User user = userService.getCurrentUser();
        MonitorTarget target = targetRepository.findById(targetId)
                .orElseThrow(() -> new RuntimeException("Target not found: " + targetId));

        if (!target.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied to target: " + targetId);
        }
    }

    private MetricDto toDto(Metric metric) {
        return MetricDto.builder()
                .id(metric.getId())
                .targetId(metric.getTarget().getId())
                .metricType(metric.getMetricType())
                .value(metric.getValue())
                .unit(metric.getUnit())
                .timestamp(metric.getTimestamp())
                .isAnomaly(metric.getIsAnomaly())
                .build();
    }
}
