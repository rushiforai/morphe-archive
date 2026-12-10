# Keep screen awake

**Patch name:** `Settings menu` *(built-in Live switch: Keep screen awake)* · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Live` (under **WIDGETS & SYSTEM**)

Prevents the screen from dimming or turning off while Locket is in the foreground — useful when framing shots, running camera self-timer countdowns, or reading History and chats.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`LocketLifecycle.applyKeepScreenAwake(Activity)`)

## How it works

1. Applies `WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON` on the resumed Locket `Activity` window whenever **Keep screen awake** is active, and clears it immediately when toggled off or when **Pause all patches** is enabled.
2. Starts **OFF** in **Akira Patches → WIDGETS & SYSTEM** so normal battery sleep behavior is preserved until you turn it on.
3. Takes effect live via `LocketLifecycle.refreshWindowFlags()` without requiring an app restart.

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
