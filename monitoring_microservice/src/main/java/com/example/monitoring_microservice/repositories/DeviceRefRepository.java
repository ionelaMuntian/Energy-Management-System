package com.example.monitoring_microservice.repositories;

import com.example.monitoring_microservice.entities.DeviceRef;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DeviceRefRepository extends JpaRepository<DeviceRef, UUID> { }
