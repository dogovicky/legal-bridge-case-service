# Legal Bridge - Case Service

# Case Service

The **Case Service** is a Spring Boot microservice responsible for all case lifecycle operations within the Legal Bridge platform. It handles case creation, updates, document management, applications, assignments, and status tracking.

---

## Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Database Schema](#database-schema)
- [API Endpoints](#api-endpoints)
- [Inter-Service Communication](#inter-service-communication)
- [Events Published](#events-published)
- [Running Locally](#running-locally)
- [Environment Variables](#environment-variables)

---

## Overview

| Property       | Value                                                |
|----------------|------------------------------------------------------|
| Language       | Java                                                 |
| Framework      | Spring Boot                                          |
| Database       | PostgreSQL                                           |
| Port           | 8080–8089 range                                      |
| Responsibility | Case CRUD, applications, assignments, status history |

---

## Tech Stack

- **Java / Spring Boot** — core business logic
- **Spring Security** — service-level auth via JWT
- **Hibernate / JPA** — ORM and transaction management
- **PostgreSQL** — persistent relational storage
- **RabbitMQ** — event publishing via Outbox Pattern
- **Protobuf** — serialization format for published events

---

## Architecture

The Case Service sits behind the API Gateway (NGINX/Kong) and communicates with other services exclusively via REST APIs or RabbitMQ — no direct cross-database access.

```
API Gateway
    └── Case Service (Spring Boot)
            ├── PostgreSQL (case data)
            └── RabbitMQ (event publishing)
                    ├── → Matching Service (Python)
                    ├── → Document Analysis Service (Python)
                    └── → Chat Service (Elixir)
```

---

## Database Schema

```sql
cases (
  id, client_id, case_type_id, title, description,
  urgency_level, budget_min, budget_max, preferred_language,
  location_city, location_state, location_country,
  is_remote_ok, case_status, is_anonymous, created_at, updated_at
)

case_documents (
  id, case_id, document_name, document_url, document_type,
  file_size, mime_type, uploaded_by, is_confidential, created_at
)

case_applications (
  id, case_id, applicant_id, applicant_type, proposed_fee,
  cover_letter, estimated_duration, application_status,
  applied_at, responded_at
)

case_assignments (
  id, case_id, lawyer_id, law_firm_id, assignment_type,
  agreed_fee, contract_terms, start_date, expected_end_date,
  actual_end_date, assignment_status, created_at, updated_at
)

case_status_history (
  id, case_id, previous_status, new_status,
  changed_by, notes, changed_at
)
```

> Cross-service references (e.g. `client_id`, `lawyer_id`) are stored as UUID strings. Referential integrity is enforced at the application level, not via foreign keys.

---

## API Endpoints

### Cases

| Method  | Endpoint                          | Description                            |
|---------|-----------------------------------|----------------------------------------|
| `POST`  | `/api/cases`                      | Create a new case                      |
| `GET`   | `/api/cases/{case_id}`            | Get case details                       |
| `PUT`   | `/api/cases/{case_id}`            | Update case                            |
| `PATCH` | `/api/cases/{case_id}`            | Delete a case (Close)                  |
| `GET`   | `/api/cases/{case_id}/basic-info` | Lightweight info for inter-service use |

### Documents

| Method | Endpoint                         | Description         |
|--------|----------------------------------|---------------------|
| `POST` | `/api/cases/{case_id}/documents` | Upload a document   |
| `GET`  | `/api/cases/{case_id}/documents` | List case documents |

### Applications

| Method  | Endpoint                                 | Description                     |
|---------|------------------------------------------|---------------------------------|
| `POST`  | `/api/cases/{case_id}/applications`      | Apply to a case (lawyer/firm)   |
| `GET`   | `/api/cases/{case_id}/applications`      | List applications for a case    |
| `PATCH` | `/api/cases/{case_id}/applications/{id}` | Accept or reject an application |

### Assignments

| Method  | Endpoint                                | Description                |
|---------|-----------------------------------------|----------------------------|
| `POST`  | `/api/cases/{case_id}/assignments`      | Assign lawyer/firm to case |
| `GET`   | `/api/cases/{case_id}/assignments`      | Get current assignment     |
| `PATCH` | `/api/cases/{case_id}/assignments/{id}` | Update assignment status   |

### Status History

| Method | Endpoint                              | Description             |
|--------|---------------------------------------|-------------------------|
| `GET`  | `/api/cases/{case_id}/status-history` | Full status audit trail |

---

## Inter-Service Communication

This service is consumed by other services via REST:

```
# Matching Service
GET /api/cases/{case_id}/basic-info

# Chat Service
GET /api/cases/{case_id}/basic-info

# Document Analysis Service
GET /api/cases/{case_id}/documents
```

All cross-service calls are authenticated via internal JWT tokens.

---

## Events Published

Events are published to RabbitMQ using the **Outbox Pattern** and serialized with **Protobuf**. The `eventType` field is used as the RabbitMQ routing key.

| Event               | Routing Key     |
|---------------------|-----------------|
| `CaseCreatedEvent`  | `case.created`  |
| `CaseUpdatedEvent`  | `case.updated`  |
| `CaseAssignedEvent` | `case.assigned` |
| `CaseClosedEvent`   | `case.closed`   |

**Exchange:** `legal_bridge.events` (topic, durable)

Consumers must bind their queues to the exact routing key. See the [legal-bridge-event-contracts](https://github.com/imbizzo-technologies/legal-bridge-event-contracts) repository for Protobuf definitions.

---

## Running Locally

```bash
# Clone with contracts submodule
git clone --recurse-submodules https://github.com/imbizzo-technologies/case-service.git
cd case-service

# Start dependencies
docker-compose up -d postgres rabbitmq

# Run the service
./mvnw spring-boot:run
```

---

## Environment Variables

| Variable           | Description              | Example                    |
|--------------------|--------------------------|----------------------------|
| `DB_HOST`          | PostgreSQL host          | `localhost`                |
| `DB_PORT`          | PostgreSQL port          | `5432`                     |
| `DB_NAME`          | Database name            | `case_service_db`          |
| `DB_USERNAME`      | DB user                  | `postgres`                 |
| `DB_PASSWORD`      | DB password              | `secret`                   |
| `RABBITMQ_HOST`    | RabbitMQ host            | `localhost`                |
| `RABBITMQ_PORT`    | RabbitMQ port            | `5672`                     |
| `JWT_SECRET`       | JWT signing secret       | `your-secret-key`          |
| `AUTH_SERVICE_URL` | Auth service base URL    | `http://auth-service:8080` |
| `USER_SERVICE_URL` | Profile service base URL | `http://user-service:8081` |