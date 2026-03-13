package com.example.authorization_microservice.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Objects;
import java.util.UUID;

@Schema(
        name = "Credential",
        description = "Public view of an account credential returned by the auth service."
)
public class CredentialDTO {

    @Schema(
            description = "Credential identifier (UUID).",
            example = "3f6c6ab0-8f74-4b3d-8ef1-9f2e2b8b7e11",
            accessMode = Schema.AccessMode.READ_ONLY
    )
    private UUID id;

    @Schema(
            description = "Unique username (usually an email).",
            example = "jane.doe@example.com"
    )
    private String username;

    @Schema(
            description = "Assigned role for authorization.",
            example = "ADMIN",
            allowableValues = {"ADMIN", "USER"}
    )
    private String role;

    public CredentialDTO() {}

    public CredentialDTO(UUID id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CredentialDTO that)) return false;
        return Objects.equals(id, that.id)
                && Objects.equals(username, that.username)
                && Objects.equals(role, that.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, role);
    }
}
