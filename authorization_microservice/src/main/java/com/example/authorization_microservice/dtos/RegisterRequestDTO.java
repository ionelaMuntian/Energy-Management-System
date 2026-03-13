package com.example.authorization_microservice.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(
        name = "RegisterRequest",
        description = "Payload for creating a new credential (user account) in the Authorization service."
)
public class RegisterRequestDTO {

    @Schema(
            description = "Unique username (often an email) used to sign in.",
            example = "jane.doe@example.com"
    )
    @NotBlank(message = "Username is required")
    private String username;

    @Schema(
            description = "Plaintext password for the new account.",
            example = "S3cureP@ssw0rd",
            accessMode = Schema.AccessMode.WRITE_ONLY,
            minLength = 6
    )
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Schema(
            description = "Role to assign to the new account.",
            example = "CLIENT",
            allowableValues = { "ADMIN", "CLIENT" }
    )
    @NotBlank(message = "Role is required")
    @Pattern(regexp = "^(ADMIN|CLIENT)$", message = "Role must be ADMIN or CLIENT")
    private String role;

    public RegisterRequestDTO() {}

    public RegisterRequestDTO(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
