package com.example.user_management_microservice.repositories;

import com.example.user_management_microservice.entities.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserProfile, UUID> {
    Optional<UserProfile> findByEmailIgnoreCase(String email);
}
