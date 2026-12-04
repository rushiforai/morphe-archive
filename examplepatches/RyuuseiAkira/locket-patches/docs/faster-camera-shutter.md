# Faster camera shutter

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

1. **Bypassing the Android 14+ capture gate:**
   - Locket's default config specifies `capture_method: "takeSnapshot"`, but `AndroidCameraConfigJsonCodec` defaults `take_photo_api_levels` to `{ min: 34 }` and routes Android 14+ (API 34+) captures through slow full `takePhoto` whenever `isApiLevelInRange(...)` returns `true`.
   - `Faster camera shutter` wraps `isApiLevelInRange` with `GuardWithRNFBConfig`, returning `false` when active so the preview `takeSnapshot` path runs cleanly.
   - Turning off the toggle or enabling **Pause all patches** in **Locket Patches** falls straight through to the original `isApiLevelInRange` bytecode.
2. **Trade-off (opt-in, `default: false`):**
   - Preview-frame snapshots prioritize instant shutter latency and trade multi-frame HDR, focus lock, and low-light processing quality.
