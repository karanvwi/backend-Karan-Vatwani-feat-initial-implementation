package com.ahold.technl.backend.application.command;

import com.ahold.technl.backend.api.dto.InvoiceResultDto;
import com.ahold.technl.backend.application.common.CommandHandler;
import com.ahold.technl.backend.domain.Delivery;
import com.ahold.technl.backend.infrastructure.client.InvoiceClient;
import com.ahold.technl.backend.infrastructure.client.dto.InvoiceRequest;
import com.ahold.technl.backend.infrastructure.client.dto.InvoiceResponse;
import com.ahold.technl.backend.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CreateInvoiceHandler implements CommandHandler<CreateInvoiceCommand, List<InvoiceResultDto>> {

    private final DeliveryRepository deliveryRepository;
    private final InvoiceClient invoiceClient;

    @Override
    public List<InvoiceResultDto> handle(CreateInvoiceCommand command) {
        return command.deliveryIds().stream()
                .map(deliveryId -> {
                    Delivery delivery = deliveryRepository.findById(deliveryId)
                            .orElseThrow(() -> new IllegalArgumentException("Delivery not found: " + deliveryId));

                    InvoiceRequest request = InvoiceRequest.builder()
                            .deliveryId(delivery.getId())
                            .address(delivery.getAddress())
                            .build();

                    InvoiceResponse response = invoiceClient.createInvoice(request);

                    return InvoiceResultDto.builder()
                            .deliveryId(delivery.getId())
                            .invoiceId(response.getId())
                            .build();
                })
                .collect(Collectors.toList());
    }
}
