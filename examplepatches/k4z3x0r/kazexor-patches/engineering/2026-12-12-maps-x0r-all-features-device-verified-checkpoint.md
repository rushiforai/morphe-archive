# Engineering Checkpoint — Google Maps X0R Full All-Features Device Verification & 10 Live Fixes (2026-12-12)

- **Device:** Xiaomi `22081212G` (`49d8c506`, Android 15 / API 35, HyperOS, `1220x2712`, non-root)
- **Companion Auth:** MicroG-RE `v7.6.1` (`app.revanced.android.gms`, `versionCode=255070337`)
- **Installed Package:** `com.google.android.apps.maps.x0r` ONLY (verified `pm list packages maps` single-app guarantee, patched from `patches-1.115.1-dev.2.mpp` against stock Google Maps `v26.49.00.1032234246`, 45 patches applied, 58 runtime features active)
- **Build & Gates:**
  - `:extensions:maps:testDebugUnitTest` — **PASS**
  - `:patches:test --tests "app.zaxor.patches.maps.*"` — **PASS**
  - `:patches:checkAndroidApi` (AnimalSniffer API 26) — **PASS**
  - `:patches:jar` — **PASS**
  - `python scripts/provenance_attribution_gate.py --strict` — **PASS** (`sources=982 modified_by=0 patches=280 errors=0 warnings=0`)

## 10 Real-Device Bugs & UX Gaps Found and Fixed During Exhaustive QA

1. **Android 15 Edge-to-Edge Status Bar Overlap in `MapsX0RSettingsActivity`**:
   - Root cause: Top bar (`Trung tâm điều khiển Maps X0R` + Palette + Close) rendered at `y=30..156`, allowing Android 15 status bar to intercept taps on `Aurora Theme Studio`.
   - Fix: Applied `AuroraMotion.applySafeSystemBarInsets(root, 0, 0, 0, 720)` in `MapsX0RSettingsActivity.onCreate()`.
   - Device verification: **PASS** — Top bar shifted to `y=147..273`, 1-tap opens `Aurora X0R Studio`.
2. **`X0R` Floating Pill & `Live GPS HUD` Overlap with `Lớp bản đồ` (Map Layers)**:
   - Root cause: `X0R` (`132dp` = `396px`) overlapped Search `Lớp bản đồ` (`381..453px`); `Live GPS HUD` (`176dp` = `528px`) overlapped Home `Lớp bản đồ` (`507..579px`).
   - Fix: Positioned `X0R` at `205dp` (`615..698px`) in `MapsX0RRuntime.java` and `Live GPS HUD` at `248dp` (`762..822px`) in `MapsLiveHud.java`.
   - Device verification: **PASS** — Zero overlap across both Home and Search layouts.
3. **Incomplete In-Place Master Pause Teardown from Quick Cockpit Sheet**:
   - Root cause: `MapsX0RRuntime.syncActivityRuntimeOnStateChange()` omitted `MapsViewDeclutterAndZoomEngine`, `MapsWindshieldHudProjector`, `MapsFloatingMediaStrip`, `MapsSpeedCameraRadar`, and `MapsCarHostAndEvBridge`.
   - Fix: Added full controller sync inside `syncActivityRuntimeOnStateChange()` plus live receiver registration when enabling `THIRD_PARTY_ALERT_BRIDGE`.
   - Device verification: **PASS** — Toggling Master Pause ON in-place removes `0 km/h`, `+`, `−` immediately; toggling OFF restores all immediately.
4. **3 Patched Features Missing Explicit Hub Switches & Runtime Wiring**:
   - Root cause: `HUD_IMPERIAL` (mph/ft), `EXTERNAL_LINKS`, and `DISABLE_SURVEYS` had no UI Switch in `MapsX0RSettingsActivity`, `MapsExternalLinks.rewriteActivityIntent` was not wired in `LifecycleCoordinator`, and `DISABLE_SURVEYS` was not wired into `MapsViewDeclutterAndZoomEngine`.
   - Fix: Exposed all 3 `*Patched()`-gated switches in `MapsX0RSettingsActivity`, wired `MapsExternalLinks.rewriteActivityIntent(activity)` in `onActivityCreated`/`onActivityResumed`, and wired `MapsMapUiTweaks.shouldDisableSurveys()` in `MapsViewDeclutterAndZoomEngine`.
5. **Backup/Restore Row Only Exported & VietMap Bridge Silent When Uninstalled**:
   - Fix: Upgraded Backup row to 5-action dialog (`Export SAF JSON`, `Import SAF JSON`, `Copy Clipboard`, `Paste Clipboard`, `Reset Safe Defaults`), and added clear localized feedback / Unbind dialog for `MapsVietmapWidget`.
   - Device verification: **PASS** — All 5 Backup/Restore options render cleanly; VietMap row displays clean Toast when absent.
6. **Windshield HUD Bottom Control Bar Edge-to-Edge Padding**:
   - Fix: Applied `AuroraMotion.applySafeSystemBarInsets(bar, 12, 10, 20, 0)` in `MapsWindshieldHudProjector.java` so `Lật Gương` / `Đổi Màu` / `Thoát HUD` sit above the Android 15 gesture bar.
   - Device verification: **PASS** — `[MIRROR]` -> `[DIRECT]` flip, color cycling, and exit verified live.
7. **OLED Power-Saver Cockpit Double-Tap Exit & Localized Debug Export**:
   - Fix: Added real 420ms double-tap exit on `root` in `MapsOledPowerSaverActivity.java` (matching the hint text), removed dead unused `Intent share` and localized debug export toast in `MapsViewDeclutterAndZoomEngine.java`, and switched `MapsCarHostAndEvBridge` to `MapsAndroid18CompatGuard.safeRegisterReceiver`.
   - Device verification: **PASS** — Double-tap exits OLED cockpit cleanly; `maps_x0r_diag_*.txt` written to `zaxor_logs/`.
8. **`+/-` Navigation Zoom Cluster Stretched Full Screen Width (`12..1166px`)**:
   - Root cause: `divider` used `MATCH_PARENT` width inside a `WRAP_CONTENT` `LinearLayout`.
   - Fix: Fixed `divider` to `dp(activity, 28)` (`Gravity.CENTER_HORIZONTAL`) and buttons to `dp(activity, 44) x dp(activity, 44)`.
   - Device verification: **PASS** — Crisp right-edge capsule at `[1034,1216][1166,1348]` (`132px` wide).
9. **Double-Back to Exit Bypassed by Android 15 Predictive Back**:
   - Root cause: Google Maps `26.49` on Android 15 exits via `OnBackInvokedDispatcher`, bypassing legacy `onBackPressed()`.
   - Fix: Added API-33-outlined `Api33PredictiveBack` (`PRIORITY_DEFAULT` LIFO callback with 2-second temporary disarm on 1st root Back press) in `MapsDoubleBackExit.java` synchronized via `MapsX0RRuntime`.
   - Device verification: **PASS** — Verified live on Android 15 (1st Back stays inside `MapsActivity`).
10. **External Maps Links Manifest `<intent-filter>`**:
    - Fix: Added `ACTION_VIEW` `<intent-filter>` for `maps.apple.com`, `openstreetmap.org`, `waze.com`, and `plus.codes` on `MapsActivity` in `MapsCockpitAndPrivacyPatches.kt`.
    - Device verification: **PASS** — Launching `https://maps.apple.com/?ll=10.7725,106.6980&q=Ben+Thanh+Market` into `com.google.android.apps.maps.x0r` rewrote offline via `MapsExternalLinks.rewriteActivityIntent()` and pinned `Ben Thanh Market (10.772500, 106.698000 | QMCX+X5X Bến Thành, Hồ Chí Minh)` directly inside Maps X0R.

## Verified Hardware/Environment-Limited Items (Honest Status — Rule 16)
- `MapsCarHostAndEvBridge` Android Auto head-unit / BYD DiLink AAOS `CarPropertyManager` (`REAL_DEVICE_TEST_REQUIRED` — requires physical Android Auto head unit / BYD vehicle).
- `MapsVietmapWidget` live speed-limit feed (`MANUAL_TEST_REQUIRED` — VIETMAP LIVE app not installed on `49d8c506`; graceful absent-app Toast verified `PASS`).
- `MapsCornerAndGForceTelemetryEngine` `>= 2.8g` severe impact auto-SOS & `0–100 km/h` highway sprint (`REAL_DEVICE_TEST_REQUIRED` — unit-tested `PASS`; live accelerometer/lean/eco readout verified `PASS` on `49d8c506`).
- `MapsAppLock` Biometric/PIN prompt & `MapsPrivacyShield` `FLAG_SECURE` (`PASS` dialog & unit tests; left OFF cleanly after test so user is not locked out).

## Deep X-Ray DEX & All-48-Patch Audit Round 2 (Latest Stable `26.49.00.1032234246` / `patches-1.115.2-dev.1.mpp`)
- **Latest Stock Version Check:** `26.49.00.1032234246` (`versionCode=1068916962`, `minSdk=32`, `targetSdk=37`) is the latest Google Maps **Stable** release (`26.50.00` is currently Beta on APKMirror; not locally staged — `NOT_RUN` for Beta).
- **Dual-Profile Morphe Patch Verification:**
  - `45` patches (Recommended + MicroG-RE): **PASS** (`15.9s`, `0` errors/warnings, `maps_x0r_final.apk`).
  - `48/48` ALL patches (including all 4 opt-in: MicroG-RE, Custom Vector Adaptive Icon, Version Lock `2147483647`, User CA Trust): **PASS** (`15.7s`, `0` errors/warnings, `68/68` patch markers = `true`, live cold-launch + Explore + signed-in verified on `49d8c506` with `0` crashes/VerifyErrors).
- **6 Deep DEX Hook & Runtime Gaps Caught and Fixed in Round 2:**
  1. **Warm `MapsActivity.onNewIntent(Intent)` missed** (`Lmyb;->onNewIntent(Intent)V`, `regs=20`): Added `hookMapsActivityOnNewIntent()` in `MapsPatchKernel.kt` + `MapsX0RRuntime.interceptNewIntent(Activity, Intent)` (`2x` callsites injected). Live verified on `49d8c506`: firing `https://maps.apple.com/?ll=10.7725,106.6980&q=Ben+Thanh+Market` while `Highlands Coffee` was already open immediately switched pin to `Ben Thanh Market (10.772500, 106.698000 | QMCX+X5X Bến Thành, Hồ Chí Minh)` (`external_links.rewritten=1`), and `zaxor-maps://settings` launched `MapsX0RSettingsActivity` directly.
  2. **Standalone `mapsLocationProviderSwitcherPatch` & live `LocationManager` updates**: Added shared idempotent `ensureMapsLocationManagerHooked()` in `MapsPatchKernel.kt` hooking `getLastKnownLocation` (`3x`), `requestLocationUpdates` (`1x` Looper), `removeUpdates` (`1x`), and `isProviderEnabled` (`4x`) with leak-safe `WeakHashMap` `LocationListener` proxy + API 26 safe `MapsDeepPrivacyAndLocationEngine.isProviderAllowed()`.
  3. **Clean Share `Intent.putExtra(String, CharSequence)` leak**: Added `interceptIntentPutExtraCharSequence` (`3x` callsites caught alongside `212x` `String` overload).
  4. **Unwired `MapsShortLinkExpander` (`maps.app.goo.gl`)**: Wired `MapsShortLinkExpander.maybeExpandNewIntent()` into `onActivityCreated`, `onActivityResumed`, and `onNewIntent`. Live verified on `49d8c506`: opening `https://maps.app.goo.gl/7ihbizkby41m8TgBA` resolved to `Highlands Coffee 26 Đồng Khởi` with `short_link.expanded=1`.
  5. **Cronet Telemetry Blocker & `MapsUpdateGuard` declutter**: Wired `MapsDeepPrivacyAndLocationEngine.isBlockedTelemetryUrl()` into `MapsApiIdentityBridge.registerCronetStreamBuilder`/`rewriteCronetHeader*` (active only when `REMOVE_TELEMETRY=true`), wired `MapsUpdateGuard.shouldBlockUpdates()` into `MapsViewDeclutterAndZoomEngine`, and added fallback `@xml/zaxor_automotive_app_desc` resource generation in `mapsAnyCarHostAndEvTelemetryPatch`.
  6. **`hookMapsActivityOnBackPressed()` superclass walk & CharSequence-safe `all { it.toString() == "J" }`**: Note — in `26.49.00.1032234246`, `Lmyb;->onBackPressed()V` has `regs=1` (`p0` only, delegates directly to `OnBackPressedDispatcher`), so `Api33PredictiveBack` (`OnBackInvokedDispatcher`) handles Android 13–18 cleanly (verified **PASS** on Android 15); legacy `onBackPressed()` on `Lmyb` safely skips rather than corrupting `p0`.
- **Final X-Ray DEX & Live Hit Counters (`49d8c506`):**
  - `48` distinct bridge methods injected (`228x` `remapComposeSurface*`, `6x` offline limits/picker, `215x` Clean Share, `9x` LocationManager, `2x` `interceptNewIntent`, `230x` gRPC status observer, `68x` generic header bridges, `58x` Cronet header bridges, `75x` MessageDigest self-cert bridges, `22x` GMS bindService router).
  - Real device diagnostic export (`maps_x0r_diag_*.txt`) confirmed live hook hits: `api_identity.grpc_pkg=32`, `api_identity.grpc_cert=32`, `api_identity.digest_sha1=18`, `api_identity.header_pkg=17`, `api_identity.header_cert=17`, `api_identity.cronet_auth_to_apikey=15`, `api_identity.location_stock_gms=1`, `short_link.expanded=1`, `external_links.rewritten=1`, `display.high_refresh=1`.
  - Final phone state: ONLY `package:com.google.android.apps.maps.x0r`, `FINAL_FATAL_COUNT=0`, Gradle + AnimalSniffer API 26 + `scripts/provenance_attribution_gate.py --strict` all **PASS**.
