package com.bank.customer.infrastructure.messaging;

import com.bank.customer.domain.Customer;
import com.bank.customer.infrastructure.persistence.CustomerOutboxEntry;
import com.bank.customer.infrastructure.persistence.CustomerOutboxRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@EnableScheduling
public class CustomerEvents {
    private static final String TOPIC = "customer.events";
    private final CustomerOutboxRepository outbox;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public CustomerEvents(CustomerOutboxRepository outbox, KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.json = json;
    }

    @Bean
    NewTopic customerEventsTopic() {
        return TopicBuilder.name(TOPIC).partitions(3).replicas(1).build();
    }

    public void enqueue(Customer customer, boolean deleted) {
        outbox.save(new CustomerOutboxEntry(customer.getId(), customer.getName(), customer.isActive(), deleted));
    }

    @Scheduled(fixedDelayString = "${bank.outbox.delay-ms:500}")
    @Transactional
    public void publishPending() {
        if (!outbox.tryLockPublisher()) {
            return;
        }

        for (var entry : outbox.findTop20ByOrderByIdAsc()) {
            publish(new CustomerEvent(entry.id(), entry.customerId(), entry.name(), entry.active(), entry.deleted()));
            outbox.delete(entry);
        }
    }

    private void publish(CustomerEvent event) {
        try {
            kafka.send(TOPIC, Long.toString(event.customerId()), json.writeValueAsString(event))
                .get(8, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Outbox publisher interrupted", exception);
        } catch (ExecutionException | TimeoutException | JsonProcessingException exception) {
            throw new IllegalStateException("Could not publish customer event " + event.eventId(), exception);
        }
    }

    record CustomerEvent(long eventId, long customerId, String name, boolean active, boolean deleted) {
    }
}
