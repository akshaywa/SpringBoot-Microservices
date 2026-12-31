package com.dailycodebuffer.datapipeline.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "processed_events", uniqueConstraints = {
        @UniqueConstraint(name = "uk_processed_events_event_id", columnNames = "event_id")
})
public class ProcessedEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, updatable = false, length = 120)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Column(name = "order_id", nullable = false, length = 120)
    private String orderId;

    @Column(name = "event_time")
    private Instant eventTime;

    @Column(name = "payload", columnDefinition = "text")
    private String payload;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    protected ProcessedEvent() {
    }

    public ProcessedEvent(String eventId, String eventType, String orderId,
                          Instant eventTime, String payload, Instant receivedAt) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.orderId = orderId;
        this.eventTime = eventTime;
        this.payload = payload;
        this.receivedAt = receivedAt;
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public String getEventType() { return eventType; }
    public String getOrderId() { return orderId; }
    public Instant getEventTime() { return eventTime; }
    public String getPayload() { return payload; }
    public Instant getReceivedAt() { return receivedAt; }
}
