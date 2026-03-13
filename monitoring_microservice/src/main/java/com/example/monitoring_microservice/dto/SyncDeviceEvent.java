package com.example.monitoring_microservice.dto;

import java.util.Map;
import java.util.UUID;

/** Generic sync payload; we only need deviceId. */
public record SyncDeviceEvent(UUID deviceId, Map<String, Object> attrs) {}
