# ChallengeMe — Google Play listing draft (v1.0.0)

Everything below describes only what the 1.0.0 app actually does: a fully
offline, on-device daily-challenge app. Do not add claims about cloud sync,
accounts on a server, social features, or AI personalisation — none exist.

## App name (max 30 chars)

ChallengeMe: Daily Challenges

## Short description (max 80 chars)

One small real-world challenge a day. Earn XP, build streaks, fully offline.

## Full description (max 4000 chars)

One day. One challenge. A better you.

ChallengeMe gives you one small, real-world challenge every day — a
twenty-minute walk, a genuine compliment, five minutes of silence, a
six-word story — and turns showing up into progress you can see.

HOW IT WORKS
• Get a daily challenge matched to your interests, preferred difficulty, and
  the time you actually have (5, 15, 30, or 60 minutes).
• Not feeling it? Replace it — you get up to three replacements a day.
• Complete challenges your way: self-confirmation, a short written
  response, a timer, or a checklist.
• Earn XP for every completion, level up, unlock achievements, and keep
  your streak alive.

EXPLORE MORE
• 49 challenges across eight categories: personal growth, fitness,
  creativity, knowledge, kindness, mindfulness, adventure, and social.
• Discover mode: search and filter the full catalog and take on extra
  challenges whenever you like.
• Mystery challenge: tell the app how much time you have and get a surprise.
• Save challenges for later, review your history, and re-read your notes
  and reflections in your journal.
• Stats show your level, XP, streaks, categories explored, and achievements.

PRIVATE BY DESIGN
ChallengeMe works fully offline. There is no server account, no ads, no
analytics, and no tracking — the app does not even request internet access.
Your progress, notes, and preferences stay on your device. Use it as a guest,
or create an optional local account protected by a password stored only as a
secure hash on your device. Export your data any time, or delete everything
from settings.

Optional daily reminders are created on your device to nudge you toward
today's challenge. Turn them off whenever you like.

Small steps, done daily, add up. Start today.

## Category and tags

- App category: **Lifestyle** (alternative: Health & Fitness — Lifestyle fits
  better because challenges span creativity, kindness, knowledge, and social
  life, not only exercise; the app makes no health claims).
- Tags: habits, daily challenge, self-improvement, streaks, journal.

## Content rating questionnaire (IARC) — expected answers

- Violence, sexual content, profanity, gambling, drugs/alcohol references:
  **No** to all. Challenge text is wholesome and includes safety notes.
- User-generated content shared with others: **No** (notes/journal are
  private on-device; there is no sharing feed. The export button uses the
  system share sheet only at the user's explicit action).
- Users can interact/communicate: **No**.
- Shares user location: **No**.
- Digital purchases: **No**.
- Expected rating: **Everyone / PEGI 3** (final rating is assigned by IARC).
- Target audience: set **13+** (onboarding offers a 13–17 age group). Do
  not include under-13 age groups, which would trigger Families policy.

## Data safety form — answers for 1.0.0

- Does your app collect or share any of the required user data types?
  **No.** The app has no INTERNET permission, no backend, no analytics or
  ads SDKs. Email/display name/password hash, preferences, notes, and
  progress are stored only on-device and never transmitted; data that never
  leaves the device is not "collected" under Play's definition.
- Is all user data encrypted in transit? **Not applicable** (no transmission).
- Do you provide a way for users to request data deletion? **Yes** —
  in-app: Profile and settings → Delete account (deletes all local data);
  uninstalling also deletes everything. No web deletion URL is needed
  because there is no server account.
- Privacy policy URL: **required** — host `docs/PRIVACY_POLICY.md` publicly
  and link it (see the note at the top of that file).

## Store assets still needed (cannot be generated from code alone)

- App icon 512×512 PNG: export from the adaptive icon
  (`res/drawable/ic_launcher_foreground.xml` on `ic_launcher_background.xml`,
  violet #4C1D95/#5B21B6 with amber check). Render at 512×512 with no
  transparency corners beyond Play's masking.
- Feature graphic 1024×500.
- At least 2 phone screenshots (home daily challenge, challenge detail,
  stats/achievements, journal). Take from a real device/emulator running the
  release build; do not mock up features that do not exist.
- Optional promo video: skip for v1.

## Release notes (v1.0.0)

First release. One daily real-world challenge matched to your time and
interests, XP, levels, streaks, achievements, discovery and mystery modes,
journal, and optional on-device reminders — fully offline, no account
required.

## Play Console declarations checklist

- [ ] Privacy policy URL (hosted, contact email filled in)
- [ ] Data safety form as above
- [ ] Content rating questionnaire as above; target audience 13+
- [ ] Ads declaration: **No ads**
- [ ] App access: **All functionality available without special access**
      (guest mode needs no credentials; reviewers can use everything)
- [ ] Government/financial/health declarations: none apply; do not claim
      health benefits in the listing
- [ ] Upload signed AAB (`bundleRelease` with `keystore.properties`) and
      enrol in Play App Signing
