# PayFlow

A digital wallet REST API built with Spring Boot. Users can register, log in with JWT, top up their account, send money to other users by phone number, request money from other users, receive notifications about incoming transfers and browse a paginated transaction history. Administrators can block and unblock user accounts.

The project focuses on the things that matter in financial systems: consistent balances, safe concurrent transfers and protection against duplicated requests.

## Tech stack

- **Java 25**, **Spring Boot 4.2**
- **Spring Security** with **OAuth2 Resource Server** (JWT, HMAC SHA-256)
- **Spring Data JPA** / Hibernate
- **MySQL 9**, **Flyway** migrations
- **Apache Kafka** (KRaft mode, Spring for Apache Kafka)
- **Docker**, **Docker Compose** (multi-stage build)
- **JUnit 5**, **Mockito**, **Testcontainers**
- Lombok, Bean Validation

## Key features

### Double-entry bookkeeping
Every money movement creates two ledger entries: a debit on one account and a credit on the other. Top-ups are booked against a dedicated internal system account, so the sum of all ledger entries in the database is always **zero**. This makes the balances auditable and easy to verify.

### Safe concurrent transfers
Accounts involved in a transfer are locked with **pessimistic write locks** (`SELECT ... FOR UPDATE`). Locks are always acquired in ascending account id order, which prevents deadlocks when two users send money to each other at the same time.

### Idempotency
Top-up and transfer requests require an `Idempotency-Key` header. If a client retries the same request (e.g. after a network timeout), the original result is returned instead of moving the money twice. Keys are unique per user, enforced by a database constraint.

### Daily transfer limit
Outgoing transfers are limited per day (configurable, default 50 000 PLN). The day boundary is calculated in the `Europe/Warsaw` time zone.

### Money requests
A user can ask another user for money by phone number. The payer sees the request in their incoming list and can **accept** or **reject** it. Requests follow a simple state machine: `PENDING → ACCEPTED` or `PENDING → REJECTED`; any other transition is rejected with `409 Conflict`.

- Only the payer can resolve a request. For anyone else the request behaves as if it did not exist (`404`), so its existence is not revealed.
- The request row is locked during accept/reject, so two simultaneous accept clicks cannot produce two transfers.
- Accepting reuses the regular transfer logic (balance check, locks, daily limit, account status). The idempotency key is derived from the request id, so one request can never create more than one transfer.
- If the transfer fails (e.g. insufficient funds), the whole transaction is rolled back and the request stays `PENDING`.

### Event-driven notifications (Kafka)
After a successful transfer the recipient gets a notification, e.g. *"You received 30.00 PLN from Jan Kowalski: Dinner"*. The transfer logic and the notifications are decoupled through Kafka:

1. `TransferService` publishes a `TransferCompletedEvent` inside the application.
2. A `@TransactionalEventListener` sends the event to the `transfer-events` topic **only after the database transaction commits**, so no notification is ever sent for a transfer that was rolled back.
3. A `@KafkaListener` consumes the event and stores a notification for the recipient.

The recipient id is used as the message key, so events for one user keep their order. Kafka delivers messages *at least once*, so the consumer is **idempotent**: it skips events whose transfer already has a notification, and a unique constraint on `transfer_id` guards against duplicates at the database level.

### Stateless JWT authentication
The application issues its own signed JWT tokens on login and validates them as an OAuth2 resource server. The user id is taken from the token (`sub` claim), never from request parameters, so a user can only operate on their own account. Blocked users cannot log in.

### Role-based access
Admin endpoints under `/api/admin/**` are restricted to users with the `ADMIN` role, which is read from the JWT `role` claim. Admin accounts (including the internal system account) cannot be blocked.

### Consistent error responses
All errors are returned in the standard **Problem Details** format (RFC 9457):

```json
{
  "title": "Operation not allowed",
  "status": 422,
  "detail": "Not enough cash balance"
}
```

Failed logins return the same generic `401` message for a wrong password and for a blocked account, so the API does not reveal which accounts exist.

### Paginated history
Transaction history is returned as pages built from ledger entries, with the counterparty account for each operation. Related entities are fetched with an entity graph to avoid the N+1 query problem.

## Running the application

### Option 1: everything in Docker

Requirements: Docker Desktop.

```bash
docker compose up --build
```

The API is available at `http://localhost:8080`. MySQL is exposed on port `3307`, Kafka on port `9092`.

### Option 2: database in Docker, application from the IDE

```bash
docker compose up -d mysql kafka
```

Then run `PayflowApplication` from your IDE (requires JDK 25).

### Configuration

| Variable | Description | Default (local only) |
|---|---|---|
| `DB_USERNAME` | Database user | `payflow` |
| `DB_PASSWORD` | Database password | `payflow` |
| `JWT_SECRET` | Secret used to sign tokens (min. 32 characters) | development key |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka broker address | `localhost:9092` |

The default values are intended for local development only. Always set real values through environment variables outside your machine.

## API

### Authentication

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | – | Register a new user (an account is created automatically) |
| `POST` | `/api/auth/login` | – | Log in and receive a JWT |

### Account and transfers

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/api/users/me` | Bearer | Current user's profile, account number and balance |
| `POST` | `/api/accounts/top-up` | Bearer | Top up your account |
| `POST` | `/api/accounts/transfer` | Bearer | Send money to another user by phone number |
| `GET` | `/api/accounts/history` | Bearer | Paginated transaction history (`?page=0&size=20`) |

### Money requests

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `POST` | `/api/money-requests` | Bearer | Request money from another user by phone number |
| `GET` | `/api/money-requests/incoming` | Bearer | Requests sent to you (paginated) |
| `GET` | `/api/money-requests/outgoing` | Bearer | Requests you have sent (paginated) |
| `POST` | `/api/money-requests/{id}/accept` | Bearer | Accept a request and pay it |
| `POST` | `/api/money-requests/{id}/reject` | Bearer | Reject a request |

### Notifications

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/api/notifications` | Bearer | Your notifications, newest first (paginated) |

### Administration

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| `GET` | `/api/admin/users` | Bearer (ADMIN) | Paginated list of users |
| `PATCH` | `/api/admin/users/{id}/block` | Bearer (ADMIN) | Block a user account |
| `PATCH` | `/api/admin/users/{id}/unblock` | Bearer (ADMIN) | Unblock a user account |

### Example flow

**1. Log in**

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "jan@example.com",
  "password": "Password123"
}
```

Response:

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

**2. Send a transfer**

```http
POST /api/accounts/transfer
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Idempotency-Key: 3f1c2a9e-7b4d-4e1a-9c2f-1a2b3c4d5e6f
Content-Type: application/json

{
  "phoneNumber": "500600700",
  "sum": 30.00,
  "title": "Dinner"
}
```

**3. Request money**

```http
POST /api/money-requests
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

{
  "phoneNumber": "500600700",
  "amount": 20.00,
  "title": "Pizza on Friday"
}
```

The payer then calls `POST /api/money-requests/{id}/accept` with their own token.

Requests without a valid token return `401 Unauthorized`; requests to admin endpoints without the `ADMIN` role return `403 Forbidden`.

## Tests

```bash
./mvnw test
```

- **Unit tests** (JUnit 5 + Mockito) cover the business rules of transfers, top-ups, registration, user profile, account blocking, money requests and notifications: insufficient balance, blocked accounts, daily limit, idempotency, request state transitions, duplicate event handling and more.
- **Integration tests** run against a real MySQL instance started by **Testcontainers**. They verify a full top-up and transfer flow, including the double-entry rule (sum of all ledger entries equals zero).

Integration tests require Docker to be running.

## Database

The schema is managed by Flyway migrations in `src/main/resources/db/migration`:

- `V1` – tables: `user`, `account`, `transfer`, `ledger_entry`
- `V2` – internal system account used for top-ups
- `V3` – unique constraint on `(initiated_by, idempotency_key)`
- `V4` – `money_request` table
- `V5` – `notification` table

## Possible extensions

- Cancelling a pending money request by the requester
- Marking notifications as read
- Transactional outbox for guaranteed event delivery