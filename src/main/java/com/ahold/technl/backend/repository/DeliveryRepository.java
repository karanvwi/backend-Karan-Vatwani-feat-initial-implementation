package com.ahold.technl.backend.repository;

import com.ahold.technl.backend.domain.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, UUID> {

    @Query("SELECT d FROM Delivery d WHERE d.startedAt >= :start AND d.startedAt < :end")
    List<Delivery> findAllStartedBetween(Instant start, Instant end);
}
