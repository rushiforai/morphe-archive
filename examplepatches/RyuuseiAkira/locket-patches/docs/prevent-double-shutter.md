# Prevent double shutter firing

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Guarded behind `RNFBConfigModule["Camera is not ready for a snapshot"]`:

- Locates the inner `takeSnapshot` catch handler (`takeSnapshotFallback`) and shared outer failure handler inside `captureButtonOnPress` (`?anon_0_`).
- Retargets the inner `takeSnapshot` exception entry to an appended filter handler that inspects `err?.message`:
  - If `err?.message === "Camera is not ready for a snapshot"` (preview truly had no ready frame), jumps into Locket's stock `capturePhoto` fallback.
  - For all other snapshot failures (e.g. post-capture or busy-camera errors), routes directly to the outer failure handler without firing the camera shutter a second time.
- Composes cleanly with **Unmirror front camera** and **Faster camera shutter** on `captureButtonOnPress`.
- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Restart` required).
