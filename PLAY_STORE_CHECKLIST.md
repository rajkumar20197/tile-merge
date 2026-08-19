# Google Play submission checklist for Tile Merge

Everything below is ordered the way Play Console asks for it. The app itself is
already compliant; most of the remaining work is form-filling.

## 0. The one thing that decides your timeline

If you register a **personal** developer account, Google requires a closed test
with **at least 12 testers opted in continuously for 14 days** before you can
apply for production access. The 14-day clock only starts once your closed-test
release is approved *and* 12 testers have opted in.

If you register as an **organization** (with a real legal business entity, D-U-N-S
number etc.), you are **exempt** from that requirement entirely.

So: personal account = budget roughly 3 weeks. Organization account = days.
This applies to accounts created after 13 November 2023.

Registration fee is a one-time $25 either way.

## 1. Technical requirements (already done in this project)

| Requirement | Status |
| --- | --- |
| `targetSdk` 36 (Android 16) - mandatory for new apps from 31 Aug 2026 | done |
| `compileSdk` 36 | done |
| Android App Bundle (`.aab`), not APK | done, `bundleRelease` |
| Edge-to-edge handled (enforced on Android 16) | done, `enableEdgeToEdge` + `safeDrawingPadding` |
| 64-bit support | done, no native code |
| No crashes / ANRs in the core flow | verified on emulator, 13 unit tests green |
| Adaptive launcher icon incl. monochrome layer | done |
| Minified release build | done, R8 enabled |

## 2. Create your upload key (do this once, then never lose the file)

```bash
keytool -genkeypair -v -keystore upload-keystore.jks \
  -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```

Put the keystore **outside** this folder (it is gitignored, but keep a backup in
your password manager or cloud drive). Then create `keystore.properties` in the
project root:

```properties
storeFile=C:/Users/rajku/keys/upload-keystore.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

`app/build.gradle.kts` picks that file up automatically and signs release builds.
Then run:

```bash
./gradlew bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

Enable **Play App Signing** when prompted in Console (it is the default). Google
then holds the real app signing key, and your upload key is only for uploads.

## 3. Target audience - this is where most simple apps go wrong

**Set the target age to 13+ or 18+, and do not select any under-13 age group.**

Selecting an under-13 audience puts the app into Google Play's **Families
policy**, which adds a much stricter review: COPPA/GDPR-K compliance, ads SDK
restrictions, no precise location, no device identifiers, extra content review,
and a separate policy team. That is the single biggest avoidable source of
rejections and delays.

Google also checks your *listing assets* against your declared audience. If your
screenshots or graphics look aimed at young children (cartoon mascots, childlike
characters) while you declared 13+, they will ask you to change them. The assets
in `store-listing/` are deliberately neutral and adult-readable.

Tile Merge is perfectly playable by kids, but it is marketed as a general puzzle
game for everyone 13+. That keeps you out of Families policy while still
reaching the same players.

## 4. Content rating questionnaire (IARC)

Category: **Game - Puzzle**. Every question answers **No**: no violence, no
sexuality, no profanity, no drugs, no gambling, no user-generated content, no
data sharing, no location sharing. Result will be **Everyone / PEGI 3**.

## 5. Data safety form

This is the section Google cross-references against your actual code, and
mismatches are one of the top rejection causes. Tile Merge makes it trivial:

- **Does your app collect or share any of the required user data types?** → **No**
- **Is all of the user data collected by your app encrypted in transit?** → N/A
- **Do you provide a way for users to request that their data is deleted?** → N/A

Why this is truthful and verifiable: the manifest declares **zero permissions**,
including no `INTERNET` permission, so the app physically cannot transmit
anything. There are no analytics, ad, or crash-reporting SDKs. The only stored
value is the best score, a single integer in local `SharedPreferences`.

## 6. Privacy policy

Required for every app, even one that collects nothing.

**This is already hosted and verified working. Paste this URL into Console:**

```
https://github.com/rajkumar20197/tile-merge/blob/main/PRIVACY_POLICY.md
```

It renders as a readable page and needs no login. Confirmed HTTP 200 on
18 August 2026.

A **broken or unreachable privacy policy URL is one of the most common hidden
rejection reasons**, so if you ever rename the repo, make it private, or rename
the file, update this URL in Console too. Re-check it in a private browser
window before each submission.

## 7. App content declarations

| Declaration | Answer |
| --- | --- |
| Ads - does your app contain ads? | **No** |
| App access - is any part behind a login? | **No, all functionality available** |
| Content rating | Puzzle game, all No (see above) |
| Target audience | 13+ (see above) |
| News app | No |
| COVID-19 contact tracing | No |
| Data safety | No data collected or shared |
| Government app | No |
| Financial features | None |
| Health apps | No |

## 8. Store listing copy

**App name (max 30 chars)**
```
Tile Merge - Number Puzzle
```

**Short description (max 80 chars)**
```
Swipe to slide and merge numbered tiles. Reach 2048 in this calm offline puzzle.
```

**Full description (max 4000 chars)**
```
Tile Merge is a clean, relaxing number puzzle you can play anywhere.

Swipe in any direction to slide every tile on the 4x4 board. When two tiles
showing the same number touch, they merge into one tile with double the value.
Two 2s become a 4, two 4s become an 8, and so on. Every move adds a new tile, so
the board keeps filling up and you have to plan ahead to keep space free.

Your goal is to build a 2048 tile. Reaching it is genuinely satisfying, and once
you do you can keep playing to push your score even higher.

FEATURES

- Simple one-thumb controls: just swipe
- Classic 4x4 grid with smooth, readable tiles
- Score and personal best tracked automatically
- Your best score is saved between sessions
- Completely offline - no internet connection needed
- No ads, ever
- No accounts, no sign-up, no permissions requested
- Tiny download and light on battery

PRIVACY

Tile Merge does not collect any personal data. It requests no permissions at
all, and it has no internet access, so nothing can leave your device. Your best
score is stored only in the app's own local storage on your phone.

Easy to learn in ten seconds, hard to master. Good for a quick break, a commute,
or winding down at the end of the day.
```

**Category:** Games → Puzzle
**Tags:** puzzle, casual, brain games
**Contact email:** your email
**Privacy policy URL:** the URL from step 6

## 9. Graphic assets (all in `store-listing/`)

| Asset | Requirement | File |
| --- | --- | --- |
| App icon | 512x512 PNG, 32-bit | `icon-512.png` |
| Feature graphic | 1024x500 PNG/JPG | `feature-graphic-1024x500.png` |
| Phone screenshots | 2-8, min 320px, max 3840px | `screenshots-phone/*.png` (1280x2856, real captures) |

Play may also ask for 7-inch and 10-inch tablet screenshots if you leave tablet
form factors enabled. Either supply them or deselect tablets in the release's
device targeting.

## 10. Submission order

1. Register the developer account, pay $25.
2. Create the app in Console. Name, default language, "Game", free.
3. Complete **App content** - every declaration in section 7. Console will not
   let you release until all of them are green.
4. Fill in the **store listing** (section 8) and upload assets (section 9).
5. Create a **Closed testing** release, upload the `.aab`, add your 12+ testers
   by email to a tester list.
6. Wait for review, then wait out the 14 days with testers opted in.
7. **Apply for production access** on the Dashboard, then promote the release to
   Production.

## 11. Things that most often cause a rejection

- Privacy policy URL that 404s or is behind a login.
- Data safety form that does not match what the code does. Not a risk here, but
  it becomes one the moment you add an ad SDK or analytics.
- Declaring a child audience without meeting Families policy.
- Crashes on first launch. Test on at least one real device, not just the emulator.
- A store listing that looks like an existing popular app (name, icon, or
  screenshots). "Tile Merge" is deliberately not named after any existing title.
- Blank or placeholder store listing fields.

## Sources

- [App testing requirements for new personal developer accounts](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Target API level requirements for Google Play apps](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
- [Meet Google Play's target API level requirement](https://developer.android.com/google/play/requirements/target-sdk)
- [Google Play Families Policies](https://support.google.com/googleplay/android-developer/answer/9893335?hl=en)
- [Manage target audience and app content settings](https://support.google.com/googleplay/android-developer/answer/9867159?hl=en)
