package com.dailycodebuffer.datapipeline.service;

import com.dailycodebuffer.datapipeline.repository.ProcessedEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OrderEventProcessorTest {

    private final ProcessedEventRepository repository = mock(ProcessedEventRepository.class);
    private final OrderEventProcessor processor = new OrderEventProcessor(new ObjectMapper(), repository);

    @Test
    void shouldRejectEventWhenRequiredFieldsAreMissing() {
        String message = """
                {"eventId":"evt-1","eventType":"ORDER_CREATED","orderId":""}
                """;

        assertThrows(IllegalArgumentException.class, () -> processor.process(message));
        verifyNoInteractions(repository);
    }

    @Test
    void shouldSkipDuplicateEvent() {
        String message = """
                {"eventId":"evt-1","eventType":"ORDER_CREATED","orderId":"order-1","payload":{"amount":100}}
                """;
        when(repository.existsByEventId("evt-1")).thenReturn(true);

        processor.process(message);

        verify(repository).existsByEventId("evt-1");
        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectMalformedJson() {
        assertThrows(IllegalArgumentException.class, () -> processor.process("{invalid-json"));
        verifyNoInteractions(repository);
    }
}
