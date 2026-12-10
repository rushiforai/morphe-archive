# Always-on flash (hold icon)

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`Home`, `onToggleFlash`, flash state reducer, camera flip timeout callback, `captureStage` effect, `HomeCameraView`, `CameraOverlayButton`, `CameraOverlayFlashButton`, `IconButton`, and fallback flash button) + `LocketBridgeDispatcher` (`locket:brightness:1/0`, `consumeEvents`) + `LocketLifecycle` + `LocketPatchesRuntime` (`RNFBConfigModule`)

## Behavior

1. **Short Tap vs. Long Press (Back & Front Cameras):**
   - **Short tap (stock):** cycles normal capture flash `off` ↔ `on`, or turns latched `torch` (rear LED or front screen brightness boost) directly back `off` in a single tap.
   - **Long press (hold) on back camera:** latches continuous hardware LED torch (`off`/`on` → `torch`; holding again → `off`) with heavy haptic confirmation via Locket's existing `HapticPressable`.
   - **Long press (hold) on front (selfie) camera ONLY (when `frontBrightnessBoost` is enabled):** latches continuous 100% screen brightness boost (`WindowManager.LayoutParams.screenBrightness = 1.0f`) as a live selfie fill-light without drawing an opaque overlay over the viewfinder.
2. **3-State Button Indicator:**
   - **`off`:** translucent dark pill with white flash icon (stock).
   - **`on` (capture flash):** translucent dark pill with yellow flash icon (stock).
   - **`torch` (always-on back LED or front brightness boost):** solid gold/yellow pill (`#FFB800` / `Colors.YELLOW` on primary overlay, `Colors.GOLD_PRIMARY` on fallback) with a black flash bolt (`#000000`) so latched mode is unmistakable at a glance.
3. **Zero-Flicker Photo & Video Capture:**
   - On the rear lens, drives NitroCamera's native `HybridCameraController.setTorchMode("on")` (`CameraControl.enableTorch(true)`), staying active seamlessly across live viewfinder preview, photo capture, and video recording.
   - Because `flashMode === "torch"` skips the stock `flashMode === "on"` flash strobe path, taking a photo uses `takeSnapshot` or `takePhoto({ flashMode: "off" })` without flickering the lit LED or flashing an opaque screen overlay over the front viewfinder.
4. **Lifecycle Auto-Pause, Camera Flip & Guaranteed Brightness Restore:**
   - Automatically turns off rear LED torch and restores system screen brightness on the post-capture review/caption screen (`POSTCAPTURE`), during upload (`SENDING` / `MEDIA_LOADING`), when switching away from the Camera tab (History/Chat/Settings via `VolumeButtonModule.consumeEvents`), when backgrounding the app, or when Master Pause is enabled.
   - Flipping Back ↔ Front automatically clears `torch` → `off` and restores brightness immediately while leaving normal `on`/`off` capture flash intact.
   - When returning to the live viewfinder (when `autoOffAfterCapture` is OFF), rear LED waits for `HomeCameraView`'s `onPreviewStarted` (`isActive && isPreviewRunning`) before re-arming `torchMode = "on"`, and front brightness boost re-applies cleanly as soon as Camera regains focus.

## Mechanism

- Reuses `Home`'s existing `flashMode` `useState("off")` slot with a third `"torch"` state (zero extra React hooks) and attaches `onToggleFlash.bind(undefined, "torch")` to both the primary viewfinder flash button (`CameraOverlayFlashButton` → `CameraOverlayButton`) and the fallback flash button (`IconButton`), with memo caches expanded to include `onLongPress` and `delayLongPress`.
- Mirrors live `cameraPosition` onto `globalThis["cameraPosition"]` in `Home` (fixing Locket's stale `useCallback(..., [])` closure in `onToggleFlash`) and edge-diffs `wantBoost` against `globalThis["useBrightness"]`, emitting `VolumeKeyModule.addListener("locket:brightness:1")` / `"locket:brightness:0"` strictly on state transitions.
- `LocketLifecycle.computeDesiredWindowBrightness(...)` arbitrates smoothly alongside `SelfieScreenFlash` so front brightness boost and temporary selfie screen-flash bursts never fight each other.
- Reads runtime toggle and options from `RNFBConfigModule`:
  - Feature guard: `RNFBConfigModule["torchMode"]` (`lp_always_on_torch`).
  - Hold delay: `RNFBConfigModule["delayLongPress"]` (`lp_opt_torch_hold_delay_ms`).
  - Auto-off after capture: `RNFBConfigModule["enableTorch"]` (`lp_opt_torch_auto_off`).
  - Front-camera brightness boost: `RNFBConfigModule["useBrightness"]` (`lp_opt_torch_front_brightness_boost`).

## Options

- **`holdDelayMs`** (`Int`, `200..1000`, default: `350` ms): How long to hold the flash icon before latching always-on flash/brightness boost. In-app presets: `250 ms (Quick)`, `350 ms (Default)`, `500 ms (Standard)`, `750 ms (Long)` (`Restart`).
- **`autoOffAfterCapture`** (`Boolean`, default: `false`): When enabled, resets always-on flash back to `off` after taking a photo or video (`POSTCAPTURE`) instead of automatically re-arming when returning to the live camera (`Restart`).
- **`frontBrightnessBoost`** (`Boolean`, default: `true`): Enables latching 100% screen brightness when holding the flash icon on the front (selfie) camera (`Restart`).

## Notes

- Enabled by default (`default: true`); runtime toggle and option changes in **Akira Patches Settings → Camera & Media** apply on **Restart**.

## Attribution

Screen brightness boost concept inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
