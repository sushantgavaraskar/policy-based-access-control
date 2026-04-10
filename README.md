# PBAC - Policy Based Access Control (Spring Boot)

A Spring-centric Policy-Based Access Control system where access decisions are evaluated using dynamic policy expressions and request context.

## Tech Stack

- Spring Boot 3
- Spring Security (JWT + method security)
- Spring Data JPA
- H2 database
- Spring Cache
- Spring AOP
- Hibernate Validator

## Core Flow

1. Client authenticates at `POST /auth/login`
2. JWT is used on protected endpoints as `Authorization: Bearer <token>`
3. Access decisions are evaluated by policy expressions in `SpelPolicyEngine`
4. Every decision is persisted into `audit_logs` using AOP

## Seeded Users

- `alice / password` (ADMIN)
- `bob / password` (EMPLOYEE)

## Main Endpoints

### Auth

- `POST /auth/login`

### Roles (ADMIN)

- `POST /roles`
- `GET /roles`

### Users (ADMIN)

- `POST /users`
- `GET /users` with optional filters: `username`, `department`, `role`, pagination: `page`, `size`, `sort`

### Resources (ADMIN)

- `POST /resources`
- `GET /resources` with optional filters: `type`, `department`, `ownerId`, pagination: `page`, `size`, `sort`

### Documents (PBAC-protected)

- `GET /documents/{id}`

### Policies (ADMIN)

- `POST /policies`
- `GET /policies` with optional filters: `name`, `effect`, `enabled`, pagination: `page`, `size`, `sort`
- `PUT /policies/{id}`
- `DELETE /policies/{id}`

### Access Checks

- `POST /access/check` (explicit `userId`)
- `POST /access/check/me` (uses authenticated principal)

### Audit Logs (ADMIN)

- `GET /audit-logs?limit=100`

## Example Policy Expressions

Both expression styles are supported:

- `user.role.name == 'ADMIN'`
- `#user.role.name == 'ADMIN'`

Context fields available during evaluation:

- `user`
- `resource`
- `action`
- `currentTime` (HH:mm)

Example:

`action == 'READ' and user.department == resource.department and currentTime < '18:00'`

## Notes

- Current environment does not have `mvn` available in terminal.
- To run locally, install Maven or add Maven Wrapper to this repository.
- Integration tests were added under `src/test/java/com/example/pbac/integration/PbacFlowIntegrationTest.java`.

## Run With Docker

1. Start app:

```bash
docker compose up --build -d
```

2. Check container:

```bash
docker compose ps
docker compose logs pbac --tail=100
```

3. Stop app:

```bash
docker compose down
```

## Postman Collection

- Collection: `postman/pbac.postman_collection.json`
- Environment: `postman/pbac.postman_environment.json`

Import both files into Postman, run "Login Admin (alice)" and "Login User (bob)" first to auto-populate tokens, then run the remaining requests.
