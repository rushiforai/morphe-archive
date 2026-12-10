# Cap camera photo resolution

**Patch name:** `Camera capture stability & speed` *(sub-feature: Cap camera photo resolution)* · **Default:** `ON` · **In-App Settings:** `Patch-time only` (status indicator under **CAMERA & MEDIA**)

Caps VisionCamera's default photo output fallback at `1440×1920` (`FHD_4_3`) instead of 12MP+ `UHD_4_3` (`3024×4032`) for ~4× faster photo capture and significantly lower intermediate bitmap RAM usage.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`: `usePhotoOutput`)

## How it works

1. VisionCamera's `usePhotoOutput()` falls back to `CommonResolutions.UHD_4_3` (`3024×4032`) whenever Remote Config leaves `photo.resolution` unset.
2. `HermesMutation.CapCameraPhotoResolution` structurally decodes `usePhotoOutput` via `HbcDecoder`, locates the unique `GetById`/`GetByIdLong` reading `"UHD_4_3"` on `CommonResolutions`, and replaces the string ID in-place with `"FHD_4_3"` (`1440×1920`).
3. Preserves the exact 4:3 framing while cutting capture latency and bitmap memory footprint ~4×. Explicit camera-config `photo.resolution` overrides still take precedence.

## Attribution

Derived from and inspired by [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) and [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
