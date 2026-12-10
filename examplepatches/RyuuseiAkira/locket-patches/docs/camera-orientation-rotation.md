# Camera orientation rotation

**Patch name:** `Camera viewfinder & orientation` *(sub-feature: Camera orientation rotation)* · **Default:** `ON` · **In-App Settings:** `Restart` (under **CAMERA & MEDIA**)

Unlocks automatic camera control rotation and photo orientation handling when holding the phone sideways in landscape orientation.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`: `androidOrientationRotationEnabled`)

## How it works

1. Guards `androidOrientationRotationEnabled()` behind `RNFBConfigModule["android_orientation_rotation_enabled"]` using `HermesMutation.GuardWithRNFBConfig`.
2. When active, returns `true` so camera controls and captured photo orientation adapt automatically when rotating the device sideways.
3. Toggleable under **Akira Patches → CAMERA & MEDIA** (takes effect on restart).

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
