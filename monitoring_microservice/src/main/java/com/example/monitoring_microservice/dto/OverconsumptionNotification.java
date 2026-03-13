package com.example.monitoring_microservice.dto;

import java.time.Instant;
import java.util.UUID;

public record OverconsumptionNotification(
        UUID deviceId,
        UUID userId,
        double limitKwh,
        double actualKwh,
        Instant bucketStart
) {}
