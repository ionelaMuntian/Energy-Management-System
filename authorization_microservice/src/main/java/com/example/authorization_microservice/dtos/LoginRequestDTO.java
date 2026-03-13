package com.example.authorization_microservice.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(
        name = "LoginRequest",
        description = "Credentials used to obtain a JWT access token."
)
public class LoginRequestDTO {

    @Schema(
            description = "Username used to sign in (often an email).",
            example = "jane.doe@example.com"
    )
    @NotBlank(message = "Username is required")
    private String username;

    @Schema(
            description = "Plaintext password for authentication.",
            example = "S3cureP@ssw0rd",
            accessMode = Schema.AccessMode.WRITE_ONLY
    )
    @NotBlank(message = "Password is required")
    private String password;

    public LoginRequestDTO() {}

    public LoginRequestDTO(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
