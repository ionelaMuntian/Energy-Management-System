// src/main/java/.../repositories/UserRefRepository.java
package com.example.device_management_microservice.repositories;

import com.example.device_management_microservice.entities.UserRef;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface UserRefRepository extends JpaRepository<UserRef, UUID> { }
