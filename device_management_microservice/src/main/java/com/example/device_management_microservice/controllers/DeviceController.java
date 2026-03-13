package com.example.device_management_microservice.controllers;

import com.example.device_management_microservice.dtos.DeviceDTO;
import com.example.device_management_microservice.dtos.DeviceDetailsDTO;
import com.example.device_management_microservice.services.DeviceService;
import com.example.device_management_microservice.services.UserServiceClient;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

// === Swagger ===
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/devices")
@Validated
@Tag(name = "Devices", description = "CRUD and assignment operations for devices")
public class DeviceController {

    private final DeviceService deviceService;
    private final UserServiceClient userClient;

    private static final String DEFAULT_INTERNAL_TOKEN = "super-secret";
    public DeviceController(DeviceService deviceService, UserServiceClient userClient) {
        this.deviceService = deviceService;
        this.userClient = userClient;
    }

    // DTO for assignment
    @Schema(name = "DeviceAssignRequest", description = "Payload to assign a device to a user")
    public static class DeviceAssignRequest {
        public UUID userId;
        public UUID getUserId() { return userId; }
        public void setUserId(UUID userId) { this.userId = userId; }
    }

    private String expectedInternalToken() {
        String fromEnv = System.getenv("EXTERNAL_INTERNAL_TOKEN");
        if (fromEnv != null && !fromEnv.isBlank()) return fromEnv;

        String fromProp = System.getProperty("EXTERNAL_INTERNAL_TOKEN");
        if (fromProp != null && !fromProp.isBlank()) return fromProp;

        return DEFAULT_INTERNAL_TOKEN;
    }

    /* ======================= READ ======================= */

    @GetMapping
    public ResponseEntity<List<DeviceDTO>> getAllDevices() {
        return ResponseEntity.ok(deviceService.findAllDevices());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeviceDetailsDTO> getDeviceById(@PathVariable UUID id) {
        return ResponseEntity.ok(deviceService.findById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DeviceDTO>> getDevicesByUserId(@PathVariable UUID userId) {
        return ResponseEntity.ok(deviceService.findByUserId(userId));
    }

    @GetMapping("/me")
    public ResponseEntity<List<DeviceDTO>> getMyDevices(
            @RequestHeader("X-Username") String usernameEmail) {

        UUID profileId = userClient.resolveProfileIdByEmail(usernameEmail);
        return ResponseEntity.ok(deviceService.findByUserId(profileId));
    }

    /* ======================= WRITE ======================= */

    @PostMapping
    public ResponseEntity<Void> createDevice(
            @RequestHeader(value = "X-Role", required = false) String role,
            @Valid @RequestBody DeviceDetailsDTO dto) {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        UUID id = deviceService.insert(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(id).toUri();
        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateDevice(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable UUID id,
            @Valid @RequestBody DeviceDetailsDTO dto) {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        deviceService.update(id, dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDevice(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable UUID id) {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        deviceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /* ================= ASSIGN / UNASSIGN ================= */

    @PatchMapping("/{id}/assign")
    public ResponseEntity<Void> assign(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable UUID id,
            @RequestBody DeviceAssignRequest body) {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        deviceService.assign(id, body.userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/unassign")
    public ResponseEntity<Void> unassign(
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable UUID id) {

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        deviceService.unassign(id);
        return ResponseEntity.noContent().build();
    }

    /* ================= INTERNAL ================= */

    @DeleteMapping("/assignments")
    public ResponseEntity<Void> unassignAllForUser(
            @RequestHeader(value = "X-Internal-Token", required = false) String token,
            @RequestParam UUID userId) {

        String expected = expectedInternalToken();

        if (token == null || !token.equals(expected)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        deviceService.unassignAllForUser(userId);
        return ResponseEntity.noContent().build();
    }
}
