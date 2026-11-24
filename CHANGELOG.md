## Version 1.0.0
**Release Date:** 2026-11-24

### New Features
- Implemented secure authentication with login, logout, password change, JWT refresh tokens and refresh-token cookies.
- Added administrator capabilities to create users, list users, enable or disable accounts and reset user passwords.
- Added match management for single and doubles matches, including match creation, cancellation and match history.
- Added match data validation for participants, team structure, scores, winners and completed match status.
- Added Elo rating calculations and automatic rating updates for singles and doubles matches.
- Added configurable Elo K-factors for singles and doubles through an administrator configuration API.
- Added match ratings with before, after and delta values for each participant.
- Added singles and doubles rankings and paginated leaderboards.
- Added player profiles, avatar uploads, head-to-head statistics and rating peak data.
- Added player rating history and rating charts filtered by match type.
- Added paginated match listings and personal match history with type and winner filters.
- Added weekly ranking snapshots and automatic weekly ranking initialization.
- Implemented a REST endpoint to verify whether a service is currently connected to the load balancer.

### Dependency Versions
- **SpringBoot:** 4.2.0
- **Spotless:** 8.11.0
- **Lombok:** 1.18.48
- **JsonWebToken:** 0.13.0
- **PostgreSQL:** 42.7.14