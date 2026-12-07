# ChallengeMe — Business Rules

**Status:** PROPOSED extraction from approved PRD — not a separately approved ruleset  
**Source:** `docs/PRODUCT_REQUIREMENTS.md`  
**Last updated:** 2026-12-07

## Daily challenge

- One primary daily challenge per user per local calendar day (timezone-aware).
- Free replacements: 3 per day (remotely configurable).
- Bonus rewarded challenges: up to 3 (remotely configurable).
- Prefer avoiding repeats within 30 days when alternatives exist.
- Completion reward awarded once per assignment (idempotent).
- Skipping does not deduct XP or punish the user.
- Missed challenges remain visible in history.
- Accepted challenge crossing midnight may finish within a configured grace period.

## Challenge state machine (proposed)

Valid states: Assigned, Accepted, InProgress, Completed, Skipped, Abandoned, Expired, PendingVerification.

Transitions will be formalized before challenge feature implementation. Invalid transitions must be rejected.

## XP and rewards

- XP cannot be purchased or transferred.
- Same assignment must not grant XP twice.
- XP amounts by difficulty (PRD defaults): Micro 10, Easy 20, Medium 35, Hard 50, Expert 75, Special up to 100.
- Bonus XP events are capped and ledgered.
- Competitive / online rewards require backend validation.
- Offline XP is provisional until reconciled.

## Levels

Milestone thresholds from PRD (0 / 500 / 1,500 / 4,000 / 9,000 / 18,000 / 50,000 for levels 1 / 5 / 10 / 20 / 35 / 50 / 100). Intermediate levels use a configurable table (not hardcoded in UI).

## Streaks

- Missing a day resets current streak unless streak protection applies.
- Resetting a streak never removes earned XP, levels, or achievements.
- Comeback rewards are allowed.

## Recommendations

Hard filters: age suitability, accessibility, safety, excluded categories.  
Weighted preferences (MVP rule-based): interests 30%, time 20%, ratings 15%, difficulty 15%, objectives 10%, novelty 10%.

## Privacy

- Evidence and profiles private by default.
- Account deletion must remove associated personal data per product/legal requirements.
