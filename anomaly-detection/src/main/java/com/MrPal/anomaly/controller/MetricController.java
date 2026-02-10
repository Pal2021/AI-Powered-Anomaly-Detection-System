package com.MrPal.anomaly.controller;

import com.MrPal.anomaly.dto.MetricDto;
import com.MrPal.anomaly.enums.MetricType;
import com.MrPal.anomaly.service.MetricService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
@Tag(name = "Metrics", description = "Submit and retrieve system metrics")
@SecurityRequirement(name = "Bearer Authentication")
public class MetricController {

    private final MetricService metricService;

    @GetMapping("/{targetId}")
    @Operation(summary = "Get metrics for a target (paginated)")
    public ResponseEntity<Page<MetricDto>> getMetrics(
            @PathVariable Long targetId,
            Pageable pageable) {
        return ResponseEntity.ok(metricService.getMetricsByTargetId(targetId, pageable));
    }

    @GetMapping("/{targetId}/recent")
    @Operation(summary = "Get recent metrics (last N hours)")
    public ResponseEntity<List<MetricDto>> getRecentMetrics(
            @PathVariable Long targetId,
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(metricService.getRecentMetrics(targetId, hours));
    }

    @GetMapping("/{targetId}/latest")
    @Operation(summary = "Get latest N metrics")
    public ResponseEntity<List<MetricDto>> getLatestMetrics(
            @PathVariable Long targetId,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(metricService.getLatestMetrics(targetId, limit));
    }

    @GetMapping("/{targetId}/type/{metricType}")
    @Operation(summary = "Get metrics by type")
    public ResponseEntity<List<MetricDto>> getMetricsByType(
            @PathVariable Long targetId,
            @PathVariable MetricType metricType) {
        return ResponseEntity.ok(metricService.getMetricsByType(targetId, metricType));
    }

    @GetMapping("/{targetId}/anomalies")
    @Operation(summary = "Get anomalies for a target")
    public ResponseEntity<List<MetricDto>> getAnomalies(@PathVariable Long targetId) {
        return ResponseEntity.ok(metricService.getAnomalies(targetId));
    }

    @PostMapping
    @Operation(summary = "Submit a new metric")
    public ResponseEntity<MetricDto> submitMetric(@Valid @RequestBody MetricDto dto) {
        return ResponseEntity.ok(metricService.submitMetric(dto));
    }

    @PostMapping("/batch")
    @Operation(summary = "Submit multiple metrics")
    public ResponseEntity<List<MetricDto>> submitMetrics(@Valid @RequestBody List<MetricDto> metrics) {
        return ResponseEntity.ok(metricService.submitMetrics(metrics));
    }
}
