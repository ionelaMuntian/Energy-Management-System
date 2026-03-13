package com.example.device_management_microservice.services;

import com.example.device_management_microservice.dtos.DeviceDTO;
import com.example.device_management_microservice.dtos.DeviceDetailsDTO;
import com.example.device_management_microservice.dtos.builders.DeviceBuilder;
import com.example.device_management_microservice.entities.Device;
import com.example.device_management_microservice.entities.DeviceAssignment;
import com.example.device_management_microservice.events.DeviceSyncPublisher;
import com.example.device_management_microservice.handlers.exceptions.model.ResourceNotFoundException;
import com.example.device_management_microservice.repositories.DeviceRepository;
import com.example.device_management_microservice.repositories.UserRefRepository;
import com.example.device_management_microservice.repositories.DeviceAssignmentRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceService.class);

    private final DeviceRepository deviceRepository;
    private final DeviceAssignmentRepository assignmentRepository;
    private final UserServiceClient userServiceClient;
    private final DeviceSyncPublisher deviceSyncPublisher;
    private final UserRefRepository userRefRepository;

    public DeviceService(DeviceRepository deviceRepository,
                         DeviceAssignmentRepository assignmentRepository,
                         UserServiceClient userServiceClient,
                         DeviceSyncPublisher deviceSyncPublisher,
                         UserRefRepository userRefRepository) {
        this.deviceRepository = deviceRepository;
        this.assignmentRepository = assignmentRepository;
        this.userServiceClient = userServiceClient;
        this.deviceSyncPublisher = deviceSyncPublisher;
        this.userRefRepository = userRefRepository;
    }

    /* ============================
              READ
       ============================ */

    @Transactional(readOnly = true)
    public List<DeviceDTO> findAllDevices() {
        return deviceRepository.findAll().stream()
                .map(this::toDeviceDTOWithUser)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DeviceDetailsDTO findById(UUID id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id));

        UUID assignedUserId = assignmentRepository.findByDevice_Id(id)
                .map(DeviceAssignment::getUserId)
                .orElse(null);

        DeviceDetailsDTO dto = DeviceBuilder.toDeviceDetailsDTO(device);
        dto.setUserId(assignedUserId);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<DeviceDTO> findByUserId(UUID userId) {
        return deviceRepository.findAllAssignedToUser(userId).stream()
                .map(device -> {
                    DeviceDTO dto = DeviceBuilder.toDeviceDTO(device);
                    dto.setUserId(userId);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /* ============================
               WRITE
       ============================ */

    @Transactional
    public UUID insert(DeviceDetailsDTO dto) {
        Device device = deviceRepository.save(DeviceBuilder.toEntity(dto));

        LOGGER.debug("Device {} inserted", device.getId());

        try {
            deviceSyncPublisher.publishDeviceCreated(device.getId(), device.getName(), device.getAddress());
        } catch (Exception ex) {
            LOGGER.error("Failed to publish device.created", ex);
        }

        if (dto.getUserId() != null) {
            ensureUserExistsOrThrow(dto.getUserId());

            if (assignmentRepository.existsByDevice_Id(device.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Device already assigned");
            }

            assignmentRepository.save(new DeviceAssignment(device, dto.getUserId()));
        }

        return device.getId();
    }

    @Transactional
    public void update(UUID id, DeviceDetailsDTO dto) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id));

        device.setName(dto.getName());
        device.setDescription(dto.getDescription());
        device.setAddress(dto.getAddress());
        device.setMaxConsumption(dto.getMaxConsumption());
        deviceRepository.save(device);

        Optional<DeviceAssignment> existing = assignmentRepository.findByDevice_Id(id);

        if (dto.getUserId() == null) {
            existing.ifPresent(assignmentRepository::delete);
            return;
        }

        ensureUserExistsOrThrow(dto.getUserId());

        if (existing.isPresent()) {
            DeviceAssignment a = existing.get();
            if (!a.getUserId().equals(dto.getUserId())) {
                a.setUserId(dto.getUserId());
                assignmentRepository.save(a);
            }
        } else {
            assignmentRepository.save(new DeviceAssignment(device, dto.getUserId()));
        }
    }

    @Transactional
    public void delete(UUID id) {
        if (!deviceRepository.existsById(id)) {
            throw new ResourceNotFoundException(Device.class.getSimpleName() + " with id: " + id);
        }

        deviceRepository.deleteById(id);

        try {
            deviceSyncPublisher.publishDeviceDeleted(id);
        } catch (Exception e) {
            LOGGER.error("Failed to publish device.deleted", e);
        }
    }

    /* ============================
           ASSIGN / UNASSIGN
       ============================ */

    @Transactional
    public void assign(UUID deviceId, UUID userId) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found: " + deviceId));

        ensureUserExistsOrThrow(userId);

        if (assignmentRepository.existsByDevice_Id(deviceId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Device already assigned");
        }

        assignmentRepository.save(new DeviceAssignment(device, userId));
        LOGGER.debug("Assigned device {} to {}", deviceId, userId);
    }

    @Transactional
    public void unassign(UUID deviceId) {
        int removed = assignmentRepository.deleteByDeviceId(deviceId);  // FIXED METHOD
        LOGGER.debug("Unassigned {} device(s) for deviceId={}", removed, deviceId);
    }

    @Transactional
    public void unassignAllForUser(UUID userId) {
        int removed = assignmentRepository.deleteAllByUserId(userId);
        LOGGER.debug("Unassigned {} device(s) for user {}", removed, userId);
    }

    /* ============================
              HELPERS
       ============================ */

    private DeviceDTO toDeviceDTOWithUser(Device d) {
        UUID assignedUser = assignmentRepository.findByDevice_Id(d.getId())
                .map(DeviceAssignment::getUserId)
                .orElse(null);

        DeviceDTO dto = DeviceBuilder.toDeviceDTO(d);
        dto.setUserId(assignedUser);
        return dto;
    }

    private void ensureUserExistsOrThrow(UUID userId) {
        boolean exists = userRefRepository.existsById(userId)
                || userServiceClient.userExists(userId);

        if (!exists) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "User does not exist");
        }
    }
}
