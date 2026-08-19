# Twoxel

A 4x4 slide-and-merge number puzzle for Android. Swipe to move every tile at
once; tiles showing the same number merge and double.

Kotlin and Jetpack Compose. No third-party SDKs, no ads, no analytics, no
network access, and no permissions that require disclosure.

## Status

Built and verified on 18 August 2026:

- 13 unit tests pass (`./gradlew test`)
- Installs and runs on an Android emulator, no crashes, no ANR attributed to the app
- Gameplay verified with real swipe input: merging, scoring, the full colour
  ramp through the 128 tile, and best score persisting across a reinstall
- Undo verified by driving the UI: board reverts to the exact pre-move state and
  the button correctly disables afterwards, enforcing one level of undo
- Release bundle builds with R8: `app-release.aab`, 1.7 MB. Release APK 748 KB
- `targetSdk` 36 confirmed in the built artifact via `aapt2 dump badging`

## Requirements

- Android Studio, installed at `C:\Program Files\Android\Android Studio`
- **JDK 21**, at `C:\Users\rajku\.jdks\openjdk-21.0.1`. The system `JAVA_HOME`
  points at JDK 20, which Gradle 8.14 rejects, so in Android Studio set
  **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**
  to `openjdk-21.0.1`.
- Android SDK platform 36 and build-tools 36.0.0

## Build

```bash
export JAVA_HOME=/c/Users/rajku/.jdks/openjdk-21.0.1

./gradlew test            # unit tests for the game rules
./gradlew assembleDebug   # debug APK
./gradlew bundleRelease   # release .aab for Play Console
```

Or open the folder in Android Studio and press Run.

## Project layout

```
app/src/main/java/com/rajthota/twoxel/
  Board.kt          Pure game rules: slide, merge, spawn, win and lose checks.
                    No Android dependencies, so it is fully unit testable.
  MainActivity.kt   Compose UI: board, swipe gestures, score, undo, overlays.
  Theme.kt          Dark colour scheme and the per-tile-value palette.

app/src/test/java/com/rajthota/twoxel/
  BoardTest.kt      13 tests, including a 20,000-move random playthrough that
                    asserts the game always reaches a legal terminal state.

store-listing/      512x512 icon, 1024x500 feature graphic, 3 phone screenshots
PLAY_STORE_CHECKLIST.md   Submission guide with every Console answer filled in
PRIVACY_POLICY.md         Hosted and linked from Console
```

## Design notes

`Board` is an immutable data class; a move returns a new board rather than
mutating one. That makes the rules trivial to test, makes `rememberSaveable`
restoration straightforward, and makes undo a one-line matter of keeping the
previous value.

The merge rule that trips up most implementations is that a tile may only merge
once per move: a row of `4 4 4 4` must become `8 8`, not `16`. `mergeLine`
handles this by consuming two entries at a time and never revisiting a merged
result. There is a test for exactly that, and for the adjacent case where the
far pair must not chain into the near pair.

Tile text colour is derived from the measured luminance of each tile colour
rather than a hand-maintained list, so adding a colour to the ramp can never
leave unreadable text behind.

## On permissions

The manifest declares none. The built artifact contains exactly one entry,
`com.rajthota.twoxel.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, injected
automatically by AndroidX for internal broadcast safety. It is signature-level,
grants no access to user data or hardware, is never shown to the user, and needs
no Data Safety disclosure. Critically there is **no `INTERNET` permission**, so
the app cannot transmit anything. That is what makes the "no data collected"
declaration verifiable rather than merely asserted.

## Before publishing

`applicationId` is `com.rajthota.twoxel`. **It is permanent once uploaded to Play
and can never be changed**, so change it now if you want something different.
Everything else is covered in `PLAY_STORE_CHECKLIST.md`.
