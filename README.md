# Real-time Collaborative Code Review Platform

A Spring Boot and Java 21 starter for collaborative code review with live updates over native WebSockets.

## Features

- Create and list review sessions
- Join a review session and track active participants
- Post review comments against a file and line number
- Broadcast live updates to connected clients
- Open a built-in browser UI at the app root

## Run

```bash
mvn spring-boot:run
```

Then open `http://localhost:8080`.

## Docker

Build and run using Docker (requires Docker installed):

```powershell
# from project root
docker build -t code-review-platform:latest .
docker run -p 8080:8080 code-review-platform:latest
```

Or with docker-compose:

```powershell
docker-compose up --build
```

## API

- `GET /api/sessions`
- `POST /api/sessions`
- `GET /api/sessions/{id}`
- `POST /api/sessions/{id}/join`
- `POST /api/sessions/{id}/comments`

## WebSocket

- Connect to `/ws`
- Send JSON messages of type `join`, `comment`, or `leave`
