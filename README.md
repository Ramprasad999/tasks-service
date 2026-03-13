# tasks-service

`tasks-service` is a containerized task management and approval workflow system built with React, Spring Boot, and PostgreSQL.

## Stack

- Frontend: React, Axios, CSS
- Backend: Spring Boot, Spring Web, Spring Data JPA, Spring Security, Maven
- Database: PostgreSQL
- Runtime: Docker Compose

## Structure

```text
tasks-service/
|-- backend/
|-- frontend/
|-- docker-compose.yml
|-- README.md
```

## Seed Users

- `admin / admin123`
- `manager / manager123`
- `user / user123`

## Features

- Role-based login and authorization
- Task creation workflow with `PENDING`, `APPROVED`, and `REJECTED` states
- Manager and admin approvals
- Console notification logging on approval and rejection
- Task filtering and sorting in the UI
- CSV export endpoint and browser download
- Backend service-layer unit tests

## Run

From the repository root:

```bash
docker-compose up --build
```

Available services:

- Frontend: http://localhost:3000
- Backend: http://localhost:8080
- Database: `localhost:5432`

## API

Authentication:

- `POST /api/auth/login`

Tasks:

- `POST /api/tasks`
- `GET /api/tasks`
- `GET /api/tasks/pending`
- `PUT /api/tasks/{id}/approve`
- `PUT /api/tasks/{id}/reject`
- `GET /api/tasks/export`

Users:

- `GET /api/users`

## Notes

- The frontend logs in through `/api/auth/login`, stores the returned Basic Auth token, and uses it for subsequent API requests.
- The backend uses environment variables from `docker-compose.yml` for the PostgreSQL connection.
- The database schema is created with `spring.jpa.hibernate.ddl-auto=update`.

## Tests

To run backend tests locally:

```bash
cd backend
mvn test
```
