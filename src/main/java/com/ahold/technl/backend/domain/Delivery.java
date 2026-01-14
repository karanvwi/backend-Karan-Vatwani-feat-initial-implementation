package com.ahold.technl.backend.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deliveries")
@Getter
@Setter
@NoArgsConstructor
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String vehicleId;

    private String address;

    private Instant startedAt;

    private Instant finishedAt;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    public Delivery(String vehicleId, String address, Instant startedAt, DeliveryStatus status, Instant finishedAt) {
        this.vehicleId = vehicleId;
        this.address = address;
        this.startedAt = startedAt;
        this.status = status;
        this.finishedAt = finishedAt;
        validate();
    }

    private void validate() {
        if (status == DeliveryStatus.IN_PROGRESS && finishedAt != null) {
            throw new IllegalArgumentException("finishedAt must be null for IN_PROGRESS status");
        }
        if (status == DeliveryStatus.DELIVERED && finishedAt == null) {
            throw new IllegalArgumentException("finishedAt must be provided for DELIVERED status");
        }
    }
}
