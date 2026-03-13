package com.example.device_management_microservice.repositories;

import com.example.device_management_microservice.entities.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {

    // All devices assigned to a specific user (via assignment table)
    @Query("""
           select d from Device d
           where d.id in (
             select a.device.id from com.example.device_management_microservice.entities.DeviceAssignment a
             where a.userId = :userId
           )
           """)
    List<Device> findAllAssignedToUser(UUID userId);

    // Devices with no assignment
    @Query("""
           select d from Device d
           where d.id not in (
             select a.device.id from com.example.device_management_microservice.entities.DeviceAssignment a
           )
           """)
    List<Device> findUnassignedDevices();
}