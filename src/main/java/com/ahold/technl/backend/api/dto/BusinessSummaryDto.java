package com.ahold.technl.backend.api.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BusinessSummaryDto {
    private long deliveries;
    private long averageMinutesBetweenDeliveryStart;
}
