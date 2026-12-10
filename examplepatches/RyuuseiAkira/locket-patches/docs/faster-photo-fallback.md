# Faster photo fallback

**Patch name:** `Camera capture stability & speed` *(sub-feature: Faster photo fallback)* · **Default:** `ON` · **In-App Settings:** `Live` (under **CAMERA & MEDIA**)

Switches VisionCamera's `usePhotoOutput()` fallback `qualityPrioritization` to speed-first CameraX ZSL capture and adds a live JPEG quality control (`60–100%`) on `PhotoOutputOptions.getQuality()`.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:**
  - Hermes HBC v96 (`assets/index.android.bundle`: `usePhotoOutput`)
  - Dalvik (`com.margelo.nitro.camera.PhotoOutputOptions.getQuality()`) -> `LocketPatchesSettings`

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Default camera JPEG quality (%)** | `defaultCameraJpegQuality` | `85` | Initial live JPEG quality returned by `PhotoOutputOptions.getQuality()` (`60–100%`) |

## How it works

1. **Speed-first ZSL fallback (`HermesMutation.FasterPhotoFallback`):**
   - Structurally locates the `"balanced"` string load inside `usePhotoOutput` via `HbcDecoder` and guards the `"speed"` override behind `RNFBConfigModule["qualityPrioritization"]` (updated live via `CommandChannel` on toggle and Master Pause), so CameraX uses its fastest Zero-Shutter-Lag capture path whenever active and restores stock `"balanced"` immediately when toggled OFF or paused.
2. **Live JPEG quality control (`PhotoOutputOptions.getQuality`):**
   - Hooks `PhotoOutputOptions.getQuality()D` to check `LocketPatchesSettings.isCameraFallbackJpegQualityOverridden()`.
   - When active, returns `LocketPatchesSettings.getCameraFallbackJpegQuality()` live so you can tune capture JPEG quality (`60–100%`) from **Akira Patches → CAMERA & MEDIA** without restarting.

## Attribution

Derived from and inspired by [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) and [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
