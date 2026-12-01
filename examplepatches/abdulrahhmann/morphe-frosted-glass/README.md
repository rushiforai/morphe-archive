# Universal Frosted Glass Morphe Patch

A universal [Morphe](https://morphe.software) patch that applies a customizable frosted glass / translucent blur UI effect to **any** Android app.

### How to use this patch

Click the button below, or manually add this repo URL to **Morphe Manager**: `https://github.com/abdulrahhmann/morphe-frosted-glass`

<a href="https://morphe.software/add-source?github=abdulrahhmann/morphe-frosted-glass">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.6.0](https://github.com/abdulrahhmann/morphe-frosted-glass/releases/tag/v1.6.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**5 patches** across **0 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Universal**](PATCHES.md#universal) | 5 | — | — |
<!-- PATCHES_END -->

## Features

- **Universal**: Works on any APK without app-specific fingerprints (auto-initializes via an internal `ContentProvider`).
- **Real-Time Blur (Android 12+ / API 31+)**: Uses Android's native `Window.setBackgroundBlurRadius`, `FLAG_BLUR_BEHIND`, `Activity.setTranslucent(true)`, and `FLAG_SHOW_WALLPAPER`.
- **Smart Surface Frosting**: Automatically makes opaque root/container backgrounds (`ColorDrawable`, `GradientDrawable`, `MaterialShapeDrawable`) semi-transparent so your blurred wallpaper shines through, while leaving images, video/surface views, WebViews, text, and small UI controls crisp.
- **Configurable Patch Options** in Morphe Manager / Morphe CLI:
  - **Blur level (0–300 px)**: Presets from `Off (0px)` to `Ultra (200px)` or any custom pixel value (`0–300`).
  - **Glass tint color**: `#AARRGGBB` hex tint (presets: Dark Frost, Midnight Obsidian, Light Frost, Warm Smoke, Ocean Ice, Clear Glass).
  - **Surface opacity (0–255)**: Controls how transparent opaque app containers become (`155` default, `255` for window-only blur).
  - **Show wallpaper behind app**: Toggle `FLAG_SHOW_WALLPAPER` (`true` by default).

## License

GNU General Public License v3.0 ([LICENSE](LICENSE))
