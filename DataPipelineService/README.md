# DataPipelineService

Spring Boot 3.4.4 / Java 17 event pipeline and multi-agent business analytics service.

## Architecture

```text
OrderService  -- order-events ----+
PaymentService -- payment-events -+--> Kafka --> DataPipelineService
InventoryService -- inventory-events+                    |
                                                        v
                                             Validate / deduplicate
                                                        |
                                                        v
                                             PostgreSQL pipeline_events
                                                        |
                                                        v
                                              AnalyticsService
                                                        |
                                                        v
                                                AgentController
                                                        |
                                                  AgentOrchestrator
                                                        |
                          +-----------------------------+----------------------+
                          |              |              |              |
                     Order Agent   Payment Agent  Inventory Agent  Sales Agent
                          +-------------- findings ------------------+
                                                        |
                                               Recommendation Agent
```

## Event contract

All three event streams use the same envelope. The payload fields can vary by domain.

```json
{
  "eventId": "evt-order-1001",
  "eventType": "ORDER_CREATED",
  "orderId": "order-1001",
  "eventTime": "2026-12-31T10:15:30Z",
  "payload": {
    "status": "CREATED",
    "totalAmount": 1299.00
  }
}
```

Payment example:

```json
{
  "eventId": "evt-payment-1001",
  "eventType": "PAYMENT_SUCCESS",
  "paymentId": "payment-1001",
  "eventTime": "2026-12-31T10:15:30Z",
  "payload": { "status": "SUCCESS", "amount": 1299.00 }
}
```

Inventory example:

```json
{
  "eventId": "evt-stock-1001",
  "eventType": "STOCK_UPDATED",
  "sku": "SKU-RED",
  "eventTime": "2026-12-31T10:15:30Z",
  "payload": { "sku": "SKU-RED", "availableQuantity": 12, "quantityDelta": -2 }
}
```

Required envelope fields: `eventId`, `eventType`. The pipeline extracts a domain key from `orderId`, `paymentId`, `productId`, or `sku` when present. Event IDs are unique in PostgreSQL, providing idempotency for repeat deliveries.

## Analytics and agent APIs

- `GET /api/v1/analytics/summary` — aggregated counts, order/payment status distributions, payment amount total, inventory movement and latest observed stock per SKU.
- `GET /api/v1/analytics/events` — recent persisted events.
- `POST /api/v1/agents/execute` — runs an agent against a freshly loaded PostgreSQL analytics snapshot.

Agent request:

```json
{
  "agentType": "BUSINESS_OVERVIEW",
  "question": "What are the main operational risks and what should we prioritize?"
}
```

No manually supplied analytics context is accepted. The controller reads the current database snapshot, passes it to specialist agents, and sends their findings to the recommendation agent.

Supported agent types: `ORDER_ANALYSIS`, `PAYMENT_ANALYSIS`, `INVENTORY_ANALYSIS`, `SALES_ANALYTICS`, `RECOMMENDATION`, `BUSINESS_OVERVIEW`.

## Local mock mode (no external dependencies)

Mock profile uses:
- H2 in-memory database instead of PostgreSQL.
- Kafka listeners disabled.
- Deterministic mock AI model instead of OpenAI.
- Six sample order, payment and inventory events inserted at startup.

Run:

```bash
cd DataPipelineService
mvn clean test
mvn spring-boot:run -Dspring-boot.run.profiles=mock
```

Then call:

```bash
curl http://localhost:8085/api/v1/analytics/summary
```

```bash
curl -X POST http://localhost:8085/api/v1/agents/execute \
  -H "Content-Type: application/json" \
  -d '{"agentType":"BUSINESS_OVERVIEW","question":"Summarize operational risks."}'
```

## Real dependency configuration

Default profile expects Kafka and PostgreSQL. Configure through environment variables:

| Variable | Default |
|---|---|
| SERVER_PORT | 8085 |
| KAFKA_BOOTSTRAP_SERVERS | localhost:9092 |
| KAFKA_CONSUMER_GROUP | data-pipeline-service |
| ORDER_EVENTS_TOPIC | order-events |
| PAYMENT_EVENTS_TOPIC | payment-events |
| INVENTORY_EVENTS_TOPIC | inventory-events |
| DB_URL | jdbc:postgresql://localhost:5432/analyticsdb |
| DB_USERNAME | analytics |
| DB_PASSWORD | analytics |
| OPENAI_API_KEY | required for real AI profile |
| OPENAI_MODEL | gpt-4o-mini |

Example:

```bash
export OPENAI_API_KEY=replace-me
export DB_URL=jdbc:postgresql://localhost:5432/analyticsdb
export DB_USERNAME=analytics
export DB_PASSWORD=replace-me
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
mvn spring-boot:run
```

Do not commit credentials. Only send aggregated and minimized business metrics to the AI provider; never include customer PII, payment credentials, access tokens or secrets.

## Reliability and production follow-ups

- Kafka consumers use event IDs for duplicate suppression and the existing retry/DLT error handler.
- The unique database constraint is the final duplicate guard; simultaneous duplicate deliveries may still need explicit unique-constraint conflict handling.
- Current aggregation scans persisted events; introduce scheduled/materialized aggregates for high-volume workloads.
- Add Flyway migrations, retention/partitioning, schema versioning, integration tests with Testcontainers, Kafka producer/outbox wiring in source services, metrics, rate limits, prompt/response evaluation, and audit records before production.
- Agents are read-only advisors. Business mutations such as refunds, order cancellations and stock updates must go through authenticated, deterministic domain APIs and approval rules.


## Docker

Build and run the mock configuration (H2 + seeded sample events + mock AI; no Kafka, PostgreSQL or OpenAI needed):

```bash
cd DataPipelineService
docker compose up --build
```

Open `http://localhost:8085/api/v1/analytics/summary`.

To stop:

```bash
docker compose down
```

The multi-stage Dockerfile builds the Spring Boot JAR with Maven and runs it on a Java 17 JRE as a non-root user. The image build does not execute tests; run `mvn clean test` separately.

## Kubernetes

Manifests are in `k8s/`:
- `configmap.yaml` — non-sensitive service configuration and external Kafka/PostgreSQL endpoints.
- `secret.example.yaml` — placeholder template only; never commit real credentials.
- `deployment.yaml` — two replicas, resource requests/limits, health probes and container security context.
- `service.yaml` — internal ClusterIP service on port 80, targeting 8085.
- `hpa.yaml` — optional CPU-based autoscaling from two to five replicas.

Build and push the image:

```bash
cd DataPipelineService
docker build -t walunja1/data-pipeline-service:latest .
docker push walunja1/data-pipeline-service:latest
```

Create the secret in the target cluster securely (example command; substitute values in your terminal, not in Git):

```bash
kubectl create secret generic data-pipeline-secrets \
  --from-literal=DB_PASSWORD='your-db-password' \
  --from-literal=OPENAI_API_KEY='your-openai-api-key'
```

Deploy:

```bash
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl apply -f k8s/hpa.yaml
kubectl rollout status deployment/data-pipeline-service
kubectl get pods,svc,hpa
```

The Kubernetes deployment uses the normal (non-mock) Spring profile and expects reachable Kafka and PostgreSQL services at the ConfigMap endpoints. The referenced Kafka topics must exist or be auto-created according to your Kafka setup. The HPA requires the Kubernetes metrics-server. Configure your cluster's image pull secret if the registry is private.
