// src/main/java/.../entities/UserRef.java
package com.example.device_management_microservice.entities;

import jakarta.persistence.*;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "user_ref")
public class UserRef {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    protected UserRef() {}
    public UserRef(UUID id) { this.id = id; }
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    @Override public boolean equals(Object o){ return o instanceof UserRef u && Objects.equals(id,u.id); }
    @Override public int hashCode(){ return Objects.hash(id); }
}
