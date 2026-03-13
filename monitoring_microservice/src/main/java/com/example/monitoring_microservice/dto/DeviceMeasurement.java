package com.example.monitoring_microservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.UUID;

/*
* DeviceMeasurement is a data model representing one telemetry reading.
* It allows the monitoring service to receive flexible JSON messages from RabbitMQ and easily access the data as Java fields.
*
*/
/** JSON from simulator: { "timestamp": "...", "device_id": "...", "measurement_value": 0.123 } */
public record DeviceMeasurement(
        Instant timestamp,
        @JsonProperty("device_id") @JsonAlias({"deviceId"}) UUID deviceId,
        @JsonProperty("measurement_value") @JsonAlias({"value","measurementValue","valueKwh"}) double measurementValueKwh
) {}
