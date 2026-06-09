# Minimal Bank with DDD, Clean Architecture, CQRS

This project is a small Spring Boot banking system with deposit, withdraw, and balance query operations.

## Modules

- `bank-domain`: pure domain model. It has no Spring, Kafka, Mongo, Redis, or H2 dependency, so it can be moved to a separate project/artifact.
- `bank-app`: application use cases, REST interface adapters, and infrastructure adapters.

## Architecture

- Domain: `Account`, `Money`, domain events, and domain exceptions.
- Application: input ports for commands/queries and output ports for repositories, cache, and event publishing.
- Interface adapters: REST API under `/api/accounts`.
- Infrastructure: H2 write model through Spring Data JPA, Mongo read projection, Kafka synchronization, Redis balance cache.

## CQRS and data stores

- Write side: H2 stores `accounts` and `outbox_events` through `JpaRepository` adapters.
- Read side: MongoDB stores `account_balances` and `processed_events`.
- Kafka topic: `bank.account-events` synchronizes write-side events to the read-side projection.
- Redis key `bank:balance:{accountId}` is used by queries before Mongo.

## Distributed-system handling

- Eventual consistency: command handlers write the new balance to Redis with a short TTL. A balance query immediately after a command can return `consistency=WRITE_SIDE_CACHE` until Mongo catches up. Once the Kafka consumer updates Mongo, it refreshes Redis with `consistency=PROJECTION`.
- Duplicated events: Mongo `processed_events` stores consumed event ids. The projection also uses aggregate `version` to ignore older events.
- Kafka/broker failure: domain events are saved into the H2 `outbox_events` table in the same transaction as the account update. `OutboxKafkaRelay` loads unpublished outbox rows through `JpaRepository` and retries them until Kafka accepts them.

## Run locally

```bash
docker compose up -d
./mvnw spring-boot:run -pl bank-app
```

## API

```bash
curl -X POST http://localhost:8080/api/accounts
curl -X POST http://localhost:8080/api/accounts/{accountId}/deposit -H "Content-Type: application/json" -d '{"amount":100}'
curl -X POST http://localhost:8080/api/accounts/{accountId}/withdraw -H "Content-Type: application/json" -d '{"amount":25}'
curl http://localhost:8080/api/accounts/{accountId}/balance
```
