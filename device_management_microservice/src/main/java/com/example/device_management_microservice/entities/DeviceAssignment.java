package com.example.device_management_microservice.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * One device -> one user (PK on device_id).
 * One user -> many devices (index on user_id).
 * PK=FK pattern: device_id is both the primary key and a foreign key to Device.id.
 */
@Entity
@Table(
        name = "device_assignment",
        indexes = @Index(name = "idx_device_assignment_user_id", columnList = "user_id")
)
public class DeviceAssignment {

    // Primary key (also FK to devices.id)
    @Id
    @Column(name = "device_id", nullable = false)
    private UUID id;

    // Share the PK with the Device FK (PK=FK)
    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(
            name = "device_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_device_assignment_device")
    )
    @OnDelete(action = OnDeleteAction.CASCADE) // ON DELETE CASCADE for the FK
    private Device device;

    // Assigned user (User service's ID)
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(
            name = "assigned_at",
            nullable = false,
            columnDefinition = "TIMESTAMPTZ NOT NULL DEFAULT now()"
    )
    private Instant assignedAt = Instant.now();

    protected DeviceAssignment() { /* JPA */ }

    public DeviceAssignment(Device device, UUID userId) {
        this.device = device;
        this.userId = userId;
    }

    // Getters/setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Device getDevice() { return device; }
    public void setDevice(Device device) { this.device = device; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public Instant getAssignedAt() { return assignedAt; }
    public void setAssignedAt(Instant assignedAt) { this.assignedAt = assignedAt; }

    // Equality on PK
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeviceAssignment that)) return false;
        return Objects.equals(id, that.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }

    @Override public String toString() {
        return "DeviceAssignment{id=" + id + ", userId=" + userId + ", assignedAt=" + assignedAt + '}';
    }
}
