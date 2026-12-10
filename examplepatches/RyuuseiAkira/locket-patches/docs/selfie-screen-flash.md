# Selfie screen-flash boost

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`HomeFauxFlash`, `showFauxFlash`, and `Home` front-camera faux-flash capture triggers) + `LocketScreenFlash` / `LocketLifecycle` / `LocketGridDrawable`

## Mechanism

1. **Customizable Softbox Tone (`HomeFauxFlash`):**
   - Replaces `StyleSheet.create({ fauxFlash: { backgroundColor: WHITE } })` with the resolved RGB hex string published by `LocketPatchesRuntime` on `RNFBConfigModule["fauxFlash"]`:
     - **Pure white:** `#FFFFFF`
     - **Warm softbox:** `#FFF3DC`
     - **Rose tint:** `#FFE6EE`
     - **Golden hour:** `#FFE0B2`
2. **Single-Owner Peak Display Brightness, Live `CommandChannel` Sync & Warm-Up Timing (`LocketScreenFlash` + `showFauxFlash`):**
   - Bypasses stock `ExpoBrightness.setBrightnessAsync(1)` inside `showFauxFlash` when active so `LocketScreenFlash` is the sole brightness owner (eliminating the dual-writer race that could save `1.0f` and leave the screen stuck at max brightness).
   - Syncs `RNFBConfigModule["HomeFauxFlash"]` live over `CommandChannel` (`"config"`) whenever `Selfie screen-flash boost`, `peakBrightness`, or **Pause all patches** toggles mid-session, keeping JS `showFauxFlash` and native `LocketScreenFlash` in lockstep without a restart.
   - Emits `locket:flash:1` **before** `showFauxFlash()` to raise `WindowManager.LayoutParams.screenBrightness = 1.0f` immediately, then waits the configured warm-up delay (default `500 ms`, replacing stock's hardcoded `200 ms`) so OLED brightness ramping and front-camera auto-exposure settle before capture.
   - Tightens the post-capture overlay fade from stock `500 ms` hold + `650 ms` fade down to `80 ms` hold + `250 ms` fade, and emits `locket:flash:0` on both normal completion and error exit to restore window brightness via `LocketLifecycle` (preserving active `CameraBrightnessBoost` when viewfinder boost is ON, or returning to `BRIGHTNESS_OVERRIDE_NONE` otherwise) after a `150 ms` fade tail, with `onActivityPaused`, preview `detach`, live toggle OFF, and a `3500 ms` watchdog as fallbacks.

## Options

- **`defaultTone`** (`white` / `warm` / `rose` / `gold`, default: `white`): Front-camera softbox tint (`Restart`).
- **`peakBrightness`** (`Boolean`, default: `true`): Temporarily raises display brightness to 100% during front-camera flash (`Live`).
- **`settleDelayMs`** (`Int`, `200–1000`, default: `500`): Flash warm-up delay in milliseconds after the screen lights up before snapping (`Restart`).

## Notes

- Enabled by default (`default: true`); peak brightness boost and `showFauxFlash` ownership sync **Live** via `CommandChannel` on toggle and Master Pause, while softbox tone and warm-up delay apply on **Restart**.
