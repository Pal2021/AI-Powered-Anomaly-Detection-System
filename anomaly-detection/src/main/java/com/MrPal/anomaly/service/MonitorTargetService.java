package com.MrPal.anomaly.service;

import com.MrPal.anomaly.dto.MonitorTargetDto;
import com.MrPal.anomaly.model.MonitorTarget;
import com.MrPal.anomaly.model.User;
import com.MrPal.anomaly.repository.MonitorTargetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MonitorTargetService {

    private final MonitorTargetRepository targetRepository;
    private final UserService userService;

    public List<MonitorTargetDto> getAllTargets() {
        User user = userService.getCurrentUser();
        return targetRepository.findByUserId(user.getId())
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<MonitorTargetDto> getActiveTargets() {
        User user = userService.getCurrentUser();
        return targetRepository.findByUserIdAndIsActiveTrue(user.getId())
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public MonitorTargetDto getTargetById(Long id) {
        MonitorTarget target = findTargetByIdAndUser(id);
        return toDto(target);
    }

    @Transactional
    public MonitorTargetDto createTarget(MonitorTargetDto dto) {
        User user = userService.getCurrentUser();

        MonitorTarget target = MonitorTarget.builder()
                .user(user)
                .name(dto.getName())
                .url(dto.getUrl())
                .targetType(dto.getTargetType())
                .checkIntervalMinutes(dto.getCheckIntervalMinutes() != null ? dto.getCheckIntervalMinutes() : 5)
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();

        target = targetRepository.save(target);
        return toDto(target);
    }

    @Transactional
    public MonitorTargetDto updateTarget(Long id, MonitorTargetDto dto) {
        MonitorTarget target = findTargetByIdAndUser(id);

        target.setName(dto.getName());
        target.setUrl(dto.getUrl());
        target.setTargetType(dto.getTargetType());
        if (dto.getCheckIntervalMinutes() != null) {
            target.setCheckIntervalMinutes(dto.getCheckIntervalMinutes());
        }
        if (dto.getIsActive() != null) {
            target.setIsActive(dto.getIsActive());
        }

        target = targetRepository.save(target);
        return toDto(target);
    }

    @Transactional
    public void deleteTarget(Long id) {
        MonitorTarget target = findTargetByIdAndUser(id);
        targetRepository.delete(target);
    }

    private MonitorTarget findTargetByIdAndUser(Long id) {
        User user = userService.getCurrentUser();
        MonitorTarget target = targetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Target not found: " + id));

        if (!target.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied to target: " + id);
        }

        return target;
    }

    private MonitorTargetDto toDto(MonitorTarget target) {
        return MonitorTargetDto.builder()
                .id(target.getId())
                .name(target.getName())
                .url(target.getUrl())
                .targetType(target.getTargetType())
                .checkIntervalMinutes(target.getCheckIntervalMinutes())
                .isActive(target.getIsActive())
                .createdAt(target.getCreatedAt())
                .build();
    }
}
