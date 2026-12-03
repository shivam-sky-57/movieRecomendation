# CineMatch — AI-Powered Movie Recommendation System

Describe what you want to watch in natural language. CineMatch uses semantic vector search and an LLM to find and explain relevant movies.

---

## Prerequisites

| Tool | Version |
|---|---|
| Java | 21+ |
| Maven | 3.9+ |
| Docker + Docker Compose | Latest |
| Node.js | 20+ |
| npm | 10+ |

---

## Quick Start

### 1. Environment setup

```bash
cp .env.example .env
```

Edit `.env` and fill in:

| Variable | Description |
|---|---|
| `DB_USER` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `DB_NAME` | PostgreSQL database name |
| `GROQ_API_KEY` | Groq API key (for llama-3.3-70b-versatile chat) — get one free at [console.groq.com/keys](https://console.groq.com/keys) |
| `GOOGLE_API_KEY` | Google AI key (for text-embedding-004 embeddings only) — get one free at [aistudio.google.com](https://aistudio.google.com/app/apikey) |
| `TMDB_API_KEY` | The Movie Database API key — get one free at [themoviedb.org](https://www.themoviedb.org/settings/api) |
| `JWT_SECRET` | Random 256-bit secret — `openssl rand -hex 32` |
| `JWT_EXPIRY_MS` | Access token lifetime in ms (default: 900000 = 15 min) |
| `REFRESH_TOKEN_EXPIRY_MS` | Refresh token lifetime in ms (default: 604800000 = 7 days) |

### 2. Start infrastructure (PostgreSQL + Redis)

```bash
docker compose up -d
```

Verify:
```bash
docker compose ps
docker exec cinematch-redis redis-cli ping   # → PONG
```

### 3. Run the backend

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Backend available at `http://localhost:8080`.

### 4. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend available at `http://localhost:5173`.

---

## Running Tests

```bash
cd backend
mvn clean test -Dspring.profiles.active=test
```

Tests use Testcontainers — Docker must be running.

Run a specific test class:
```bash
mvn clean test -Dspring.profiles.active=test -Dtest=HybridRankerTest
```

---

## Ingest Movies

First create an admin user (seed the database or set role=ADMIN on a registered user):

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your@email.com';
```

Then call the ingest endpoint:
```bash
curl -X POST http://localhost:8080/api/admin/movies/ingest \
  -H "Authorization: Bearer <ADMIN_JWT>" \
  -H "Content-Type: application/json" \
  -d '{"pages": 5}'
```

---

## Project Structure

```
cinematch/
├── backend/                  Spring Boot 3 / Java 21
│   ├── src/main/java/com/cinematch/
│   │   ├── ai/               EmbeddingService, ExplanationService
│   │   ├── config/           JwtProperties, RankingConfig, VectorStoreConfig, etc.
│   │   ├── controller/       REST controllers
│   │   ├── dto/              Request/response records
│   │   ├── entity/           JPA entities + enums
│   │   ├── exception/        Custom exceptions + GlobalExceptionHandler
│   │   ├── integration/      TMDB WebClient
│   │   ├── repository/       Spring Data JPA repositories
│   │   ├── security/         JWT provider, filter, security config
│   │   └── service/          Business logic
│   └── src/main/resources/
│       ├── application.yml
│       ├── application-local.yml
│       ├── application-test.yml
│       └── db/migration/     Flyway V1–V5 migrations
├── frontend/                 React 18 + Vite + Tailwind CSS
│   └── src/
│       ├── api/              Axios client + typed API calls
│       ├── components/       auth/, movie/, search/, ui/
│       ├── context/          AuthContext
│       ├── hooks/            React Query hooks
│       ├── pages/            Route-level page components
│       ├── routes/           PrivateRoute
│       └── types/            Shared TypeScript interfaces
├── docker-compose.yml
├── .env.example
└── README.md
```

---

## Key Architecture Decisions

- **AI provider**: Groq `llama-3.3-70b-versatile` via OpenAI-compatible endpoint (chat/explanations)
- **Hybrid ranking**: 70% vector similarity + 30% user preference signal (configurable via `cinematch.ranking.*`)
- **Vector search**: Redis Stack with Spring AI `RedisVectorStore` (cosine similarity, 768-dim embeddings)
- **Graceful degradation**: Recommendations return without explanations if the LLM is unavailable
- **JWT strategy**: Short-lived access token (15 min) + long-lived refresh token (7 days), HS256
- **Anonymous access**: Recommendation and browse endpoints work without authentication; personalization requires login

---

## API Reference

See [`docs/api-reference.md`](docs/api-reference.md) for the full endpoint reference.
