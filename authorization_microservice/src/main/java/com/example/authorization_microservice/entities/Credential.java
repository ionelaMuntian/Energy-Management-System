package com.example.authorization_microservice.entities;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.UUID;
import com.example.authorization_microservice.entities.enums.Role;

/**
 * JPA Entity representing user credentials (username, password, role).
 */
@Entity
@Table(name = "credentials")
public class Credential implements Serializable {

    // Primary key: UUID, auto-generated
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    // Unique username (not null)
    @Column(nullable = false, unique = true)
    private String username;

    // User password (hashed in practice, not null)
    @Column(nullable = false)
    private String password;

    // User role (ADMIN or CLIENT), stored as string
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Default constructor required by JPA
    public Credential() {
    }

    // Parameterized constructor for convenience (id is auto-generated)
    public Credential(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters and setters for all fields:
    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }
    public void setRole(Role role) {
        this.role = role;
    }
}
