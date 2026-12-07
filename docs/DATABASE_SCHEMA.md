# ChallengeMe — Database Schema

**Status:** Phase 3 Room schema implemented locally; backend DDL still conceptual  
**Last updated:** 2026-12-08

## Backend (PostgreSQL)

Conceptual tables from the PRD (physical DDL deferred):

`users`, `user_profiles`, `user_preferences`, `categories`, `challenges`, `challenge_translations`, `challenge_steps`, `challenge_assignments`, `challenge_completions`, `challenge_evidence`, `challenge_feedback`, `saved_challenges`, `xp_transactions`, `levels`, `achievements`, `user_achievements`, `user_streaks`, `quests`, `quest_challenges`, `user_quests`, `journeys`, `user_journeys`, `events`, `friendships`, `groups`, `group_members`, `challenge_invitations`, `notifications`, `device_tokens`, `reports`, `subscriptions`, `app_configurations`, `admin_audit_logs`.

**Invariant:** Challenge definitions stay separate from user assignments and completions so history survives definition edits.

## Android (Room)

### Database

- Name: `challenge_me.db`
- Version: `1`
- Schema export: configured via KSP `room.schemaLocation`

### Entities (Phase 3)

| Table | Purpose |
| --- | --- |
| `categories` | Challenge categories (seeded) |
| `challenges` | Challenge catalog definitions (seeded) |
| `challenge_assignments` | Per-user daily/manual assignments + status/evidence notes |
| `challenge_feedback` | Post-completion ratings/comments |
| `saved_challenges` | Local saved-challenge bookmarks (DAO ready; UI later) |

### Local repository behavior

- `LocalChallengeRepository` seeds catalog on first use
- Daily assignment via `DailyChallengeSelector` (interests, difficulty, time budget, recent avoidance)
- Replace daily challenge capped at ≤3/day
- Discovery filters and mystery reveal operate on the local catalog
- Designed to swap for a remote-backed repository without UI rewrites

### Planned additions (later phases)

- Sync queue with idempotency keys
- Saved challenges / history mirrors
- Evidence file metadata (not binary blobs)
- Provisional XP / streak / achievement mirrors for offline-first

Migrations must be additive and tested; destructive migration is not a production strategy.
