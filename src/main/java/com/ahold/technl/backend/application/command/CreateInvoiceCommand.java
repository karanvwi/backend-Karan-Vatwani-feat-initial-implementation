package com.ahold.technl.backend.application.command;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record CreateInvoiceCommand(@NotEmpty(message="Delivery IDs cannot be empty")List<UUID>deliveryIds){}
