# Google Maps (`com.google.android.apps.maps`) — Verification & Test Results

> **Verified Supported APKs (`COMPATIBILITY_MAPS`):**
> - **`26.47.00.1022347503`** (`versionCode: 1068892333`, `minSdk: 29`, `arm64-v8a`, Google LLC official sig `7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053`)
> - **`26.44.06.1006895251`** (`versionCode: 1068856906`, `minSdk: 29`, `arm64-v8a`)
>
> **Final Tested Wave 6 APKs (`101` total / `89` default-ON, Passed `apksigner verify`, `dexdump -c` `14/14` & Dual-Device Non-Root Audit):**
> 1. **`26.47.00` Default Wave 6 (89/89 default patches):** `app.zaxor.android.apps.maps` (`zaxor-maps-26.47.00-waveC-default.apk`) — `105,785,191` bytes — SHA-256: `73011C0C071AEEF7FDD345464B687193ACC1FD929A20A26AA3C825141E104A6A`
> 2. **Wave 5 `26.44.06` Default Baseline (85/85):** `app.zaxor.android.apps.maps` (`zaxor-maps-2644-w5-default.apk`) — `275,471,046` bytes — SHA-256: `2A5611397FA7068C83B1EB8ECE68EF83FBE9F262DE384D5938E4196465AF57E7`
> 3. **`26.49.00.1032234246` Non-Destructive Probe (SHA-256 `E36B7A73...8133`):** `62/89` default patches matched cleanly (`RC=0` with `--continue-on-error`; NOT advertised in `COMPATIBILITY_MAPS` until remaining projection/voice classes are remapped).
>
> *(Wave 4 Full Opt-In `91/91` profiles for `26.47.00` & `26.44.06` remain verified on `app.zaxor.android.apps.maps.microg`, `vc=2147483647`.)*

---

## 1. Automated Unit Tests, API Compliance & Coordinator Suite

| Suite | Command | Result | Highlights |
|---|---|---|---|
| **Maps Java Extension JUnit Suite** | `.\gradlew :extensions:maps:test` | **PASS (Exit 0)** | Full Wave 1–5 regression suite covering all Wave 1–4 modules PLUS all Wave 5 helpers & audit regressions (`MapsSpeedLimitAlert` clamp/hysteresis/cooldown/`>85 m/s` glitch rejection/clock-skew; `MapsDrivingGuard` 45m trigger/snooze/`>=10m` stationary & gap reset; `MapsThermalShield` `-40..120 °C` range, `2 °C` hysteresis & `HOT` badge; `MapsScreenComfort.computeEffectiveBrightness` unified boost+thermal reconciler; `MapsSosCard` offline payload & Virtual GPS warning; `MapsQuickNotes` 128 KB cap, `FORMAT`/Bidi/surrogate sanitizer, post-sanitize empty title rejection & `quick_notes_*` PII backup exclusion; `MapsAppLock.isLockedOrUnauthenticatedAt` background-timeout fail-closed check). |
| **Maps Car Projection JUnit Suite** | `.\gradlew :extensions:maps-car:test` | **PASS (Exit 0)** | Verifies hardened `HostPolicy` recognized-host allowlist (rejects unknown apps even when UID matches), `NativeCarService` session/lifecycle & `MapsAppLock` fail-closed guard, and `ProjectionRenderer.nativeIntent()` untrusted extra stripping (`ProjectionSavedStateTest`). |
| **AnimalSniffer Android API 26 Check** | `.\gradlew :patches:test :patches:checkAndroidApi :patches:assemble` | **PASS (Exit 0)** | All **97** Kotlin Google Maps patches pass `:patches:test` and Android API 26 binary compatibility with zero signature violations. |
| **Shared-Device FIFO Coordinator Suite** | `python tools/device-coordinator/test_device_coordinator.py` | **PASS (3/3 suites, 3.48s)** | Verifies OS named mutex race serialization, strict FIFO head promotion, dead-owner recovery, SHA-256 hashed tokens, `queue_secret`, fail-closed state, and blocked disruptive ADB subcommands. |

---

## 2. Strict APK Patching, Cross-DEX Verification & Signing (Wave 5 Builds)

| Build Profile | Target Version | Patches Applied | DEX Verification (`--validate` + `dexdump -c`) | `apksigner` | Static Non-Root Audit |
|---|---|---|---|---|---|
| **Wave 5 Default Stable (`app.zaxor.android.apps.maps`)** | `26.47.00.1022347503` | **85 / 85** (0 failed) | **OK (`73,785` classes; `dexdump -c` `14 / 14` PASS)** | **Verifies (`CN=Morphe`)** | `43` perms (`0` forbidden), `0` root tokens |
| **Wave 5 Default Stable (`app.zaxor.android.apps.maps`)** | `26.44.06.1006895251` | **85 / 85** (0 failed) | **OK (`73,776` classes; `dexdump -c` `14 / 14` PASS)** | **Verifies (`CN=Morphe`)** | `43` perms (`0` forbidden), `0` root tokens |

---

## 2C. Wave 6 Real-Device Acceptance Verification (`49d8c506` Android 15 + `127.0.0.1:16544` Non-Root Android 12)

Executed on the **exact final signed Wave 6 APK** (`zaxor-maps-26.47.00-waveC-default.apk`, SHA-256 `73011C0C071AEEF7FDD345464B687193ACC1FD929A20A26AA3C825141E104A6A`, `89/89` default patches out of `101` total, `14/14` DEX `dexdump -c` PASS, `apksigner verify RC=0`):

| Device & Environment | Verification Gate | Result | Measured Evidence |
|---|---|---|---|
| **Xiaomi 12T Pro (`49d8c506`, Android 15 / API 35, `arm64-v8a`, Dual-FIFO)** | Streamed Non-Root Install + ART `dex2oat` Verify | **PASS** | `adb install -r` **`Success`** in `11.02s`, `cmd package compile -m verify -f` **`Success`**. |
| **Xiaomi 12T Pro (`49d8c506`, Android 15)** | Cold Launch, `geo:` Deep-Link & Wave 6 Hub + Nav Verification | **PASS** | `cold_launch_alive: True`, `geo_intent_alive: True`, `customization_hub_profiles: True` (Master Pause + 1-Tap Driving Profiles), `nav_waveC_features: True` (Cockpit Night Vision + Digital Compass & Parked-Car Radar + Offline GPX Importer). |
| **Xiaomi 12T Pro (`49d8c506`, Android 15)** | Process Logcat Hygiene & Memory Footprint | **PASS** | **`0` FATAL / `VerifyError` / `LinkageError` / `NoSuchMethodError` / `ANR`**, **`TOTAL PSS: 268,024 KB`**, Dual-FIFO locks released cleanly. |
| **ASUS_AI2205_A (`127.0.0.1:16544`, Android 12 / API 32, Genuine Non-Root `SU=NO_SU`, Dual-FIFO)** | Genuine Non-Root Streamed Install + ART `dex2oat` Verify | **PASS** | `adb install -r` **`Success`** in `10.18s`, `genuine_non_root: True` (`NO_SU`), `art_verify: True` (`14/14` DEX verified), `zero_fatals: True`, Dual-FIFO locks released cleanly. |

---

## 2B. Wave 5 Real-Device Acceptance Verification (`49d8c506` Android 15 + `127.0.0.1:16544` Non-Root Android 12)

Executed on the **exact final signed Wave 5 APK** (`zaxor-maps-2647-w5-default.apk`, SHA-256 `A0332ED422A914AE7FAEE65C7D58FD859644FAB9791CB281ED6D05469DDFB633`, `85/85` default patches):

| Device & Environment | Verification Gate | Result | Measured Evidence |
|---|---|---|---|
| **Xiaomi 12T Pro (`49d8c506`, Android 15 / API 35, `arm64-v8a`, FIFO `maps-wave5-e2e-v3-53e79bede2`)** | Clean Non-Root Streamed Install + ART `dex2oat` Verify | **PASS** | `adb install -r -d` **`Success`** in `11.01s` (`vc=1068892333`, `minSdk=29`), `cmd package compile -m verify -f` **`Success`**. |
| **Xiaomi 12T Pro (`49d8c506`, Android 15)** | Cold Launch, `geo:` Handoff & Real Home → Warm Resume (`onPause` → `onResume`) | **PASS** | Cold launch **`906 ms`** (`PID=15828`, strictly unprivileged `u:r:untrusted_app` `u0_a363`), `geo:21.028511,105.854165?q=Hoan+Kiem+Lake+Hanoi` **`Status: ok` (`9 ms`)**, Home → Warm Resume **`206 ms`** (`PID=15828` intact). |
| **Xiaomi 12T Pro (`49d8c506`, Android 15)** | Process Logcat Hygiene & Memory Footprint | **PASS** | **`327` PID logcat lines**, **`0` FATAL / `VerifyError` / `LinkageError` / `NoSuchMethodError` / `IntentReceiverLeaked`**, **`0` crash buffer matches**, **`TOTAL PSS: 291,445 KB` (`284.6 MB`)**, FIFO lock cleanly released (`VERIFIED`). |
| **ASUS_AI2205_A (`127.0.0.1:16544`, Android 12 / API 32, Genuine Non-Root `SU=NO_SU`)** | Non-Root Streamed Install & Android 12 ART Bytecode Verification | **PASS** | `adb install -r -d` **`Success`** (`8.4s`), `cmd package compile -m verify -f` **`Success`** (`14/14` DEX verified cleanly without root; stock Google `arm64-v8a` `libgoogle3.so` hits MuMu x86_64 emulator `libtcb.so` translator limitation on native load — zero Java/DEX errors). |

---

## 3. Historical Wave 4 Real-Device Full 17-Gate E2E Suite (`49d8c506`, Xiaomi 12T Pro, Android 15 — 17/17 PASS)

Executed on the **exact final signed Wave 4 APKs above** under exclusive FIFO ownership (`coordinator_job_id: job-a942325b5496`, cleanly released `ok=True`). Every APK ran strictly as an unprivileged Android user app (`app_uid: 10360`, installed via standard non-root `adb install`).

| # | Acceptance Gate | Result | Measured Evidence |
|---|---|---|---|
| 1 | **Clean Non-Root Streamed Install (`26.47.00` Default 80-Patch)** | **PASS** | `adb install zaxor_maps_wave4_2647_default.apk` succeeded in **`11.45s`** (`Performing Streamed Install / Success`). |
| 2 | **Cold Launch & Unprivileged Sandbox** | **PASS** | Cold start **`1,334 ms`**, PID `10223`, unprivileged **`app_uid: 10360`**, `0 FATAL EXCEPTION`, `0` linkage/VerifyError across `4,327` startup Logcat lines. |
| 3 | **Warm Launch & Memory Footprint** | **PASS** | Warm launch **`256 ms`**, **`293,290 KB` (`286.4 MB`)** Total PSS. |
| 4 | **Account Sheet → Customization Hub (User Tap)** | **PASS** | Tapped `selected_account_disc` → verified `Customization` & `Local saved` rows → opened **Zaxor Maps Customization Hub** cleanly. |
| 5 | **Hub Live Search Wave 4 (`vietmap` + `dpi`)** | **PASS** | Typing `vietmap` matched VietMap/WYN/Waze Mod Companion Setup; typing `dpi` matched Custom Display Density (`vietmap_matched: true`, `dpi_matched: true`). |
| 6 | **Keep Awake + Live HUD + Brightness 90% + Night Dimmer 35% + Immersive + Wave 4 UI Rows + Cold-Restart Persistence** | **PASS** | Verified Watermark, DPI & Auto Night Dimmer rows visible; toggled all 5 live → verified **`fl=KEEP_SCREEN_ON`** + **`brt=0.9`** + HUD pill → survived **`am force-stop`** cold restart (`keep_screen_on: true`, `brightness: 0.9`, `hud_persist: true`). |
| 7 | **Wave 4 Privacy Shield (`FLAG_SECURE`) & Hide Controls** | **PASS** | Verified Ask Maps, Video Autoplay & Surveys/Shake Feedback rows visible; selected Full Shield → verified **`SECURE`** flag live on `MapsActivity` window. |
| 8 | **Wave 4 Virtual GPS Teleport (Tokyo) & Offline Controls** | **PASS** | Verified 4G/5G Offline Mobile Data & External Map Links rows visible; selected Teleport Pin → Tokyo → verified **`[VIRTUAL]`** live in HUD. |
| 9 | **Wave 4 Master Pause Full Lifecycle (ON → OFF)** | **PASS** | Master Pause ON cleared `FLAG_KEEP_SCREEN_ON`, `FLAG_SECURE`, `screenBrightness`, and detached Live HUD; Master Pause OFF restored all 4 cleanly. |
| 10 | **Wave 4 Parking Spot Saver + Trip Computer Live HUD Badges** | **PASS** | Verified Speed-Cam Full Audio & Alert Options row visible; saved 60m Parking Spot + started Trip Computer → verified **`[VIRTUAL] [P 1h] TRIP 0.0km 0₫ · -- · -- · ±8m`** live in HUD! |
| 11 | **Wave 4 External Map Link Offline Rewrite (Apple Maps → `geo:`)** | **PASS** | Launched `https://maps.apple.com/?ll=21.028511,105.854165&q=Hoan%20Kiem%20Lake` into `MapsActivity` → `Status: ok`, PID alive, and `external_links.rewritten` recorded in Diagnostics. |
| 12 | **Wave 4 VietMap Live / WYN / Waze Mod Companion Row** | **PASS** | Opened `Camera tốc độ & Nguồn ngoài` → verified `VIETMAP LIVE / WYN / Waze Mod / xADAS` companion setup row visible cleanly. |
| 13 | **Wave 4 Live Diagnostics (All 12 Wave 4 Modules + All 9 Live Hook Hits), SAF `.json`, VI↔EN & Safe Reset** | **PASS** | Verified SAF `.json` rows, **`missing_wave4_modules: []`** (all 12 Wave 4 `[v]` modules present), **`missing_expected_hits: []`** (`keep_awake.on`, `hud.attached`, `privacy.flag_secure`, `comfort.brightness`, `comfort.dimmer`, `display.immersive`, `external_links.rewritten`, `parking.saved`, `trip_computer.started`), switched live to English, and confirmed Safe Reset cleared `KEEP_SCREEN_ON`, `SECURE`, and `screenBrightness`. |
| 14 | **Live Maps `geo:` Search & Zero Sponsored Cards** | **PASS** | `geo:0,0?q=Hoan+Kiem+Lake+Hanoi` loaded real results with **0** sponsored cards. |
| 15 | **Full-Session Logcat Hygiene (`26.47.00`)** | **PASS** | **`88,210` Logcat lines** scanned across entire 17-gate run: **`0` FATAL EXCEPTION**, **`0` VerifyError / NoSuchMethodError / NoSuchFieldError / ClassNotFoundException / Resources$NotFoundException / LinkageError**. |
| 16 | **91-Patch Full Opt-In (`26.47.00`) Side-by-Side Install, `versionCode=2147483647` & Launch** | **PASS** | `app.zaxor.android.apps.maps.microg` installed side-by-side, verified `versionCode=2147483647` on device, cold-launched with PID alive and `0` fatals, then cleanly uninstalled. |
| 17 | **Multi-Version Live Verification: `26.44.06.1006895251` Default 80-Patch Install, Launch & Hub** | **PASS** | Installed `zaxor_maps_wave4_2644_default.apk`, verified `versionName=26.44.06.1006895251`, cold-launched with PID alive, opened Zaxor Customization Hub cleanly on 26.44 with **`0` fatals / `0` linkage errors**, then restored `26.47.00` cleanly. |

---

## 4. Independent Specialist Reviews (Wave 2 + Wave 3 + Wave 4 + Wave 5)

- **Wave 5 Independent Security & Privacy Audit (`security-auditor`):** Re-audited after remediation — **VERDICT: PASS (`0 Critical / 0 High / 0 Medium / 0 Low open`)**. Resolved `MapsAppLock` / `MapsPrivacyShield` `AlertDialog` bypass via `MapsWindowSecurity.secureDialog()` + `dismissAllSensitiveDialogs()`, pre-`onResume` background-timeout evaluation in `MapsAppLock.isLockedOrUnauthenticatedAt()`, `MapsThermalShield` `ApplicationContext` `BroadcastReceiver` + API 33+ `RECEIVER_NOT_EXPORTED` + action/temp bounds, isolated `zaxor_maps_quick_notes` prefs + `128 KB` JSON cap + `Character.FORMAT`/surrogate sanitization, and single-transform anti-double-jitter HUD tracking.
- **Wave 5 Independent Senior Code Review (`code-reviewer`):** Re-reviewed after remediation — **VERDICT: APPROVE** (independently re-ran `:extensions:maps:testDebugUnitTest :extensions:maps-car:testDebugUnitTest :patches:test :patches:checkAndroidApi` → `BUILD SUCCESSFUL`). Resolved brightness ownership reconciliation via unified `MapsScreenComfort.reconcileBrightness()`, `MapsDrivingGuard` `minDistance=0f` + `>=10m` gap/stationary reset + live banner text update, live sticky battery % & full `Location` altitude/accuracy in `MapsSosCard`, `>85 m/s` speed glitch rejection & clock-skew safety, and `-1` picker pre-selection for non-preset imported values.
- **Wave 2, Wave 3 & Wave 4 Independent Senior Code Reviews (`code-reviewer`):** Reviewed every Zaxor Java class, Kotlin patch, and coordinator script across all waves. Remediated 100% of Critical, High, Medium, and Low findings (Wave 4 highlights: `HideMapWatermarkPatch` `addInstructionsAtLabel` + `move-object/from16` branch-label & 16-bit register safety, `TripComputerPatch` standalone `LocationListener` when Live HUD is OFF + long-pause/glitch re-anchor + synchronized `summaryLine`, `MapsExternalLinks` anchored full-precision coordinate regexes + Bing destination `lastIndexOf("pos.")` + legacy OSM `?lat=&lon=` + 8-char Plus Code, `NativeNavigationPatch` / `NativeContentBindings` `registerCount >= 4` + structural 26.47 detection + symmetric 26.47 validation, verified `IF_EQZ`/`IF_NEZ` polarity guards on Wave 4 bytecode patches, and `MapsScreenComfort` live foreground dusk/dawn boundary `Handler` timer).
- **Wave 2, Wave 3 & Wave 4 Independent Security & Privacy Audits (`security-auditor`):** Confirmed **0 root tokens** and **0 forbidden permissions** across all 4 APKs; remediated 100% of findings (Wave 4 highlights: `HostPolicy` strict recognized-host allowlist + `NativeCarService` fail-closed `MapsAppLock.isLockedOrUnauthenticated()` check + `ProjectionRenderer.nativeIntent()` untrusted extra stripping; `MapsExternalLinks` strict `java.net.URI` authority/port/userinfo checks + BiDi/ISO control stripping + path-scoped manifest `<intent-filter>`s + `MapsAppLock` fail-closed `onCreate`/`onNewIntent`; `MapsParkingSpot` fail-closed Teleport & Privacy Jitter handling + paren/BiDi note sanitization + `parking_*` PII backup exclusion; honest Companion Setup relabeling & Master Pause gating in `MapsVietnamAlerts`; and defense-in-depth `ZaxorMapsPrefs.isSensitiveKey()` + strict currency validation).
