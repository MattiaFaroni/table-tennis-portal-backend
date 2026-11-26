<h1 align="center">Table Tennis Portal Backend</h1>

<p align="center">
<img width=70 src="img/logo.png" alt=""/>
</p>

<p align="center">
<img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="">
<img src="https://img.shields.io/badge/gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="">
<img src="https://img.shields.io/badge/Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=fff" alt="">
<img src="https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white" alt="">
</p>

--------

REST backend for a table tennis match management portal. It provides authentication, user and match management, Elo rating calculations, and singles and doubles rankings.

## Prerequisites

- Java 21
- PostgreSQL
- Gradle Wrapper (included in the repository)

## Features

- JWT authentication with access tokens and refresh tokens stored in HttpOnly cookies.
- Administrative management of users, matches, and Elo settings.
- Creation and retrieval of singles and doubles matches, with validation of scores and participants.
- Automatic Elo rating updates and rating change history.
- Singles and doubles rankings and leaderboards, including weekly snapshots.
- Player profiles, avatars, rating history and charts, peak rating, and head-to-head statistics.
- Application health status through Spring Boot Actuator.

## Architecture

The application follows a layered architecture organized by domain:

```text
src/main/java/com/tabletennis/portal/
├── auth/       Authentication and user-account management
├── elo/        Elo configuration and rating computation
├── match/      Match creation, validation, cancellation and history
├── ranking/    Singles and doubles rankings
├── security/   JWT filtering and authentication services
├── token/      Refresh-token persistence and lifecycle
├── user/       Profiles, avatars, leaderboards and statistics
└── config/     Application configuration and startup initializers
```

Each domain is separated into controllers, DTOs, entities, repositories, and services. Configuration is externalized through environment variables and Spring application properties.

## Configuration

The application listens on port 8080 and requires PostgreSQL. Environment variables take precedence over both application.properties and profile-specific properties.

| Variable | Description | Default |
| --- | --- | --- |
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | PostgreSQL database name | `table_tennis_portal` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | Required |
| `JWT_SECRET` | Secret used to sign JWT access and refresh tokens | Development fallback |
| `JWT_ACCESS_TOKEN_EXPIRATION_MS` | Access-token lifetime in milliseconds | `900000` (15 minutes) |
| `JWT_REFRESH_TOKEN_EXPIRATION_MS` | Refresh-token lifetime in milliseconds | `86400000` (24 hours) |
| `ADMIN_USERNAME` | Username for the administrator account initialized during startup | `admin` |
| `ADMIN_PASSWORD` | Password for the administrator account initialized during startup | Development fallback |
| `APP_SECURITY_ALLOWED_ORIGINS` | CORS origins allowed to access the API, separated by commas | `http://localhost:5173` |
| `APP_SECURITY_REFRESH_COOKIE_SECURE` | Adds the `Secure` attribute to refresh cookies | `true` |
| `APP_SECURITY_REFRESH_COOKIE_SAME_SITE` | `SameSite` policy for refresh cookies | `Lax` |
| `APP_AVATARS_DIR` | Directory used to store avatars | `/app-data/avatars` |
| `LOG_LEVEL_APP` | Logging level for the application | `INFO` |
| `LOG_LEVEL_SQL` | Hibernate SQL logging | `INFO` |
| `LOG_LEVEL_WEB` | Spring Web logging | `INFO` |
| `LOG_LEVEL_TX` | Spring transaction logging | `INFO` |
| `LOG_LEVEL_SECURITY` | Spring Security logging | `INFO` |
| `SPRINGDOC_ENABLED` | Enables Swagger UI and OpenAPI JSON | `false` |

The initial administrator is created only when the configured username does not already exist. Override JWT and administrator secrets outside development.  
Use HTTPS and set `APP_SECURITY_REFRESH_COOKIE_SECURE=true` in production.  
The avatar directory must be writable and persistent.

## API

Most API endpoints are under /api and require authentication. Login, refresh, logout, public avatars, Swagger, and health endpoints are accessible without authentication. Administrative routes require the ADMIN role.

| Area | Main routes |
| --- | --- |
| Authentication | `POST /api/auth/login`, `POST /api/auth/refresh`, `POST /api/auth/logout`, `POST /api/auth/change-password` |
| Users and profiles | `GET /api/users`, `GET /api/users/me/**`, `GET/POST /api/users/{userId}/**` |
| Player statistics | `/api/users/me/rating-history`, `/api/users/me/rating-chart`, `/api/users/{userId}/head-to-head/{opponentId}`, and related public rating endpoints |
| Matches | `GET /api/matches`, `GET /api/matches/me`, `GET /api/matches/{matchId}` |
| Rankings | `GET /api/leaderboard`, `GET /api/leaderboard/me`, `GET /api/rankings/single`, `GET /api/rankings/double` |
| Avatars | `GET /api/avatars/{filename}` |
| Administration | `/api/admin/users/**`, `/api/admin/matches/**`, `GET/PUT /api/admin/elo-config`, `GET /api/users/disabled` |
| Health | `GET /actuator/health` |

Send access tokens in the `Authorization` HTTP header. Refresh tokens are stored in an HttpOnly cookie scoped to /api/auth.  
When SPRINGDOC_ENABLED=true, Swagger UI is available at `/swagger-ui/index.html` and the OpenAPI document at `/v3/api-docs`.

## Security

- Stateless authentication with Spring Security and JWT bearer access tokens.
- Short-lived access tokens and server-persisted refresh tokens.
- Refresh-token rotation on renewal and revocation on logout.
- Refresh tokens stored in an HttpOnly cookie with configurable `Secure` and `SameSite` attributes.
- BCrypt password hashing.
- Role-based authorization for administrative endpoints; login and refresh operations are public.
- Configurable CORS origins and permitted HTTP methods.
- CSRF protection disabled for the stateless REST API.
- Public exposure limited to login, refresh, logout, public avatars, Swagger, and health endpoints.

Production deployments must use HTTPS, a unique JWT secret, strong administrator credentials, persistent database storage, and a persistent avatar volume.
