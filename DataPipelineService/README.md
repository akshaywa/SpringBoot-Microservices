# DataPipelineService

A Spring Boot 3.4.4 / Java 17 service that consumes order events from Kafka, validates the event envelope, and stores accepted events in PostgreSQL for downstream analytics and AI agents.

## Flow

`OrderService -> Kafka (order-events) -> OrderEventListener -> OrderEventProcessor -> PostgreSQL`

The consumer uses an event ID to skip already-processed messages. Failed messages are retried twice after the initial attempt and then published to the `<topic>.DLT` dead-letter topic.

## Expected event

```json
{
  "eventId": "evt-1001",
  "eventType": "ORDER_CREATED",
  "orderId": "order-1001",
  "eventTime": "2026-12-31T10:15:30Z",
  "payload": {
    "customerId": "customer-42",
    "totalAmount": 1299.00,
    "currency": "INR"
  }
}
```

## Configuration

Configuration is externalized through environment variables:

| Variable | Default |
| --- | --- |
| SERVER_PORT | 8085 |
| KAFKA_BOOTSTRAP_SERVERS | localhost:9092 |
| KAFKA_CONSUMER_GROUP | data-pipeline-service |
| ORDER_EVENTS_TOPIC | order-events |
| DB_URL | jdbc:postgresql://localhost:5432/analyticsdb |
| DB_USERNAME | analytics |
| DB_PASSWORD | analytics |

The defaults are for local development only. Set real values through your environment or deployment secret manager; do not commit credentials.

## Run

Start Kafka and PostgreSQL locally, create database `analyticsdb`, then run:

```bash
cd DataPipelineService
mvn clean test
mvn spring-boot:run
```

Health endpoint: `GET http://localhost:8085/actuator/health`

Pipeline summary: `GET http://localhost:8085/api/v1/pipeline/summary`

Recent events: `GET http://localhost:8085/api/v1/pipeline/events`

## Notes

- This is the first ingestion foundation, not the complete analytics pipeline yet.
- The service currently consumes `order-events`; payment and inventory consumers can be added using the same event envelope and processing pattern.
- Schema migrations (Flyway), stronger concurrent idempotency handling, metrics, integration tests, and production Kafka security are follow-up work.
