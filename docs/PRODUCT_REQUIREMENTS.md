# ChallengeMe – Complete Product Requirements

**Status:** Approved product requirements (source of truth for product scope)  
**App concept:** One day. One challenge. A better you.

ChallengeMe is an interactive, gamified mobile application that encourages people to discover new experiences, improve themselves, develop skills, and make everyday life more interesting by completing real-world challenges.

Unlike traditional habit trackers or to-do applications, ChallengeMe tells users **what interesting thing they could do today**, rather than requiring them to create their own tasks.

The application should be simple enough for anyone to use, engaging enough to encourage daily visits, and scalable enough to become an independent commercial product.

This document focuses on product requirements, functionality, business logic, gamification, technical architecture and future scalability. UI/UX design is discussed separately.

---

## 1. Product overview

| Attribute | Requirement |
| --- | --- |
| Application name | ChallengeMe (working name) |
| Tagline | One day. One challenge. A better you. |
| Application type | Lifestyle, entertainment and personal development |
| Target audience | General public |
| Recommended initial age group | 13+ with age-appropriate content |
| Initial platform | Android |
| Future platforms | iOS and Web |
| Business model | Freemium |
| Initial language | English |
| Future languages | Multilingual |
| Core concept | Daily real-world challenges |
| Engagement strategy | Discovery, gamification, progression and social interaction |
| Internet requirement | Hybrid – online and offline |

## 2. Product objectives

The application should help users:

- Break boring daily routines.
- Discover new activities and experiences.
- Improve physical and mental well-being.
- Develop creativity, knowledge and practical skills.
- Build confidence and discipline.
- Spend less time passively scrolling social media.
- Interact with friends through meaningful challenges.
- Experience a sense of achievement.

The application should not feel like another productivity application. It should feel like a daily adventure.

## 3. Target audience

| Audience | Purpose |
| --- | --- |
| Students | Learning, creativity and confidence |
| Professionals | Breaking routine and managing everyday stress |
| Friends | Completing challenges together |
| Couples | Fun activities and shared experiences |
| Families | Family-friendly activities |
| Fitness enthusiasts | Physical activity challenges |
| Introverts | Gradual confidence-building activities |
| Creative individuals | Photography, writing and artistic challenges |
| General users | Entertainment and discovering new experiences |

## 4. Core application experience

1. **Discover** — Receive a personalized daily challenge.
2. **Accept** — Understand the objective, difficulty and estimated duration.
3. **Take action** — Complete the challenge in real life.
4. **Submit** — Confirm completion or optionally attach evidence.
5. **Get rewarded** — Earn XP, achievements and progression.
6. **Reflect and return** — Rate the experience and discover another challenge.

The core interaction should take less than a minute inside the application. The meaningful activity happens outside the application.

## 5. Challenge categories

Dynamic category system; new categories without an application update.

Categories include (non-exhaustive): Personal growth, Fitness, Creativity, Knowledge, Social, Kindness, Mindfulness, Photography, Adventure, Productivity, Financial awareness, Digital detox, Communication, Food and cooking, Environment, Entertainment, Confidence, Relationships, Family, Random fun.

Categories are backend-configurable (availability, icons, age suitability, content).

## 6. Functional requirements

### Module 1 — Authentication and onboarding

| ID | Requirement |
| --- | --- |
| AUTH-01 | Continue as a guest |
| AUTH-02 | Register using email |
| AUTH-03 | Sign in with Google |
| AUTH-04 | Login and logout |
| AUTH-05 | Password recovery |
| AUTH-06 | Email verification |
| AUTH-07 | Account deletion |
| AUTH-08 | Convert guest account into registered account |
| AUTH-09 | Synchronize registered user progress across devices |

Onboarding collects: display name, age group, interests, preferred difficulty, available daily time, preferred activity types, notification preference, personal objectives. Optional questions may be skipped. Guests can complete challenges without an account.

### Module 2 — Daily challenge system

One primary challenge per day, personalized by interests, time, difficulty and history.

Challenge fields: title, description, instructions, category, difficulty, estimated duration, XP reward, completion method, requirements, environment, cost, safety information, age suitability, availability.

Actions: accept, skip/replace, start, complete, optional evidence, save, report, rate, view history.

Daily rules (remotely configurable): midnight local timezone reset; one primary daily challenge; three free replacements; up to three bonus rewarded challenges; avoid repeats within 30 days; missed challenges remain in history; grace period for accepted challenges at midnight; completion reward once per assignment; paid challenges not required for progression.

### Module 3 — Challenge discovery

Recommended, trending, recently added, quick, weekend, indoor/outdoor, individual/group, random, saved. Filters: category, duration, difficulty, cost, activity type.

### Module 4 — Surprise / mystery challenge

User selects available time; application reveals a mystery challenge.

### Module 5 — Challenge completion and evidence

MVP methods: self-confirmation, text, photo, timer, checklist. Later: step count, voice, partner confirmation. Evidence private by default; never force personal photos of people.

## 7. Gamification system

### Module 6 — XP

| Difficulty | Duration | XP |
| --- | --- | --- |
| Micro | 1–5 min | 10 |
| Easy | 5–15 min | 20 |
| Medium | 15–30 min | 35 |
| Hard | 30–60 min | 50 |
| Expert | 60+ min | 75 |
| Special event | Variable | Up to 100 |

Bonuses: first challenge 25 XP; first in new category 10 XP; weekly quest 50 XP; 7-day streak 50 XP; 30-day streak 200 XP; special events configurable.

Rules: XP not purchasable or transferable; no duplicate XP for same assignment; skipping does not deduct XP; reward ledger required; competitive rewards backend-validated.

### Module 7 — Levels (milestone examples)

Level 1 Beginner 0 XP; Level 5 Explorer 500; Level 10 Adventurer 1,500; Level 20 Achiever 4,000; Level 35 Champion 9,000; Level 50 Master 18,000; Level 100 Legend 50,000. Intermediate levels via configurable table.

### Module 8 — Achievements / badges

Configurable (First Step, On Fire, Unstoppable, Explorer, Kind Heart, Creative Mind, Early Bird, Comeback, Centurion, etc.). Support hidden, category, milestone, seasonal achievements.

### Module 9 — Streaks

Current/longest streak, calendar, weekly history, milestones, reminders, limited streak protection, comeback rewards. Missed day resets current streak unless protected; does not remove XP/levels/achievements.

### Module 10 — Virtual rewards (no separate currency in MVP)

Titles, avatar accessories, frames, collections, themes, streak protection, certificates.

## 8–9. Advanced and social (mostly post-MVP)

Weekly quests, journeys, special events, custom challenges, friends, challenge-a-friend, groups, optional leaderboards. Public feed and messaging excluded from first release.

## 10. Personalization

Rule-based recommendation for MVP (interests 30%, time 20%, ratings 15%, difficulty 15%, objectives 10%, novelty 10%). Age, accessibility, safety, excluded categories are hard filters. AI assistant is future.

## 11–13. Progress, notifications, profile/settings

Statistics, challenge journal, smart notifications (non-manipulative), profile, settings including privacy, data export, account deletion.

## 14. Admin panel

Challenge/category/user/achievement/level/quest/journey/event/notification/moderation/subscription/remote config/analytics/audit. Roles enforced on backend.

## 15. Database entities (conceptual)

users, user_profiles, user_preferences, categories, challenges, challenge_translations, challenge_steps, challenge_assignments, challenge_completions, challenge_evidence, challenge_feedback, saved_challenges, xp_transactions, levels, achievements, user_achievements, user_streaks, quests, quest_challenges, user_quests, journeys, user_journeys, events, friendships, groups, group_members, challenge_invitations, notifications, device_tokens, reports, subscriptions, app_configurations, admin_audit_logs.

Challenge definitions remain separate from assignments and completions.

## 16. Technical architecture

Android: Kotlin, XML + View Binding, MVVM + Repository, Coroutines/Flow, Hilt, Room, DataStore, Retrofit/OkHttp, WorkManager, Navigation, Coil/Glide. Backend: FastAPI, SQLAlchemy, Alembic, PostgreSQL, Firebase Auth verification, FCM, S3-compatible storage. Single Gradle `:app` module initially.

Provisional Android application ID / namespace used in Phase 1: `com.challengeme.app` (PRD scaffold example used `com.challenge.me`).

## 17. High-level API (v1)

Auth/register, users/me, categories, challenges/daily, challenges, mystery, assignments accept/skip/complete/feedback, progress, achievements, history, quests, leaderboards, friends, invitations, sync, config, account deletion. Full schemas TBD before implementation.

## 18. Offline

Cache challenges; complete offline; timer; history; journal; local evidence; provisional XP; sync when online. Social/live/AI require network.

## 19–20. Security and NFRs

HTTPS, token auth, backend authorization, private media, rate limits, idempotency, GDPR-oriented deletion/export. Startup &lt;2s target; API p95 &lt;500ms; crash-free ≥99.5%; download &lt;30MB target; Android 8.0+; localized strings; accessibility.

## 21. Monetization

Launch MVP without ads/subscriptions. Never sell competitive XP. Premium hypotheses later (€2.99/mo, €19.99/yr).

## 22. Engagement principles

Curiosity, achievement, autonomy, competence, social connection, progress visibility, immediate feedback, personalization, novelty, low cognitive load, positive reinforcement, optional reflection. Optimize for meaningful real-world activity, not screen time.

## 23. MVP scope

**In:** Guest/auth, onboarding, daily challenge, categories, discovery, mystery, accept/complete, evidence/feedback, XP/levels/achievements/streaks, history/stats, profile/settings, notifications, offline + sync, privacy/deletion, FastAPI + PostgreSQL + admin challenge/reward config.

**Out:** Public feed, messaging, global leaderboard, AI generation, virtual currency, paid subscriptions, realtime multiplayer, wearables, iOS.

## 24. Roadmap (product)

1. Foundation — architecture, auth, DB, onboarding, backend foundation  
2. Core experience — daily, discovery, mystery, completion  
3. Gamification — XP, levels, achievements, streaks, stats  
4. Supporting — offline sync, notifications, admin, privacy  
5. Testing and beta  
6. Social expansion (after validation)  
7. Commercial expansion (after retention)

## 25–30. Content, KPIs, acceptance, differentiation

Launch target ~500 challenges across ~20 categories. North star: weekly users completing ≥3 meaningful challenges. MVP acceptance scenarios cover guest completion, personalization, skip/replace, XP idempotency, offline sync, levels, achievements, streaks, admin publish, notifications off, account deletion, evidence authorization, safety filters.

Differentiation vs habit trackers: discovery and adventure, not repetitive self-authored tasks.

**Primary product question:** What will you challenge yourself to do today?
