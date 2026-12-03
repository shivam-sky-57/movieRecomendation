# CineMatch API Reference

Base URL: `http://localhost:8080`

All responses use `Content-Type: application/json`.  
Error responses always follow the `ErrorResponse` envelope:

```json
{
  "timestamp": "2026-12-03T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "fieldErrors": { "email": "must be a valid email" }
}
```

---

## Authentication

### POST /api/auth/register

Register a new user.

**Request body:**
```json
{ "email": "user@example.com", "password": "Password1", "name": "Jane Doe" }
```

**Password rules:** min 8 characters, at least one digit, one uppercase letter.

**Response 200:**
```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 900000
}
```

**Errors:** 400 (validation), 409 (email already registered)

---

### POST /api/auth/login

**Request body:**
```json
{ "email": "user@example.com", "password": "Password1" }
```

**Response 200:** Same as register.

**Errors:** 401 (invalid credentials), 400 (validation)

---

## Movies

### GET /api/movies

Browse movies with optional filters.

**Query params:**

| Param | Type | Default | Description |
|---|---|---|---|
| `genre` | string | — | Filter by genre name |
| `language` | string | — | ISO 639-1 code (e.g. `en`) |
| `yearFrom` | int | — | Minimum release year |
| `yearTo` | int | — | Maximum release year |
| `maxRuntime` | int | — | Maximum runtime in minutes |
| `minRating` | double | — | Minimum vote average |
| `page` | int | 0 | Page number |
| `size` | int | 20 | Page size (max 50) |

**Response 200:**
```json
{
  "content": [{ "id": 1, "title": "...", "genres": ["Drama"], ... }],
  "currentPage": 0,
  "totalPages": 10,
  "totalElements": 200
}
```

---

### GET /api/movies/{id}

Get a single movie.

**Response 200:** `MovieDto`  
**Errors:** 404

---

### GET /api/movies/{id}/similar

Get movies similar to the specified movie.

**Response 200:**
```json
{ "movies": [{ "id": 2, "title": "...", ... }] }
```

**Errors:** 404

---

## Recommendations

### POST /api/recommendations

Natural-language movie search. Works anonymously; personalization requires a valid JWT.

**Request body:**
```json
{
  "query": "slow-burn psychological thriller from the 2010s",
  "genre": "Thriller",
  "language": "en",
  "yearFrom": 2010,
  "yearTo": 2019,
  "maxRuntime": 150,
  "minRating": 7.0,
  "topN": 10
}
```

Only `query` is required. `topN` defaults to 10, min 5, max 10.

**Response 200:**
```json
{
  "items": [
    {
      "movie": { "id": 5, "title": "...", ... },
      "score": 0.8420,
      "explanation": "This matches your request because..."
    }
  ],
  "message": null
}
```

`explanation` may be `null` if the LLM is unavailable (graceful degradation).  
`message` is set when no results are found.

---

## User Interactions

### POST /api/movies/{id}/interactions

**Auth required (Bearer token)**

**Request body:**
```json
{ "action": "LIKED", "rating": 8 }
```

`action` values: `WATCHED`, `LIKED`, `DISLIKED`, `SKIPPED`, `ADDED_TO_WATCHLIST`  
`rating` is optional (1–10).

**Response 201:** Interaction details  
**Errors:** 401 (unauthenticated), 404 (movie not found), 400 (validation)

---

## User

### GET /api/users/me

**Auth required**

**Response 200:**
```json
{ "id": "uuid", "email": "user@example.com", "name": "Jane Doe", "role": "USER", "createdAt": "..." }
```

---

### GET /api/users/me/history

**Auth required**

Paginated list of watched movies.

**Query params:** `page` (default 0), `size` (default 20, max 50)

**Response 200:** `PagedMovieResponse`

---

### GET /api/users/me/watchlist

**Auth required**

Paginated list of movies added to watchlist.

**Query params:** `page`, `size`

**Response 200:** `PagedMovieResponse`

---

## Admin

### POST /api/admin/movies/ingest

**Auth required (ADMIN role)**

Trigger TMDB movie ingestion.

**Request body:**
```json
{ "pages": 5 }
```

`pages`: 1–20 (default 5). Each TMDB page returns ~20 movies.

**Response 200:**
```json
{
  "moviesProcessed": 100,
  "moviesUpserted": 98,
  "errors": ["Embedding failed for tmdbId=1234: timeout"]
}
```

**Errors:** 403 (not admin), 502 (TMDB unavailable)
