package com.dailycodebuffer.datapipeline.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name="pipeline_events", indexes={@Index(name="idx_pipeline_domain",columnList="domain"),@Index(name="idx_pipeline_received",columnList="received_at")})
public class PipelineEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="event_id",nullable=false,unique=true,length=120) private String eventId;
 @Column(nullable=false,length=30) private String domain;
 @Column(name="event_type",nullable=false,length=80) private String eventType;
 @Column(name="aggregate_key",length=120) private String aggregateKey;
 private Instant eventTime;
 @Column(columnDefinition="text") private String payload;
 @Column(nullable=false) private Instant receivedAt;
 protected PipelineEvent(){}
 public PipelineEvent(String eventId,String domain,String eventType,String aggregateKey,Instant eventTime,String payload,Instant receivedAt){this.eventId=eventId;this.domain=domain;this.eventType=eventType;this.aggregateKey=aggregateKey;this.eventTime=eventTime;this.payload=payload;this.receivedAt=receivedAt;}
 public Long getId(){return id;} public String getEventId(){return eventId;} public String getDomain(){return domain;} public String getEventType(){return eventType;} public String getAggregateKey(){return aggregateKey;} public Instant getEventTime(){return eventTime;} public String getPayload(){return payload;} public Instant getReceivedAt(){return receivedAt;}
}