package com.ahold.technl.backend.api.dto;

import com.ahold.technl.backend.domain.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryDto {
    private UUID id;
    private String vehicleId;
    private String address;
    private Instant startedAt;
    private Instant finishedAt;
    private DeliveryStatus status;
}
