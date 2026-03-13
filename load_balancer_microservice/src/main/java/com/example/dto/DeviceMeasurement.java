package com.example.load_balancer_microservice.dto;

import java.time.Instant;
import java.util.UUID;

public record DeviceMeasurement(
        Instant timestamp,
        UUID deviceId,
        double valueKwh
) {}
