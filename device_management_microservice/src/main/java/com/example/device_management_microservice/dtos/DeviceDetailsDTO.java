package com.example.device_management_microservice.dtos;

import com.example.device_management_microservice.dtos.validators.annotation.ConsumptionLimit;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Objects;
import java.util.UUID;

@Schema(
        name = "DeviceDetails",
        description = "Full device payload used for create/update and detailed reads. " +
                "When provided on create/update, `userId` (optional) assigns the device to that user."
)
public class DeviceDetailsDTO {

    @Schema(
            description = "Device identifier (UUID). Omitted on create; present on read.",
            example = "8e9bb4a1-6a7c-4a9a-bf8e-1a0a7f9a3c55",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private UUID id;

    @NotBlank(message = "Device name is required")
    @Schema(
            description = "Human-friendly device name.",
            example = "Smart Plug - Living Room",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String name;

    @Schema(
            description = "Optional description of the device.",
            example = "Controls the TV and console power"
    )
    private String description;

    @Schema(
            description = "Location / address where the device is installed.",
            example = "Cluj-Napoca, Str. Memorandumului 10"
    )
    private String address;

    @NotNull(message = "Max consumption is required")
    @ConsumptionLimit(max = 10000)
    @Schema(
            description = "Maximum power consumption in watts. Validated by custom @ConsumptionLimit(max=10000).",
            example = "1500",
            minimum = "1",
            maximum = "10000",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private Double maxConsumption;

    @Schema(
            description = "Optional user profile ID to assign the device to. If present on create/update, the device is (re)assigned.",
            example = "0e969027-083a-47d9-8b79-939b3f0559f6",
            nullable = true
    )
    private UUID userId;

    public DeviceDetailsDTO() {}

    public DeviceDetailsDTO(UUID id, String name, String description, String address, Double maxConsumption) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.maxConsumption = maxConsumption;
    }

    public DeviceDetailsDTO(UUID id, String name, String description, String address,
                            Double maxConsumption, UUID userId) {
        this(id, name, description, address, maxConsumption);
        this.userId = userId;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getMaxConsumption() { return maxConsumption; }
    public void setMaxConsumption(Double maxConsumption) { this.maxConsumption = maxConsumption; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeviceDetailsDTO that)) return false;
        return Objects.equals(name, that.name)
                && Objects.equals(address, that.address)
                && Objects.equals(maxConsumption, that.maxConsumption);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, address, maxConsumption);
    }
}
