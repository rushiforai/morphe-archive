# Engineering Checkpoint — Google Photos X0R Dual-Clone Architecture (4K Original Unlimited + Pixel 10 Pro XL Max AI Studio)

- **Date:** 2026-12-11
- **Branch:** `dev`
- **Target APK:** `com.google.android.apps.photos` `8.3.0.1035852144` (`photos.apks`, 4-split universal)
- **Physical Device:** Xiaomi 12T Pro (`49d8c506`, `22081212G`, Android 15 / SDK 35, `arm64-v8a`)

## 1. Objective & Design Rationale

Users wanting **both** (a) **Unlimited Original-Quality 4K/60fps HDR & RAW/JPG backup** (which requires pure 2016 Pixel XL `marlin` / `NEXUS_PRELOAD` with ALL 2017–2027 Pixel experience flags suppressed so Google's server never downgrades upload quota) **and** (b) **all modern client-gated Pixel AI features** (which require 2017–2027 `PIXEL_*_EXPERIENCE` / `MIDYEAR_EXPERIENCE` flags) cannot reliably mix mutually exclusive `PIXEL_*` feature sets in a single upload-enabled process without risking Drive quota consumption.

**Solution (Option 1 — Dual Coexisting Clones):**
1. Added **`Pixel 10 Pro XL (Max AI Studio)`** (`pixel_10_pro_xl` / `mustang` / Android 16 `BD3A.250721.001`) to `PhotosDeviceProfileEngine.java`, `PhotosSystemAndCoexistPatches.kt`, and `PhotosSettingsDialog.java`:
   - Grants every `PIXEL_*` flag observed in Google Photos `8.3.0.1035852144` DEX (`2017..2027`, including `PIXEL_2025_EXPERIENCE`, `PIXEL_2025_MIDYEAR_EXPERIENCE`, `PIXEL_2026_EXPERIENCE`, `PIXEL_2026_MIDYEAR_EXPERIENCE`, `PIXEL_2027_MIDYEAR_EXPERIENCE`) across `hasSystemFeature(String)`, `hasSystemFeature(String, int)`, and `getSystemAvailableFeatures()`.
   - Strictly suppresses `NEXUS_PRELOAD`, `PIXEL_2016_PRELOAD`, `2028+`, Tablet, and Fold flags; zero regression on `Auto / Pixel XL` (still suppresses `2017..2027`).
   - Selecting `pixel_10_pro_xl` or `pixel_9_pro_xl` in `PhotosSettingsDialog` auto-disables `HIDE_AI_TOOLS` (if applied) and reminds the user to keep Backup OFF.
2. Built, validated, signed, installed, and live-verified **two isolated side-by-side Clones** alongside untouched stock `com.google.android.apps.photos`:
   - **Clone #1 (`Photos 4K X0R`):** `com.google.android.apps.photos.x0r`, icon `Emerald Optical`, profile `auto` (`Pixel XL 4K`), `18/19` patches (`Backup ON 24/7`).
   - **Clone #2 (`Photos AI X0R`):** `com.google.android.apps.photos.x0r.ai`, icon `Cyber Indigo`, profile `pixel_10_pro_xl` (`Pixel 10 Pro XL • Max AI`), `16/19` patches (`Hide AI & Gemini tools` + `Customize bottom navigation tabs` excluded so AI Editor & `Ask`/`Create` stay 100% unlocked; `Backup OFF`).

## 2. Verification Summary

| Gate | Status | Verified Details |
| :--- | :---: | :--- |
| `:extensions:photos:test` & `:patches:test` | **PASS** | All `PhotosDeviceProfileEngineTest` (incl. `pixel_10_pro_xl`, `mustang`, `2017..2027` grant/isolation, `filterFeatureArray`, JSON round-trip, 80k-op concurrency) & `PhotosExtensionSyncTest` PASS |
| `:patches:checkAndroidApi` & `:patches:buildAndroid` | **PASS** | `0` AnimalSniffer API 26 violations, `patches-1.99.1.mpp` & `patches-list.json` regenerated (`27s`) |
| Static, Provenance, Gap & Perf CI Gates | **PASS** | `portfolio_quality_gate --strict-warnings` (`blockers=0, warnings=0`), `provenance_attribution_gate --strict` (`sources=835, modified_by=0, errors=0, warnings=0`), `feature_gap_gate --strict`, `aurora_performance_gate` |
| Clone #1 (`photos-4k-x0r-signed.apk`) | **PASS** | `18/18` Morphe `--validate`, `apksigner` v3 PASS, `11/11` `dexdump -c`, `71.58 MB`, SHA-256 `EDE5CCD6CDA16C9C6A0A88F4513BA657D6BCAE285BCF35D9E92A5B3495CB3349` |
| Clone #2 (`photos-ai-x0r-signed.apk`) | **PASS** | `16/16` Morphe `--validate`, `apksigner` v3 PASS, `11/11` `dexdump -c`, `71.56 MB`, SHA-256 `2DB06FEE0A1784837D1721A56502A9C684D9390BF51A9667F73FF6608BF4FDE2` |
| Live Device Coexistence & Telemetry (`49d8c506`) | **PASS** | All 3 packages coexist (`stock` untouched + `.x0r` + `.x0r.ai`); ART verify `Success` on both; Clone #1 live UI confirmed **`Không gian lưu trữ không giới hạn`** + `auto (Pixel XL/marlin · 4K Original) \| build=434 \| grant=1 \| suppress=19` (`PID 5722`, `FATAL_COUNT=0`); Clone #2 live UI confirmed **`Tính năng sao lưu đang tắt`** + `pixel_10_pro_xl (Pixel 10 Pro XL/mustang · Max AI 2025-2027) \| build=1934 \| grant=1 \| suppress=0`, `HIDE_AI_SWITCH_HITS=0`, `BOTTOM_NAV_SWITCH_HITS=0` (`PID 2489`, `FATAL_COUNT=0`) |

## 3. Modified Files

- `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosDeviceProfileEngine.java`
- `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettingsDialog.java`
- `extensions/photos/src/test/java/app/zaxor/extension/photos/PhotosDeviceProfileEngineTest.java`
- `patches/src/main/kotlin/app/zaxor/patches/photos/system/PhotosSystemAndCoexistPatches.kt`
- `patches/src/test/kotlin/app/zaxor/patches/photos/PhotosExtensionSyncTest.kt`
- `patches-list.json`
- `docs/photos/PATCH_CATALOG.md`, `docs/photos/FEATURE_MATRIX.md`, `docs/photos/TEST_RESULTS.md`
- `engineering/2026-12-11-photos-dual-clone-4k-plus-pixel10-ai-checkpoint.md`
