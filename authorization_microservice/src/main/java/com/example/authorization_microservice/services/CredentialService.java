package com.example.authorization_microservice.services;

import com.example.authorization_microservice.dtos.CredentialDTO;
import com.example.authorization_microservice.dtos.LoginRequestDTO;   // ✅ FIXED
import com.example.authorization_microservice.dtos.RegisterRequestDTO;
import com.example.authorization_microservice.entities.Credential;
import com.example.authorization_microservice.entities.enums.Role;
import com.example.authorization_microservice.events.UserSyncPublisher;
import com.example.authorization_microservice.mappers.CredentialMapper;
import com.example.authorization_microservice.repositories.CredentialRepository;
import com.example.authorization_microservice.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CredentialService {

    private final CredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserSyncPublisher userSyncPublisher;

    @Autowired
    public CredentialService(CredentialRepository credentialRepository,
                             PasswordEncoder passwordEncoder,
                             JwtUtil jwtUtil,
                             UserSyncPublisher userSyncPublisher) {
        this.credentialRepository = credentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.userSyncPublisher = userSyncPublisher;
    }

    @Transactional
    public CredentialDTO register(RegisterRequestDTO request) {

        final String username = request.getUsername().trim();
        final String rawPassword = request.getPassword();
        final String roleStr = request.getRole().trim().toUpperCase();

        final Role role;
        try {
            role = Role.valueOf(roleStr);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Role must be ADMIN or CLIENT");
        }

        if (credentialRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Username already exists");
        }

        final String hash = passwordEncoder.encode(rawPassword);
        Credential saved = credentialRepository.save(new Credential(username, hash, role));

        // Publish sync event -> user-service and device-service will create local references
        userSyncPublisher.publishUserCreated(
                saved.getId(),
                saved.getUsername(),
                saved.getRole().name()
        );

        return CredentialMapper.toDTO(saved);
    }

    public String login(LoginRequestDTO request) {

        final String username = request.getUsername().trim();
        final String rawPassword = request.getPassword();

        Credential cred = credentialRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid username or password"));

        if (!passwordEncoder.matches(rawPassword, cred.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "Invalid username or password");
        }

        return jwtUtil.generateToken(
                cred.getId(),
                cred.getUsername(),
                cred.getRole().name()
        );
    }
}
