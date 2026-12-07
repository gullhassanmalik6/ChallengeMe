# ChallengeMe — API Contract

**Status:** PROPOSED draft — not approved; schemas incomplete  
**Last updated:** 2026-12-07

## Principles

- Versioned REST under `/api/v1`
- JSON request/response bodies
- HTTPS only
- Token-based authentication (Firebase Auth subject to backend verification — integration deferred)
- Idempotency keys for completion and reward-sensitive mutations
- Detailed request/response schemas, pagination, and error codes must be finalized before production client wiring

## Endpoints (high-level from PRD)

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/v1/auth/register` | Initialize user account |
| GET | `/api/v1/users/me` | Current profile |
| PATCH | `/api/v1/users/me` | Update profile |
| GET | `/api/v1/categories` | Categories |
| GET | `/api/v1/challenges/daily` | Daily assignment |
| GET | `/api/v1/challenges` | Explore challenges |
| POST | `/api/v1/challenges/mystery` | Assign mystery challenge |
| POST | `/api/v1/assignments/{id}/accept` | Accept |
| POST | `/api/v1/assignments/{id}/skip` | Skip |
| POST | `/api/v1/assignments/{id}/complete` | Complete |
| POST | `/api/v1/assignments/{id}/feedback` | Feedback |
| GET | `/api/v1/users/me/progress` | Progress |
| GET | `/api/v1/users/me/achievements` | Achievements |
| GET | `/api/v1/users/me/history` | History |
| GET | `/api/v1/quests` | Quests |
| POST | `/api/v1/quests/{id}/join` | Join quest |
| GET | `/api/v1/leaderboards` | Rankings |
| POST | `/api/v1/friends/requests` | Friend request |
| POST | `/api/v1/invitations` | Invite participants |
| POST | `/api/v1/sync` | Offline sync |
| GET | `/api/v1/config` | Remote configuration |
| DELETE | `/api/v1/users/me` | Delete account |

## Phase 1 Android status

- Retrofit/OkHttp client shell only
- No Retrofit service interfaces for the endpoints above
- Debug `BASE_URL` placeholder via `BuildConfig` (no production secrets)

## Error taxonomy (client)

Map transport/API failures into: Network, Timeout, Unauthorized, Forbidden, Validation, NotFound, RateLimited, Server, Unknown. Never surface stack traces to users.
