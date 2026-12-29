# ChallengeMe — Release Checklist (1.0.0, fully offline)

**Version:** `1.0.0` (`versionCode` 1), `applicationId` `com.challengeme.app`,
minSdk 26, targetSdk 37.

ChallengeMe 1.0.0 ships as a fully offline app: no backend, no Firebase, no
INTERNET permission, no ads/analytics. See `LAUNCH_AUDIT.md` for the full
audit and `docs/PLAY_STORE_LISTING.md` for listing text and Play Console
declarations.

## Build verification

```bash
./gradlew testDebugUnitTest lintDebug assembleRelease bundleRelease
```

`bundleRelease` is signed only when a local `keystore.properties` exists
(see `keystore.properties.example`); never commit it or the keystore.

## Manual smoke (device/emulator)

1. Guest continue → onboarding (allow/deny notifications) → home daily challenge
2. Accept → start → complete → feedback → XP/streak update on home
3. Replace daily challenge; discovery assign + mystery reveal
4. Stats / achievements / history / saved / journal
5. Profile: toggle notifications, save prefs, export data, logout
6. Register/login local account; delete account clears local user data
7. Airplane mode: everything works (the app never uses the network)

## Before Play submission (owner tasks)

- [ ] Create upload keystore, fill `keystore.properties`, build signed AAB,
      enrol in Play App Signing
- [ ] Host `docs/PRIVACY_POLICY.md` at a public URL with contact details
      filled in; paste URL into Play Console
- [ ] 512×512 icon, 1024×500 feature graphic, ≥2 real screenshots
- [ ] Data safety, content rating (target audience 13+), ads = No,
      app access = no special access needed (guest mode)
- [ ] Confirm developer account, payments/tax profile if ever monetising
