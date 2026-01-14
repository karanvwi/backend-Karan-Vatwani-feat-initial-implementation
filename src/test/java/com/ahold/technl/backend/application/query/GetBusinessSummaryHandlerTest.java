package com.ahold.technl.backend.application.query;

import com.ahold.technl.backend.api.dto.BusinessSummaryDto;
import com.ahold.technl.backend.domain.Delivery;
import com.ahold.technl.backend.repository.DeliveryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetBusinessSummaryHandlerTest {

    @Mock
    private DeliveryRepository deliveryRepository;

    private GetBusinessSummaryHandler handler;

    @BeforeEach
    void setUp() {
        // Fixed clock: 2023-10-10 T 12:00:00 UTC
        Clock fixedClock = Clock.fixed(Instant.parse("2023-10-10T12:00:00Z"), ZoneId.of("UTC"));
        handler = new GetBusinessSummaryHandler(deliveryRepository, fixedClock);
    }

    @Test
    void handle_ShouldReturnZeroDefault_WhenNoDeliveries() {
        when(deliveryRepository.findAllStartedBetween(any(), any())).thenReturn(Collections.emptyList());

        BusinessSummaryDto result = handler.handle(new GetBusinessSummaryQuery());

        assertEquals(0, result.getDeliveries());
        assertEquals(0, result.getAverageMinutesBetweenDeliveryStart());
    }

    @Test
    void handle_ShouldCalculateAverage_WhenMultipleDeliveries() {
        // Yesterday for Amsterdam (UTC+2 in Oct) would be 2023-10-09
        Delivery d1 = new Delivery();
        d1.setStartedAt(Instant.parse("2023-10-09T10:00:00Z")); // 10:00

        Delivery d2 = new Delivery();
        d2.setStartedAt(Instant.parse("2023-10-09T12:00:00Z")); // 12:00

        Delivery d3 = new Delivery();
        d3.setStartedAt(Instant.parse("2023-10-09T14:00:00Z")); // 14:00

        when(deliveryRepository.findAllStartedBetween(any(), any())).thenReturn(Arrays.asList(d1, d3, d2)); // unsorted

        BusinessSummaryDto result = handler.handle(new GetBusinessSummaryQuery());

        assertEquals(3, result.getDeliveries());
        // (14:00 - 10:00) / 2 = 4 hours / 2 = 2 hours = 120 minutes
        assertEquals(120, result.getAverageMinutesBetweenDeliveryStart());
    }
}
