package com.example.authorization_microservice.repositories;

import com.example.authorization_microservice.entities.Credential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CredentialRepository extends JpaRepository<Credential, UUID> {

    Optional<Credential> findByUsername(String username);

    boolean existsByUsername(String username);
}