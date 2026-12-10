# Smooth camera UI render

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`CameraConfigModule.setCaptureOverrides`) + Hermes HBC v96 (`applyCaptureOverrides`)

## Mechanism

- Converts `CameraConfigModule.setCaptureOverrides(String, double, double, String, String)Z` from `@ReactMethod(isBlockingSynchronousMethod = true)` returning `boolean` to an asynchronous `@ReactMethod(isBlockingSynchronousMethod = false)` returning `void`, preventing synchronous bridge stalls on the JS render thread during camera startup and focus/config updates.
- Inserts `LoadConstTrue` before the trailing `Ret` in JS `applyCaptureOverrides` (preserving its stack-top `Call` frame size) so callers continue receiving `true`.
- Enabled by default (`default: true`), baked at patch time (`Patch-time only`).
