# ChallengeMe — Release Checklist (local MVP)

**Version:** `1.0.0-mvp-local` (`versionCode` 1)  
**Audience:** Internal / local validation builds — **not** a production store release

## Pre-flight

- [ ] UI/UX pack still temporary (Material3 DayNight) — confirm stakeholders accept
- [ ] Confirm local adapters are intentional (auth, challenges, progress, sync)
- [ ] No secrets committed (`google-services.json`, keystores, `secrets.properties`)
- [ ] Review `docs/QUALITY_REVIEW.md`

## Build verification

```bash
./gradlew clean testDebugUnitTest lintDebug assembleDebug assembleRelease
```

Expected: all tasks **BUILD SUCCESSFUL**.

## Manual smoke (device/emulator)

1. Guest continue → onboarding → home daily challenge
2. Accept → start → complete → feedback → XP/streak update on home
3. Discovery assign + mystery reveal
4. Stats / achievements / history / saved / journal
5. Profile: toggle notifications, save prefs, export data, logout
6. Register/login local account; delete account clears local user data
7. Airplane mode: complete a challenge; provisional XP still awards locally

## Signing (store builds later)

- Create upload keystore (never commit)
- Configure `signingConfigs` for release
- Replace placeholder `BASE_URL` with production HTTPS API
- Swap local auth/challenge/progress adapters for backend implementations

## Store listing blockers (deferred)

- Final branding, screenshots, privacy policy URL
- Production Firebase / push / backend sync
- Play App Signing + Data safety form aligned with actual data collection
