package com.example.device_management_microservice.mapper;

import com.example.device_management_microservice.dtos.DeviceDTO;
import com.example.device_management_microservice.dtos.DeviceDetailsDTO;
import com.example.device_management_microservice.entities.Device;

public final class DeviceMapper {

    private DeviceMapper() { /* utility */ }

    public static DeviceDTO toDeviceDTO(Device device) {
        return new DeviceDTO(
                device.getId(),
                device.getName(),
                device.getMaxConsumption()
        );
    }

    public static DeviceDetailsDTO toDeviceDetailsDTO(Device device) {
        return new DeviceDetailsDTO(
                device.getId(),
                device.getName(),
                device.getDescription(),
                device.getAddress(),
                device.getMaxConsumption(),
                null
        );
    }

    public static Device toEntity(DeviceDetailsDTO dto) {
        Device device = new Device();
        device.setId(dto.getId());
        device.setName(dto.getName());
        device.setDescription(dto.getDescription());
        device.setAddress(dto.getAddress());
        device.setMaxConsumption(dto.getMaxConsumption());
        return device;
    }
}
