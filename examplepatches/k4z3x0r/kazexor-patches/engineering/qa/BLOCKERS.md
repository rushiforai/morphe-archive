# KAZEXOR TITAN — Verified Blockers & Limitations

Updated: 2026-12-12T03:15:00Z

## Active Release-Verification Blockers

1. **BLOCKER-01 — Missing Unpatched Stock Locket `2.2.3` (versionCode 671) APK in Local Corpus**
   - **Impact:** Prevents running Morphe CLI clean-stock repatch, `dexdump -c`, `apksigner`, `art_verify_gate.py`, and physical-device retest of our 9 Native `2.2.3`-specific code fixes (`BUG-LOCKET-01..07`, `BUG-LOCKET-09`, `BUG-LOCKET-10`).
   - **Observed State:** Exhaustive scan of `~/.kazexor/` confirmed local corpus `locket.apks` contains legacy React Native `1.247.3` (versionCode `636`, SHA-256 `1fdd4693...`); installed `com.locket.Locket` (`2.2.3`, `671`) on device `49d8c506` is already patched (`v1.108.0`, signature `6c976819`) and preserved untouched per Section 04.
   - **Dual-Arch Mitigation Verified (`86dba650`, `114a0db7`):** `locket.apks` (`1.247.3`, `version = null` compatibility path) patches **63/63 Recommended** (`validationErrors=0`), passes `dexdump -c` `7/7`, and verifies v3 signature (`403605954653...`), confirming zero regressions in shared Locket infrastructure.
   - **Resolution Required:** Place an authorized unmodified stock Locket `2.2.3` APK into the local corpus outside Git, patch with the rebuilt `.mpp` (local SHA-256 `0300acc99a7e9cf0e6e0138ca345bba6e908914267539cdf85793efbc351515d`), sign, and retest `BUG-LOCKET-01..07, 09, 10` on device.

2. **BLOCKER-02 — Environment Coverage (Android 17 / One UI 9 & Non-Root Stock Devices)**
   - **Impact:** Physical testing ran exclusively on a single rooted Xiaomi `22081212G` (Android 15 / API 35, `arm64-v8a`). Issue `#83` was reported on a non-root Samsung Galaxy A36 (One UI 9 / Android 17 / API 37).
   - **Resolution Required:** Validate on a non-root Android 15–17 device and collect reporter confirmation on Issue `#83` after publishing the `dev` pre-release.

3. **BLOCKER-03 — Manual-Only Field / Network / DRM Scenarios (Not Automated)**
   - **Google Maps:** Real outdoor road driving, GNSS tunnel dead reckoning, Android Auto head-unit projection.
   - **Google Photos:** Live Google Cloud upload quota & Magic Editor server-side operations.
   - **Zalo:** Real peer messaging, VoIP call recording, and real VietQR banking transfers (intentionally avoided per Section 16; personal `com.zing.zalo` untouched).
   - **Netflix:** Active Widevine DRM video playback (Auto-Skip, A-B Loop, 5-Band EQ DSP audio session, External SRT overlay during playback).

4. **BLOCKER-04 — Morphe 24–48 Hour Dev Validation Period**
   - Stable promotion (`dev -> main`, PR `#103`) MUST wait until the updated `dev` pre-release passes remote CI/release verification, BLOCKER-01 is resolved, and the 24–48h `dev` validation period elapses.
