package com.example.user_management_microservice.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Objects;
import java.util.UUID;

@Schema(
        name = "UserProfileDetails",
        description = "Full representation of a user profile used for reads and writes."
)
public class UserProfileDetailsDTO {

    @Schema(
            description = "Unique identifier of the user (UUID). Returned on reads; ignored on create.",
            format = "uuid",
            accessMode = Schema.AccessMode.READ_ONLY,
            example = "2d4705f1-aea9-4c91-a0eb-79c3804f34a3"
    )
    private UUID id;

    @Schema(description = "First name", example = "Alice", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "First name is required")
    private String firstName;

    @Schema(description = "Last name", example = "Popescu", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Last name is required")
    private String lastName;

    @Schema(description = "Street address", example = "Str. Memorandumului 12, Cluj-Napoca", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Address is required")
    private String address;

    @Schema(description = "Email address", format = "email", example = "alice.popescu@example.com")
    @Email(message = "Invalid email format")
    private String email;

    @Schema(description = "Contact phone number in international or local format",
            example = "+40 721 234 567")
    @Pattern(
            regexp = "^\\+?[0-9 .-]{7,20}$",
            message = "Phone should contain digits, spaces, '.', '-' and optional leading '+'"
    )
    private String phoneNumber;

    public UserProfileDetailsDTO() {}

    public UserProfileDetailsDTO(String firstName, String lastName,
                                 String address, String email, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public UserProfileDetailsDTO(UUID id, String firstName, String lastName,
                                 String address, String email, String phoneNumber) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserProfileDetailsDTO that)) return false;
        return Objects.equals(firstName, that.firstName) &&
                Objects.equals(lastName, that.lastName) &&
                Objects.equals(address, that.address) &&
                Objects.equals(email, that.email) &&
                Objects.equals(phoneNumber, that.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, address, email, phoneNumber);
    }
}
