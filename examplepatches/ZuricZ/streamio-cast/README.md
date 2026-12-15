# Stremio Cast patches for Morphe

Morphe patches that restore Chromecast casting in Stremio for Android phones
(`com.stremio.one` 2.7.0). Casting existed in Stremio 1.x and was never rebuilt in the 2.x rewrite.

**Status:** in development. No patches are published yet. See [CLAUDE.md](CLAUDE.md) for the
findings, the patch design and the order of work.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/ZuricZ/streamio-cast

<a href="https://morphe.software/add-source?github=ZuricZ/streamio-cast">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/ZuricZ/streamio-cast/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Stremio**](PATCHES.md#stremio-comstremioone) | 1 | `2.7.0` | [`com.stremio.one`](https://play.google.com/store/apps/details?id=com.stremio.one) |
<!-- PATCHES_END -->

## Repository layout

- `patches/`: the patches (Kotlin, Morphe patcher API). Target app in `patches/.../shared/Constants.kt`.
- `extensions/extension/`: code merged into the patched app (the Cast hook and `CastActivity` go here).
- `receiver-test/`: throwaway sender app to test the Cast receiver ID (step 1). Not part of the patches.
- `testing/stremio-stand-in/`: a small R8-minified app whose external player contract builds the same
  intent as Stremio 2.7.0, with an in-app player on libVLC and mpv stubs (backed by a VideoView, with
  the libraries' native method names and R8 keeping only those), to test the patch without Stremio. Package `com.stremio.one.standin`, so it
  installs next to Stremio.
- `scripts/extract_library_values.py` (run with the mediarouter, cast-framework, cast, base and basement AARs): regenerates `patches/src/main/resources/stremio/cast/library-values.xml`
  from the library AARs after a library update.

## Development

Requires a JDK (17 or newer) and the Android SDK (`ANDROID_HOME`). Build the patches file with

```
./gradlew buildAndroid
```

The output is `patches/build/libs/patches-*.mpp`. Apply it with Morphe Desktop or Morphe Manager.

To patch an APK or an APKMirror bundle directly and verify the DEX files with the SDK tools:

```
./gradlew :patches:patchApk -PpatchApkInput=/abs/path/stremio.apkm -PpatchApkOutput=/abs/path/out-unsigned.apk
apksigner sign --ks <keystore> --out stremio-cast.apk /abs/path/out-unsigned.apk
```

Unit tests: `./gradlew :extensions:extension:testDebugUnitTest`.

### How the patch works

1. The bytecode hook finds Stremio's external player contract by its strings (`return_result`,
   `startfrom`, `position`, `video/*`) and passes every intent it returns through `CastHook.wrap`.
   The external player intent becomes an intent for `CastActivity`; others are left alone.
2. A cast button in Stremio's player control bar, after its external player button. Stremio draws
   those icons with one composable (`jn.c` in 2.7.0); `ControlBarButtonHook` finds the call that
   draws the external player icon (by its drawable id and the function's shape) and adds
   `CastButton.compose(composer)` after it, which draws one more icon with the same function: the
   patch's `streamiocast_cast` drawable, with `CastClick` as onClick (the patch gives `CastClick` the
   app's `Function0` type). So the button looks, hides and lays out like Stremio's own and covers
   nothing. The stream, position and subtitle come from `StremioPlayerHooks`, which finds Stremio's
   player interface (its ExoPlayer, libVLC, mpv and YouTube engines implement it) by the track class's
   `Track(type=…)` string and its signatures, and hooks load, track selection, the subtitle list,
   subtitle delay, stop and release. A tap pauses the player and opens `CastActivity` at its
   position, with the addon subtitle it shows (embedded ones cannot be cast). Closing it moves the
   player to where casting stopped, and plays on if casting stopped.
3. `CastActivity` shows a device picker (framework dialog, MediaRouter routes for the receiver),
   starts the Cast session, rewrites `127.0.0.1` to the phone's Wi-Fi address, loads the stream at the
   start position, stays open as a remote control laid out like Stremio's player (back, title, cast
   icon; skip back/forward by 10 s, play/pause; seek bar; Stremio's icons and font) and returns the
   position to Stremio. "Play on this
   phone" opens the external player Stremio would have opened. A subtitle goes through the phone's
   Stremio server (`/subtitles.vtt?from=…`, which converts it and sends CORS headers): to Stremio's
   receiver as a message after the load, to Google's as a text track. If Stremio's receiver does not start
   or cannot play, it retries once with Google's Default Media Receiver, for that cast. When the
   device reports that it does not know Stremio's receiver, the default one is remembered; a "Use
   Stremio's receiver again" button undoes that.
4. Morphe drops an extension class when the app has one of the same name, and the app's copy is
   shrunk by R8. So the extension build gives the bundled libraries' classes their own names
   (`IconCompat` becomes `IconCompat$$sc`, same package). It keeps the names of what is found by
   name or cannot collide: Cast, R and platform classes, classes named in library manifests or looked
   up by name, classes with native methods, `android.support` Parcelables, and the types in their
   APIs. `extensions/extension/build/morphe/relocation.txt` lists them with the reason. The
   libraries' `META-INF/services` files are renamed the same way and added to the APK. For kept
   classes that the app also has, `SharedClasses` adds missing members when the app's copy is the
   extension's copy minus members (same flags and code), and logs the rest.
5. Morphe merges extension code but not library resources. The resource patch adds the manifest
   entries and the value resources of the Cast and MediaRouter libraries. The library R classes come with
   the extension, so their ids are wrong in Stremio; `LibraryResources.remap` sets them to Stremio's ids
   by name at runtime, before any Cast code runs. Library UI (layouts, drawables, styles) is not used.

Based on [morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template). Release
workflow notes from the template:

- Make changes on the `dev` branch and use semantic commits (`feat:`, `fix:`, `chore:`).
  `feat:` and `fix:` create pre-releases; merge `dev` into `main` (merge, not squash) for a stable release.
- Releases are created only by `.github/workflows/release.yml`. Do not edit generated files
  (`patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`) by hand.
- In the GitHub repo settings, enable Settings > Actions > General > "Allow GitHub Actions to create and approve pull requests".
