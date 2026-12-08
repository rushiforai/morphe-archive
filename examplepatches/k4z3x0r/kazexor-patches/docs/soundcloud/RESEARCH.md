# SoundCloud (`com.soundcloud.android`) Research Inventory (72 Patches)

This document records the open-source repositories, Android customization techniques, DEX hook patterns, licensing requirements, and scope filtering decisions used to engineer the **SoundCloud X0R** Morphe patch suite (**72 patches**: 1 base Settings Hub + 71 toggleable/configurable feature patches).

## Target Application Metadata

- **Package**: `com.soundcloud.android`
- **Publisher SHA-256 Certificate**: `aff930d671fa0a57b8c41d1678cc2a8ea717075a74e346942a140afa441339d2`
- **Validated Stock Baseline**: `2026.12.03-release` (`384050`, SHA-256 `CEFD78A60F5EF0191E0AC297AC8A99647FC49EDB2F9E1789DF434172ED85A4BC`)
- **Additional Compatible Targets**: `2026.11.20-release`, `2026.11.02-release`, `2026.10.28-release`, `2026.09.09-release`, `2026.08.26-release`, plus experimental fallback (`minSdk = 29`)
- **Bundle Format**: `APKM` (`FormFactor.MOBILE`, icon accent `#FF5500`)

## Upstream Repositories & Sources Researched

| # | Repository / Source | License | Legitimate Techniques Adopted / Adapted | Items Explicitly Excluded (Scope Policy) |
|---|---|---|---|---|
| 1 | `longthree1/morphe-patches` | GPL-3.0 | Vietnamese UI localization (`values-vi` strings/plurals/arrays + `locales_config.xml`), live SDUI & system playlist label translation (`VietnameseLabels`), AMOLED dark surfaces, Android Auto Home & Queue, Hide Cast & Hide Message hooks | DRM / 10-device limit bypasses |
| 2 | `johninnld/nl-morphe-patches` | GPL-3.0 | Android Auto GraphQL SDUI Home mapper (`HomeSections`, `HomeMapper`, `SduiHomeMapper`) and real Up Next queue exporter (`QueueExport`) with direct item selection | 10-device limit bypass |
| 3 | `2kshoka/morphe-patches` | GPL-3.0 | Real-time Android 13+ AGSL Liquid Glass bottom capsule & mini-player (`LiquidGlassTabBar`, upgraded with live Zaxor Settings tuner), circular rotary Sleep Timer (`SleepTimer*`, upgraded with bilingual VI/EN UI, 30s smooth fade-out & end-of-track mode) | DRM / download ripping |
| 4 | `Hoo-dles/morphe-patches` | GPL-3.0 | AMOLED pure black `#000000` surface token palette | DRM circumvention |
| 5 | `V4n1X/morphe-patches` | GPL-3.0 | Material You Monet dynamic wallpaper accent palette (`res/values-v31/colors.xml`), OneTrust consent popup & telemetry gating concepts | DRM / device-limit circumvention |
| 6 | `kondratjev/morphe-patches` | GPL-3.0 | Multi-version compatibility metadata, publisher SHA-256 verification, `READ_PHONE_STATE` removal | DRM / device-limit circumvention |
| 7 | `Allvoid/arsound` | GPL-3.0 | Media3 software `AudioProcessor` DSP (`SoftEffects`, 10-band EQ, preamp, bass shelf, Schroeder reverb, ITU-R BS.1770 loudness normalizer, zero-clip limiter), playback speed/pitch & retimed-title skip, smooth track crossfade, Android 14–17 `MediaService` foreground-service demotion guard, Play Along With Other Apps, ExoPlayer stream cache capacity/pruning/storage fallback, Play Next FIFO queue fix, hide pop-up comments, notification artwork authority fix, whole square cover art, custom waveform accent color, bottom nav customization & start tab, Feed reposts & duplicate recommendations filter, 120Hz Likes scroll / smooth sheet collapse / progress ring / marquee / spinner / Read More / Top Fans optimizations, hide import banner, dynamic cover-tinted player widget heart, local listening stats, disable screenshot share sheet, battery polling/Wi-Fi lock optimization, lower min SDK, smart telemetry blocker preserving `PlaybackSessionEvent`, MoEngage promo/nudge & SDUI upsell blocking, `MediaNotificationManager` 5/sec pacing & 5-mode Play Mode controller, LRCLIB synced lyrics + `MediaService` metadata capture, Up Next swipe-left Play Next, Likes Glance widget `BitmapFactory` placeholder fix, Android 8–10 legacy edge-to-edge guard, `READ_PHONE_STATE` removal | Track downloader/ripping (`ExternalDownloadMenuItem`), Widevine DRM `ShortLivedLicenseRepository` hooks, SSL pinning bypass (`CertificatePinner`/`HostnameVerifier`), DataDome anti-bot interception (`co.datadome.sdk`), 10-device limit bypass (`DeviceManagement`) |
| 8 | `lootdev78/psylos-morphe-patches` | GPL-3.0 | Original Hide Cast icon hook design | External downloader routing |

## Original SoundCloud X0R Innovations (Including Wave B Additions)

1. **Unified Bilingual Studio Hub (`SoundCloud X0R`)**: Category filter strip (`All / Active / Audio / UI & Glass / Privacy & Sys`), 4 one-tap Studio Profiles (**Audiophile**, **Night Owl**, **Minimalist**, **Pure Stock**), Vietnamese diacritic-insensitive search, live `AUTO / VI / EN` toggle, styled contrast-safe Orange/Slate `Switch`es, Master Pause, JSON backup/restore, and live DSP & audio-route diagnostics.
2. **Long DJ Mix & Podcast Auto-Resume (`MixResumePositionPatch`)**: Saves playback position locally every 5s for tracks `>= 15 min` (configurable `5/10/15/30 min`, capped 60-track LRU) and resumes smoothly on reopen; auto-clears at `>= 96%` completion.
3. **Automatic Per-Output-Device EQ Profiles (`OutputDeviceAudioProfilePatch`)**: Uses Android API 26+ `AudioManager.AudioDeviceCallback` (100% non-root, zero extra permissions) to switch your 10-band EQ preset automatically across **Bluetooth**, **Wired / USB-C DAC**, and **Phone Speaker**.
4. **In-Player X0R Quick Studio Dock (`PlayerQuickDockPatch`)**: Compact `X0R` pill inside `TrackPagePresenter` opening a 1-tap studio sheet for Speed (`0.75x–1.50x`), 14 EQ Presets, A-B Loop (`A / B / Clear`), Synced Lyrics, Sleep Timer, and Play Mode without leaving the playing track.
5. **Double-Tap Artwork Seek (`ArtworkDoubleTapSeekPatch`)**: Smooth left/right double-tap seek (`±5s / ±10s / ±15s / ±30s`) on full-screen player artwork with translucent feedback HUD without swallowing SoundCloud's stock tap/swipe gestures.
6. **Non-Root Biometric & PIN App Lock (`SoundCloudAppLockPatch`)**: Protects SoundCloud behind Android `BiometricPrompt` (API 29+) + `FLAG_SECURE` curtain with configurable timeout (`Immediate / 30s / 1m / 5m`) and automatic pass-through if no device lock is set.
7. **Synced Lyrics `±250ms` Timing Calibration & Accessibility DSP**: Live `±250ms` LRCLIB offset strip, Light/Dark adaptive contrast, Mono Downmix, Stereo L/R Balance, Mid/Side Stereo Width, and Safe Volume Ceiling (`-12 dB .. 0 dB`).
