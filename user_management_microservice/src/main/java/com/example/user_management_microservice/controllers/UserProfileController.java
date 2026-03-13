package com.example.user_management_microservice.controllers;

import com.example.user_management_microservice.dtos.UserProfileDTO;
import com.example.user_management_microservice.dtos.UserProfileDetailsDTO;
import com.example.user_management_microservice.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@Validated
@Tag(name = "Users", description = "User profile read/update/delete endpoints (no user creation here)")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    // ------------------------------------
    // LIST USERS
    // ------------------------------------
    @GetMapping
    @Operation(summary = "List all users")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK",
                    content = @Content(mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = UserProfileDTO.class))))
    })
    public ResponseEntity<List<UserProfileDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }

    // ------------------------------------
    // GET USER BY ID
    // ------------------------------------
    @GetMapping("/{id}")
    @Operation(summary = "Get user by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found",
                    content = @Content(schema = @Schema(implementation = UserProfileDetailsDTO.class))),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<UserProfileDetailsDTO> getUserById(
            @PathVariable UUID id) {
        return ResponseEntity.ok(userService.findUserById(id));
    }

    // HEAD check
    @RequestMapping(value = "/{id}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> headUserExists(@PathVariable UUID id) {
        userService.findUserById(id);
        return ResponseEntity.ok().build();
    }

    // ------------------------------------
    // UPDATE USER
    // ------------------------------------
    @PutMapping("/{id}")
    @Operation(summary = "Update user")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Updated"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<Void> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserProfileDetailsDTO dto) {

        userService.update(id, dto);
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------
    // DELETE USER
    // ------------------------------------
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------
    // GET USER BY EMAIL
    // ------------------------------------
    @GetMapping("/by-email")
    @Operation(summary = "Get user by email")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    public ResponseEntity<UserProfileDetailsDTO> getByEmail(
            @RequestParam String email) {
        return ResponseEntity.ok(userService.findByEmail(email));
    }
}
