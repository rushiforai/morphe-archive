# Default back camera

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

Locket's `Home` component initializes its camera state via `useState("front")` before resolving `useCameraDevice(cameraPosition)`.

- Injects a runtime-guarded trampoline (`GuardInitialCameraFacing`) before that `useState("front")` call inside `Home`, checking `RNFBConfigModule["cameraPosition"]`.
- When enabled, swaps the initial argument to `"back"`; when disabled or paused in **Akira Patches**, leaves `"front"` untouched.
- The camera flip button (`front` <-> `back`), Dual Camera, and QR Scanner behavior remain untouched.
- Enabled by default in Morphe (`default: true`); **defaults OFF in Akira Patches Settings** (`Restart` required to apply).
