package com.example.device_management_microservice.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "devices")
public class Device implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "address")
    private String address;

    @Column(name = "max_consumption")
    private Double maxConsumption;

    public Device() { }

    public Device(UUID id, String name, String description, String address, Double maxConsumption) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.maxConsumption = maxConsumption;
    }

    public Device(String name, String description, String address, Double maxConsumption) {
        this.name = name;
        this.description = description;
        this.address = address;
        this.maxConsumption = maxConsumption;
    }

    // Getters / Setters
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

    // equals/hashCode on id (safe for JPA entities)
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Device device)) return false;
        return id != null && id.equals(device.id);
    }
    @Override public int hashCode() { return Objects.hashCode(id); }
}
