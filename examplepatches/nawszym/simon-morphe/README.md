<img src="patches-bundle.png" alt="Simon - Android TV - Morphe Patches icon" width="96">

# Simon - Android TV - Morphe Patches

**One Morphe bundle for KICK TV and Twitch TV · version 1.1**

[![Morphe](https://img.shields.io/badge/Morphe-patch%20bundle-9146FF)](https://morphe.software/)
[![KICK](https://img.shields.io/badge/KICK-1.9.0-53FC18)](https://kick.com/)
[![Twitch](https://img.shields.io/badge/Twitch-13.0.0.2-9146FF)](https://www.twitch.tv/)
[![License](https://img.shields.io/badge/license-GPLv3-blue)](LICENSE)

[Project rules](AGENTS.md) · [Changelog](CHANGELOG.md) · [Source](https://github.com/nawszym/simon-morphe)

---

## What this project is

A single `.mpp` bundle that adds a shared set of tweaks to two Android TV apps:
**KICK: Live Streaming** and **Twitch (Android TV)**. Morphe Manager shows only
the patches that belong to the app you selected.

All patches are enabled by default. Every tweak can be turned off in
**Simon's Patch Settings**, a native dialog built from plain Android views. It
uses the same layout in both apps; the only difference is the accent colour —
KICK green on KICK, Twitch purple on Twitch.

No root access is needed. The patches modify the APK at patch time, and the
settings are stored in the app's own preferences.

## Supported apps

| App | Package | Version | versionCode | Tile colour |
| --- | --- | --- | --- | --- |
| KICK: Live Streaming | `com.kick.mobile` | 1.9.0 | 208 | `#53FC18` |
| Twitch (Android TV) | `tv.twitch.android.app` | 13.0.0.2 | 1100000018 | `#9146FF` |

The two `.apkm` inputs used for testing must match these versions. A newer
build needs fresh fingerprints before it can be patched.

## Patches

### KICK TV

| Category | Patch | What it does |
| --- | --- | --- |
| Base | Simon's Patch Settings | Adds the accent-coloured settings dialog required by every KICK patch. |
| Chat & Appearance | EMOTES | 7TV, BTTV, FFZ and KICK image emotes, with Native or Twitch-like size. |
| Chat & Appearance | CHAT SIZE | Native, Twitch-like (about a quarter of the screen) or Big; resizing stays on. |
| Chat & Appearance | CHAT TEXT SIZE | Native or Twitch-like: 15 sp text, 20 sp line height, 6 dp message gap, light messages and bold names. |
| Chat & Appearance | EXPAND CHAT | Hides the Join the Chat footer so chat fills the panel. |
| Chat & Appearance | HIDE PINNED | Removes the pinned message card and its ad banner. |
| Chat & Appearance | CHAT BACKGROUND | Pure black chat panel for AMOLED screens. |
| Playback & Navigation | SKIP 18+ WARNING | Auto-accepts the mature-content warning. |
| Playback & Navigation | STOP ON MINIMIZE | Stops audio and video when the app is minimized. |
| Playback & Navigation | DEFAULT HOME DESTINATION | Opens the chosen tab when KICK starts. |
| Playback & Navigation | DEFAULT SPLIT VIEW | Starts streams in video/chat split view. |

### Twitch TV

| Category | Patch | What it does |
| --- | --- | --- |
| Base | Simon's Patch Settings | Adds the accent-coloured settings dialog required by every Twitch patch. |
| Chat & Appearance | EMOTES | 7TV, BTTV and FFZ emotes in chat. |
| Chat & Appearance | EXPAND CHAT | Hides the Join the conversation footer. |
| Chat & Appearance | HIDE PINNED | Removes the pinned card, label, badge and highlight. |
| Chat & Appearance | AMOLED | Pure black page, player bars and chat panel. |
| Playback & Navigation | AD BLOCK | Filters stitched ads and uses an ad-free player type during breaks. |
| Playback & Navigation | SKIP 18+ WARNING | Auto-accepts the mature-content warning. |
| Playback & Navigation | DEFAULT HOME TAB | Opens the chosen tab on every launch. |

## Getting started

### Add the source to Morphe Manager

1. Open **Sources** and add this repository:
   `https://github.com/nawszym/simon-morphe`
2. Morphe reads `patches-bundle.json` for the bundle URL and
   `patches-list.json` for the patch list.
3. Select the patches you want. They are all enabled by default; switch any of
   them off in **Simon's Patch Settings** inside the patched app.

### Patch an app

1. Pick the KICK 1.9.0 or Twitch 13.0.0.2 APK in Morphe.
2. Apply the bundle and install the patched APK.
3. Uninstall the store version first — the patched APK uses a different
   signing key and cannot be installed over it.

The repository also contains scripts that build and sign patched APKs locally;
see the commands below.

## Build from source

Requirements: Windows, JDK 21, Android SDK with `platforms/`, `build-tools/`
and `platform-tools/`, Kotlin compiler with `kotlin-stdlib.jar`, the Morphe
desktop JAR in `tools/`, and `git` on `PATH` for publishing.

```powershell
$env:PATH = "tools\jdk21\bin;tools\kotlinc\bin;" + $env:PATH
$env:ANDROID_HOME = "tools\android-sdk"

# Build the bundle only
powershell -ExecutionPolicy Bypass -File scripts\build-patch.ps1 -Version 1.1

# Build bundle plus patched, signed APKs
powershell -ExecutionPolicy Bypass -File scripts\build-kick-apk.ps1 -Version 1.1
powershell -ExecutionPolicy Bypass -File scripts\build-twitch-apk.ps1 -Version 1.1

# Regenerate metadata and staging files
powershell -ExecutionPolicy Bypass -File scripts\generate-patches-list.ps1 -Version 1.1
powershell -ExecutionPolicy Bypass -File scripts\prepare-remote.ps1 -Owner nawszym -Repo simon-morphe -Version 1.1
```

The bundle is written to `dist/SimonMorphe-1.1.mpp`. The versioned copy at the
repository root is the one tracked by git.

## Repository layout

```
patches/src/main/kotlin/app/morphe/patches/
  kicktv/                  KICK compatibility and 11 patches
  twitch/                  Twitch compatibility and 8 patches
extension/src/app/morphe/extension/
  kicktv/base/             settings dialog, theme, shared UI kit
  kicktv/<feature>/        KICK runtime prefs, sections and hooks
  twitch/base/             settings dialog, theme, bridge, injector, UI kit
  twitch/<feature>/        Twitch runtime prefs, bridges and injectors
extension/js/              readable sources for the injected Twitch scripts
scripts/                   build, metadata, staging and publish scripts
assets/                    app icons
patches-list.json          generated patch metadata
patches-bundle.json        hand-maintained bundle manifest
CHANGELOG.md               release notes read by Morphe Manager
SimonMorphe-1.1.mpp        tracked bundle
LICENSE                    GPLv3
```

Generated directories (`build/`, `dist/`, `remote/`, `tools/`, `patch-classes/`,
`patch-dex/`, `extension/classes/`, `extension/dex/`, `extension/generated/`)
are not committed.

## Verification

1. `build-patch.ps1` exits 0 and reports the bundle size.
2. The bundle contains all 19 `.mpe` modules and no stale ones.
3. The APK builders pass `apksigner verify --print-certs` and `zipalign -c -p 4`.
4. Open a stream on an Android TV device and check the settings dialog,
   focus navigation and each changed behaviour.

An agent cannot confirm real-device behaviour alone; the user must verify it.

## Third-party notices

`extension/js/twitch-adblock.js` is adapted from CeladonTV and
TwitchAdSolutions (MIT). Its attribution header is kept in the source. The
project itself is licensed under GPLv3; see [LICENSE](LICENSE).

## License

GPLv3. See [LICENSE](LICENSE) for the full text.
