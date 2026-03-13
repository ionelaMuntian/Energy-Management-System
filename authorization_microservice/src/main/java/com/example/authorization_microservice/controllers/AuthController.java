// src/main/java/com/example/authorization_microservice/controllers/AuthController.java
package com.example.authorization_microservice.controllers;

import com.example.authorization_microservice.dtos.CredentialDTO;
import com.example.authorization_microservice.dtos.LoginRequestDTO;
import com.example.authorization_microservice.dtos.RegisterRequestDTO;
import com.example.authorization_microservice.security.JwtUtil;
import com.example.authorization_microservice.services.CredentialService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// --- Swagger / OpenAPI annotations ---
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@Tag(
        name = "Authorization",
        description = "User registration, login (JWT issuance) and token validation for the gateway."
)
@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private final CredentialService credentialService;
    private final JwtUtil jwtUtil;

    public AuthController(CredentialService credentialService, JwtUtil jwtUtil) {
        this.credentialService = credentialService;
        this.jwtUtil = jwtUtil;
    }

    @Operation(
            summary = "Register a new account",
            description = "Creates credentials for a new user. **Public** endpoint.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Registration payload",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegisterRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "RegisterExample",
                                    value = """
                                            {
                                              "username": "jane.doe@example.com",
                                              "password": "Str0ng!Pass",
                                              "role": "CLIENT",
                                              "userId": "3f6c6ab0-8f74-4b3d-8ef1-9f2e2b8b7e11"
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registered successfully",
                    content = @Content(schema = @Schema(implementation = CredentialDTO.class))),
            @ApiResponse(responseCode = "409", description = "Username/email already exists",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content)
    })
    @PostMapping("/register")
    public ResponseEntity<CredentialDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        CredentialDTO created = credentialService.register(request);
        return ResponseEntity.ok(created);
    }

    @Operation(
            summary = "Login and get JWT",
            description = "Authenticates with username/password and returns a signed JWT. **Public** endpoint.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Login payload",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LoginRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "LoginExample",
                                    value = """
                                            {
                                              "username": "jane.doe@example.com",
                                              "password": "Str0ng!Pass"
                                            }
                                            """
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authenticated",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(
                                    name = "LoginSuccess",
                                    value = """
                                            {
                                              "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                                            }
                                            """
                            ))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content)
    })
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginRequestDTO request) {
        try {
            String jwt = credentialService.login(request);
            return ResponseEntity.ok(Map.of("token", jwt));
        } catch (IllegalArgumentException | org.springframework.security.core.userdetails.UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
        }
    }

    //--------------------------------------------------- validation
    @Operation(
            summary = "Validate JWT (Gateway ForwardAuth)",
            description = """
                    Validates the `Authorization: Bearer <token>` header and **returns identity headers** \
                    for Traefik to forward to downstream services:
                    - `X-User-Id`
                    - `X-Username`
                    - `X-Role`
                    This endpoint is typically called by the reverse proxy (Traefik), not by clients directly.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Valid token; identity headers set", content = @Content),
            @ApiResponse(responseCode = "401", description = "Missing/invalid token", content = @Content)
    })
    @RequestMapping(value = "/validate", method = { RequestMethod.GET, RequestMethod.POST, RequestMethod.HEAD })
    public ResponseEntity<Void> validate(
            @Parameter(
                    description = "Authorization header in the format `Bearer <JWT>`",
                    required = false,
                    example = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
            )
            @RequestHeader(name = "Authorization", required = false) String authHeader
    ) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build();
        }
        var claims = jwtUtil.parseAndValidate(authHeader.substring(7));
        return ResponseEntity.ok()
                .header("X-User-Id",  claims.userId())
                .header("X-Username", claims.username())
                .header("X-Role",     claims.role())
                .build();
    }
}
