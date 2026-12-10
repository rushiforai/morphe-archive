# AMOLED black & custom backdrop theme

**Patch name:** `AMOLED black & custom backdrop theme` · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Live` (under **APPEARANCE**)

Overrides Locket's dynamic feed and History backdrop colors live to Pure AMOLED Black (`#000000`) or 6 curated dark palettes with zero restart.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`ChromeRampViewManager.setColor`, `ColorFillViewManager.setColor`) -> `LocketBackdropTheme`

## Options

| Option | Key | Default | Description |
|---|---|---|---|
| **Default backdrop theme** | `backdropThemePreset` | `amoled_black` | Fixed dark surface palette (`amoled_black`, `midnight_navy`, `obsidian_gray`, `rose_noir`, `emerald_night`, `warm_espresso`, `royal_indigo`) |

## How it works

1. **Genuine color caching preserved:** `BackdropColorModule.getBackdropColor` is intentionally left unhooked so JS always computes and caches each photo's real backdrop color instead of poisoning caches with `#000000`.
2. **Native ramp & fill override:** Hooks `ChromeRampViewManager.setColor` and `ColorFillViewManager.setColor` through `LocketBackdropTheme.onManagerSetColor` (`resolveViewColor`) to record each view's genuine stock color and replace the RGB channels with the selected dark theme while preserving original alpha.
3. **Live switching & clean restore:** Starts **OFF** in **Akira Patches → APPEARANCE**. Enabling it, changing the preset, toggling it **OFF**, or enabling **Pause all patches** repaints mounted views immediately (restoring real photo colors cleanly with zero restart).

## Attribution

Derived from and inspired by [k4z3x0r/kazexor-patches](https://github.com/k4z3x0r/kazexor-patches) (GPL-3.0).
