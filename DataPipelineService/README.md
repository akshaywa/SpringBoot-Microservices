# DataPipelineService

A Spring Boot 3.4.4 / Java 17 service that consumes Kafka order events, stores accepted events in PostgreSQL, and exposes a bounded Spring AI multi-agent workflow.

## Event pipeline

`OrderService -> Kafka (order-events) -> OrderEventListener -> OrderEventProcessor -> PostgreSQL`

The consumer uses an event ID to skip already-processed messages. Failed messages are retried twice after the initial attempt and then published to the `<topic>.DLT` dead-letter topic.

## Agentic AI architecture

`AgentController -> AgentOrchestrator -> Specialist Agent -> Spring AI ChatClient -> OpenAI model`

The orchestrator routes a task to a specialist agent:
- `ORDER_ANALYSIS`: order volume, cancellations, fulfilment patterns.
- `PAYMENT_ANALYSIS`: payment failures, refunds and reconciliation signals.
- `INVENTORY_ANALYSIS`: stock levels and replenishment signals.
- `SALES_ANALYTICS`: revenue and product trends.
- `RECOMMENDATION`: prioritized recommendations based on supplied findings.
- `BUSINESS_OVERVIEW`: runs the four analysis agents and passes their findings to the recommendation agent.

This is a bounded multi-agent workflow: the orchestrator selects the agents and controls the sequence. Agents do not have unrestricted tools or permission to execute business transactions. Payment, refund, order cancellation and inventory changes must remain in deterministic, authenticated business APIs with normal authorization and approval checks.

## Agent API

`POST /api/v1/agents/execute`

Example request:

```json
{
  "agentType": "BUSINESS_OVERVIEW",
  "context": "Orders: 1200 total, 8% cancelled. Payments: 94% successful. Inventory: 3 products below reorder threshold. Revenue: INR 850000 this month."
}
```

Supported `agentType` values: `ORDER_ANALYSIS`, `PAYMENT_ANALYSIS`, `INVENTORY_ANALYSIS`, `SALES_ANALYTICS`, `RECOMMENDATION`, `BUSINESS_OVERVIEW`.

Example response:

```json
{
  "agent": "business-overview",
  "output": "Prioritized findings and recommendations...",
  "completedAt": "2026-12-31T10:15:30Z"
}
```

## Configuration

Set these environment variables in your local environment or deployment secret manager:

| Variable | Default |
| --- | --- |
| SERVER_PORT | 8085 |
| KAFKA_BOOTSTRAP_SERVERS | localhost:9092 |
| KAFKA_CONSUMER_GROUP | data-pipeline-service |
| ORDER_EVENTS_TOPIC | order-events |
| DB_URL | jdbc:postgresql://localhost:5432/analyticsdb |
| DB_USERNAME | analytics |
| DB_PASSWORD | analytics |
| OPENAI_API_KEY | required for agent requests |
| OPENAI_MODEL | gpt-4o-mini |

Do not commit API keys or production credentials. Agent requests should contain aggregated, minimized business data; do not send customer PII, payment credentials, tokens, or secrets to the model.

## Run

Start Kafka and PostgreSQL locally, create database `analyticsdb`, configure `OPENAI_API_KEY`, then run:

```bash
cd DataPipelineService
mvn clean test
mvn spring-boot:run
```

Health endpoint: `GET http://localhost:8085/actuator/health`

Pipeline summary: `GET http://localhost:8085/api/v1/pipeline/summary`

Recent events: `GET http://localhost:8085/api/v1/pipeline/events`

## Current limitations

- The AI workflow accepts supplied context; it is not yet connected to aggregated PostgreSQL metrics automatically.
- The overview workflow currently runs specialist calls sequentially.
- Add data aggregation/read services, prompt and response evaluation, rate limiting, audit logging, timeout/retry policy, and integration tests before production use.
- Use Flyway migrations and stronger concurrent idempotency handling for the event pipeline.
