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
