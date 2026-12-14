# TrackLite

A lightweight click and conversion tracker built with Angular, Spring Boot (Java 21 + JdbcTemplate), and PostgreSQL.

## Live Demo

- **Frontend (Vercel):** _Pending deployment_
- **Backend API (Render):** _Pending deployment_

## Architecture

```mermaid
flowchart LR
    U[User / Browser] -->|Dashboard & Demo Shop| FE[Angular on Vercel]
    FE -->|REST API /api/*| BE[Spring Boot on Render]
    U -->|GET /t/code| BE
    BE -->|302 Redirect ?click_id=...| FE
    BE -->|JdbcTemplate / Plain SQL| DB[(PostgreSQL on Neon)]
```

## Local Setup

### Prerequisites
- Docker & Docker Compose
- Java 21 + Maven (or run via Docker)
- Node.js 20+ & npm

### 1. Start PostgreSQL
```bash
docker compose up -d
```

### 2. Run Backend
```bash
cd backend
mvn spring-boot:run
```
Or run unit tests:
```bash
cd backend
mvn test
```

### 3. Run Frontend
```bash
cd frontend
npm install
npm start
```
Open `http://localhost:4200`.

## API List

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/health` | Health check |
| `GET` | `/api/campaigns` | List campaigns with clicks, conversions, and conversion rate |
| `POST` | `/api/campaigns` | Create a campaign (`{ name, destinationUrl }`) |
| `GET` | `/t/{code}` | Record a unique click and 302 redirect to `destinationUrl?click_id=...` |
| `POST` | `/api/conversions` | Record a conversion (`{ clickId }`), once per `clickId` |
