# SongCraft — User guide

SongCraft is the Spotify patch family in Craft v1.5.0. It embeds the Mornye engine for on-device audio downloads and local playback. It is not Spotify Premium, is not an official Spotify or Mornye product and does not distribute an APK or bundled audio sources.

## Compatibility and installation

| Requirement | Supported target |
|---|---|
| Spotify | 9.2.4.2644, build 148916300 |
| Input | Authorized `com.spotify.music` APK with ARM64-v8a |
| Android | API 24 / Android 7.0 minimum (declared, not a comprehensive tested OS range) |
| Craft bundle | [v1.5.0](https://github.com/Idoatelunch/Craft/releases/tag/v1.5.0) (published December 19, 2026) |
| Optional dev clone | `com.spotify.music.filmcraftdev`, label SongCraft Spotify Dev |

Use [installation and data protection](INSTALLATION.md) before changing an installation. Other Spotify builds and non-ARM64 devices are not supported. Re-signing can affect account access and updates; keep important accounts and data protected, use authorized testing arrangements and follow the service's terms. The optional clone separates app data and can coexist with stock Spotify; it does not guarantee account protection.

## What the patches add

| Patch | Default | Behavior |
|---|---|---|
| Built-in song downloads via Mornye | On | Adds a SongCraft tab, audio-related track/album/playlist menu actions, browser sign-in and Local Files integration. |
| SongCraft Spotify Dev clone | Off | Changes the output package and label and isolates manifest authorities/permissions for side-by-side testing. |

The SongCraft tab replaces the bottom Premium navigation entry. The original Premium entitlement and native Premium download controls are not unlocked or modified. Browser-based sign-in replaces the original native sign-in buttons; it does not grant an account or service entitlement.

## In-app sections

Open the **SongCraft** tab to see **SongCraft Mornye**:

| Section | Purpose |
|---|---|
| Queue | View download jobs, progress, errors and output information. |
| Providers | Manage user-supplied extension registries and packages. |
| Settings | Manage downloader preferences. |

The interface includes an **Instructions (Recommended)** button linking to an external page. External content, services and extensions are not guaranteed or audited by Craft. No registry, provider extension or third-party audio source is installed by default. Only use trusted sources and content that you have permission to download; do not use third-party extensions to circumvent subscription, copyright or access restrictions. Some provider challenges may open an in-app verification dialog.

## Local audio and permissions

SongCraft saves completed audio through Android MediaStore, normally under `Music/SongCraft/`. Existing saved folder preferences take precedence; audio already stored in `Music/FilmCraft/` is not automatically moved or deleted. Spotify's Local Files feature can still scan those files.

The integration enables Spotify's Local Files setting once per installation and requests audio-read permission when opening the SongCraft tab or following a completed job, if necessary. Android 13+ uses `READ_MEDIA_AUDIO`; Android 12 and earlier use `READ_EXTERNAL_STORAGE`. The download foreground service uses `FOREGROUND_SERVICE_DATA_SYNC` where required.

Authorized saved audio appears under **Your Library → Local Files**. It is grouped in Local Files, not mapped automatically onto Spotify's original catalog entries or individual playlists. Do not confuse local playback with Spotify's official Premium offline downloads.

## Limitations and troubleshooting

- If a target is unsupported, confirm the exact Spotify version, build, ABI and input package in [compatibility](COMPATIBILITY.md).
- If audio is missing from Local Files, check audio permission, whether Local Files is enabled and whether the file exists in shared storage.
- If a provider fails, check the error in Queue or Providers; availability and behavior depend on independent extension code and services. Craft does not promise a particular provider, source or audio quality.
- If sign-in or updates fail, a modified app or different signing identity may be involved. Use the official app for important accounts. Back up important data before uninstalling or clearing storage.
- When reporting a problem, include the app version/build, Craft version, device, Android and Morphe versions, relevant patches, and a redacted error. Do not post APKs, account tokens, private logs, signing keys or personal information.

Prior SongCraft builds were reported tested on Galaxy A35 and an Android 15 ARM64 emulator. The unified release branch passed CI and Spotify patching checks; the exact final integrated APK launch on hardware was not recorded at the preparation checkpoint. See [testing](TESTING.md) and [technical architecture](../spotify/README.md).

[Craft releases](https://github.com/Idoatelunch/Craft/releases) · [License](../LICENSE) · [Notices](../spotify/NOTICE)
