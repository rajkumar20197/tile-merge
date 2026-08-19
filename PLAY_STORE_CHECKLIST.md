# Google Play submission checklist for Twoxel

Your account has the closed-testing requirement **active**, so the goal of this
document is to get a release into closed testing as fast as possible, because
the 14-day clock is the real bottleneck.

## 0. Your situation, confirmed in Play Console

- Personal developer account with the testing requirement active.
- **0 testers currently opted in.**
- Closed testing is locked until the "Finish setting up your app" declarations
  are complete.

Order of operations that matters: the 14-day clock starts only once your closed
testing release is **approved** *and* at least 12 testers are opted in. It then
runs on wall-clock time. So publish the closed test early and do the polishing
while the clock runs.

## 1. Do these two things first, today

**Recruit 12+ testers.** This is almost always the slow part and you are at
zero. Aim for 15 so a dropout does not reset you. Testers must opt in via your
closed-test link and stay opted in; if someone opts out and rejoins, their 14
days restart from scratch.

**Complete "Finish setting up your app"** to unlock the closed track. Answers
below.

## 2. App content declarations

| Declaration | Answer |
| --- | --- |
| App access | All functionality available, no login required |
| Ads | No, the app contains no ads |
| Content rating | Game → Puzzle, every question **No**. Result: Everyone / PEGI 3 |
| Target audience | **13+. Do not select any under-13 age group** |
| Data safety | No data collected, no data shared |
| News app | No |
| Health / COVID-19 tracing | No |
| Government app | No |
| Financial features | None |
| Privacy policy URL | See section 4 |

**Why 13+ and not younger.** Declaring an under-13 audience puts the app into
Google Play's Families policy, which triggers a much stricter review: COPPA and
GDPR-K compliance, ad SDK restrictions, no precise location, no device
identifiers, and extra content review. Google also checks your listing assets
against the declared audience. Twoxel is perfectly playable by kids, but it is
presented as a general puzzle game, which keeps you out of that programme while
reaching the same players.

## 3. Data safety form

Google cross-references this section against what the code actually does, and
mismatches are a top rejection cause. For Twoxel:

- **Does your app collect or share any of the required user data types?** → **No**
- **Encrypted in transit?** → N/A
- **Way to request data deletion?** → N/A

This is verifiable. Confirmed against the built release APK with `aapt2 dump
badging`:

- **No `android.permission.INTERNET`.** The app has no network capability, so it
  physically cannot transmit anything.
- No analytics, ad, or crash-reporting SDKs.
- The only stored value is the best score, one integer in local
  `SharedPreferences`.

One honest detail: the built manifest does contain a single entry,
`com.rajthota.twoxel.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. That is a
self-defined, signature-level permission injected automatically by the AndroidX
libraries for internal broadcast safety. It grants no access to user data or
hardware, is never shown to the user, and requires no Data Safety disclosure.
Every AndroidX app has it. Nothing to declare, but now you know what it is if a
reviewer or a scanner ever mentions it.

## 4. Privacy policy

Required for every app, even one that collects nothing. **Live and verified:**

```
https://github.com/rajkumar20197/twoxel/blob/main/PRIVACY_POLICY.md
```

A privacy policy URL that 404s or sits behind a login is one of the most common
hidden rejection causes. If you rename the repo, make it private, or rename the
file, update this URL in Console too.

## 5. Create your upload key

Do this once and never lose the file.

```bash
keytool -genkeypair -v -keystore upload-keystore.jks \
  -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```

Keep the keystore **outside** this folder and back it up. Then create
`keystore.properties` in the project root:

```properties
storeFile=C:/Users/rajku/keys/upload-keystore.jks
storePassword=...
keyAlias=upload
keyPassword=...
```

`app/build.gradle.kts` detects that file and signs release builds automatically.
Then:

```bash
./gradlew bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

Accept **Play App Signing** when Console offers it. Google then holds the real
signing key and your upload key only authorises uploads.

## 6. Store listing copy

**App name (max 30 chars)**
```
Twoxel
```

**Short description (max 80 chars)**
```
Slide the tiles, merge matching numbers, and double your way to a high score.
```

**Full description**
```
Twoxel is a clean, calm number puzzle you can play anywhere.

Swipe in any direction to slide every tile on the board at once. When two tiles
showing the same number touch, they merge into a single tile worth double. Two
2s become a 4, two 4s become an 8, and the colours climb from cool slate blues
through teal and mint into violet as your numbers grow.

Every move drops a new tile onto the board, so space runs out fast and you have
to think a few moves ahead to keep room to manoeuvre. Reaching the 2048 tile is
the classic goal, and you can keep going afterwards to push your score higher.

Made a bad swipe? One-step undo has you covered, so a single slip does not throw
away a good run.

FEATURES

- One-thumb controls: just swipe
- One-step undo for misfires
- Score and personal best tracked automatically, saved between sessions
- Completely offline, no internet connection needed
- No ads, ever
- No accounts, no sign-up, no permissions requested
- Tiny download and light on battery

PRIVACY

Twoxel collects no personal data. It has no internet access, so nothing can
leave your device. Your best score is stored only in the app's own local storage
on your phone.

Easy to learn in ten seconds, hard to put down. Good for a commute, a coffee
break, or winding down at the end of the day.
```

**Category:** Games → Puzzle
**Tags:** puzzle, casual, brain games
**Contact email:** your email
**Privacy policy URL:** section 4

**Deliberate omission:** "2048" does not appear in the app name, short
description, or tags, and appears exactly once in the full description as a
factual statement of the win condition. *Threes!* was once pulled from Google
Play for using "2048" as a keyword, so the term is treated carefully here rather
than used for search traffic.

## 7. Graphic assets, all in `store-listing/`

| Asset | Requirement | File |
| --- | --- | --- |
| App icon | 512x512 PNG, 32-bit | `icon-512.png` |
| Feature graphic | 1024x500 | `feature-graphic-1024x500.png` |
| Phone screenshots | 2-8, min 320px, max 3840px | `screenshots-phone/*.png`, 1280x2856 real captures |

Console may also request 7-inch and 10-inch tablet screenshots if tablet form
factors are enabled. Supply them or deselect tablets in the release's device
targeting.

## 8. Submission order

1. Complete every **App content** declaration, section 2. Console will not
   unlock the closed track until all are green.
2. Fill in the **store listing**, section 6, and upload assets, section 7.
3. Create your upload key, section 5, and build the signed `.aab`.
4. Create a **Closed testing** release, upload the `.aab`, build a tester list.
5. Send the opt-in link to 15 people. Confirm at least 12 show as opted in.
6. Wait for review approval, then wait out the 14 days.
7. **Apply for production access** on the Dashboard, then promote to Production.

## 9. Technical requirements, already satisfied

| Requirement | Status |
| --- | --- |
| `targetSdk` 36, mandatory for new apps from 31 Aug 2026 | done, verified in the built APK |
| Android App Bundle rather than APK | done, 1.7 MB |
| Edge-to-edge, enforced on Android 16 | done, `enableEdgeToEdge` + `safeDrawingPadding` |
| 64-bit support | done, no native code |
| No crashes or ANRs in the core flow | verified on emulator, 13 unit tests green |
| Adaptive icon with monochrome layer | done |
| R8 minification | done |
| Original name, cleared against Play | done, see section 10 |
| Original visual design | done, see section 10 |

## 10. Why this should clear Repetitive Content review

Google does not allow apps that "merely provide the same experience as other
apps already on Google Play." The genre is crowded, which is fine on its own;
what draws rejections is being a low-effort duplicate of a specific known app.
Twoxel addresses that directly:

- **Name cleared against Google Play before release.** No app named Twoxel
  exists on the store. Rejected during the search: Tile Merge, Merge Tiles,
  Doubles, Doublo, Doublets, Twofold, Twinfold, Binaro, all live listings.
- **Original palette.** The tile ramp, board, and background were designed for
  this app. This matters legally as well as for policy: in *Tetris Holding v.
  Xio Interactive*, mechanics were held to be free to copy but the defendant
  lost for copying the colour, shading, borders, and overall look and feel.
  Mechanics are ideas; their visual expression is protected.
- **Features beyond the genre baseline.** One-step undo, luminance-derived tile
  ink so text contrast is always correct, and full state restoration across
  rotation and process death.
- **No ads, no SDKs, no tracking, no network.** Nothing resembling a
  made-for-ads shell, which is what the spam policy chiefly targets.

On copyright generally: game rules and mechanics are not copyrightable. The
genre's own lineage is *Threes!* to *1024!* to *2048*, and 2048 was released
under the MIT license by an author who welcomes spinoffs. All code here is
original.

## Sources

- [App testing requirements for new personal developer accounts](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
- [Google Play Families Policies](https://support.google.com/googleplay/android-developer/answer/9893335?hl=en)
- [Manage target audience and app content settings](https://support.google.com/googleplay/android-developer/answer/9867159?hl=en)
- [Spam and minimum functionality policy](https://play.google.com/about/spam-min-functionality/spam/made-for-ads/)
- [Intellectual Property](https://support.google.com/googleplay/android-developer/answer/9888072?hl=en)
