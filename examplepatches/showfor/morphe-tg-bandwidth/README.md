# Telegram Bidirectional Bandwidth & Preload Control (`morphe-tg-bandwidth`)

> An independent, minimal, conflict-free **Morphe `.mpp` patch source** for official Telegram Android (`org.telegram.messenger` and `org.telegram.messenger.web`).

<!-- PATCHES_START -->
> **[v1.5.0](https://github.com/showfor/morphe-tg-bandwidth/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Telegram**](PATCHES.md#telegram-orgtelegrammessenger) | 4 | `12.10.1`, `13.4.6` | [`org.telegram.messenger`](https://play.google.com/store/apps/details?id=org.telegram.messenger) |
| 2 | [**Telegram (Direct)**](PATCHES.md#telegram-direct-orgtelegrammessengerweb) | 4 | `13.4.6`, `12.10.1` | [`org.telegram.messenger.web`](https://play.google.com/store/apps/details?id=org.telegram.messenger.web) |
<!-- PATCHES_END -->

## Features (4 Independent Patches)

1. **Bidirectional Bandwidth & Preload Control** (`default: true`)
   - **Saver Mode (default on Cellular 4G/5G)**:
     - Tightens ExoPlayer (`DefaultLoadControl`) buffer ceiling (`5s / 10s / 15s / 30s`) and halts chunk fetching immediately when paused or swiped away.
     - Enforces non-blocking token-bucket rate limiting (`256 KB/s`, `512 KB/s`, `1 MB/s`, `2 MB/s`, or custom) in `FileLoadOperation` with 64 KB chunks and concurrency = 1.
     - Tracks live `FileStreamLoadOperation` read offset to cap pre-download ahead of playhead (`default: 3 MB`).
   - **Default Mode**: Passes straight through Telegram's native download logic.
   - **Boost Mode (default on Wi-Fi / manual one-tap)**: Safely raises chunk size (512 KB) and concurrency (up to 8) inside the same engine — cleanly replaces third-party speed boost patches without Hook collisions.
   - **Fully Configurable Scope**: Choose **Video Streaming Only** or **All Media & Files**, with independent Cellular vs. Wi-Fi rules.
2. **Bandwidth Control Settings Panel** (`default: true`)
   - Non-destructive additive floating button inside **Settings → Data and Storage** (`DataSettingsActivity`), designed to coexist cleanly with other Morphe patch sources.
3. **Video Player Real-Time Speed HUD** (`default: true`)
   - Lightweight translucent pill inside Telegram's video player (`PhotoViewer`) displaying live `KB/s`, buffered seconds, and downloaded MB for the active video. Tap for one-tap switching (`Saver` / `Freeze Preload` / `Default` / `Boost` / `Settings`).
4. **Telegram Coexistence (Change Package Name)** (`default: false`)
   - Optional package rename (`org.telegram.messenger.bw` / `Telegram BW`) updating `AndroidManifest.xml`, `FileProvider` authorities, and custom permissions for non-root side-by-side testing alongside official Telegram.

## Stacking with Other Morphe Patch Sources

This repository is intentionally focused so you can stack it in **Morphe Manager** alongside community patch sources (such as `Doom's Morphe Patches` or `HushTelegram`) while keeping upstream updates cleanly decoupled:
- **Important**: Disable any third-party *Download Speed Boost* patch on the same APK so it does not compete with our `FileLoadOperation` hook (use our built-in **Boost Mode** for Wi-Fi or one-tap full speed instead).

## Local Build & Test

Requires JDK 21 and Android SDK (configured in `local.properties`):

```powershell
# Build .mpp bundle and regenerate patches-list.json
.\gradlew.bat :patches:buildAndroid :patches:generatePatchesList --no-daemon

# Full dev loop: build -> patch -> validate -> install on emulator/device
.\scripts\dev-loop.ps1 -Coexist -Validate -Install
```

Inspect real-time throttling and buffer cutoff logs over ADB:

```powershell
adb logcat -s MorpheTG-BW:V
```
