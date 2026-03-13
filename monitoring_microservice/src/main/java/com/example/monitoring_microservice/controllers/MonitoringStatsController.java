package com.example.monitoring_microservice.controllers;

import com.example.monitoring_microservice.dto.MonitoringStatsDTO;
import com.example.monitoring_microservice.services.MonitoringStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/monitoring")
@Tag(name = "Monitoring Analytics")
public class MonitoringStatsController {

    private final MonitoringStatsService service;
    public MonitoringStatsController(MonitoringStatsService service) {
        this.service = service;
    }

    @GetMapping("/stats")
    @Operation(summary = "Returns analytics for Admin Dashboard")
    public MonitoringStatsDTO getStats() {
        return service.gatherStats();
    }
}
