# YouTube & Spotify Head Unit Patches

Morphe patches for **YouTube** and **YouTube Music** on car head units, used **together with Morphe's own
patches** (add this repository as a second patch source).

## Patches

| Patch | Apps | What it does |
|---|---|---|
| UI density from MyLauncher | YouTube 21.35.448, YouTube Music 9.35.54, Spotify 9.2.0.2053 | The app asks MyLauncher at start-up which screen density to use (Settings › Apps › YouTube / YouTube Music / Spotify display size: System, 200, 213 or 240 dpi) and applies it to all its screens. The rest of the head unit keeps its own density. Without MyLauncher, or set to System, nothing changes. |
| Low memory mode | YouTube Music 9.35.54 | Off by default. Tells YouTube Music the head unit is a low-memory device (its 10 `isLowRamDevice` and 3 memory-class checks), so the image loader keeps smaller caches for album art and thumbnails and more memory stays free for Maps and the system. Album art may look slightly softer. |
| Low memory mode | YouTube 21.35.448 | Off by default. Same as for YouTube Music: YouTube is told the head unit is a low-memory device (every `isLowRamDevice` and memory-class check in its code), so it keeps smaller caches for thumbnails and more memory stays free for Maps and the system. Thumbnails may look slightly softer. |
| Normal heap | YouTube Music 9.35.54 | Experimental, off by default. Switches off YouTube Music's "large heap", so its Java memory is capped at the head unit's normal limit and it frees memory sooner; buffers sized from that limit shrink too. The biggest saving, but YouTube Music may crash with an out-of-memory error if it needs more: try it on your own head unit first. |
| Normal heap | YouTube 21.35.448 | Experimental, off by default. Same as for YouTube Music: switches off YouTube's "large heap" (if its manifest asks for one), so its Java memory is capped at the head unit's normal limit. May crash with an out-of-memory error, especially during long or high-resolution videos: try it on your own head unit first. |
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
