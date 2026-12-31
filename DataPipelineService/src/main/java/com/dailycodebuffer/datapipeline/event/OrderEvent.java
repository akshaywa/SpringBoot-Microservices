package com.dailycodebuffer.datapipeline.event;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;

public record OrderEvent(
        String eventId,
        String eventType,
        String orderId,
        Instant eventTime,
        JsonNode payload
) {
}
