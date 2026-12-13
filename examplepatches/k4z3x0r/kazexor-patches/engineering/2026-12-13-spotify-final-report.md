# Spotify 9.2.8.2987 — KazeXor Spotify X0R Suite (40 Clean-Room Patches) Final Engineering Report (2026-12-13)

Target: `com.spotify.music` `9.2.8.2987` (`versionCode 149442989`, APKMirror universal APK, SHA-256 `E1E2008E305724928F16DB980CCE2FDEA03B6BC4AD3A4747C1CA89C60D7FCD9F`).
Device: Xiaomi 12T Pro (`22081212G`), Android 15 / API 35, `arm64-v8a`, rooted (KernelSU; serial omitted). Stock `com.spotify.music` was never modified or uninstalled; all device runs used isolated clone `com.spotify.music.x0r` (`Spotify X0R`).
Evidence directory (outside Git): `C:\Users\KazeLAB\.kazexor\qa-spotify-20261213\` (`patch-40.log`, `logcat-40-cold.txt`, `logcat-40-hub.txt`, `ui-40-cold.xml`, `ui-40-hub.xml`, `spotify-tests.log`, `gradle-mpp.log`, `stability\`).

## 1. Defect Discovered & Resolved via Real-Device ART Verification

- **Defect:** On the first full 40-patch boot on Android 15 ART, `p.uqg1.onCreate()` failed verification with `java.lang.VerifyError: register v0 has type Precise Reference: java.lang.String but expected Precise Reference: android.os.StrictMode$ThreadPolicy` at `0x157`.
- **Root Cause:** Spotify's Application superclass (`p.uqg1.onCreate()`) holds a live `StrictMode$ThreadPolicy` in `v0` across `super.onCreate()` (`idx=72`). Injecting `const-string v0, "..."` directly into `onCreate()` clobbered live `v0`.
- **Fix:** Synthesized a register-isolated `private static zaxorBootstrap(Landroid/content/Context;)V` (`regs=2`) helper in `SpotifyHookEngine.kt` holding all `markApplied`, `applyPatchDefault`, `configureSectionCaseMap`, and `onApplicationCreate` calls, leaving only a single zero-clobber `invoke-static/range {p0 .. p0}` instruction in `onCreate()`.
- **Re-Verification:** Rebuilt `patches.mpp`, re-patched all 40/40 patches (11.1 s, 0 errors), re-signed (`v2=true`, `v3=true`), installed clone, cold-started to `LoginActivity` with **0 FATAL / 0 VerifyError**, tapped the floating `X0R` pill at `(1118, 329)`, and verified the live **Aurora X0R v5.1 Hub** (`Spotify X0R`, `v1.119.0-dev.1 • 9.2.8.2987 • 120Hz`, `12 / 37 tính năng đang bật`, Master Pause, Quick Studios: Sleep Timer Pro / EQ / Quick-Pins / Track Notes Vault) via UIAutomator with **0 FATAL**.

## 2. Complete 40-Patch Implementation & Verification Matrix

All 40 patches are 100% clean-room KazeXor originals (`0` collisions vs. 242 external names in `docs/FEATURE_GAP_MATRIX.json`, `0` raw reflection, `0` hardcoded obfuscated names, `0` root/Xposed APIs, `0` payment/DRM/entitlement bypasses).

| # | Patch Name | Category | Default | Build & Morphe 40/40 | Real-Device Verification Status |
| --: | :-- | :-- | :--: | :-- | :-- |
| 1 | Spotify X0R Settings Hub | Settings | `true` | PASS | **FUNCTIONAL TEST PASSED** (Floating `X0R` pill + live Aurora v5.1 Hub + `12/37` `isApplied` counter verified on Android 15; Non-Root: `PARTIALLY VERIFIED`) |
| 2 | Hide Premium tab and upsell | Ads & Upsell | `true` | PASS | BUILD PASSED; `MANUAL_TEST_REQUIRED` (login-gated) |
| 3 | Block in-app messages | Ads & Upsell | `true` | PASS | BUILD PASSED (CMP `DiscardReason.PresentationFailed` verified in DEX + 4 unit tests); `MANUAL_TEST_REQUIRED` |
| 4 | Empty Esperanto ad queue | Ads & Upsell | `false` | PASS | BUILD PASSED (experimental opt-in; does not claim server audio-ad block); `MANUAL_TEST_REQUIRED` |
| 5 | Hide Home & Browse brand ads and promo shelves | Ads & Upsell | `true` | PASS | BUILD PASSED (zero-reflection `HomeStructure`/`BrowseStructure` `ProtobufList` filter + unit tests); `MANUAL_TEST_REQUIRED` |
| 6 | Hide Watch Feed, Stories & video carousels | Ads & Upsell | `true` | PASS | BUILD PASSED (shares proto filter + live toggle); `MANUAL_TEST_REQUIRED` |
| 7 | Suppress player & context upsell indicators | Ads & Upsell | `true` | PASS | BUILD PASSED (7 remote-config flags matched in real DEX); `MANUAL_TEST_REQUIRED` |
| 8 | Block video ad pre-caching | Ads & Upsell | `true` | PASS | BUILD PASSED (`video_ads_caching_enabled` matched in real DEX); `MANUAL_TEST_REQUIRED` |
| 9 | Home pull to refresh | Home & Navigation | `true` | PASS | BUILD PASSED (structural `SwipeRefreshLayout.setEnabled` flag override + live toggle); `MANUAL_TEST_REQUIRED` |
| 10 | Hide concerts, merch & live-event clutter | Home & Navigation | `true` | PASS | BUILD PASSED (5 flags + `HomeStructure` concert/event filter); `MANUAL_TEST_REQUIRED` |
| 11 | Hide Create (+) navigation entry | Home & Navigation | `true` | PASS | BUILD PASSED (2 create-menu flags matched in real DEX); `MANUAL_TEST_REQUIRED` |
| 12 | Disable Smart Shuffle defaults & upsells | Home & Navigation | `true` | PASS | BUILD PASSED (5 smart-shuffle flags matched in real DEX); `MANUAL_TEST_REQUIRED` |
| 13 | Hide audiobooks upsell & podcast hero shelves | Home & Navigation | `true` | PASS | BUILD PASSED (locked-audiobook flag + `PODCAST_HERO_CAROUSEL` filter); `MANUAL_TEST_REQUIRED` |
| 14 | Raise Your Library pin limit | Home & Navigation | `true` | PASS | BUILD PASSED (configurable 8–99 in Hub + 4 unit tests); `MANUAL_TEST_REQUIRED` (server may still cap) |
| 15 | Local Quick-Pins launcher dock | Home & Navigation | `true` | PASS | **HUB TILE VERIFIED LIVE** (`Ghim nhanh URI` + URL->URI unit tests); deep-link launch `MANUAL_TEST_REQUIRED` |
| 16 | Double-Back exit guard | Home & Navigation | `true` | PASS | BUILD PASSED (`Window.Callback` key guard); `MANUAL_TEST_REQUIRED` |
| 17 | Disable Canvas video loops | Appearance | `true` | PASS | BUILD PASSED (5 canvas flags matched in real DEX); `MANUAL_TEST_REQUIRED` |
| 18 | Spotify OLED black theme | Appearance | `false` | PASS | BUILD PASSED (static `#121212->#000000` resource rewrite); visual check `MANUAL_TEST_REQUIRED` |
| 19 | OLED bedtime comfort veil & extra-dim filter | Appearance | `true` | PASS | BUILD PASSED (DecorView hardware tint overlay); `MANUAL_TEST_REQUIRED` |
| 20 | 120Hz smooth scroll refresh lock | Appearance | `true` | PASS | BUILD PASSED (`120Hz` display detected in live Hub); `MANUAL_TEST_REQUIRED` |
| 21 | Mute heart & UI touch haptics | Appearance | `true` | PASS | BUILD PASSED (`enable_haptic_feedback_on_heart` matched in real DEX); `MANUAL_TEST_REQUIRED` |
| 22 | Smart Sleep Timer Pro with fade-out & shake extend | Playback & Audio | `true` | PASS | **HUB TILE VERIFIED LIVE** (`Hẹn giờ ngủ Pro`); fade/shake audio cycle `MANUAL_TEST_REQUIRED` |
| 23 | Per-device Bluetooth & wired audio volume profiles | Playback & Audio | `true` | PASS | BUILD PASSED (`AudioDeviceCallback` registered on boot, 0 crash); BT switch test `MANUAL_TEST_REQUIRED` |
| 24 | Ear Health safe volume ceiling & session guard | Playback & Audio | `true` | PASS | BUILD PASSED (ceiling math unit-tested); headphone playback test `MANUAL_TEST_REQUIRED` |
| 25 | Audio Clarity EQ & Loudness Studio | Playback & Audio | `true` | PASS | **HUB TILE VERIFIED LIVE** (`EQ: FLAT` + preset curve unit tests); audio check `MANUAL_TEST_REQUIRED` |
| 26 | Now Playing touch lock & volume-key track skip | Playback & Audio | `true` | PASS | BUILD PASSED (long-press pill + `Window.Callback` key hold); `MANUAL_TEST_REQUIRED` |
| 27 | Auto-pause on disconnect & car auto-play shield | Playback & Audio | `true` | PASS | BUILD PASSED (`ACTION_AUDIO_BECOMING_NOISY` receiver registered); `MANUAL_TEST_REQUIRED` |
| 28 | Force internal audio capture policy (DSP / EQ) | Playback & Audio | `true` | PASS | BUILD PASSED (structural `setAllowedCapturePolicy` helper matched uniquely + unit test); RootlessJamesDSP check `MANUAL_TEST_REQUIRED` |
| 29 | Keep screen awake on Lyrics & enhanced lyrics flags | Lyrics, Car & Vault | `true` | PASS | BUILD PASSED (3 lyrics flags matched + `WeakHashMap` window flag); `MANUAL_TEST_REQUIRED` |
| 30 | Driving & Desk high-contrast HUD with landscape lock | Lyrics, Car & Vault | `true` | PASS | BUILD PASSED (Studio launcher wired in Hub); `MANUAL_TEST_REQUIRED` |
| 31 | Personal track notes & podcast timestamp vault | Lyrics, Car & Vault | `true` | PASS | **HUB TILE VERIFIED LIVE** (`Sổ ghi chú nhạc` + CRUD/JSON unit tests); interactive test `MANUAL_TEST_REQUIRED` |
| 32 | On-device listening time stats & bedtime curfew | Lyrics, Car & Vault | `true` | PASS | BUILD PASSED (offline delta accumulation unit-tested, 0 telemetry); `MANUAL_TEST_REQUIRED` |
| 33 | Sanitize share links | Privacy | `true` | PASS | BUILD PASSED (unique `p.uxv1` DEX match + 11 unit tests); logged-in Share check `MANUAL_TEST_REQUIRED` |
| 34 | Zero Advertising ID & telemetry hygiene | Privacy | `true` | PASS | BUILD PASSED (`AdvertisingIdClient$Info` zero-extra-reg hook + unit tests); `MANUAL_TEST_REQUIRED` |
| 35 | Biometric & PBKDF2 PIN app lock | Privacy | `true` | PASS | BUILD PASSED (PBKDF2-HMAC-SHA256 31k-iter unit-tested); `MANUAL_TEST_REQUIRED` |
| 36 | Recents thumbnail privacy shield | Privacy | `true` | PASS | BUILD PASSED (`FLAG_SECURE` applied via lifecycle); `MANUAL_TEST_REQUIRED` |
| 37 | Per-app HTTP & SOCKS5 proxy router | Privacy | `true` | PASS | BUILD PASSED (validation unit-tested, `ProxySelector` initialized at boot); `MANUAL_TEST_REQUIRED` |
| 38 | Enable third-party & MIUI launcher widgets | Setup & Coexistence | `true` | PASS | BUILD PASSED (2 widget flags matched in real DEX); launcher widget test `MANUAL_TEST_REQUIRED` |
| 39 | Spotify clone package | Setup & Coexistence | `false` | PASS | **INSTALLATION PASSED & REGRESSION PASSED** (`com.spotify.music.x0r` coexists with stock `com.spotify.music`; Non-Root: `PARTIALLY VERIFIED`) |
| 40 | Custom Spotify app name | Setup & Coexistence | `false` | PASS | **FUNCTIONAL TEST PASSED** (`aapt2 dump badging` confirms `application-label:'Spotify X0R'`) |

> Note on Home Scroll Restore: previously investigated and documented as `BLOCKED` (stock 9.2.8.2987 already persists Home scroll state; no logged-in repro available to prove a defect).

## 3. Automated Tests & CI Gate Results (Real Runs)

- **Extension Unit Tests (`:extensions:spotify:test`):** **27/27 PASS** (`SpotifyInAppMessagesTest` 4/4, `SpotifyPinLimitTest` 4/4, `SpotifyShareLinkTest` 11/11, `SpotifySuiteEngineTest` 8/8; 0 failures, 0 skips).
- **Patch & Real-APK DEX Fingerprint Tests (`:patches:test --tests "app.zaxor.patches.spotify.*"` with `SPOTIFY_APK` set):** **6/6 PASS** (40/40 1:1 FeatureId sync, 0/40 external name collisions, 0 raw reflection, and real 9.2.8.2987 DEX fingerprint proofs across all hooks).
- **Android API 26 Compatibility (`:patches:checkAndroidApi` / AnimalSniffer):** **PASS**.
- **CI Security & Quality Gates:**
  - `python scripts/provenance_attribution_gate.py --strict`: **PASS** (`sources=1129`, `errors=0`, `warnings=0`).
  - `python scripts/bytecode_safety_gate.py --strict`: **PASS** (`files=518`, `HIGH=0`, `MEDIUM=0`, `LOW=0`, `GUARDED=14`).
  - `python scripts/portfolio_quality_gate.py`: **PASS** (`prod_files=1136`, `blockers=0`).
  - `python scripts/portfolio_compatibility_report.py`: **PASS** (exit 0).
- **Unrelated Workspace WIP (Not Modified):** Untracked `extensions/messenger/` has pre-existing Java compile errors (`MessengerRecalledMessageKeeper.java`) and pre-existing `PatchNameOriginalityTest` collisions in Messenger; Spotify builds/tests excluded `:extensions:messenger:syncExtension` without disturbing Messenger files.

## 4. Artifacts & SHA-256 Checksums

| Artifact | Location | SHA-256 |
| :-- | :-- | :-- |
| `spotify-x0r-40-signed.apk` (40 patches, clone `com.spotify.music.x0r`) | `C:\Users\KazeLAB\.kazexor\qa-spotify-20261213\spotify-x0r-40-signed.apk` | `D255CC5AFF01471316BE1A6BA1692AB8CFADBA8762853A73BAC43F261FA5C7C7` |
| `patches-1.119.0-dev.1.mpp` | `patches/build/libs/patches-1.119.0-dev.1.mpp` | `62A1EE251661A171D8B0CBAF0B722E4AF5A27CB43471D1E2EDDD88895C97E0F4` |
| `extensions/spotify.mpe` (R8 release, 1.62 MB) | `patches/build/resources/main/extensions/spotify.mpe` | `8A00A4D6A0B8597A99A46BE61CDCDAC38EDD5F7FE5F9526F1CF4C85CD0D1BBED` |
| Stock Spotify `9.2.8.2987` APK | repo root `com.spotify.music_9.2.8.2987-*.apk` | `E1E2008E305724928F16DB980CCE2FDEA03B6BC4AD3A4747C1CA89C60D7FCD9F` |

Signed locally with dedicated test keystore `kazexor-local-test` (outside Git; production signing key untouched).

## 5. Install, Rollback & Post-Login Verification Steps

- **Install / Update Clone:** `adb install -r C:\Users\KazeLAB\.kazexor\qa-spotify-20261213\spotify-x0r-40-signed.apk`
- **Rollback Clone Only:** `adb uninstall com.spotify.music.x0r` (stock `com.spotify.music` stays untouched).
- **Post-Login Manual Verification:** Log into `Spotify X0R` (`com.spotify.music.x0r`), tap the green floating **`X0R`** pill, toggle features live (Pull-to-Refresh, Brand Ads/WatchFeed/Concerts filter, Disable Canvas, Smart Shuffle off, Sleep Timer Pro fade + shake, EQ Studio, Driving HUD, Touch Lock, Share -> Copy link without `si=`, Quick-Pins URI launch), and confirm zero crashes in `adb logcat -d | findstr /i "FATAL VerifyError"`.
