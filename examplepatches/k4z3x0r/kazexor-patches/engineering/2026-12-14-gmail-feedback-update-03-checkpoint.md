# Engineering Checkpoint — Gmail Feedback Update #03 (`2026-12-14`)

## Summary of Addressed Reports

### 1. `[LOCKET-NEW-01]` Missing Camera Color Control (`Locket 2.2.3` · `v1.139.0`)
- **Verified Root Causes:**
  1. `LocketGridDrawable.attach(View)` was only invoked from legacy React Native `HybridPreviewViewManager.createViewInstance`, so on pure-native Kotlin **Locket `2.2.3`** (AndroidX CameraX `PreviewView`), the viewfinder overlay (including `BTN_FILTER`) never attached automatically.
  2. `LocketGridDrawable.isFilterButtonVisible()` only checked `LIVE_CAMERA_FILTERS`, hiding the color control button whenever a user enabled `PRO_COLOR_TONE_STUDIO` or `CUSTOM_LUT_3D_STUDIO` without `LIVE_CAMERA_FILTERS`.
- **Implemented Fix:**
  - Added `LocketGridDrawable.scanAndAttachNativePreview(Activity)` (idempotent CameraX `PreviewView` walker) wired from `LocketPatchesEntry.onActivityResumed(Activity)` (immediate + `450ms` post-layout pass).
  - Updated `LocketGridDrawable.shouldShowColorControlButton(...)` / `isFilterButtonVisible()` so the camera color control remains visible whenever viewfinder icons are ON and any of `LIVE_CAMERA_FILTERS` (with quick toggle), `PRO_COLOR_TONE_STUDIO`, or `CUSTOM_LUT_3D_STUDIO` is active.
- **Verification:**
  - JVM Unit & Regression Tests (`LocketCameraColorControlTest` + full `:extensions:locket:test`): **`PASS`**
  - Physical Device Verification (Xiaomi 2211133C / Locket 2.2.3 live preview): **`REAL_DEVICE_TEST_REQUIRED`**

### 2. `[ZALO-NEW-09]` Text Overflow in Rounded Bubbles / Horizontal Bars (`Zalo 26.12.01` · `v1.137.0`)
- **Verified Root Causes:**
  1. In `ChatScreenGlass.java`, `inputView` padding added `extraStart` on the leading edge without matching `extraEnd` for the trailing rounded pill arc, and was not idempotent across re-attach cycles (risking accumulated padding).
  2. In `ChatScreenGlass.alignHeaderTitleInset(...)`, long Vietnamese chat titles/subtitles inside rounded horizontal headers (especially in narrow Mini Chat / bubble windows) were not clamped with `maxWidth` + `TruncateAt.END` against the trailing rounded arc.
- **Implemented Fix:**
  - Added pure helpers `computeSafePillHorizontalPaddingPx(int, float)` and `computeClampedHeaderTextMaxWidthPx(int, int, int)`.
  - Stored original `inputView` padding idempotently via `TAG_INPUT_ORIG_PADDING` and applied balanced leading + trailing arc insets.
  - Added post-padding overflow clamp (`setMaxWidth` + `TruncateAt.END`) in `alignHeaderTitleInset(...)` only when text width exceeds the available trailing pill width (preserving `ChatHeaderPaddingRobolectricTest` exact pixel convergence).
- **Verification:**
  - JVM Unit, Robolectric & Regression Tests (`ZaloRoundedBubbleOverflowTest` + `ChatHeaderPaddingRobolectricTest` + full `:extensions:zalo:test`, 596/596): **`PASS`**
  - Physical Device Verification (Android 13/15/16/17 Mini Chat + Liquid Glass): **`REAL_DEVICE_TEST_REQUIRED`**

### 3. `[MAP-FR-NEW-01]` Route Weather Indicator every 10–20 km (`Google Maps Aurora` — Lukas Has)
- **Implemented Upgrade (`MapsSectionControlAndWeatherEngine.java` + `ZaxorMapsPrefs.java`):**
  - Removed hardcoded fallback coordinates (`10.7725, 106.6980`) when location permission/fix is unavailable — displays honest `☁ --` without fabricating weather data or issuing network calls.
  - Added pure Haversine distance calculator (`haversineKm`) and distance-based refresh gate (`shouldRefreshRouteWeather`: refreshes every configurable `10–20 km`, default `15 km`, respecting a `90s` Open-Meteo rate-limit cooldown, OR after `20m` TTL).
  - Added live UI pill text update on fetch completion (`liveWeatherPillRef.post(...)`) and stale-data age indicator (`formatRouteWeatherLabel`: appends `· XXm` when cached data is older than 30 minutes).
- **Verification:**
  - JVM Unit & Regression Tests (`MapsRouteWeatherHudTest` + full `:extensions:maps:test`): **`PASS`**
  - Physical Device / 300 km Road Navigation Test: **`REAL_DEVICE_TEST_REQUIRED`**

### 4. `[POSITIVE-02]` User Reaction (Gia Bảo Trần — `ZALO-NEW-06`)
- Logged positive reaction (`💖`); noted as non-independent confirmation until explicit device verification is received.

## Gate & Build Results

| Check | Status |
| :--- | :---: |
| `.\gradlew.bat :extensions:locket:test :extensions:zalo:test :extensions:maps:test --quiet` | **`PASS`** |
| `python scripts/provenance_attribution_gate.py --root . --strict` (`modified_by=0`) | **`PASS`** |
| `python scripts/portfolio_quality_gate.py --root . --strict` (`blockers=0, warnings=0`) | **`PASS`** |
| Physical Device Live Smoke (`Locket 2.2.3`, `Zalo 26.12.01`, `Maps 26.49.00`) | **`REAL_DEVICE_TEST_REQUIRED`** |
