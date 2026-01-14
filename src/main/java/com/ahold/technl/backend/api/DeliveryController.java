package com.ahold.technl.backend.api;

import com.ahold.technl.backend.api.annotation.IdempotentApi;
import com.ahold.technl.backend.api.dto.BusinessSummaryDto;
import com.ahold.technl.backend.api.dto.DeliveryDto;
import com.ahold.technl.backend.api.dto.InvoiceResultDto;
import com.ahold.technl.backend.application.command.CreateDeliveryCommand;
import com.ahold.technl.backend.application.command.CreateDeliveryHandler;
import com.ahold.technl.backend.application.command.CreateInvoiceCommand;
import com.ahold.technl.backend.application.command.CreateInvoiceHandler;
import com.ahold.technl.backend.application.query.GetBusinessSummaryHandler;
import com.ahold.technl.backend.application.query.GetBusinessSummaryQuery;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final CreateDeliveryHandler createDeliveryHandler;
    private final CreateInvoiceHandler createInvoiceHandler;
    private final GetBusinessSummaryHandler getBusinessSummaryHandler;

    @PostMapping
    @IdempotentApi
    public ResponseEntity<DeliveryDto> createDelivery(@RequestBody @Valid CreateDeliveryCommand command) {
        DeliveryDto result = createDeliveryHandler.handle(command);
        return new ResponseEntity<>(result, HttpStatus.CREATED); // 201 Created
    }

    @PostMapping("/invoice")
    public ResponseEntity<List<InvoiceResultDto>> createInvoices(@RequestBody @Valid CreateInvoiceCommand command) {
        List<InvoiceResultDto> result = createInvoiceHandler.handle(command);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/business-summary")
    public ResponseEntity<BusinessSummaryDto> getBusinessSummary() {
        BusinessSummaryDto result = getBusinessSummaryHandler.handle(new GetBusinessSummaryQuery());
        return ResponseEntity.ok(result);
    }
}
