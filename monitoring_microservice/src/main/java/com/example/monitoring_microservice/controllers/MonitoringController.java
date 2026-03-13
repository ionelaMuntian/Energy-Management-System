package com.example.monitoring_microservice.controllers;

import com.example.monitoring_microservice.entities.HourlyConsumption;
import com.example.monitoring_microservice.repositories.HourlyConsumptionRepository;
import com.example.monitoring_microservice.services.AggregationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/monitoring")
@Tag(name = "Monitoring", description = "Query aggregated energy consumption")
public class MonitoringController {

    private final AggregationService service;
    private final HourlyConsumptionRepository hourlyRepo;

    public MonitoringController(AggregationService service,
                                HourlyConsumptionRepository hourlyRepo) {
        this.service = service;
        this.hourlyRepo = hourlyRepo;
    }

    @Operation(
            summary = "Get HOURLY energy consumption for a UTC day",
            description = "Always returns 24 hourly buckets: [{hourStart, totalKwh}]"
    )
    @GetMapping("/consumption")
    public ResponseEntity<List<Map<String,Object>>> getDay(
            @RequestParam UUID deviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dayUtc
    ) {

        Instant dayStart = dayUtc.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant dayEnd   = dayUtc.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<HourlyConsumption> rows =
                hourlyRepo.findByDeviceIdAndHourStartBetweenOrderByHourStartAsc(
                        deviceId, dayStart, dayEnd
                );

        Map<Instant, Double> hourMap = new HashMap<>();
        for (HourlyConsumption h : rows) {
            hourMap.put(h.getHourStart(), h.getTotalKwh());
        }

        List<Map<String,Object>> out = new ArrayList<>(24);

        for (int hour = 0; hour < 24; hour++) {
            Instant hourStart = dayUtc.atTime(hour, 0).toInstant(ZoneOffset.UTC);

            out.add(Map.of(
                    "hourStart", hourStart.toString(),
                    "totalKwh", hourMap.getOrDefault(hourStart, 0.0)
            ));
        }

        return ResponseEntity.ok(out);
    }
}
