# Extended zoom tap stops

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + Dalvik (`classes4.dex`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["neutralZoom"]` (JS) and `LocketPatchesSettings.isActive("zoom_tap_stops")` (native):

1. **Customizable Zoom Stop Array (`getNextZoomValue`):** Relocates `getNextZoomValue(neutralZoom, currentZoom, minZoom)` to parse your configured zoom stop list (`RNFBConfigModule["maxZoom"]`, JSON array e.g. `[0.5,1,3]` or `[0.5,1,2,3]`), clamp each stop up to the active lens's `minZoom` (handling both `0.6x` ultrawides and `1x` single-lens cameras seamlessly), and step cleanly through every stop before wrapping back to the first stop.
2. **Hardware Lens Clamp (`HybridCameraControllerSpec.setZoom(D)`):** Dynamically locates the CameraX controller subclass and clamps requested zoom values to `[getMinZoom(), getMaxZoom()]` before dispatching to CameraX so tapping higher stops on lenses with lower maximum zoom never throws `` `zoom` is out of range! ``.

## Options

- **`zoomStops`** (`String`, default: `"0.5, 1, 2, 3"`): Comma- or space-separated list of `2–8` zoom stops between `0.5×` and `10×` (e.g. `0.5, 1, 3`, `0.5, 1, 2, 3`, `0.5, 1, 1.5, 3`, or `1, 2, 3`). Customizable in **Akira Patches** Settings with one-tap presets and custom input (`Restart`).
- **`alwaysShowZoomButton`** (`Boolean`, default: `true`): Shows Locket's camera zoom button on every Android device even without an ultra-wide lens (independently toggleable in Settings under **Always show zoom button**).

## Notes

- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Restart` required for JS stop changes; DEX range clamp is live).
