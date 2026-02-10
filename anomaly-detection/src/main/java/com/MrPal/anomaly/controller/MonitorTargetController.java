package com.MrPal.anomaly.controller;

import com.MrPal.anomaly.dto.MonitorTargetDto;
import com.MrPal.anomaly.service.MonitorTargetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/targets")
@RequiredArgsConstructor
@Tag(name = "Monitor Targets", description = "Manage monitored systems/websites")
@SecurityRequirement(name = "Bearer Authentication")
public class MonitorTargetController {

    private final MonitorTargetService targetService;

    @GetMapping
    @Operation(summary = "Get all monitor targets")
    public ResponseEntity<List<MonitorTargetDto>> getAllTargets() {
        return ResponseEntity.ok(targetService.getAllTargets());
    }

    @GetMapping("/active")
    @Operation(summary = "Get all active monitor targets")
    public ResponseEntity<List<MonitorTargetDto>> getActiveTargets() {
        return ResponseEntity.ok(targetService.getActiveTargets());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a monitor target by ID")
    public ResponseEntity<MonitorTargetDto> getTargetById(@PathVariable Long id) {
        return ResponseEntity.ok(targetService.getTargetById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new monitor target")
    public ResponseEntity<MonitorTargetDto> createTarget(@Valid @RequestBody MonitorTargetDto dto) {
        return ResponseEntity.ok(targetService.createTarget(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a monitor target")
    public ResponseEntity<MonitorTargetDto> updateTarget(
            @PathVariable Long id,
            @Valid @RequestBody MonitorTargetDto dto) {
        return ResponseEntity.ok(targetService.updateTarget(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a monitor target")
    public ResponseEntity<Void> deleteTarget(@PathVariable Long id) {
        targetService.deleteTarget(id);
        return ResponseEntity.noContent().build();
    }
}
