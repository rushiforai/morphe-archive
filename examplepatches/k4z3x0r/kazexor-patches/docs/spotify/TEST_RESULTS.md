# Spotify X0R — Verified Test Results & Artifact Provenance (`v1.50.0` · Wave 4+F Unified · 54 Patches)

> **Verification Date:** 2026-12-07 · **Morphe CLI:** `morphe-desktop-2.6.3-all.jar` · **Android Build Tools:** `36.0.0` · **Coordinator Protocol:** Dual Host-Wide FIFO (`scripts/device_coordinator.py` + `tools/device-coordinator/zaxor_device_coordinator.py`, both self-tested & cleanly released)

---

## 1. Cryptographically Verified Input Stock APKs

| Stock Baseline | Version / Code | ABIs | Size (Bytes) | SHA-256 | Signature Verification |
|---|---|---|---|---|---|
| `com.spotify.music_9.2.6.2785-stock.apk` | `9.2.6.2785` (`149179431`, `targetSdk=37`) | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | `159,650,794` | `C046380C5CF0C069CD6AC13E645B99BD808CA59996C07BA3559762B217E465DE` | `apksigner rc=0`, official Spotify AB (`6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd`) + Google Source Stamp |
| `com.spotify.music_9.2.4.2659-stock.xapk` (`base_924.apk`) | `9.2.4.2659` (`148916405`, `targetSdk=37`) | `arm64-v8a` base | `98,886,328` (XAPK) | `CA4A8DBFCD39BFA00DB755E5EAA60A563B0F625D43D9128347A273FFE8B4322F` | `apksigner rc=0`, identical official Spotify AB certificate |

> **Honest Upstream Note (`9.2.8.2978`):** Spotify `9.2.8.2978` (published 2026-12-06 on Uptodown, Universal 4-ABI, `153.83 MB`, Uptodown SHA-256 `85959e0a05faf7d814f6ede4865840ae3204665896363d0372eb7ab20a7033a8`) was observed during upstream checks but was **not** locally acquired due to browser `.apk` download blocking + Cloudflare Turnstile / APKPure Cloudflare 403 (zero bypass attempted). Only locally verified stock baselines (`9.2.6.2785` and `9.2.4.2659`) are claimed as verified targets.

---

## 2. Verified Final Wave 4+F Patched APK Artifacts (`--validate`, `apksigner`, `dexdump -c`)

| Config | Target Stock | Package ID / Label | Applied Patches | `apksigner` | `dexdump -c` | Final Artifact SHA-256 |
|---|---|---|---|---|---|---|
| **Config A (Default-28 VI)** | `9.2.6.2785` | `com.spotify.music` / `Spotify` (`vc=149179431`, `USE_BIOMETRIC=false`, `QUERY_ALL=false`) | **28** (1 base + 27 defaults) | `rc=0` PASS | `16/16 DEX` PASS (`0` bad) | `E32B27450C5E6A96E40DE151706DE67BE34E24F6BC03325B11988404EB910C42` |
| **Config B (All-53 VI)** | `9.2.6.2785` | `com.spotify.music` / `Spotify X0R` (`vc=2147483647`, `USE_BIOMETRIC=true`, `QUERY_ALL=false`) | **53** (1 base + 52 features) | `rc=0` PASS | `16/16 DEX` PASS (`0` bad) | `7C5E0F19EEEEEDAE4189300CDA62A17AC95E5AEB9B118A0D32F51355393DADB6` |
| **Config C (All-54 Clone VI)** | `9.2.6.2785` | `com.spotify.music.x0r` / `Spotify X0R` (`vc=2147483647`, `USE_BIOMETRIC=true`, `QUERY_ALL=false`) | **54** (1 base + 53 features) | `rc=0` PASS | `16/16 DEX` PASS (`0` bad) | `4A995BFD2ADA1382334D723174A31B21727CF6B7EA89EEC3076191D6E3549830` |
| **Config D (Multi-Version All-54 VI)** | `9.2.4.2659` | `com.spotify.music.x0r` / `Spotify X0R` (`vc=2147483647`, `USE_BIOMETRIC=true`, `QUERY_ALL=false`) | **54** (1 base + 53 features) | `rc=0` PASS | `16/16 DEX` PASS (`0` bad) | `E4586B1DAAD4CA974F2BE7B6509C79DB4F7594DEE8CD51A741A7EA70F22F27AE` |

All 4 configurations patched with `--validate` (`patches-1.50.0.mpp`) with **0 warnings** and **0 errors** across BOTH `9.2.6.2785` AND `9.2.4.2659`, and verified via stock-only DEX forensic audit (**`51/54` live stock bridges**, including Wave F `filterCarMediaBrowserRootAllowed` + live pill position/accent + `SleepTimer.cancelIfDisabled()`, zero new zero-hit hooks): all Wave 1–3+F hooks PLUS all 6 new Wave 4 native RemoteConfig hook families (`shouldEnableLyricsTranslation 6x`, `shouldEnableVocalRemoval 4x` on 9.2.6 / `2x` on 9.2.4, `shouldEnableQueuePowerTools 14x`, `shouldShowCampfireOrNudge 10x` on 9.2.6 / `8x` on 9.2.4, `shouldShowNpvCommentsOrPolls 4x`, `shouldShowClipsMerchOrMiniChat 16x` + R8-immune `HomeStructure.sections_` `MerchCarousel`/`ClipsCarousel` filtering guarded by `hasEmbeddedAdMarker`) and all 4 original Wave 4 Studios (`PerDeviceEqProfiles` via API 26+ `AudioDeviceCallback`, `LongTrackResumeSeek` over Esperanto `ContextPlayer.SeekTo`, `HdCoverArtSaver` via `image_xlarge_url` + SSRF-safe CDN allowlist + `MediaStore` `IS_PENDING`, and `EarHealthGuard` exposure engine).

---

## 3. Build, API 26, Unit, Contract, Code Review, Security Audit & Visual QA Results

| Suite | Result | Details |
|---|---|---|
| `:extensions:spotify:test` | **PASS** | **23/23** JUnit 4 tests (all Wave 1–3+F tests incl. pill X/Y, `SleepTimer.cancelIfDisabled()`, Biometric Safe Mode immunity + Wave 4 RemoteConfig gates, `MerchCarousel`/`ClipsCarousel` embedded-ad guard, per-device EQ route classification & global isolation, hostile/overflow/fractional Wave 4 JSON import hardening, `ensureLoaded(null)` latch guard, strict URI validator, `60`-entry LRU eviction, `lastAutoResumedUid` dedup, `seekToPosition` ad guard, strict CDN URL edge cases & filename/ext sanitization, and `EarHealthGuard` 2-hour pause-break reset & rising-edge transition tests) |
| `:patches:test` | **PASS** | **136/136** tests across 56 test classes covering all **10 apps**, including `SpotifyExtensionSyncTest` (54 patches metadata/signature, 53/53 1:1 `SpotifyFeatureId`↔`SpotifyPatchFeature`, auto-extracted Kotlin→Java DEX bridge audit, `exported="false"` enforcement, 0 hardcoded `L[a-z]{1,2}/*`, 0 root/DRM/piracy/ad-bypass/security-bypass tokens) + cross-app `ExtensionBridgeVerificationTest` |
| `:patches:buildAndroid` (`checkAndroidApi`) | **PASS** | AnimalSniffer Android API 26 verification passed with 0 errors across all **908** patches |
| Full 10-App Extension Suites | **PASS** | **851/851** JUnit tests across 122 test classes (`:extensions:messenger:test`, `zalo`, `locket`, `maps`, `instagram`, `soundcloud`, `netflix`, `threads`, `chess`, `spotify` — **987/987** combined Gradle tests PASS) |
| Coordinator Self-Tests | **PASS** | `scripts/test_device_coordinator.py` (**8/8** OK) + `tools/device-coordinator/test_device_coordinator.py` (**3/3** OK) |
| Independent Adversarial Code Review | **APPROVE (57/57 Resolved)** | Wave 1 (`18/18`) + Wave 2 (`14/14`) + Wave 3 (`10/10` + `3/3` nits) + Wave 4 (`12/12` findings — `SP-016`) all resolved, rebuilt, repatched, re-verified, and independently re-reviewed **`APPROVE` (0 blocking remaining)** |
| Independent Security & Compliance Audit | **SECURITY AUDIT PASS** | Wave 4 independent `security-auditor` (`4e5b9beb`): **`0` Critical · `0` High (`1/1` fixed) · `0` Medium (`3/3` fixed) · `0` Low (`5/5` fixed) · Policy Compliance `PASS`** |
| Independent Visual Screenshot QA Audit | **PASS (Wave 4 4/4)** | Wave 4 fresh screenshots on BOTH Xiaomi 12T Pro Android 15 ARM64 (`1220×2712`, `28 / 53` ↔ `53`) AND Android 12 Non-Root Emulator (`1600×900`, `28 / 52` ↔ `52`) in VI & EN verified **`PASS`**: uniform `5×3 = 15`-tile Quick Tools grid (incl. new Wave 4 tiles `⏩ Tua & Nhớ mốc`/`Seek & Resume`, `🖼 Ảnh bìa HD`/`Cover Art HD`, `👂 Bảo vệ tai`/`Ear Health`), custom emerald/slate switches (`0` black `BẬT`/`TẮT` leaks), fading chip edges, `0` VI↔EN leaks |

---

## 4. Coordinated Real-Device Verification Results (Wave 4+F Final Artifacts — BOTH Real Devices PASS)

### Environment A — Genuine Non-Root Android 12 (`127.0.0.1:16544`, Fresh Wave 4+F Run)
- **Device Posture:** `ASUS_AI2205_A`, Android 12 (SDK 32), `x86_64`, `ro.build.tags=release-keys`, `ro.debuggable=0`, `su` absent (**100% genuine non-root**)
- **Wave 4+F Artifacts Live-Tested:**
  - Config B (`spotify-9.2.6.2785-configB-all53-vi.apk`, `com.spotify.music`, SHA-256 `7C5E0F19EEEEEDAE4189300CDA62A17AC95E5AEB9B118A0D32F51355393DADB6`)
  - Config A (`spotify-9.2.6.2785-configA-default28-vi.apk`, `com.spotify.music`, SHA-256 `E32B27450C5E6A96E40DE151706DE67BE34E24F6BC03325B11988404EB910C42`)
  - Config C Clone (`spotify-9.2.6.2785-configC-clone-x0r-all54-vi.apk`, `com.spotify.music.x0r`, SHA-256 `4A995BFD2ADA1382334D723174A31B21727CF6B7EA89EEC3076191D6E3549830`)

| Verification Check | Result | Measured Evidence |
|---|---|---|
| Clean sideload install (`adb install -r`) | **PASS** | `rc=0 (Success)` in `10.3s` |
| On-device ART DEX verification (`cmd package compile -m verify -f`) | **PASS** | `rc=0 (Success)` in `7.05s` (verifies all 53 Wave 4+F patches & bytecode hooks) |
| Cold launch `SpotifyMainActivity` | **PASS** | Live PID `18157` (post-torture `19954`), baseline PSS `245,929 KB`, `0` LinkageError / `0` FATAL |
| Floating `X0R` pill & Dynamic Shortcut | **PASS** | `floating_pill_on_main=true`, `dynamic_shortcut_registered=true` (`zaxor_spotify_x0r_settings`) |
| Security (`exported="false"` external deep-link block) | **PASS** | External `am start -d zaxor-spotify://settings` cleanly blocked (`external_deeplink_blocked_exported_false=true`); Hub opens cleanly via real user tap on Floating `X0R` pill |
| Cosmos `PlayerBridge` runtime hook | **PASS** | Logcat: `Spotify X0R initialized (applied=52, safeMode=false, pkg=com.spotify.music)` & `Cosmos PlayerBridge attached (cx51)` |
| Bilingual VI/EN Hub, diacritic-free search & **13/13** Studio modals | **PASS** | `v1.50.0`, `28 / 52 đang bật` / `28 / 52 active`, `'hen gio'` search `true`, `VI → EN → VI` (`en=true`, `vi_leaks=0`, `vi_back=true`), **13/13** interactive modals `opened=true` (`AudioStudio`, `SleepTimer`, `ABLoop`, `SeekResume`, `CoverArtHD`, `EarHealth`, `TrashBin`, `Appearance`, `Stats`, `Backup`, `Diagnostics`, `ComfortShuffle`, `AppLock`) |
| Lifecycle torture (Home/Resume 2x) + Timestamp-scoped Logcat | **PASS** | Live PID `19954`, `0` FATAL, `0` VerifyError/NoSuchMethodError/ClassCastException, `0` ANR, `0` WindowLeaked |
| Config A (`Default-28`) + Config C Clone (`All-54` side-by-side) | **PASS** | Config A: `install rc=0`, `ART verify rc=0`, `applied=27`, `0` FATAL. Config C Clone (`com.spotify.music.x0r` coexisting beside Config A): `install rc=0`, `ART verify rc=0`, live PID `20991`, `applied=53`, `0` FATAL |
| Clean uninstall & dual FIFO lock release | **PASS** | Both `com.spotify.music` & `com.spotify.music.x0r` uninstalled (`rc=0`), locks released `COMPLETED` |

### Environment B — Physical ARM64 Xiaomi 12T Pro 120Hz AMOLED (`49d8c506`, Android 15 SDK 35, Fresh Wave 4+F Run)
- **Device Posture:** `22081212G` (`diting`), Android 15 (SDK 35), `arm64-v8a`, 120Hz AMOLED (rooted development device used for physical ARM64 + side-by-side coexistence + disk `SharedPreferences` diagnostics; APK runtime uses zero root)
- **Wave 4+F Artifact Live-Tested:** Config C (`spotify-9.2.6.2785-configC-clone-x0r-all54-vi.apk`, `com.spotify.music.x0r`, SHA-256 `4A995BFD2ADA1382334D723174A31B21727CF6B7EA89EEC3076191D6E3549830`)

| Verification Check | Result | Measured Evidence |
|---|---|---|
| Side-by-side install next to user's `com.spotify.music` (`9.2.4.2659`) | **PASS** | `rc=0 (Success)` in `12.29s` (`0` conflicting provider / duplicate permission errors) |
| On-device ARM64 ART DEX verification | **PASS** | `rc=0 (Success)` in `2.56s` |
| Cold launch `SpotifyMainActivity` & Floating `X0R` pill | **PASS** | Live PID `4361` (post `5571`), `floating_pill_on_main=true`, baseline PSS `265,108 KB` |
| Dynamic shortcut, `exported="false"` block & Cosmos `PlayerBridge` | **PASS** | `zaxor_spotify_x0r_settings` registered; external deep-link blocked (`true`); logcat `applied=53, safeMode=false, pkg=com.spotify.music.x0r` & `Cosmos PlayerBridge attached (cx51)` |
| Bilingual VI/EN Control Hub, diacritic-free search & **13/13** modals | **PASS** | `v1.50.0`, `28 / 53 đang bật` / `28 / 53 active`, `'hen gio'` search `true`, `en=true (vi_leaks=0)`, `vi_back=true`, **13/13** Studio modals `opened=true` (incl. `SeekResume`, `CoverArtHD`, `EarHealth`) |
| Timestamp-scoped Logcat audit | **PASS** | `0` FATAL, `0` VerifyError/NoSuchMethodError/ClassCastException, `0` ANR, `0` WindowLeaked |
| Clean uninstall & preservation of user's `com.spotify.music` | **PASS** | `com.spotify.music.x0r` uninstalled cleanly (`rc=0`); user's `com.spotify.music` (`9.2.4.2659`, `vc=148916405`, `lastUpdateTime=2026-12-03 12:26:13`) verified **100% untouched**; dual FIFO locks released `COMPLETED` |
