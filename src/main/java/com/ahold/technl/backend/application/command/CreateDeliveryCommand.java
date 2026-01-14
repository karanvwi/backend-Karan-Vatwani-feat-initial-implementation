package com.ahold.technl.backend.application.command;

import com.ahold.technl.backend.domain.DeliveryStatus;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateDeliveryCommand(@NotNull(message="Vehicle ID is required")String vehicleId,

@NotNull(message="Address is required")String address,

@NotNull(message="StartedAt is required")Instant startedAt,

@NotNull(message="Status is required")DeliveryStatus status,

Instant finishedAt){}
