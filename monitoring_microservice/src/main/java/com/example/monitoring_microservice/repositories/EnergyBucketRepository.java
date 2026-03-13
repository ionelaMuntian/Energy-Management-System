package com.example.monitoring_microservice.repositories;

import com.example.monitoring_microservice.entities.EnergyBucket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnergyBucketRepository extends JpaRepository<EnergyBucket, UUID> {
    Optional<EnergyBucket> findByDeviceIdAndBucketStart(UUID deviceId, Instant bucketStart);

    @Query("""
         select b from EnergyBucket b
          where b.deviceId = :deviceId
            and b.bucketStart >= :startInclusive
            and b.bucketStart <  :endExclusive
          order by b.bucketStart asc
         """)
    List<EnergyBucket> findSeries(UUID deviceId, Instant startInclusive, Instant endExclusive);
}
