package com.ahold.technl.backend.infrastructure.client;

import com.ahold.technl.backend.infrastructure.client.dto.InvoiceRequest;
import com.ahold.technl.backend.infrastructure.client.dto.InvoiceResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class InvoiceClient {

    @Value("${invoice.service.url:http://mock-api:8000/v1/invoices}")
    private String invoiceServiceUrl;

    private final RestClient.Builder restClientBuilder;
    private RestClient restClient;

    @PostConstruct
    public void init() {
        this.restClient = restClientBuilder.build();
    }

    @CircuitBreaker(name = "invoiceService", fallbackMethod = "fallbackCreateInvoice")
    public InvoiceResponse createInvoice(InvoiceRequest request) {
        return restClient.post()
                .uri(invoiceServiceUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(InvoiceResponse.class);
    }

    public InvoiceResponse fallbackCreateInvoice(InvoiceRequest request, Throwable t) {
        // Fallback logic: e.g., return a pending status or log error
        // For now, we propagate the error but logging it, or return null if acceptable.
        // Better: throw a custom exception that the controller handles.
        throw new RuntimeException("Invoice service unavailable", t);
    }
}
