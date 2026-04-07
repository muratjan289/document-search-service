# Document Search Service

Document Search Service is a Java 17 backend application for storing documents, asynchronous indexing, full-text search, and cached search responses.

The project demonstrates a production-style backend architecture using Spring Boot, PostgreSQL, RabbitMQ, Elasticsearch, Redis, Liquibase, and Docker Compose.

## Features

- Store documents in PostgreSQL
- Update documents through REST API
- Asynchronous document indexing with RabbitMQ
- Full-text search with Elasticsearch
- Reindex a single document
- Reindex all documents
- Cache search results with Redis
- Database schema management with Liquibase
- Local infrastructure startup with Docker Compose

## Tech Stack

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Data Elasticsearch
- Spring Cache
- PostgreSQL
- RabbitMQ
- Elasticsearch
- Redis
- Liquibase
- Docker Compose
- Maven

## Architecture Overview

The system uses PostgreSQL as the source of truth and Elasticsearch as a read-optimized search index.

### Main flow

1. A document is created or updated through REST API.
2. The document is saved in PostgreSQL.
3. An indexing event is published to RabbitMQ.
4. A consumer receives the event and triggers indexing logic.
5. The document is transformed into an Elasticsearch index model.
6. The document becomes searchable through the search API.
7. Repeated search requests are served from Redis cache.

### Why this architecture

This design separates:
- transactional storage
- asynchronous indexing
- optimized search queries
- cached read responses

It reflects a common backend pattern where the relational database is the primary storage, while Elasticsearch is used for fast and flexible search.


### Architecture Decisions
- PostgreSQL was chosen for transactional consistency and structured document storage
- Elasticsearch was chosen for full-text search and flexible filtering
- RabbitMQ was introduced to decouple document writes from indexing operations
- Redis was added to cache repeated search queries and reduce search load


## Example Workflow

1. Create a document through REST API
2. Save it in PostgreSQL
3. Publish indexing event to RabbitMQ
4. Consume the event and index the document in Elasticsearch
5. Search the document through `/api/search`
6. Cache repeated search results in Redis


## High-Level Flow

Client
-> REST API
-> PostgreSQL (source of truth)
-> RabbitMQ (indexing event)
-> Indexing Consumer
-> Elasticsearch (search index)
-> Search API
-> Redis Cache


## Project Structure

```text
src/main/java/com/murat/documentsearchservice
├── config        # Spring and infrastructure configuration
├── controller    # REST controllers
├── dto           # Request/response DTOs
├── elastic       # Elasticsearch index models
├── entity        # JPA entities and enums
├── exception     # Custom exceptions and handlers
├── messaging     # RabbitMQ event producer and consumer
├── repository    # JPA and Elasticsearch repositories
└── service       # Business logic, indexing, search, caching 
```

## Implemented Endpoints

### Document API

#### Create Document

```http
POST /api/documents
```

Example request:

```json
{
  "title": "Creator Agreement",
  "content": "This agreement defines platform verification and publishing rules.",
  "documentType": "contract",
  "jurisdiction": "TR"
}
```

#### Get Document by ID

```http
GET /api/documents/{id}
```

#### Update Document

```http
PUT /api/documents/{id}
```

Example request:

```json
{
  "title": "Updated Creator Agreement",
  "content": "Updated content for verification and moderation rules.",
  "documentType": "contract",
  "jurisdiction": "TR"
}
```

### Search API
#### Search documents
```http
GET /api/search?q=creator
GET /api/search?q=verification&documentType=contract&jurisdiction=TR&page=0&size=10
```

### Reindex API

#### Reindex One Document

```http
POST /api/documents/{id}/reindex
```

#### Reindex All Documents

```http
POST /api/documents/reindex-all
```

## Document Lifecycle

A document moves through several states:

- `INDEX_PENDING` — document is saved but indexing is pending
- `INDEXING` — indexing is in progress
- `INDEXED` — document is indexed and available in Elasticsearch
- `INDEX_FAILED` — indexing failed

This allows the system to reflect asynchronous processing status explicitly.

## Search and Caching

Search requests are executed against Elasticsearch, not PostgreSQL.

Redis is used to cache search responses in order to reduce repeated Elasticsearch queries for identical requests.

### Cache Behavior

- the first search request executes the real search
- repeated identical requests are served from cache
- cache is invalidated after document updates or reindex operations

## Running Locally

### 1. Clone Repository

```bash
git clone git@github.com:muratjan/document-search-service.git
cd document-search-service
```

### 2. Start Infrastructure

```bash
docker compose up -d
```

This starts:
- PostgreSQL
- RabbitMQ
- Elasticsearch
- Redis

### 3. Run Application

```bash
./mvnw spring-boot:run
```

The application will start on:

```text
http://localhost:8080
```

### 4. Check Infrastructure

#### Elasticsearch

```bash
curl http://localhost:9200
```

## Database Migrations

Liquibase is used for schema versioning.

Changelog files are located under:

```text
src/main/resources/db/changelog
```

This allows the schema to be recreated consistently in local and future environments.

## Notes

- PostgreSQL is the source of truth
- Elasticsearch is the search index
- RabbitMQ is used for asynchronous event-driven indexing
- Redis is used for caching search responses
- search consistency is eventual, not immediate

## Future Improvements

Possible next steps for the project:

- add integration tests with Testcontainers
- add dead-letter queue handling for failed indexing events
- add retry/backoff strategy for indexing failures
- add metrics and observability
- add authentication and authorization
- improve search relevance and analyzers
- add deployment configuration

## Why This Project

This project was built as a portfolio backend system to demonstrate practical experience with:

- event-driven processing
- asynchronous indexing
- search integration with Elasticsearch
- cache invalidation with Redis
- database migrations with Liquibase
- Docker-based local infrastructure
- modular backend design

It is intentionally designed as a compact but realistic backend system rather than a minimal CRUD demo.