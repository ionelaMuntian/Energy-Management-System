package com.example.monitoring_microservice.services;

import com.example.monitoring_microservice.config.MonitorProps;
import com.example.monitoring_microservice.dto.MonitoringStatsDTO;
import com.example.monitoring_microservice.entities.HourlyConsumption;
import com.example.monitoring_microservice.repositories.DeviceRefRepository;
import com.example.monitoring_microservice.repositories.HourlyConsumptionRepository;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

@Service
public class MonitoringStatsService {

    private final HourlyConsumptionRepository hourlyRepo;
    private final DeviceRefRepository deviceRepo;
    private final MonitorProps props;

    private final ConcurrentLinkedDeque<MonitoringStatsDTO.OverconsumptionDTO> alertHistory =
            new ConcurrentLinkedDeque<>();

    private long messagesInLastMinute = 0;
    private long lastReset = System.currentTimeMillis();

    private long bucketSeconds;

    public MonitoringStatsService(
            HourlyConsumptionRepository hourlyRepo,
            DeviceRefRepository deviceRepo,
            MonitorProps props
    ) {
        this.hourlyRepo = hourlyRepo;
        this.deviceRepo = deviceRepo;
        this.props = props;
    }

    @PostConstruct
    void init() {
        this.bucketSeconds = props.getBucketSeconds();
    }

    // REQUIRED BY AggregationService
    public synchronized void registerIngestionEvent() {
        long now = System.currentTimeMillis();
        messagesInLastMinute++;
        if (now - lastReset >= 60_000) {
            messagesInLastMinute = 0;
            lastReset = now;
        }
    }

    public void registerAlert(UUID deviceId, UUID userId, double limit, double actual, Instant bucketStart) {
        alertHistory.addFirst(new MonitoringStatsDTO.OverconsumptionDTO(
                deviceId.toString(),
                (userId != null ? userId.toString() : ""),
                limit,
                actual,
                bucketStart.toString()
        ));

        if (alertHistory.size() > 1000) alertHistory.removeLast();
    }

    public MonitoringStatsDTO gatherStats() {

        List<HourlyConsumption> all = hourlyRepo.findAll();

        long totalAlerts = alertHistory.size();

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        long alertsToday =
                alertHistory.stream()
                        .filter(a -> Instant.parse(a.bucketStart())
                                .atOffset(ZoneOffset.UTC)
                                .toLocalDate()
                                .equals(today))
                        .count();

        var last10 = alertHistory.stream().limit(10).toList();

        var top = all.stream()
                .collect(Collectors.groupingBy(
                        HourlyConsumption::getDeviceId,
                        Collectors.summingDouble(HourlyConsumption::getTotalKwh)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<UUID,Double>comparingByValue().reversed())
                .limit(5)
                .map(e -> new MonitoringStatsDTO.TopDeviceDTO(
                        e.getKey().toString(),
                        e.getValue()))
                .toList();

        var avg = all.stream()
                .collect(Collectors.groupingBy(
                        h -> h.getHourStart().atOffset(ZoneOffset.UTC).getHour(),
                        Collectors.averagingDouble(HourlyConsumption::getTotalKwh)
                ))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new MonitoringStatsDTO.AvgHourDTO(
                        e.getKey() + ":00",
                        e.getValue()))
                .toList();

        return new MonitoringStatsDTO(
                totalAlerts,
                alertsToday,
                last10,
                top,
                avg
        );
    }
}
