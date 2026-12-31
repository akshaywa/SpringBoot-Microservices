package com.dailycodebuffer.datapipeline.service;

import com.dailycodebuffer.datapipeline.entity.ProcessedEvent;
import com.dailycodebuffer.datapipeline.event.OrderEvent;
import com.dailycodebuffer.datapipeline.repository.ProcessedEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class OrderEventProcessor {

    private final ObjectMapper objectMapper;
    private final ProcessedEventRepository repository;

    public OrderEventProcessor(ObjectMapper objectMapper, ProcessedEventRepository repository) {
        this.objectMapper = objectMapper;
        this.repository = repository;
    }

    @Transactional
    public void process(String message) {
        final OrderEvent event;
        try {
            event = objectMapper.readValue(message, OrderEvent.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Kafka message is not a valid order event", exception);
        }

        validate(event);

        // Kafka delivery is at-least-once. Ignore events already persisted by eventId.
        if (repository.existsByEventId(event.eventId())) {
            return;
        }

        try {
            String payload = event.payload() == null ? "{}" : objectMapper.writeValueAsString(event.payload());
            repository.save(new ProcessedEvent(
                    event.eventId(),
                    event.eventType(),
                    event.orderId(),
                    event.eventTime(),
                    payload,
                    Instant.now()
            ));
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to serialize event payload", exception);
        }
    }

    private void validate(OrderEvent event) {
        if (event == null
                || isBlank(event.eventId())
                || isBlank(event.eventType())
                || isBlank(event.orderId())) {
            throw new IllegalArgumentException("eventId, eventType and orderId are required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
