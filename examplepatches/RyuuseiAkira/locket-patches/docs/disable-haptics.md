# Disable haptic feedback

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) + `LocketPatchesRuntime`

## Mechanism

- Wraps `androidHapticsEnabled` (`android_haptics_enabled`) via `GuardWithRNFBConfig(..., OP_LOAD_CONST_FALSE)` to turn off vibration feedback across `fireHaptic` and UI press handlers.
- Enabled by default in Morphe (`default: true`); defaults OFF in **Akira Patches** Settings (`Restart` required to apply).
