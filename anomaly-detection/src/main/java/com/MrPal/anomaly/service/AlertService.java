package com.MrPal.anomaly.service;

import com.MrPal.anomaly.dto.AlertDto;
import com.MrPal.anomaly.model.Alert;
import com.MrPal.anomaly.model.User;
import com.MrPal.anomaly.repository.AlertRepository;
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
public class AlertService {

    private final AlertRepository alertRepository;
    private final UserService userService;

    public Page<AlertDto> getAllAlerts(Pageable pageable) {
        User user = userService.getCurrentUser();
        return alertRepository.findAllByUserId(user.getId(), pageable)
                .map(this::toDto);
    }

    public List<AlertDto> getUnreadAlerts() {
        User user = userService.getCurrentUser();
        return alertRepository.findByTargetUserIdAndIsReadFalse(user.getId())
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Long getUnreadCount() {
        User user = userService.getCurrentUser();
        return alertRepository.countUnreadByUserId(user.getId());
    }

    @Transactional
    public AlertDto markAsRead(Long id) {
        Alert alert = findAlertByIdAndUser(id);
        alert.setIsRead(true);
        alert.setReadAt(LocalDateTime.now());
        alert = alertRepository.save(alert);
        return toDto(alert);
    }

    @Transactional
    public void markAllAsRead() {
        User user = userService.getCurrentUser();
        List<Alert> unreadAlerts = alertRepository.findByTargetUserIdAndIsReadFalse(user.getId());
        LocalDateTime now = LocalDateTime.now();

        for (Alert alert : unreadAlerts) {
            alert.setIsRead(true);
            alert.setReadAt(now);
        }

        alertRepository.saveAll(unreadAlerts);
    }

    private Alert findAlertByIdAndUser(Long id) {
        User user = userService.getCurrentUser();
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert not found: " + id));

        if (!alert.getTarget().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied to alert: " + id);
        }

        return alert;
    }

    private AlertDto toDto(Alert alert) {
        return AlertDto.builder()
                .id(alert.getId())
                .targetId(alert.getTarget().getId())
                .targetName(alert.getTarget().getName())
                .metricId(alert.getMetric() != null ? alert.getMetric().getId() : null)
                .severity(alert.getSeverity())
                .message(alert.getMessage())
                .isRead(alert.getIsRead())
                .createdAt(alert.getCreatedAt())
                .readAt(alert.getReadAt())
                .build();
    }
}
