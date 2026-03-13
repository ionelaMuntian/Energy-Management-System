package com.example.device_management_microservice.repositories;

import com.example.device_management_microservice.entities.DeviceAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceAssignmentRepository extends JpaRepository<DeviceAssignment, UUID> {

    // 1 user -> many devices
    List<DeviceAssignment> findByUserId(UUID userId);

    // Lookup assignment by device id
    Optional<DeviceAssignment> findByDevice_Id(UUID deviceId);

    // Check if device already has an assignment
    boolean existsByDevice_Id(UUID deviceId);

    /**
     * Unassign all devices for a user (used by User deletion flow)
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from DeviceAssignment a where a.userId = :userId")
    int deleteAllByUserId(@Param("userId") UUID userId);

    /**
     * FIXED: Unassign a single device by its device id using JPQL DELETE.
     * This avoids the ClassCastException seen with derived deletes.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from DeviceAssignment a where a.device.id = :deviceId")
    int deleteByDeviceId(@Param("deviceId") UUID deviceId);
}
