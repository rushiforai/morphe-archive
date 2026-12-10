# Hide Locket in Recents

**Patch name:** `Settings menu` *(built-in Live switch: Hide Locket in Recents)* · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Live` (under **FEED & PRIVACY**)

Blanks Locket's thumbnail in Android's Recent Apps (App Switcher) overview independently of biometric lock, without breaking in-app screenshots on Android 13+.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`LocketLifecycle` window & activity lifecycle callbacks)

## How it works

1. **Android 13+ (API 33+):** Calls `Activity.setRecentsScreenshotEnabled(false)` whenever **Hide Locket in Recents** is active (and restores `true` when disabled or paused). This hides Locket's App Switcher snapshot cleanly without setting `FLAG_SECURE`, so in-app screenshots and screen recording continue to work normally.
2. **Android 8–12 (API 26–32):** Coordinates cleanly with `LocketAppLock` and `ScreenshotPrivacy` without conflicting with `FLAG_SECURE` clearing on resumed screens.
3. **Live toggle:** Starts **OFF** in **Akira Patches → FEED & PRIVACY** and applies immediately via `LocketLifecycle.refreshWindowFlags()` whenever toggled or when **Pause all patches** changes.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
