# Tile Merge

A 4x4 slide-and-merge number puzzle for Android. Swipe to move every tile; equal
tiles merge and double. Reach 2048.

Kotlin + Jetpack Compose. No third-party SDKs, no ads, no analytics, no network
access, and no Android permissions at all.

## Status

Built and verified on 18 August 2026:

- 13 unit tests pass (`./gradlew test`)
- Debug APK installs and runs on an Android emulator without crashes or ANRs
- Gameplay verified end-to-end via real swipe input: merging, scoring, colour
  progression up to the 128 tile, and best score persisting across a reinstall
- Release bundle builds with R8 minification: `app-release.aab`, 1.7 MB
- Release APK: 748 KB

## Requirements

- Android Studio (already installed at `C:\Program Files\Android\Android Studio`)
- JDK 21. This machine has it at `C:\Users\rajku\.jdks\openjdk-21.0.1`.
  The system `JAVA_HOME` points at JDK 20, which Gradle 8.14 will reject, so in
  Android Studio set **Settings → Build, Execution, Deployment → Build Tools →
  Gradle → Gradle JDK** to `openjdk-21.0.1`.
- Android SDK platform 36 and build-tools 36.0.0 (already installed)

## Build

From a shell, with JDK 21:

```bash
export JAVA_HOME=/c/Users/rajku/.jdks/openjdk-21.0.1

./gradlew test            # unit tests for the game rules
./gradlew assembleDebug   # debug APK
./gradlew bundleRelease   # release .aab for Play Console
```

Or open the folder in Android Studio and press Run.

## Project layout

```
app/src/main/java/com/rajthota/tilemerge/
  Board.kt          Pure game rules: slide, merge, spawn, win/lose. No Android
                    dependencies, so it is fully unit testable.
  MainActivity.kt   Compose UI: board rendering, swipe gestures, score, overlays.
  Theme.kt          Colour scheme and the per-tile-value palette.

app/src/test/java/com/rajthota/tilemerge/
  BoardTest.kt      13 tests, including a 20,000-move random playthrough that
                    asserts the game always reaches a legal terminal state.

store-listing/      512x512 icon, 1024x500 feature graphic, 3 phone screenshots
PLAY_STORE_CHECKLIST.md   Step-by-step Play Console submission guide
PRIVACY_POLICY.md         Ready to host and link from Console
```

## Design notes

`Board` is an immutable data class. A move returns a new board rather than
mutating, which makes the rules easy to test and makes `rememberSaveable` state
restoration straightforward.

The merge rule that trips up most implementations is that a tile may only merge
once per move: a row of `4 4 4 4` must become `8 8`, not `16`. `mergeLine`
handles this by consuming two entries at a time and never revisiting a merged
result. There is a test for it.

## Before publishing

Change `applicationId` in `app/build.gradle.kts` if you want a different package
name. **It is permanent once uploaded to Play and can never be changed**, so
decide now. Everything else is covered in `PLAY_STORE_CHECKLIST.md`.
