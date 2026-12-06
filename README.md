<h1 align="center">Table Tennis Portal Backend</h1>

<p align="center">
<img width="70" src="img/logo.png" alt="Table Tennis Portal logo">
</p>

<p align="center">
<img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java">
<img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle">
<img src="https://img.shields.io/badge/Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot">
<img src="https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL">
</p>

---

REST API backend for managing table-tennis matches and players. Built with Java 21, Spring Boot, Spring Security, Spring Data JPA, and PostgreSQL, it exposes endpoints for authentication, player and match management, Elo ratings, and singles and doubles rankings.

## Prerequisites

- Java 21
- PostgreSQL
- Gradle Wrapper included in the repository

## Features

- Stateless authentication with short-lived JWT bearer access tokens and persisted refresh tokens delivered in HttpOnly cookies. Refresh tokens rotate on renewal and are revoked on logout or password changes.
- User administration includes account activation, profile and avatar management, password resets, and role-based access.
- Match records support singles and doubles, participant assignment, scores, winner, status, and played date. Score validation enforces a winning score of at least 11 and a two-point margin. Match creation calculates and persists each participant's rating change in the same transaction.
- Separate Elo ratings are maintained for singles and doubles. Team ratings are calculated from participant averages, then updated using the configured match-type K-factor and the standard Elo expected-score formula.
- Ranking endpoints return enabled players ordered by rating descending, with username ascending as a tie-breaker. The result limit defaults to 50 entries and accepts values from 1 to 200. Weekly rank positions are tracked separately from current ratings.
- Player endpoints expose rating history, chart data, peak rating, and head-to-head statistics. Avatars are served from the configured filesystem directory.
- Spring Boot Actuator provides the health endpoint.

## Architecture

The application uses a domain-oriented architecture. Each domain groups its REST controllers, request/response DTOs, JPA entities, repositories, and services:

```text
src/main/java/com/tabletennis/portal/
├── auth/       Authentication and account management
├── config/     Application configuration and startup initializers
├── elo/        Elo configuration and rating calculations
├── match/      Match creation, validation, cancellation, and history
├── ranking/    Singles and doubles rankings
├── security/   JWT filters and authentication services
├── token/      Refresh-token persistence and lifecycle
└── user/       Profiles, avatars, leaderboards, and statistics
```

Controllers define the HTTP API, DTOs form the external request and response contract, services implement business rules and transactional operations, and repositories provide persistence through Spring Data JPA. Cross-cutting configuration, security, and shared exception handling are kept outside the domain packages.

## Configuration

The application listens on port 8080 and requires PostgreSQL. The table lists the environment variables read by the application; values supplied in the environment override the defaults declared in application.properties.

| Variable | Purpose | Default |
| --- | --- | --- |
| `DB_HOST` | PostgreSQL hostname | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `table_tennis_portal` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |
| `JWT_SECRET` | Signing key for access and refresh tokens | Development fallback |
| `JWT_ACCESS_TOKEN_EXPIRATION_MS` | Access-token lifetime (milliseconds) | `900000` (15 minutes) |
| `JWT_REFRESH_TOKEN_EXPIRATION_MS` | Refresh-token lifetime (milliseconds) | `86400000` (24 hours) |
| `ADMIN_USERNAME` | Startup administrator username | `admin` |
| `ADMIN_PASSWORD` | Startup administrator password | Development fallback |
| `APP_SECURITY_ALLOWED_ORIGINS` | Comma-separated CORS origins | `http://localhost:5173` |
| `APP_SECURITY_REFRESH_COOKIE_SECURE` | Set the cookie `Secure` attribute | `true` |
| `APP_SECURITY_REFRESH_COOKIE_SAME_SITE` | Refresh-cookie `SameSite` policy | `Lax` |
| `APP_AVATARS_DIR` | Avatar storage directory | `/app-data/avatars` |
| `LOG_LEVEL_APP` | Application log level | `INFO` |
| `LOG_LEVEL_SQL` | Hibernate SQL log level | `INFO` |
| `LOG_LEVEL_WEB` | Spring Web log level | `INFO` |
| `LOG_LEVEL_TX` | Spring transaction log level | `INFO` |
| `LOG_LEVEL_SECURITY` | Spring Security log level | `INFO` |
| `SPRINGDOC_ENABLED` | Enable Swagger UI and OpenAPI JSON | `false` |

On startup, the application creates the configured administrator only if that username does not already exist. Replace the development JWT secret and administrator credentials outside local development. In production, use HTTPS and set APP_SECURITY_REFRESH_COOKIE_SECURE to true. The avatar directory must be writable and mounted on persistent storage.

## API

Unless listed as public, endpoints under `/api` require a valid access token in the Authorization header. The login, refresh, logout, avatar, Swagger, and health endpoints are public; routes under `/api/admin` require the ADMIN role.

| Area | Example routes |
| --- | --- |
| Authentication | `POST /api/auth/login`<br>`POST /api/auth/refresh`<br>`POST /api/auth/logout`<br>`POST /api/auth/change-password` |
| Users and profiles | `GET /api/users`<br>`GET /api/users/me/**`<br>`GET, POST /api/users/{userId}/**` |
| Player statistics | `/api/users/me/rating-history`<br>`/api/users/me/rating-chart`<br>`/api/users/{userId}/head-to-head/{opponentId}` |
| Matches | `GET /api/matches`<br>`GET /api/matches/me`<br>`GET /api/matches/{matchId}` |
| Rankings | `GET /api/leaderboard`<br>`GET /api/leaderboard/me`<br>`GET /api/rankings/single`<br>`GET /api/rankings/double` |
| Avatars | `GET /api/avatars/{filename}` |
| Administration | `/api/admin/users/**`<br>`/api/admin/matches/**`<br>`GET, PUT /api/admin/elo-config`<br>`GET /api/users/disabled` |
| Health | `GET /actuator/health` |

The access token is sent in the Authorization header. The refresh token is sent as an HttpOnly cookie scoped to `/api/auth`; cookie security attributes are configurable in the environment. `/api/auth/change-password` requires authentication.

Set SPRINGDOC_ENABLED to true to enable the generated OpenAPI document and Swagger UI at `/swagger-ui/index.html`. The OpenAPI JSON is available at `/v3/api-docs`.

## Security

- Spring Security uses a stateless filter chain; a JWT authentication filter validates bearer access tokens on protected requests.
- Refresh tokens are persisted server-side, checked for validity, rotated transactionally, and revoked on logout or password changes.
- Passwords are hashed with BCrypt. Administrative routes are protected by role-based authorization.
- CORS allows configured origins, credentials, and the API's supported HTTP methods.
- CSRF protection is disabled in Spring Security. The refresh token is sent in an HttpOnly cookie with configurable Secure and SameSite attributes.
- Only login, refresh, logout, public avatars, Swagger, and health endpoints are exposed without authentication. Password changes require authentication.

Production deployments require HTTPS, a unique JWT signing secret, strong administrator credentials, persistent database storage, and a persistent volume for avatars.
