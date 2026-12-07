# Spotify X0R — Verified Test Results & Artifact Provenance (`v1.45.0` · Wave 2 + Wave E5.1 · 44 Patches)

> **Verification Date:** 2026-12-07 · **Morphe CLI:** `morphe-desktop-2.6.3-all.jar` · **Android Build Tools:** `36.0.0` · **Coordinator Protocol:** Dual Host-Wide FIFO (`scripts/device_coordinator.py` + `tools/device-coordinator/zaxor_device_coordinator.py`, both self-tested & cleanly released)

---

## 1. Cryptographically Verified Input Stock APKs

| Stock Baseline | Version / Code | ABIs | Size (Bytes) | SHA-256 | Signature Verification |
|---|---|---|---|---|---|
| `com.spotify.music_9.2.6.2785-stock.apk` | `9.2.6.2785` (`149179431`, `targetSdk=37`) | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` | `159,650,794` | `C046380C5CF0C069CD6AC13E645B99BD808CA59996C07BA3559762B217E465DE` | `apksigner rc=0`, official Spotify AB (`6505b181933344f93893d586e399b94616183f04349cb572a9e81a3335e28ffd`) + Google Source Stamp |
| `com.spotify.music_9.2.4.2659-stock.xapk` (`base_924.apk`) | `9.2.4.2659` (`148916405`, `targetSdk=37`) | `arm64-v8a` base | `98,886,328` (XAPK) | `CA4A8DBFCD39BFA00DB755E5EAA60A563B0F625D43D9128347A273FFE8B4322F` | `apksigner rc=0`, identical official Spotify AB certificate |

> **Honest Upstream Note (`9.2.8.2978`):** Spotify `9.2.8.2978` (published 2026-12-06 on Uptodown, Universal 4-ABI, `153.83 MB`, Uptodown SHA-256 `85959e0a05faf7d814f6ede4865840ae3204665896363d0372eb7ab20a7033a8`) was observed during upstream checks but was **not** locally acquired due to browser `.apk` download blocking + Cloudflare Turnstile / APKPure Cloudflare 403 (zero bypass attempted). Only locally verified stock baselines (`9.2.6.2785` and `9.2.4.2659`) are claimed as verified targets.

---

## 2. Verified Final Wave 2 Patched APK Artifacts (`--validate`, `apksigner`, `dexdump -c`)

| Config | Target Stock | Package ID / Label | Applied Patches | `apksigner` | `dexdump -c` | Final Artifact SHA-256 |
|---|---|---|---|---|---|---|
| **Config A (Default-23 VI)** | `9.2.6.2785` | `com.spotify.music` / `Spotify` (`vc=149179431`, `USE_BIOMETRIC=false`, `QUERY_ALL=false`) | **23** (1 base + 22 defaults) | `rc=0` PASS | `16/16 DEX` PASS (`0` bad) | `37CC7E4E914878CAD1DB57027044C5BBC6B91FF785CBE5876B989CECB8138405` |
| **Config B (All-43 VI)** | `9.2.6.2785` | `com.spotify.music` / `Spotify X0R` (`vc=2147483647`, `USE_BIOMETRIC=true`, `QUERY_ALL=false`) | **43** (1 base + 42 features) | `rc=0` PASS | `16/16 DEX` PASS (`0` bad) | `B9659A2CE62AFAC800915D5288D10D9492018EF3B471CC768BF93A7AF72E69E3` |
| **Config C (All-44 Clone VI)** | `9.2.6.2785` | `com.spotify.music.x0r` / `Spotify X0R` (`vc=2147483647`, `USE_BIOMETRIC=true`, `QUERY_ALL=false`) | **44** (1 base + 43 features) | `rc=0` PASS | `16/16 DEX` PASS (`0` bad) | `B64D9F67243B99EDB3031F66BD1F0815078281891D649DC5E7DCE2C573BF9004` |
| **Config D (Multi-Version All-44 VI)** | `9.2.4.2659` | `com.spotify.music.x0r` / `Spotify X0R` (`vc=2147483647`, `USE_BIOMETRIC=true`, `QUERY_ALL=false`) | **44** (1 base + 43 features) | `rc=0` PASS | `16/16 DEX` PASS (`0` bad) | `BC4386E247911CCF71C3B3246D12A8317530C36F71F0EF2BEEDB7677A2922996` |

All 4 configurations patched with `--validate` (`patches-1.40.0.mpp`) with **0 warnings** and **0 errors** across BOTH `9.2.6.2785` AND `9.2.4.2659`, confirming exact structural hooks on both versions: Cosmos `NativeRouter` holder (`shutdownHooks=1` branch-safe), `enable_fullscreen_track_change` (`Lp/pt4;->b()Z` / `Lp/ys4;->a()Z`), field-bound `create_button_enabled` (`Lp/xto;<init>` / `Lp/mmo;<init>`, `field=c`), `create_menu_entry_point_enabled` (`Lp/bm4;->b()Z` / `Lp/ll4;->a()Z`), `luc_create_menu_enabled`, `canvas_enabled` (`Lp/la6;->b()Z` / `Lp/j96;->a()Z`), `explicit_canvas_enabled`, `enable_video_interceptor_overlay`, 3 Concerts flags, `MediaProvider.openFile` `BIND_APPWIDGET`, `HomeStructure.sections_` `ProtobufList`, `AndroidAutoSupport` 4/4 hooks (zero `QUERY_ALL_PACKAGES`), Activity-verified `setRequestedOrientation` (4 sites), `Typeface.createFromAsset`/`Resources.getFont` (icon-font safe), 4-layer `SanitizeSharingLinks` (incl. 29 Share Sheet `Intent.putExtra(EXTRA_TEXT)` sites on 9.2.6 / 27 on 9.2.4), `AudioStudio DSP` (7 sites), `MediaFilter` (59 calls), `DisableHaptics` (33 calls), `DisablePlayAutoUpdates` (47 `PackageInfo` sites), and `SpotifyMainActivity` superclass `dispatchKeyEvent`/`onBackPressed` hooks.

---

## 3. Build, API 26, Unit, Contract, Code Review & Visual QA Results

| Suite | Result | Details |
|---|---|---|
| `:extensions:spotify:test` | **PASS** | **12/12** JUnit 4 tests (URL sanitization, Share Sheet `Intent.putExtra` `String` & `CharSequence` preservation, canonical URI strict validation, icon-font exclusion, Master Pause security count, Fisher-Yates & cooldown, strict `ProtobufList` `mutableCopyWithCapacity` + fail-open, live Esperanto position extrapolation, `PackageInfo` package scoping, A-B loop, allowlist JSON + hostile type-confusion + PIN preservation, VI/EN diacritic folding, MediaFilter) |
| `:patches:test` | **PASS** | **127/127** tests across all **10 apps** including `SpotifyExtensionSyncTest` (4/4: 44 patches metadata/signature, 43/43 1:1 `SpotifyFeatureId`↔`SpotifyPatchFeature`, auto-extracted Kotlin→Java DEX bridge audit, 0 hardcoded `L[a-z]{1,2}/*` across Kotlin & Java, 0 root/DRM/piracy/ad-bypass/security-bypass tokens) |
| `:patches:buildAndroid` (`checkAndroidApi`) | **PASS** | AnimalSniffer Android API 26 verification passed with 0 errors across all **871** patches |
| Full 10-App Extension Suites | **PASS** | `:extensions:messenger:test`, `:extensions:zalo:test`, `:extensions:locket:test`, `:extensions:maps:test`, `:extensions:instagram:test`, `:extensions:soundcloud:test`, `:extensions:netflix:test`, `:extensions:threads:test`, `:extensions:chess:test`, `:extensions:spotify:test` |
| Coordinator Self-Tests | **PASS** | `scripts/test_device_coordinator.py` (8/8 OK) + `tools/device-coordinator/test_device_coordinator.py` (3/3 OK) |
| Independent Adversarial Code Review | **APPROVE (32/32 Resolved)** | Wave 1 (`18/18`) + Wave 2 (`14/14`: 1 Blocker, 4 High, 3 Medium, 5 Low, 1 Nit — `SP-008`–`SP-013`) all resolved, unit-tested, rebuilt, repatched, re-verified on both devices, and independently re-reviewed **`APPROVE` (0 remaining)** |
| Independent Visual Screenshot QA Re-Audit | **PASS (4/4)** | All 4 freshly captured Wave 2 screenshots (Xiaomi 12T Pro Android 15 VI/EN + Android 12 Emulator VI/EN) verified: `v1.40.0` subtitle, exact `22/43` & `43` (Xiaomi) and `22/42` & `42` (Emulator) badges/search hints, `#1ED760`/`#FFFFFF` ON & `#34443C`/`#D5E0DA` OFF switches, fading chip edges, harmonized 3×4 Quick Tools grid, `0` VI/EN leaks |

---

## 4. Coordinated Real-Device Verification Results (Wave 2 Final Artifacts)

### Environment A — Genuine Non-Root Android 12 (`127.0.0.1:16544`)
- **Device Posture:** `ASUS_AI2205_A`, Android 12 (SDK 32), `x86_64`, `ro.build.tags=release-keys`, `ro.debuggable=0`, `su` absent (**100% genuine non-root**)
- **Primary Artifact Tested:** Config B (`spotify-9.2.6.2785-configB-all43-vi.apk`, `com.spotify.music`, SHA-256 `B9659A2CE62AFAC800915D5288D10D9492018EF3B471CC768BF93A7AF72E69E3`) + Config A spot-check (`37CC7E4E914878CAD1DB57027044C5BBC6B91FF785CBE5876B989CECB8138405`)

| Verification Check | Result | Measured Evidence |
|---|---|---|
| Clean sideload install (`adb install -r`) | **PASS** | `rc=0 (Success)` in `13.28s` |
| On-device ART DEX verification (`cmd package compile -m verify -f`) | **PASS** | `rc=0 (Success)` in `8.57s` |
| Cold launch `SpotifyMainActivity` | **PASS** | Live PID `3028`, baseline PSS `247,775 KB`, `0` LinkageError / `0` FATAL |
| Floating `X0R` pill on `SpotifyMainActivity` | **PASS** | Rendered cleanly (`floating_pill_on_main=true`) |
| Dynamic `ShortcutManager` launcher shortcut | **PASS** | `zaxor_spotify_x0r_settings` registered for `com.spotify.music` |
| Cosmos `PlayerBridge` runtime hook | **PASS** | Logcat: `ZaxorSpotify: Spotify X0R initialized (applied=42, safeMode=false, pkg=com.spotify.music)` & `Cosmos PlayerBridge attached (cx51)` |
| Cold-start deep link `zaxor-spotify://settings` (VI) | **PASS** | Hub opened (`v1.40.0`, `22 / 42 đang bật`, `Tìm nhanh 42 tính năng (không dấu)…`), 100% Vietnamese labels |
| Diacritic-free Vietnamese search (`"hen gio"`) | **PASS** | Matched `Đồng hồ hẹn giờ tắt nhạc`, cleared via dedicated `Xóa tìm kiếm` button |
| 3-way language round-trip (`VI → EN → Auto → VI`) | **PASS** | Switched cleanly to pure English (`0` Vietnamese diacritic leaks, `0` `BẬT`/`TẮT` switch leaks) and cycled back to Vietnamese |
| Category chips & 10 Studio sub-modals | **PASS** | All 4 visible category chips + **10/10** interactive modals opened & dismissed cleanly (`AudioStudio`, `SleepTimer`, `ABLoop`, `TrashBin`, `Appearance`, `Stats`, `Backup`, `Diagnostics`, `ComfortShuffle`, `AppLock` — all `true`) |
| Toggle persistence across `am force-stop` | **PASS** | Verified state persisted across full process kill & relaunch (atomic `SharedPreferences.commit()`) |
| Lifecycle torture (Home/Resume 2x) + Logcat audit | **PASS** | Live PID `4631`, `0` FATAL, `0` VerifyError/runtime errors, `0` ANR, `0` WindowLeaked |
| Config A (`Default-23`) spot-check | **PASS** | `install rc=0`, `ART verify rc=0`, `applied=22`, `0` FATAL, `0` verify errors |
| Clean uninstall & dual FIFO lock release | **PASS** | `adb uninstall rc=0`, locks released `COMPLETED` (`active: null, queue_length: 0`) |

### Environment B — Physical ARM64 Xiaomi 12T Pro 120Hz AMOLED (`49d8c506`, Android 15 SDK 35)
- **Device Posture:** `22081212G` (`diting`), Android 15 (SDK 35), `arm64-v8a`, 120Hz AMOLED (rooted development device used for physical ARM64 + side-by-side coexistence + disk `SharedPreferences` diagnostics; APK runtime uses zero root)
- **Primary Artifact Tested:** Config C (`spotify-9.2.6.2785-configC-clone-x0r-all44-vi.apk`, `com.spotify.music.x0r`, SHA-256 `B64D9F67243B99EDB3031F66BD1F0815078281891D649DC5E7DCE2C573BF9004`)

| Verification Check | Result | Measured Evidence |
|---|---|---|
| Side-by-side install next to user's `com.spotify.music` (`9.2.4.2659`) | **PASS** | `rc=0 (Success)` in `14.07s` (`0` conflicting provider / duplicate permission errors) |
| On-device ARM64 ART DEX verification | **PASS** | `rc=0 (Success)` in `2.68s` |
| Cold launch `SpotifyMainActivity` & Floating `X0R` pill | **PASS** | Live PID `20324`, `floating_pill_on_main=true`, baseline PSS `267,378 KB` |
| Dynamic shortcut & Cosmos `PlayerBridge` runtime hook | **PASS** | `zaxor_spotify_x0r_settings` registered for `com.spotify.music.x0r`; logcat `applied=43, safeMode=false, pkg=com.spotify.music.x0r` & `Cosmos PlayerBridge attached (cx51)` |
| Bilingual VI/EN Control Hub, diacritic-free search, 10/10 modals, toggle persistence | **PASS** | `v1.40.0`, `22 / 43 đang bật`, `en=true (vi_leaks=0)`, `vi_back=true`, **10/10** Studio modals `true`, toggle persistence across `am force-stop` `true` (post-lifecycle PID `21713`), root-diag `zaxor_spotify_patches.xml` verified on disk |
| Timestamp-scoped Logcat audit | **PASS** | `0` FATAL, `0` VerifyError/NoSuchMethodError/ClassCastException, `0` ANR, `0` WindowLeaked (only 1 benign GMS `FlagStore` signature warning expected on custom-signed clone packages) |
| Clean uninstall & preservation of user's `com.spotify.music` | **PASS** | `com.spotify.music.x0r` uninstalled cleanly (`rc=0`); user's `com.spotify.music` (`9.2.4.2659`, `vc=148916405`, `lastUpdateTime=2026-12-03 12:26:13`) verified **100% untouched**; dual FIFO locks released `COMPLETED` (`active: null, queue_length: 0`) |
