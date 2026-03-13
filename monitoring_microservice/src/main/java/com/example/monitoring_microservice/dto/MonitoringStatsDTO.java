package com.example.monitoring_microservice.dto;

import java.util.List;

public record MonitoringStatsDTO(
        long totalAlerts,
        long alertsToday,
        List<OverconsumptionDTO> latestAlerts,
        List<TopDeviceDTO> topDevices,
        List<AvgHourDTO> avgConsumptionPerHour
) {

    public record OverconsumptionDTO(
            String deviceId,
            String userId,
            double limitKwh,
            double actualKwh,
            String bucketStart
    ) {}

    public record TopDeviceDTO(
            String deviceId,
            double totalKwh
    ) {}

    public record AvgHourDTO(
            String hour,
            double avgKwh
    ) {}
}
