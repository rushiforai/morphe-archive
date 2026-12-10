# Custom font

**Patch name:** `Custom font` · **Default:** `ON` (defaults **OFF** in Settings) · **In-App Settings:** `Restart` (under **APPEARANCE**)

Replaces Locket's UI text with an Android system font family chosen in Akira Patches Settings while explicitly preserving vector icon fonts (`Ionicons`, `MaterialIcons`, `FontAwesome`, `Feather`, `AntDesign`, `Octicons`, etc.) so icons never break into tofu boxes.

## Target

- **App:** Locket Widget (`com.locket.Locket`)
- **Confirmed versions:** `1.247.3`, `1.247.2`, `1.247.1`
- **Runtime:** Dalvik (`ReactFontManager` asset loader `(String, int, AssetManager) -> Typeface` matched structurally via `"fonts/"` + `Typeface.createFromAsset`, routed into `LocketFonts.override(String, int)`).

## Options

| Option | Key | Default | Values |
|---|---|---|---|
| **Default system font family** | `defaultFontFamily` | `default` | `default`, `sans-serif`, `serif`, `monospace`, `sans-serif-condensed`, `sans-serif-light`, `sans-serif-medium`, `cursive` |

## Attribution

Concept and React Native `Typeface` loader hook by [toidicakhia/morphe-app-patches](https://github.com/toidicakhia/morphe-app-patches) (commit `79ee42de`, GPL-3.0); enhanced with structural non-obfuscated fingerprinting, vector icon-font protection, and Settings integration for Akira Patches.
