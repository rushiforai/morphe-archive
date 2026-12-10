# Faster camera shutter

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["take_photo_api_levels"]`:

1. **Bypassing the Android 14+ API-level gate (`isApiLevelInRange`):**
   - Locket's default config specifies `take_photo_api_levels: { min: 34 }` and routes Android 14+ (API 34+) captures through slow full `takePhoto` whenever `isApiLevelInRange(...)` returns `true`.
   - Wraps `isApiLevelInRange` with `GuardWithRNFBConfig`, returning `false` when active so the preview `takeSnapshot` path runs cleanly.
2. **Bypassing remote `captureMethod: "takePhoto"` overrides (`captureButtonOnPress`):**
   - Also intercepts the `captureMethod === "takePhoto"` comparison inside `captureButtonOnPress` (`?anon_0_`), forcing the comparison result to `false` when active so fetched Firebase Remote Config overrides cannot silently re-enable slow `takePhoto` while leaving front-camera flash handling untouched.
3. **Toggleable (`Restart`, `default: true`):**
   - Turning off the switch or enabling **Pause all patches** in **Akira Patches** falls straight through to stock `isApiLevelInRange` and `captureMethod` logic.
   - Preview-frame snapshots prioritize instant shutter latency and trade multi-frame HDR, focus lock, and low-light processing quality.
