# ChallengeMe — UI/UX Requirements

**Status:** PROPOSED — not approved  
**Last updated:** 2026-12-07

## Purpose

Capture UI/UX requirements once the final design pack is approved. Until then, Android Phase 1 uses only a temporary Material3 DayNight theme and a minimal navigation host.

## Constraints (approved engineering)

- Native Android XML layouts only
- Jetpack Compose is prohibited
- Do not finalize colors, typography, bottom navigation, drawer, illustrations, branding, or animations in Phase 1
- Navigation information architecture is deferred until UI/UX approval

## Temporary Phase 1 UI

| Item | Approach |
| --- | --- |
| Theme | `Theme.Material3.DayNight.NoActionBar` (stock temporary) |
| Host | Single `MainActivity` + `NavHostFragment` |
| Destination | Temporary foundation placeholder fragment |
| Bottom nav / drawer | Not implemented |

## Open decisions

- Primary navigation pattern (bottom nav vs other)
- Brand palette and typography
- Challenge card and mystery reveal interactions
- Empty / loading / error visual patterns
- Motion and celebration language

## Next step

Replace this document with approved design-system and screen specifications when the UI/UX pack is delivered.
