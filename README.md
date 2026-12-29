# ChallengeMe

One day. One challenge. A better you.

ChallengeMe is an Android app that gives you one small real-world challenge a
day, matched to your interests, preferred difficulty, and available time.
Completing challenges earns XP, levels, streaks, and achievements. It also
includes discovery and mystery modes, saved challenges, history, a journal of
your notes and reflections, stats, and optional on-device daily reminders.

**ChallengeMe 1.0.0 is fully offline.** There is no backend, no server
account, no ads, and no analytics; the app does not request the INTERNET
permission. Guest use needs no account. The optional local account (display
name, email, salted PBKDF2 password hash) and all progress live only in the
app's private storage on the device, can be exported from settings, and can
be permanently deleted in-app.

## Tech

- Kotlin, single-activity + Navigation Component, ViewBinding, Material 3
- Hilt, Room, DataStore Preferences, WorkManager (local reminders)
- `applicationId` `com.challengeme.app`, minSdk 26, targetSdk 37
- Unit tests under `app/src/test`

## Build

Requires JDK 17 and the Android SDK (platform 37).

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

## Release build

Release signing is read from a gitignored `keystore.properties` in the
project root — see `keystore.properties.example`. Without it, release builds
are unsigned and cannot be uploaded to Play.

```bash
./gradlew bundleRelease   # signed AAB for Play, once keystore.properties exists
```

See `LAUNCH_AUDIT.md` for the launch audit, `docs/PRIVACY_POLICY.md` for the
privacy policy text, and `docs/PLAY_STORE_LISTING.md` for the store listing
draft and Play Console declarations.
