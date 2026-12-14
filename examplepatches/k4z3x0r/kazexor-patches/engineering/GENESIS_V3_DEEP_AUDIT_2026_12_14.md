# KAZEXOR GENESIS V3 — Deep Audit & Physical Device QA Checkpoint (2026-12-14)

- **Branch:** `dev`
- **Bundle Verified:** `patches-1.137.0-dev.12.mpp` (524 patches across 8 applications)
- **Test Hardware:** Xiaomi `22081212G` (`49d8c506`), Android 15 (API 35), `arm64-v8a`, `1220x2712 @ 480dpi`, KernelSU (`uid=0(root)`), 11,157 MB RAM, 398 GB free `/data`
- **Signing Identity (Local Test Only):** `CN=KazeXor Local Test Signing, OU=QA, O=KazeXor Patches, C=VN` (`SHA-256: 8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`), `zipalign -p 4`, `apksigner verify = 0`

## 1. Confirmed Defects Found & Fixed at Root Cause

1. **Google Maps Floating X0R Pill Pre-Reload Default (`extensions/maps/src/main/java/app/zaxor/extension/maps/ZaxorMapsPrefs.java:201`)**
   - **Defect:** `FLOATING_PILL` static field initialized to `true` before `reload()` ran, creating a startup race window violating the `Floating X0R Pill Default OFF` invariant.
   - **Fix:** Changed initial field value to `false`.
   - **Verification:** Rebuilt `dev.12`, installed `com.google.android.apps.maps.x0r`, verified `leaked_x0r_pill=False` on `MapsActivity` and live toggle persistence (`false -> true -> restart=true -> restore=false`).

2. **Instagram Exclusive Settings Card Leaking onto Login `ModalActivity` (`extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramRuntime.java:226`)**
   - **Defect:** `syncExclusiveSettingsEntry()` matched `"modalactivity"` unconditionally, attaching the `Instagram X0R | STUDIO` card onto the Instagram Login screen (`com.instagram.modal.ModalActivity`) and non-Settings modal sheets.
   - **Fix:** Added `hasVisibleInstagramSettingsHeader(Activity)` + 600ms delayed re-check so `ModalActivity` only attaches the exclusive settings card when actual Settings headers (`Settings`, `Settings and privacy`, `Cài đặt`, `Cài đặt và quyền riêng tư`, `Preferences`) are visible and never when login/onboarding controls (`Log in`, `Đăng nhập`, `Create new account`, `Tạo tài khoản mới`) are present.
   - **Verification:** Rebuilt merged `base.apk + split_config.xxhdpi.apk` with `dev.12`, installed `com.instagram.android.x0r`, verified `leaked_x0r_card=False` on Login `ModalActivity` and live toggle persistence on `zaxor-instagram://settings` (`false -> true -> restart=true -> restore=false`).

3. **Instagram Clone Missing DPI Split on Previous Device Install**
   - **Defect:** Pre-existing `com.instagram.android.x0r` install on `49d8c506` only had `base.apk` without `split_config.xxhdpi.apk`, causing `UnsupportedOperationException: Failed to resolve attribute 0x7f040e40` on `IgPanorama`.
   - **Fix:** Merged `apks/instagram-458.0.0.58.163/base.apk` + `split_config.xxhdpi.apk`, patched with `dev.12` (`SEVERE=0`), aligned, signed, and installed cleanly.

## 2. Build, Unit Tests & CI Gates

| Gate / Command | Result | Details |
| :--- | :---: | :--- |
| `.\gradlew.bat :extensions:instagram:testDebugUnitTest :extensions:maps:testDebugUnitTest :patches:assemble :patches:test :patches:checkAndroidApi` | **PASS** | `BUILD SUCCESSFUL in 1m 20s` (275 tasks) |
| `python scripts/provenance_attribution_gate.py --strict` | **PASS** | `sources=1237 modified_by=0 patches=524 errors=0 warnings=0` |
| `python scripts/bytecode_safety_gate.py --strict` | **PASS** | 0 high/blocker issues |
| `python scripts/portfolio_quality_gate.py` | **PASS** | `prod_files=1245 secret_files=1879 so_16kb=1/1 blockers=0 warnings=0` |

## 3. Application-by-Application Verification Matrix

| App & Version | Package / Mode | Patch / Validate | Signed APK SHA-256 | Device Runtime & Interactive Verification (`49d8c506`) | Logcat Fatal | Status |
| :--- | :--- | :--- | :--- | :--- | :---: | :---: |
| **Zalo `26.12.01`** | `com.zing.zalo.clone` (Clone) | `24.9s` (`SEVERE=0`) | `6D881114DD3C26D4C00CC5E92F26163DD1719DE99E4A77C49107CA652551D703` | Launch + BG/FG (`pid=27324`), stable | `0` | **PASS** (Logged-in Contacts tab call prompt: `MANUAL_TEST_REQUIRED`) |
| **Messenger `590.0.0.61.199`** | `com.facebook.orca.x0r` (Clone) | `41.1s` (`SEVERE=0`) | `359515332D35FC86519D4B729E106CAF2254A5E84DB1CA2EDB1D51B265D2B558` | Logged-in Inbox launch + scroll + BG/FG (`pid=26252`), `[Đã thu hồi]` rendered | `0` | **PASS** |
| **Google Photos `8.4.0.1038368332`** | `com.google.android.apps.photos.x0r` (Clone) | `38.5s` (`SEVERE=0`) | `72AD527A45B6257E2484B2143D010CE2E81E2950F4D440566FDFEE5B4DE74F38` | `zaxor-photos://settings` Hub; `#171` toggle `false -> true -> restart=true -> restore=false`; BG/FG (`pid=25498`) | `0` | **PASS** (`720x1466` narrow-screen layout: `MANUAL_TEST_REQUIRED`) |
| **Spotify `9.2.8.2987`** | `com.spotify.music.x0r` (Clone) | `10.7s` (`SEVERE=0`) | `72FCE815AD6C7E36AB2FC79DD216AC2372861E82EC013E1E6C906345A1EF8042` | Main UI clean (`leaked_x0r_pill=False`); `zaxor-spotify://settings` toggle `false -> true -> restart=true -> restore=false` | `0` | **PASS** |
| **Google Maps `26.49.00.1032234246`** | `com.google.android.apps.maps.x0r` (Clone) | `17.5s` (`SEVERE=0`) | `EF4DFDF0026EA9CDAC004F93F9B24351B5A9A488192F65BA8EFFB2EED8F45AC2` | `MapsActivity` clean (`leaked_x0r_pill=False`); `zaxor-maps://settings` toggle `false -> true -> restart=true -> restore=false` | `0` | **PASS** |
| **Instagram `458.0.0.58.163`** | `com.instagram.android.x0r` (Clone) | `9.8s` (`SEVERE=0`) | `5371913D3067E008AA3A7C0FC072E290EB02A9FC09975BB7EEBEAD165F2F95E6` | Login `ModalActivity` clean (`leaked_x0r_card=False`); `zaxor-instagram://settings` toggle `false -> true -> restart=true -> restore=false` | `0` | **PASS** |
| **Locket `2.2.3`** | `com.locket.Locket` (Stock-only) | `--validate PASS` (`6.0s`, `SEVERE=0`) | `B84D2ABAF5E746133C38866073262FD8B6ED1E33BC4C3F9A9484C0FECFDDA14A` | Build/validate/sign `PASS`; device overwrite skipped to protect personal stock app | N/A | **PASS (Build/Validate)** / **NOT_RUN (Device Stock Protected)** |
| **Netflix `9.95.0 build 3 74836`** | `com.netflix.mediaclient` (Stock-only) | `--validate PASS` (`16.5s`, `SEVERE=0`) | `F044A6197D4D4F422E33FAA429C1B64359B21517F907861E0635AEAB6754B3E0` | Build/validate/sign `PASS`; device overwrite skipped to protect personal stock app | N/A | **PASS (Build/Validate)** / **NOT_RUN (Device Stock Protected)** |

## 4. Environment Limitations & Release Readiness

- Physical device tests were executed on a single rooted Android 15 (`arm64-v8a`, Xiaomi `22081212G`) device; non-root compatibility is preserved in source (zero root/Xposed dependencies) but not independently re-executed on a separate non-root device in this run.
- Open GitHub issues were refreshed and verified current; all actionable issues from the recent wave (`#78`, `#118`, `#146`, `#168`–`#174`) have code fixes on `dev` and language-matched replies posted.
- Ready for `dev` pre-release validation (standard 24–48h soak before `dev -> main` promotion).
