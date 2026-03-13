package com.example.device_management_microservice.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Objects;
import java.util.UUID;

@Schema(
        name = "Device",
        description = "Compact device representation used in list views and lightweight responses."
)
public class DeviceDTO {

    @Schema(
            description = "Device identifier (UUID).",
            example = "8e9bb4a1-6a7c-4a9a-bf8e-1a0a7f9a3c55",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private UUID id;

    @Schema(
            description = "Human-friendly device name.",
            example = "Smart Plug - Living Room"
    )
    private String name;

    @Schema(
            description = "Maximum power consumption in watts.",
            example = "1500",
            minimum = "1",
            maximum = "10000"
    )
    private Double maxConsumption;

    @Schema(
            description = "If present, the user profile ID this device is assigned to.",
            example = "0e969027-083a-47d9-8b79-939b3f0559f6",
            nullable = true
    )
    private UUID userId;

    public DeviceDTO() { }

    public DeviceDTO(UUID id, String name, Double maxConsumption) {
        this.id = id;
        this.name = name;
        this.maxConsumption = maxConsumption;
    }

    public DeviceDTO(UUID id, String name, Double maxConsumption, UUID userId) {
        this.id = id;
        this.name = name;
        this.maxConsumption = maxConsumption;
        this.userId = userId;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getMaxConsumption() { return maxConsumption; }
    public void setMaxConsumption(Double maxConsumption) { this.maxConsumption = maxConsumption; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeviceDTO other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }
}
