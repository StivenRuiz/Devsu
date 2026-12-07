package com.bank.account.infrastructure.messaging;

import com.bank.account.infrastructure.persistence.CustomerProjectionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.backoff.FixedBackOff;

@Component
class CustomerEventListener {
    private final CustomerProjectionRepository customers;
    private final ObjectMapper json;

    CustomerEventListener(CustomerProjectionRepository customers, ObjectMapper json) {
        this.customers = customers;
        this.json = json;
    }

    @Bean
    DefaultErrorHandler customerEventErrorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(1_000L, FixedBackOff.UNLIMITED_ATTEMPTS));
    }

    @KafkaListener(topics = "customer.events")
    void apply(String message) throws JsonProcessingException {
        var event = json.readValue(message, CustomerEvent.class);
        customers.applyEvent(event.customerId(), event.name(), event.active(), event.deleted(), event.eventId());
    }

    record CustomerEvent(long eventId, long customerId, String name, boolean active, boolean deleted) {
    }
}
