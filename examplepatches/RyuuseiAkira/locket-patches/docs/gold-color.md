# Gold colour

**Part of patch:** `Locket Gold & cosmetics` · **Default:** `ON` (`goldColor` defaults to stock `#FFD871` no-op until customized) · **In-App Settings:** `Patch-time` (status indicator under **APPEARANCE**)

Changes Locket Gold's `#FFD871` theme, badge, and profile accent colour to another built-in colour from Locket's own palette.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Hermes HBC v96 (`assets/index.android.bundle`) — structurally locates the Gold theme entry (`#FFD871` identity & accent pair) inside the HBC object-value buffer and swaps both 16-bit string IDs in-place.

## Options

| Option | Key | Default | Values |
|---|---|---|---|
| **Gold accent colour** | `goldColor` | `#FFD871` | Locket yellow (`#FFD871`), Hot pink (`#FF2D65`), Cyan (`#19F1FF`), Lime (`#88FF6A`), Lavender (`#EAAAFF`), Amber (`#FFB800`), White (`#FFFFFF`), Black (`#000000`) |

## Attribution

Concept and HBC object-value buffer palette-swap discovery by [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) (commit `79ee42de`, GPL-3.0); structurally re-engineered using HBC v96 header bounds for Akira Patches.
