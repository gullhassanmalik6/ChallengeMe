# ChallengeMe — Development Roadmap

**Status:** PROPOSED engineering roadmap aligned with PRD MVP — not a locked schedule  
**Last updated:** 2026-12-08

## Android delivery phases

| Phase | Focus | Notes |
| --- | --- | --- |
| 1 | Project foundation | Gradle, Hilt, Room deps, DataStore, network shell, Navigation host, error model, tests — **complete** |
| 2 | User entry | Splash, onboarding, auth, guest mode, preferences — **complete** (local auth adapter) |
| 3 | Core challenges | Home, daily, details, discovery, mystery, accept/complete/feedback — **complete** (local Room catalog) |
| 4 | Gamification | XP, levels, achievements, streaks, stats — **complete** (local progress adapter) |
| 5 | Supporting | History, journal, saved, profile, settings, notifications, offline sync, privacy — **complete** |
| 6 | Quality | Automated tests, security/performance/accessibility review, release prep — **complete** |

## Explicitly deferred (post-MVP / later)

Weekly quests, journeys, special events, custom challenges, friends/groups, leaderboards, community feed, AI recommendations, premium subscriptions, iOS/Web.

## Documentation set

| Document | Role |
| --- | --- |
| `PRODUCT_REQUIREMENTS.md` | Approved product scope |
| `UI_UX_REQUIREMENTS.md` | Proposed until design pack approved |
| `BUSINESS_RULES.md` | Proposed extraction from PRD |
| `API_CONTRACT.md` | Proposed; schemas incomplete |
| `DATABASE_SCHEMA.md` | Phase 3 Room entities documented; backend DDL still conceptual |
| `DEVELOPMENT_STATUS.md` | Living implementation status |
| `QUALITY_REVIEW.md` | Phase 6 security / performance / accessibility review |
| `RELEASE_CHECKLIST.md` | Local MVP release verification checklist |
