package com.example.monitoring_microservice.entities;

import jakarta.persistence.*;
import java.util.Objects;
import java.util.UUID;

/*
* This class is a tiny database entity used by the monitoring microservice to keep track of which devices exist.
*
*/
@Entity
@Table(name = "device_ref")
public class DeviceRef {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    protected DeviceRef() {}
    public DeviceRef(UUID id) { this.id = id; }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    @Override public boolean equals(Object o){ return o instanceof DeviceRef d && Objects.equals(id,d.id); }
    @Override public int hashCode(){ return Objects.hash(id); }
}
