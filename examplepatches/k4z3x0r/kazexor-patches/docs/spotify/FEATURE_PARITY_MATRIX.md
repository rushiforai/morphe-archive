# Spotify X0R — Cross-Repository Feature Parity & Compliance Matrix

**Total Spotify X0R Suite:** **44 patches** (**1** bilingual Control Hub + **43** independently toggleable feature patches; **23** default ON, **21** opt-in OFF).

## 1. Feature Parity Matrix (Implemented & Upgraded)

| # | Spotify X0R Patch | Category | Default | Toggle Mode | Provenance / Disposition | Key Zaxor Upgrade |
|---:|---|---|---:|---|---|---|
| 1 | `Settings menu` | Settings | ON | Base Hub | Original (KazeXor Hub) | Bilingual VI/EN Obsidian-Emerald Control Hub, `zaxor-spotify://settings`, localized launcher shortcut, search, presets, Master Pause, CrashGuard Safe Mode, allowlisted JSON backup/restore |
| 2 | `Shuffle+ (True random shuffle)` | Playback & Audio | ON | Live | `spicetify` + `farbener` (**IMPROVED**) | Unbiased `SecureRandom` Fisher-Yates + configurable 0–168h recently-played cooldown + tap/long-press option |
| 3 | `Shuffle+ from car & external controls` | Playback & Audio | OFF | Live | `farbener` (**IMPROVED**) | Opt-in live intercept of `SetShufflingContext` from Android Auto / Bluetooth |
| 4 | `Disable Smart Shuffle default` | Playback & Audio | ON | Restart | `dunecache/oyasumi` (**IMPROVED**) | Zero-hardcode `hookRemoteConfigBooleanFlag` for both Liked Songs & playlists |
| 5 | `Auto-skip explicit tracks` | Playback & Audio | OFF | Live | `Nightwave` (**IMPROVED**) | Live opt-in via Esperanto `PlayerBridge` with explicit `!state.advertisement` guard |
| 6 | `Auto-skip music videos` | Playback & Audio | OFF | Live | `Nightwave` (**IMPROVED**) | Live opt-in skipping non-ad `video` items for uninterrupted audio sessions |
| 7 | `Trash Bin (Auto-skip songs & artists)` | Playback & Audio | ON | Live | `spicetify` (**IMPROVED**) | Local blocklist + 5-skip loop guard + Spicetify Desktop JSON import/export + in-hub modal |
| 8 | `Keep Repeat One across track changes` | Playback & Audio | ON | Live | `spicetify` (**IMPROVED**) | Auto-reapplies Repeat One across manual skips via `PlayerBridge` |
| 9 | `Play a random song from Library` | Playback & Audio | ON | Live | `spicetify` (**IMPROVED**) | One-tap Quick Tool picking random song across Library playlists + Liked Songs fallback |
| 10 | `Sleep timer dial & fade-out` | Playback & Audio | ON | Live | Original (Zaxor Studio) | Interactive circular dial (5–180 min), saved favorites, end-of-track, +5 min extend, 30s smooth volume fade-out |
| 11 | `A-B section loop` | Playback & Audio | ON | Live | Original (Zaxor Studio) | Custom A/B timestamps with `SeekTo` poller & auto-clear on track change |
| 12 | `Audio Studio DSP (EQ, Bass & Loudness)` | Playback & Audio | ON | Live | Original (Zaxor Studio) | Standard Android `AudioEffect` Equalizer (12 presets), BassBoost, LoudnessEnhancer (+0..+15 dB), Safe Volume Ceiling attached to 7 hooked audio session sites |
| 13 | `Native song speed menu (Zephyr)` | Playback & Audio | ON | Restart | `miercolesv` (**IMPROVED**) | Pure DEX `android-zephyr` RemoteConfig hook (zero opaque `.so` binaries!) |
| 14 | `Play along with other apps` | Playback & Audio | OFF | Live | Original (Zaxor Studio) | Hooks all `OnAudioFocusChangeListener`s; continues playing with games/maps while still pausing for real phone/VoIP calls |
| 15 | `Auto-pause on headset disconnect` | Playback & Audio | ON | Live | Original (Zaxor Studio) | API 33–37 safe `RECEIVER_NOT_EXPORTED` `ACTION_AUDIO_BECOMING_NOISY` guard |
| 16 | `Shake phone to skip or pause` | Playback & Audio | OFF | Live | Original (Zaxor Studio) | Foreground-only accelerometer gesture (zero background battery drain), 3 sensitivity levels |
| 17 | `Restore Home scroll position` | Interface & Themes | ON | Live | `sircoderin` (**IMPROVED**) | Fixes blank Home bug after Back + restores vertical & horizontal carousel scroll with live switch |
| 18 | `Home pull-to-refresh` | Interface & Themes | ON | Restart | `sircoderin` (**IMPROVED**) | Enables built-in `SwipeRefreshLayout` pull-to-refresh with toggle |
| 19 | `Now Playing scroll lock button` | Interface & Themes | ON | Live | `sujaan13` (**IMPROVED**) | Draggable padlock on `PeekScrollView` locking accidental vertical scrolling while keeping horizontal swipes smooth |
| 20 | `Custom AMOLED & curated dark palettes` | Interface & Themes | OFF | Patch-time | `spicetify` + `pablobaro` (**IMPROVED**) | 7 curated themes (AMOLED `#000000`, Catppuccin Mocha, Nord, Dracula, Tokyo Night, Midnight Ocean, AURA Olive) + custom hex override across XML & Compose |
| 21 | `Dark & AMOLED Now Playing player` | Interface & Themes | ON | Live | `pablobaro` (**IMPROVED**) | Upgraded from static patch-time to live 7-palette switcher for full-screen & mini player |
| 22 | `Custom app font & UI scale studio` | Interface & Themes | OFF | Restart | Original (Zaxor Studio) | Native `Typeface.createFromAsset` & `Resources.getFont` interception (icon/glyph font excluded) + 6 built-in styles + SAF `.ttf`/`.otf` import + Accessibility-safe 85%–135% UI scale |
| 23 | `120Hz / 90Hz high refresh rate` | Interface & Themes | ON | Live | Original (Zaxor Studio) | Requests highest supported display refresh rate mode (90/120/144Hz) |
| 24 | `Hide podcasts & audiobooks shelves` | Interface & Themes | OFF | Live | `spicetify` (**IMPROVED**) | Non-ad `HomeStructure.sections_` `ProtobufList`-safe live filter + Cosmos bridge |
| 25 | `Hide music video shelves on Home` | Interface & Themes | OFF | Live | `johninnld` (**IMPROVED**) | Zero-hardcode `HomeStructure.sections_` `ProtobufList`-safe live filter (explicitly skips ad sections) |
| 26 | `Audio-only mode (Disable Canvas & video)` | Interface & Themes | OFF | Live | `menipdf-svg` (**IMPROVED**) | Dual-layer: native Canvas/video-first RemoteConfig flags (`canvas_enabled`, `explicit_canvas_enabled`, `enable_video_interceptor_overlay`) + live `MediaCodec` video filter |
| 27 | `Minimal data saver (Block cover images)` | Interface & Themes | OFF | Live | `menipdf-svg` (**IMPROVED**) | Independent opt-in live `BitmapFactory`/`ImageDecoder`/`Drawable` data saver |
| 28 | `Screen comfort & OLED night dimmer` | Interface & Themes | ON | Live | Original (Zaxor Studio) | Foreground Keep Screen On + 1%–60% OLED night brightness dimmer + warm blue-light tint overlay |
| 29 | `Floating X0R quick-access button` | Interface & Themes | ON | Live | Original (Zaxor Studio) | Draggable translucent emerald `X0R` pill with live Sleep Timer countdown (`X0R · 14m`) & A-B loop (`X0R · A⇄B`) badge (tap: Hub; long-press: Sleep Timer) |
| 30 | `Hide '+ Create' navbar button` | Interface & Themes | OFF | Restart | Original (Zaxor Studio) | Field-bound `create_button_enabled` preference repository hook + native RemoteConfig flags (`create_menu_entry_point_enabled`, `luc_create_menu_enabled`) |
| 31 | `Fullscreen Lyrics Comfort & Track Swipe` | Interface & Themes | ON | Live | Original (Zaxor Studio) | Auto `FLAG_KEEP_SCREEN_ON` on `LyricsFullscreenPageActivity` + single-property `enable_fullscreen_track_change` RemoteConfig hook |
| 32 | `Hide Concerts & Live Events cards` | Interface & Themes | OFF | Restart | Original (Zaxor Studio) | Declutters concert carousels, event-day banners & share-card nudges via 3 `android-libs-concerts-properties` RemoteConfig flags (zero audio ad interference) |
| 33 | `Sanitize sharing & copied links` | Privacy & Input | ON | Live | `spicetify` + `pablobaro` (**IMPROVED**) | 4-layer protection (`ShareResult.<init>`, local share URL builder, `ClipData.newPlainText`, 29-site Share Sheet `Intent.putExtra(EXTRA_TEXT)`) + one-tap Copy Clean Track Link |
| 34 | `Offline local listening statistics` | Privacy & Input | ON | Live | Original (Zaxor Studio) | 100% offline plays, listening minutes, peak hour, Top 10 tracks/artists & Copy Clean Track Link |
| 35 | `Biometric / PIN lock & Recents shield` | Privacy & Input | OFF | Live | Original (Zaxor Studio) | `BiometricPrompt` / custom PIN (**immune to Master Pause**, zero-flash `SpotifySettingsActivity`, redacted from JSON backup) + `FLAG_SECURE` Recents privacy shield |
| 36 | `Double-back to exit` | Privacy & Input | ON | Live | Original (Zaxor Studio) | 2-second double-Back confirmation on root `SpotifyMainActivity` |
| 37 | `Disable haptic feedback` | Privacy & Input | OFF | Live | Original (Zaxor Studio) | 1-instruction replacement across all 33 `View.performHapticFeedback` call sites + decor toggle |
| 38 | `Long-press volume keys to skip tracks` | Privacy & Input | OFF | Live | Original (Zaxor Studio) | Foreground Volume Up (Next) / Volume Down (Previous) long-press skipping |
| 39 | `Fix third-party launchers widgets` | Car, Widgets & System | ON | Live | `pablobaro` (**IMPROVED**) | Supports BOTH legacy boolean helper AND R8-inlined `MediaProvider.openFile` `BIND_APPWIDGET` on Spotify 9.2.4+/9.2.6+ |
| 40 | `Android Auto support (All car hosts)` | Car, Widgets & System | OFF | Patch-time | `johninnld` (**IMPROVED**) | Opt-in CarAppBinder `HostValidator`, MediaBrowser admission, 6 root checks, AA root provider + targeted `<queries>` (zero `QUERY_ALL_PACKAGES`) |
| 41 | `Orientation lock & car landscape mode` | Car, Widgets & System | OFF | Live | Original (inspired by `zeekr-adapt`) | Manifest portrait unlock + Activity-verified programmatic `setRequestedOrientation(int)` interception + non-clobbering live Auto/Portrait/Landscape/Full-Sensor selector |
| 42 | `Custom launcher app name` | Car, Widgets & System | OFF | Patch-time | Original (Zaxor System) | Customizes `<application>` and inheriting component labels without changing package ID |
| 43 | `Change package name (Side-by-side install)` | Car, Widgets & System | OFF | Patch-time | `pablobaro` (**ADOPTED**) | Rewrites package ID (`com.spotify.music.x0r`), custom permissions, non-prefixed & `@string/` provider authorities, and launcher label in `finalize` |
| 44 | `Disable Play Store auto-updates` | Car, Widgets & System | OFF | Patch-time | Original (Morphe pattern) | Sets manifest `versionCode=2147483647` while restoring real stock `versionCode` across all 47 `PackageInfo` read sites |

---

## 2. Explicitly Excluded Upstream Patches (Strict Policy & License Compliance)

All excluded patches from the 17 researched repositories are accounted for below and **statically blocked by `SpotifyExtensionSyncTest`**:

| Upstream Feature / Patch | Source Repos | Disposition | Rationale |
|---|---|---|---|
| `MuteAudioAds`, `DisableAdBreaks`, `HidePlayerAds`, `HideAdSections`, `HideAdViews`, `BlockPopupAds`, `HideContextMenuUpsells`, `HidePremiumTab`, `BrandAds`, `PlayerAdCards` | `pablobaro`, `2eno`, `spicetify`, `Nightwave`, `jaydenluuuu-sys` | **EXCLUDED** | Free-tier ad/monetization circumvention is strictly outside permitted scope. |
| `RemoveShuffleRestrictionPatch`, `AndroidAutoUpNextPatch` (free-tier peek bypass), `ProductStateProto` / `AccountAttributes` spoofing | `johninnld` | **EXCLUDED** | Circumvents Spotify Free-tier playback entitlements / subscription paywalls. |
| `AllowInternalAudioCapturePatch` (`ALLOW_CAPTURE_BY_NONE` weakening) | `aioue/morphe-spotify-capture-patches` | **EXCLUDED** | Weakens platform audio-capture restriction / DRM stream protection. |
| `RootBypass`, `SignatureSpoof`, `EmulatorBypass`, `NetworkBypass` | `mormislaw/zeekr-adapt-morphe-patches` | **EXCLUDED** | Integrity, signature, and network security check bypasses. |
| `libpmshim.so` precompiled native ELF shim | `miercolesv/miercolesv-patches` | **EXCLUDED** | Opaque native binary shim (security/ABI risk); safe pure-DEX Zephyr speed flag used instead. |
| `AuraLaunchPatch` & `CustomBrowserPatch` | `GiulioFreitaS/aura-vinland-mobile`, `M4TH1EU/veloce-patches` | **EXCLUDED** | Repositories have `license: null` (all rights reserved); zero source code copied. |
| `SpotifyBrandingPatch` | `tomi38/quackify-morphe-patches` | **NOT APPLICABLE** | Targets `Quackify`, not `com.spotify.music`. |
