package com.MrPal.anomaly.dto;

import com.MrPal.anomaly.enums.TargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorTargetDto {
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    private String url;

    @NotNull(message = "Target type is required")
    private TargetType targetType;

    private Integer checkIntervalMinutes;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
