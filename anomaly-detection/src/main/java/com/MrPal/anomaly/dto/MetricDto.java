package com.MrPal.anomaly.dto;

import com.MrPal.anomaly.enums.MetricType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetricDto {
    private Long id;

    @NotNull(message = "Target ID is required")
    private Long targetId;

    @NotNull(message = "Metric type is required")
    private MetricType metricType;

    @NotNull(message = "Value is required")
    private BigDecimal value;

    private String unit;
    private LocalDateTime timestamp;
    private Boolean isAnomaly;
}
