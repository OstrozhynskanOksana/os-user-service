# user-service

Stores user profiles: creates them from registration events and lets users view and update their own. Port `8082`.

## API

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/user/me` | Get the current user's profile | 200 |
| PUT | `/user/me` | Update the current user's profile | 200 |
| GET | `/v3/api-docs` | OpenAPI spec (YAML: `/v3/api-docs.yaml`) | 200 |

Both `/user/me` requests require the `X-User-Id` header.

Request (`PUT`):

```json
{ "firstName": "John", "lastName": "Smith", "phone": "+380501234567" }
```

Response (the same for `GET` and `PUT`):

```json
{ "firstName": "John", "lastName": "Smith", "email": "user@example.com", "phone": "+380501234567" }
```

First and last name: optional, at most 50 characters each.
Phone: optional, 10 to 15 digits, may start with `+`.

Email comes from `auth-service` and cannot be changed here: `PUT` ignores it.

`PUT` replaces the other fields: those that are not sent are cleared.

## Errors

`400` invalid request, missing or invalid `X-User-Id`, `404` profile not found.

Error body:

```json
{ "status": "404 NOT_FOUND", "message": "User does not exist", "timestamp": "2026-01-01T12:00:00Z" }
```

## Authentication

The service does not check the JWT. It trusts the user id in the `X-User-Id` header,
so it stands behind the API Gateway.

## Configuration

Copy `.env.example` to `.env` in the project root and fill in all values:

| Variable | Description |
|---|---|
| `USER_SERVICE_PORT` | Service port, locally `8082` |
| `USER_DB_URL` | Locally `jdbc:postgresql://localhost:5432/user_db` |
| `USER_DB_USERNAME` | Locally `postgres` |
| `USER_DB_PASSWORD` | Locally `1234` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka broker address, locally `localhost:9092` |

## Database and events

PostgreSQL database `user_db`, table `user_profile`. Migrations are in `src/main/resources/db/migration`.

The service listens to the Kafka topic `user-registered` and creates a profile from each message
with `userId`, `email`, `provider` and `createdAt`. If the profile already exists, the message is skipped.

## Run locally

Start PostgreSQL with an empty database `user_db` and Kafka on the addresses from `.env`.
Then, from the project root:

```
./gradlew bootRun
```
