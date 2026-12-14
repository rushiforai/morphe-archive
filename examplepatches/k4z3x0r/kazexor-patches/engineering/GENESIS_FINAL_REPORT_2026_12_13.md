# KAZEXOR GENESIS — Verification & Real-Device Report (2026-12-13)

- **Branch / Bundle:** `dev` (`v1.137.0-dev.5`, **524** unique modular patches)
- **Device:** Xiaomi `22081212G` (`49d8c506`), Android 15 (API 35), `arm64-v8a`, `1220x2712 @ 480dpi`, KernelSU `uid=0(root)`

## 1. Real-Device Runtime & Hub Verification Results
1. **Spotify X0R (`com.spotify.music.x0r`, `9.2.8.2987`, `45/45` applied):**
   - **Defect Caught & Fixed:** `zaxor-spotify://settings` previously attached to `SpotifyMainActivity` (redirected to `LoginActivity` when logged out). Moved `<intent-filter>` directly onto `SpotifySettingsActivity` with `android:exported="true"` in `SpotifySettingsMenuPatch.kt`.
   - **Re-Verification (`PASS`):** Rebuilt `patches-1.137.0-dev.5.mpp`, repatched (`8.4s`), signed (`kazexor-local-test.jks`, SHA-256 `8bb99386...`), reinstalled, launched `zaxor-spotify://settings` -> UIAutomator confirmed `SpotifySettingsActivity` (`Spotify Aurora`, `v1.137.0-dev.5 • 9.2.8.2987 • 120Hz`, `11 / 43 tính năng đang bật`, `ERRORS=NONE`).
2. **Instagram X0R (`com.instagram.android.x0r`, `458.0.0.58.163`, `41/41` applied):**
   - **Verification (`PASS`):** UIAutomator confirmed `InstagramSettingsActivity` (`8 / 41 tính năng đang bật`, `Nút nổi X0R: TẮT`), toggled `Nút nổi X0R` -> `BẬT`, ran `am force-stop`, relaunched `zaxor-instagram://settings`, confirmed persistence (`Nút nổi X0R: BẬT`), restored to `TẮT`, `ERRORS=NONE`.
3. **Messenger X0R (`com.facebook.orca.x0r`, `590.0.0.61.199`):** UIAutomator confirmed `MessengerSettingsActivity` (`Messenger Aurora`, `84 / 149 đang bật`), toggled `Tạm dừng` -> `am force-stop` -> confirmed `0 / 149 Đang tạm dừng bản vá`, tapped `Tiếp tục` to restore, `ERRORS=NONE`.
4. **Google Maps X0R (`com.google.android.apps.maps.x0r`, `26.49.00.1032234246`):** UIAutomator confirmed `MapsX0RSettingsActivity` (`13 / 58 tính năng đang bật`, `ERRORS=NONE`).
5. **Google Photos X0R (`com.google.android.apps.photos.x0r`, `8.4.0.1038368332`):** UIAutomator confirmed `PhotosSettingsActivity` (`24 / 41 tính năng đang bật`, `Hook 100%`, `ERRORS=NONE`).
6. **Zalo Clone (`com.zing.zalo.clone`, `26.12.01`):** Cold-start `PASS` (`PID=28867`, `0` FATAL / `0` VerifyError).
7. **Netflix (`9.95.0 build 3 74836`) & Locket (`2.2.3`):** `morphe-desktop --validate` **`PASS`** (`14.4s` for Netflix; `4.3s` with `0 ERROR` for Locket after fixing `minSdk = 27 -> 29` in `locket/shared/Constants.kt`). Stock-only on device so runtime remains `REAL_DEVICE_TEST_REQUIRED` per `AGENTS.md` Rule 15.

## 2. Automated Tests & CI Gates
- `:patches:test`, `:patches:checkAndroidApi`, `:extensions:instagram:test`, `:extensions:spotify:test`, `:extensions:zalo:testDebugUnitTest`: **`PASS`**
- `scripts/provenance_attribution_gate.py --strict`: **`PASS`** (`sources=1237`, `patches=524`, `errors=0`, `warnings=0`)
- `scripts/bytecode_safety_gate.py --strict`: **`PASS`** (`HIGH=0`)
- `scripts/portfolio_quality_gate.py`: **`PASS`** (`prod_files=1245`, `so_16kb=1/1`, `blockers=0`)

## 3. Honest Remaining Scope
- Non-root stock-device interactive feature testing (logged-in feeds, camera filters, calls, DRM playback) across API 30–37 remains `MANUAL_TEST_REQUIRED` / `REAL_DEVICE_TEST_REQUIRED`.
- Open community issues `#169` (Messenger auto-status / edited-msg / Liquid Glass) and `#153` (Locket 2-finger settings gesture toggle) were triaged and remain tracked for dedicated follow-up fixes.
