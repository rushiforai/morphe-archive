# SongCraft — Spotify Patches (Mornye Downloader)

Spotify patch product inside **Craft — Creative Patches** that embeds a Mornye-powered on-device downloader without running Python, hosting a server, or installing a separate Mornye app.

> **Status:** Integrated into the unified Craft v1.5.0 bundle. Prior builds were reported tested on an Android 15 (API 35) ARM64 emulator and Galaxy A35 (browser sign-in, downloads and local playback); the exact final integration APK's device launch was not recorded at the preparation checkpoint. See [testing](../docs/TESTING.md) and [SongCraft user guide](../docs/SONGCRAFT.md).

## Scope & Target

- Package: `com.spotify.music`
- Target version: `9.2.4.2644` (build `148916300`, ARM64 / universal APK)
- Reference APK SHA-256: `997b1abe9c5f47df677d3d2d8ec05d5333e968fa89f51cc1cddfc03aad7ec82c`
- Official Spotify signer SHA-256: `6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd`
- Spotify's native Premium download controls are left untouched.
- No extension registry or third-party provider is bundled or preconfigured; users supply their own Mornye-compatible `registry.json` URLs or `.mornye-ext` / `.sflx` packages.
- Internal identifiers (`dev.filmcraft.*`, `libfilmcraft_mornye.so`, `com.spotify.music.filmcraftdev`) are preserved intentionally so existing sessions, queues, and side-by-side dev installations keep working.

## Patches

- **`Built-in song downloads via Mornye`** (`default = true`) — Adds SongCraft Mornye to the top of track, album, and playlist menus, replaces the Premium bottom navigation tab with **SongCraft**, replaces native sign-in buttons with browser OAuth (PKCE), and automatically enables Spotify Local Files (`ANDROID_MEDIA_STORE`) once per install with a runtime audio read permission prompt so downloaded tracks play locally inside Spotify.
- **`SongCraft Spotify Dev clone`** (`default = false`) — Renames package to `com.spotify.music.filmcraftdev` and label to `SongCraft Spotify Dev` with isolated manifest authorities and permissions for separate side-by-side installation; this is not an account or data-safety guarantee.

## Architecture

- `native/crates/filmcraft-mornye/` — Thin safe-JNI Rust `cdylib` (`libfilmcraft_mornye.so`, ARM64, API 24+, 16 KB page aligned) linking Mornye's `mornye-core`, `mornye-network`, `mornye-providers`, and `mornye-extensions` crates (QuickJS via `rquickjs`, `rustls` with Android `/apex/com.android.conscrypt/cacerts`, FLAC/ID3/MP4/OGG/WAV taggers, cover embedding, progress and cancellation registries).
- `extensions/spotify/` — Android extension (`extensions/spotify.mpe`) containing `MornyeNative`, `MornyeConfig`, `MornyeModels`, `SpotifyMetadataBridge`, `MornyeDownloadManager`, `MornyeDownloadService`, `MediaStorePublisher`, `MornyeSettingsDialog`, `MornyeVerificationDialog`, `SpotifyAuthBridge`, `SpotifyBrowserAuth`, and `MornyeAppHooks`.
- `patches/src/main/smali/` — Minimal smali bridge classes assembled into `extensions/mornye_bridge.dex`.
- `patches/src/main/kotlin/` — Morphe patches included in the unified root **Craft** Gradle build (`../patches/build.gradle.kts`), which embeds `lib/arm64-v8a/libfilmcraft_mornye.so`, `extensions/spotify.mpe`, and `extensions/mornye_bridge.dex` alongside NeoFilm (`extensions/neofilm.mpe`).

## Build

The unified Craft bundle is built from the repository root. Prerequisites: JDK 21, Android SDK + NDK `30.0.16248370`, Rust toolchain with `aarch64-linux-android` target, and Xcode CLT / `libclang` (or `libclang-dev` on Linux for `rquickjs` bindgen).

```sh
bash spotify/scripts/fetch-mornye.sh   # fetches pinned Mornye commit into gitignored spotify/native/vendor-mornye/
bash spotify/scripts/build-native.sh   # builds 16 KB aligned ARM64 libfilmcraft_mornye.so
./gradlew buildAndroid checkAndroidApi :patches:generatePatchesList --no-daemon
```

Preserved unified bundle: `delivery/<version>/craft-<version>-stable.mpp`.

## Licensing & Notices

See [NOTICE](NOTICE), [root NOTICE](../NOTICE), and [GPL-3.0 license](../LICENSE). Use only authorized installations, trusted extensions and audio you are permitted to download; no Premium entitlements are granted.
