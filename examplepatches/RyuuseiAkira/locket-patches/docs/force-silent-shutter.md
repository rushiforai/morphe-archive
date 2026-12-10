# Force-silent shutter

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`classes4.dex`, Nitro Camera `HybridCameraPhotoOutputSpec`)

## Mechanism

Guarded live behind `LocketPatchesSettings.isActive("force_silent_shutter")`:

1. **Policy Override (`LNf/o->F(CapturePhotoSettings)Z`):** Fingerprints the shutter-sound policy method (`"on"` / `"off"` override + `CapturePhotoSettings` parameter) and returns `false` immediately when active.
2. **Callback-Safe `MediaActionSound.play` Guard (`capturePhoto` / `capturePhotoToFile` inner classes):** Dynamically resolves both coroutine callback methods invoking `MediaActionSound.play(I)V` and zeroes their boolean `playSound` parameter at entry so `onWillBeginCapture` and `onWillCapturePhoto` callbacks still execute normally while no shutter sound plays.

## Notes

- Stock Locket is already silent unless Firebase Remote Config sets `shutterSound="on"` or the device triggers the `jp`/`kr` regional shutter default. `HomeFauxFlash` is untouched.
- Enabled by default (`default: true`), toggleable in **Akira Patches** (`Live`).
