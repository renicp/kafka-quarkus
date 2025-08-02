# Kafka User Management System - Hexagonal Architecture

A mini-project demonstrating Hexagonal Architecture (Ports & Adapters) with Quarkus, Kafka, and PostgreSQL for user CRUD operations.

## Architecture

The project follows Hexagonal Architecture with clear separation:

- **Domain Layer**: Business logic and models (`UserEvent`)
- **Application Layer**: Use cases (`UserEventProcessingService`)
- **Infrastructure Layer**: Adapters for Kafka, PostgreSQL, and REST API

## Features

- Kafka consumer listening to `users` topic
- User CRUD operations via Kafka events (create, update, delete)
- Soft delete functionality
- `users-dlq` topic for failed messages
- Automatic retry with exponential backoff (3 attempts)
- REST API to query users

## Prerequisites

- Java 17
- Maven 3.8+
- Docker & Docker Compose

## Quick Start

1. **Start infrastructure** (MUST be done first):
   ```bash
   docker-compose up -d
   ```

2. **Run the application**:
   ```bash
   ./mvnw quarkus:dev
   ```

3. **Create Kafka topics**:
   ```bash
   ./scripts/create-topics.sh
   ```

4. **Test User Operations**:
   ```bash
   # Create user
   ./scripts/send-test-event.sh create
   
   # Update user (ID 1)
   ./scripts/send-test-event.sh update
   
   # Delete user (ID 1) - soft delete
   ./scripts/send-test-event.sh delete
   ```

5. **Query users**:
   ```bash
   curl http://localhost:8080/users
   ```

6. **Check failed messages in DLQ**:
   ```bash
   docker exec kafka kafka-console-consumer.sh --topic users-dlq --bootstrap-server localhost:9092 --from-beginning --timeout-ms 5000
   ```

7. **Monitor with AKHQ**:
   ```
   http://localhost:8081
   ```

## Testing

Run unit tests:
```bash
./mvnw test
```

## Event Format

### Create User Event
```json
{
  "eventName": "create",
  "userId": null,
  "timestamp": "2024-12-01T10:00:00",
  "createdBy": "system",
  "userData": {
    "name": "John Doe",
    "email": "john.doe@example.com"
  }
}
```

### Update User Event
```json
{
  "eventName": "update",
  "userId": "1",
  "timestamp": "2024-12-01T11:00:00",
  "updatedBy": "admin",
  "userData": {
    "name": "John Smith",
    "email": "john.smith@example.com"
  }
}
```

### Delete User Event
```json
{
  "eventName": "delete",
  "userId": "1",
  "timestamp": "2024-12-01T12:00:00",
  "updatedBy": "admin"
}
```

## Database Schema

```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    created_by VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_by VARCHAR(100),
    updated_at TIMESTAMP DEFAULT NOW(),
    deleted_at TIMESTAMP
);
```

## Project Structure

```
src/
├── main/java/com/example/
│   ├── domain/
│   │   ├── model/UserEvent.java
│   │   └── port/
│   │       ├── UserEventInputPort.java
│   │       └── UserEventOutputPort.java
│   ├── application/
│   │   └── UserEventProcessingService.java
│   └── infrastructure/
│       ├── kafka/
│       │   └── KafkaUserEventConsumer.java
│       ├── database/
│       │   ├── UserEntity.java
│       │   └── DatabaseUserEventAdapter.java
│       └── rest/
│           └── UserResource.java
└── test/java/com/example/
    └── application/
        └── EventProcessingServiceTest.java
```

## Key Features

- **Event-Driven CRUD**: User operations via Kafka events
- **Automatic Retry**: 3 retry attempts with exponential backoff (1s, 2s, 4s)
- **Kafka DLQ**: Failed messages automatically sent to `users-dlq` topic
- **Transaction Safety**: Database operations are atomic
- **Hexagonal Architecture**: Clean separation of concerns

## Error Handling

- **Invalid eventName**: → Retry 3x → Kafka DLQ (`users-dlq`)
- **User not found**: → Retry 3x → Kafka DLQ (`users-dlq`)
- **Database errors**: → Retry 3x → Kafka DLQ (`users-dlq`)
- **Duplicate email**: → Retry 3x → Kafka DLQ (`users-dlq`)
- **Missing required fields**: → Retry 3x → Kafka DLQ (`users-dlq`)

## Topics

- **users**: Main topic for user events
- **users-dlq**: Topic for failed messages