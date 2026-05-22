package com.notificationmatcher.customer.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class CustomerServiceClient {

    private final WebClient webClient;

    @Value("${customer.service.base-url}")
    private String baseUrl;

    public Map<String, Object> getCustomerAttributes(String customerId) {
        return webClient.get()
                .uri(baseUrl + "/customers/{id}", customerId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .blockOptional()
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customerId));
    }
}
