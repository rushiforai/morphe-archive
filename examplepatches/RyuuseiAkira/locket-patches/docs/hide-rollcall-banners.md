# Hide Rollcall banners

**Patch name:** `Hide UI clutter & prompts` *(sub-feature: Hide Rollcall banners)* · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Restart` (under **APPEARANCE**)

Hides intrusive Rollcall promotional banners on both the Home camera screen and Profile screen without breaking friends' normal Rollcall posts.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`: `androidRollcallBannerHomeEnabledNow`, `androidRollcallBannerProfileEnabledNow`)

## How it works

1. Guards both `androidRollcallBannerHomeEnabledNow()` and `androidRollcallBannerProfileEnabledNow()` behind `RNFBConfigModule["android_rollcall_banner_config"]` using `HermesMutation.GuardWithRNFBConfig`, returning `false` when active.
2. Suppresses promotional Rollcall banners on Home and Profile while leaving actual Rollcall moments from friends intact.
3. Starts **OFF** in **Akira Patches → APPEARANCE** (takes effect on restart).

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
