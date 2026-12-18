# YouTube & Spotify Head Unit Patches

Morphe patches for **YouTube** and **YouTube Music** on car head units, used **together with Morphe's own
patches** (add this repository as a second patch source).

## Patches

| Patch | Apps | What it does |
|---|---|---|
| UI density from MyLauncher | YouTube 21.35.448, YouTube Music 9.35.54, Spotify 9.2.0.2053 | The app asks MyLauncher at start-up which screen density to use (Settings › Apps › YouTube / YouTube Music / Spotify display size: System, 200, 213 or 240 dpi) and applies it to all its screens. The rest of the head unit keeps its own density. Without MyLauncher, or set to System, nothing changes. |
| Disable Canvas | Spotify 9.2.0.2053 | Turns off Canvas (the looping videos that replace the cover art) for good, whatever the server or the app's own setting says. Saves CPU on head units and keeps the cover art steady. Found by Spotify's Canvas flag names, not its obfuscated code, so it should survive most updates. |

Changing the size in MyLauncher closes the app; it opens with the new size. Needs MyLauncher 3.32 or newer (4.21 or newer for Spotify).

**Spotify:** these patches change only the screen density and Canvas. Spotify may refuse to log in on a re-signed app; sign in with email. If it still refuses, a signature-spoof patch is needed.

## Build

1. Add a repository secret `PACKAGES_TOKEN`: a GitHub classic personal access token with `read:packages`
   (Morphe's Gradle plugin and libraries are on GitHub Packages).
2. Actions › **Build patch bundle** › Run workflow, with a version higher than the last one (first: `0.1.0`).
3. In Morphe, add `https://github.com/otonieru/youtube-headunit-patches` as a remote patch source.

Local build: set `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties`, then `./gradlew buildAndroid`.

## How it works

`extensions/headunit` (`UiDensity.java`) runs inside the app. The patch (`patches/.../headunit/UiDensityPatch.kt`)
hooks `attachBaseContext` of the app's `Application` and of every activity root (the app's classes that extend the
framework's activity classes directly), so it needs no fingerprints of YouTube's own code. The density comes from
MyLauncher's content provider `content://com.mylauncher.uidensity` (method `density`, argument the app's package
name, result `dpi`), which only answers each app about itself.
