package com.example.monitoring_microservice.repositories;

import com.example.monitoring_microservice.entities.HourlyConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HourlyConsumptionRepository extends JpaRepository<HourlyConsumption, UUID> {

    Optional<HourlyConsumption> findByDeviceIdAndHourStart(UUID deviceId, Instant hourStart);

    @Query("""
           SELECT h FROM HourlyConsumption h
           WHERE h.deviceId = :deviceId
             AND h.hourStart >= :startInclusive
             AND h.hourStart < :endExclusive
           ORDER BY h.hourStart ASC
           """)
    List<HourlyConsumption> findByDeviceIdAndHourStartBetweenOrderByHourStartAsc(
            UUID deviceId,
            Instant startInclusive,
            Instant endExclusive
    );

    @Query("""
           SELECT COUNT(DISTINCT h.deviceId)
           FROM HourlyConsumption h
           WHERE h.hourStart >= :cutoff
           """)
    long countDevicesWithActivityAfter(Instant cutoff);

    @Query("""
           SELECT COUNT(h)
           FROM HourlyConsumption h
           WHERE h.totalKwh > 0
           """)
    long countOverconsumptionEvents();
}
