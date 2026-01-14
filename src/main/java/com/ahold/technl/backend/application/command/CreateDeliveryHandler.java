package com.ahold.technl.backend.application.command;

import com.ahold.technl.backend.api.dto.DeliveryDto;
import com.ahold.technl.backend.application.common.CommandHandler;
import com.ahold.technl.backend.domain.Delivery;
import com.ahold.technl.backend.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateDeliveryHandler implements CommandHandler<CreateDeliveryCommand, DeliveryDto> {

    private final DeliveryRepository deliveryRepository;

    @Override
    @Transactional
    public DeliveryDto handle(CreateDeliveryCommand command) {
        Delivery delivery = new Delivery(
                command.vehicleId(),
                command.address(),
                command.startedAt(),
                command.status(),
                command.finishedAt());

        Delivery saved = deliveryRepository.save(delivery);

        return DeliveryDto.builder()
                .id(saved.getId())
                .vehicleId(saved.getVehicleId())
                .address(saved.getAddress())
                .startedAt(saved.getStartedAt())
                .finishedAt(saved.getFinishedAt())
                .status(saved.getStatus())
                .build();
    }
}
