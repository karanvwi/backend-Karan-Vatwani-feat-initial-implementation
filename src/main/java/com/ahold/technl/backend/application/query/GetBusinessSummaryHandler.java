package com.ahold.technl.backend.application.query;

import com.ahold.technl.backend.api.dto.BusinessSummaryDto;
import com.ahold.technl.backend.application.common.QueryHandler;
import com.ahold.technl.backend.domain.Delivery;
import com.ahold.technl.backend.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetBusinessSummaryHandler implements QueryHandler<GetBusinessSummaryQuery, BusinessSummaryDto> {

    private final DeliveryRepository deliveryRepository;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    @Cacheable("business-summary")
    public BusinessSummaryDto handle(GetBusinessSummaryQuery query) {
        ZoneId amsterdam = ZoneId.of("Europe/Amsterdam");
        // Ensure we get "yesterday" relative to Amsterdam time, regardless of system
        // clock
        LocalDate yesterday = LocalDate.now(clock.withZone(amsterdam)).minusDays(1);

        Instant start = yesterday.atStartOfDay(amsterdam).toInstant();
        Instant end = yesterday.plusDays(1).atStartOfDay(amsterdam).toInstant();

        List<Delivery> deliveries = deliveryRepository.findAllStartedBetween(start, end);
        int count = deliveries.size();
        long averageMinutes = 0;

        if (count >= 2) {
            deliveries.sort(Comparator.comparing(Delivery::getStartedAt));
            Instant first = deliveries.get(0).getStartedAt();
            Instant last = deliveries.get(count - 1).getStartedAt();

            long totalDurationMinutes = ChronoUnit.MINUTES.between(first, last);
            averageMinutes = totalDurationMinutes / (count - 1);
        }

        return BusinessSummaryDto.builder()
                .deliveries(count)
                .averageMinutesBetweenDeliveryStart(averageMinutes)
                .build();
    }
}
