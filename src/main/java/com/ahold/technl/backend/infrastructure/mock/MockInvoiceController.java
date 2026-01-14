package com.ahold.technl.backend.infrastructure.mock;

import com.ahold.technl.backend.infrastructure.client.dto.InvoiceRequest;
import com.ahold.technl.backend.infrastructure.client.dto.InvoiceResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Embedded Mock for Cloud/Demo environments where the external WireMock is not available.
 * Point invoice.service.url to /mock/v1/invoices to use this.
 */
@RestController
@RequestMapping("/mock/v1/invoices")
public class MockInvoiceController {

    @PostMapping
    public InvoiceResponse createInvoice(@RequestBody InvoiceRequest request) {
        return new InvoiceResponse(UUID.randomUUID(), true);
    }
}
