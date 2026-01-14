# Albert Heijn Backend Technical Assignment

## Implementation Overview

This project implements a **production-ready** microservice for delivery management using Java 21 and Spring Boot 3. The architecture follows **Domain-Driven Design (DDD)** principles and implements the **Command Query Responsibility Segregation (CQRS)** pattern (technically Command Pattern) to separate write and read concerns.

This service is fully containerized and deployable to **Google Cloud Run**, with support for Cloud SQL.

### Key Features
*   **Production Readiness**:
    *   **Architecture**: Clean Architecture / Hexagonal-style separation (API, Application, Domain, Infrastructure).
    *   **Observability**: Structured JSON logging (`logstash-logback-encoder`), Distributed Tracing (`TraceId`/`SpanId` injection), and Prometheus Metrics (`/actuator/prometheus`).
    *   **Reliability**: `Resilience4j` Circuit Breaker protects external calls to the Invoice Service.
    *   **Idempotency**: Custom `@IdempotentApi` annotation ensures safe retries for POST requests.
    *   **Performance**: `Caffeine` caching for the Business Summary endpoint (10-minute expiry).
    *   **Database Migrations**: `Flyway` manages schema versioning (PostgreSQL 16).
    *   **Graceful Shutdown**: Enabled for safe termination.

### Endpoints (Implemented)
All required endpoints are fully functional:
1.  `POST /deliveries`: Create/Update deliveries with status validation.
2.  `POST /deliveries/invoice`: Batch invoice generation with Circuit Breaker protection.
3.  `GET /deliveries/business-summary`: Calculates start metrics for "yesterday" (Amsterdam timezone), cached for performance.

---

## How to Run

### 1. Prerequisite
Ensure you have Docker and Docker Compose installed.

### 2. Run Locally (Docker)
The easiest way to run the full stack (App + Postgres + Mock API):

```bash
docker-compose up --build
```

Access the application:
*   **Base URL**: `http://localhost:8080`
*   **Actuator (Health)**: `http://localhost:8080/actuator/health`
*   **Swagger UI**: `http://localhost:8080/swagger-ui.html`
*   **Prometheus Metrics**: `http://localhost:8080/actuator/prometheus`

### 3. Run Locally (Maven/IDE)
To run just the app (requires the Database container to be running):

1.  Start dependencies:
    ```bash
    docker-compose up -d database mock-api
    ```
2.  Run App:
    ```bash
    ./mvnw spring-boot:run
    ```

### 4. Deploy to Google Cloud Run
A `deploy.sh` script is included to automate deployment to GCP (Cloud Run + Cloud SQL).
*   **Pre-requisite**: gcloud CLI authenticated and project configured.
*   **Command**: `./deploy.sh`

---

## Assignment Details

### Endpoints Specification

<table>
<tr>
   <td>Endpoint</td><td>Description</td><td>Request body example</td><td>Response body example</td>
</tr>
<!-- POST /deliveries -->
<tr>
   <td>POST /deliveries</td>
   <td>

   Creates a new delivery. <br>`status` is only allowed to be `IN_PROGRESS` or `DELIVERED`. For status `IN_PROGRESS` the `finishedAt` field must be `null`. For status `DELIVERED` the `finishedAt` field must be provided.
 
   </td>
   <td>

   ```json
   {
      "vehicleId": "AHV-589",
      "address": "Example street 15A",
      "startedAt": "2023-10-09T12:45:34.678Z",
      "status": "IN_PROGRESS"
   }
   ```

   </td>
   <td>

   ```json
   {
      "id": "69201507-0ae4-4c56-ac2d-75fbe27efad8",
      "vehicleId": "AHV-589",
      "address": "Example street 15A",
      "startedAt": "2023-10-09T12:45:34.678Z",
      "finishedAt": null,
      "status": "IN_PROGRESS" 
   }
   ```

   </td>
</tr>

<!-- POST /deliveries/invoice -->
<tr>
   <td>POST /deliveries/invoice</td>
   <td>
   
   Uses third party service (as defined in the [mock api](#mock-api)) to send invoices to customers.
   
   </td>
   <td>

   ```json
   {
      "deliveryIds": [
         "7167fc04-0625-49fc-98a9-8785a4a32b60"
      ]
   }
   ```

   </td>
   <td>

   ```json
   [
      { 
         "deliveryId": "7167fc04-0625-49fc-98a9-8785a4a32b60",
         "invoiceId": "e891827f-487f-4884-a8c3-77316212b81b"
      }
   ]
   ```

   </td>
</tr>

<!-- GET /deliveries/business-summary -->
<tr>
   <td>GET /deliveries/business-summary</td>
   <td colspan="2">
   
   Business wants a summary of yesterday's deliveries (Amsterdam time).<br>The summary must include how many deliveries were **started**. The summary should also include the average time between delivery start. This means if there are 3 deliveries that started at `01:00`, `03:00` and `09:00` the time between starting deliveries is `2 hours` (01:00-03:00) and `6 hours` (03:00 - 09:00) so the average is `4 hours` or `240 minutes`
   
   </td>
   <td>

   ```json
   {
      "deliveries": 3,
      "averageMinutesBetweenDeliveryStart": 240
   }
   ```

   </td>
</tr>
</table>

## To-do and considerations
-   **Security**: Spring Security (OAuth2/OIDC) should be added for authentication/authorization. Currently disabled for assignment execution simplicity.
-   **Events**: Consider implementing Domain Events (e.g., `DeliveryCompletedEvent`) to decouple the Invoice logic from the HTTP request cycle (Eventual Consistency).
-   **Monitoring**: Add specific Alerts for Circuit Breaker open states or high error rates.
-   **Refactoring**: Further abstraction of the "Time" concept for easier testing (partially done with `Clock` bean).

## Sending in the assignment
- We expect a docker compose file that we can run with `docker-compose up` which should start up a functional application at port 8080 (including dependencies like a database).
- Create a pull request with your changes. Notify us via e-mail when the assignment is ready for review.

Thank you for your interest and time invested into making this assignment.
