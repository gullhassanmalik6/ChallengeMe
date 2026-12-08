# ChallengeMe — Database Schema

**Status:** Phase 4 Room schema implemented locally (v2); backend DDL still conceptual  
**Last updated:** 2026-12-08

## Backend (PostgreSQL)

Conceptual tables from the PRD (physical DDL deferred):

`users`, `user_profiles`, `user_preferences`, `categories`, `challenges`, `challenge_translations`, `challenge_steps`, `challenge_assignments`, `challenge_completions`, `challenge_evidence`, `challenge_feedback`, `saved_challenges`, `xp_transactions`, `levels`, `achievements`, `user_achievements`, `user_streaks`, `quests`, `quest_challenges`, `user_quests`, `journeys`, `user_journeys`, `events`, `friendships`, `groups`, `group_members`, `challenge_invitations`, `notifications`, `device_tokens`, `reports`, `subscriptions`, `app_configurations`, `admin_audit_logs`.

**Invariant:** Challenge definitions stay separate from user assignments and completions so history survives definition edits.

## Android (Room)

### Database

- Name: `challenge_me.db`
- Version: `2`
- Schema export: configured via KSP `room.schemaLocation`
- Migration: `1 → 2` additive (`ChallengeMeMigrations.MIGRATION_1_2`)

### Entities (Phase 3–4)

| Table | Purpose |
| --- | --- |
| `categories` | Challenge categories (seeded) |
| `challenges` | Challenge catalog definitions (seeded) |
| `challenge_assignments` | Per-user daily/manual assignments + status/evidence notes |
| `challenge_feedback` | Post-completion ratings/comments |
| `saved_challenges` | Local saved-challenge bookmarks (DAO ready; UI later) |
| `xp_transactions` | Idempotent XP ledger (provisional until backend sync) |
| `user_progress` | Total XP, streak counters, protection tokens |
| `achievements` | Achievement definitions (seeded) |
| `user_achievements` | Per-user unlock timestamps |

### Local repository behavior

- `LocalChallengeRepository` seeds catalog on first use
- Daily assignment via `DailyChallengeSelector` (interests, difficulty, time budget, recent avoidance)
- Replace daily challenge capped at ≤3/day
- Discovery filters and mystery reveal operate on the local catalog
- `LocalProgressRepository` awards XP on completion (idempotent), updates streaks, evaluates achievements
- Designed to swap for a remote-backed repository without UI rewrites

### Phase 5 local library behavior

- History / saved / journal are derived from existing Room tables (no schema bump)
- Account deletion clears user-scoped assignments, feedback, saved rows, XP, progress, and achievements
- Provisional XP rows remain marked until a real backend reconciles them

### Planned additions (later phases)

- Sync queue with backend reconciliation for provisional XP
- Evidence file metadata (not binary blobs)

Migrations must be additive and tested; destructive migration is not a production strategy.
