# Force camera roll home preview

**Patch name:** `Camera viewfinder & orientation` *(sub-feature: Force camera roll home preview)* · **Default:** `ON` · **In-App Settings:** `Restart` (under **CAMERA & MEDIA**)

Forces the live thumbnail preview of the latest photo in your Camera Roll directly on Locket's home camera screen, even if Firebase Remote Config disables `android_camera_roll_home_preview` for your account/cohort.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`: `androidCameraRollHomePreviewEnabled`)

## How it works

1. Guards `androidCameraRollHomePreviewEnabled()` behind `RNFBConfigModule["android_camera_roll_home_preview"]` using `HermesMutation.GuardWithRNFBConfig`.
2. When active, returns `true` so Locket keeps rendering the live latest-photo Camera Roll thumbnail button on the home camera screen even if Remote Config flips it off server-side.
3. Toggleable under **Akira Patches → CAMERA & MEDIA** (takes effect on restart).

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
