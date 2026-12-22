# Universal iOS Liquid Glass Morphe Patch

A universal [Morphe](https://morphe.software) patch that transforms **any** Android app into authentic **iOS 26 Liquid Glass** across all surfaces — complete with GPU AGSL optical refraction, chromatic edge dispersion, tilt-reactive Fresnel specular rims, touch liquid bloom, and live in-app controls.

### How to use this patch

Click the button below, or manually add this repo URL to **Morphe Manager**: `https://github.com/abdulrahhmann/morphe-frosted-glass`

<a href="https://morphe.software/add-source?github=abdulrahhmann/morphe-frosted-glass">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.8.0](https://github.com/abdulrahhmann/morphe-frosted-glass/releases/tag/v1.8.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**5 patches** across **0 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Universal**](PATCHES.md#universal) | 5 | — | — |
<!-- PATCHES_END -->

## Features

- **Universal**: Works on any APK without app-specific fingerprints (auto-initializes via an internal `ContentProvider`).
- **Authentic iOS 26 Liquid Glass Optics (AGSL RuntimeShader on Android 13+ / Multi-Pass Optical Canvas Fallback on Android 8–12)**:
  - **Real Optical Edge Refraction (Snell Lensing)**: Curved bevels bend and magnify the vibrant wallpaper behind every scrolling card, bar, pill, and dialog in real time.
  - **Prismatic Chromatic Dispersion**: Subtle RGB refractive edge dispersion along curved glass rims.
  - **Dual-Sided Tilt-Reactive Fresnel Specular Rims**: Low-power gravity-driven specular catchlights glide across glass edges as you tilt your phone, paired with a glossy convex top meniscus sheen.
  - **Touch Liquid Bloom**: Interactive buttons, cards, chips, and pills illuminate with a smooth liquid specular glow under your finger without interfering with app touch listeners.
- **Full All-Surface Coverage**:
  - Edge-to-edge transparent status & navigation bars and cleared system chrome scrims.
  - Top/bottom navigation bars, toolbars, tab bars, and navigation drawers (`AppBarLayout`, `Toolbar`, `BottomNavigationView`, `TabLayout`, `NavigationView`).
  - Cards, panels, and **live `RecyclerView` / `ListView` items** via chained hierarchy attach hooks with zero double-stacking mud.
  - Interactive controls (`Button`, `MaterialButton`, `FAB`, `Chip`, `EditText`, `SearchBar`, `TextInputLayout`) — preserving vibrant CTA brand colors as authentic **Tinted Liquid Glass**.
  - Secondary windows (**AlertDialogs, BottomSheetDialogs, PopupWindows, Dropdowns & Menus**) discovered via `WindowManagerGlobal` with rounded Android 12+ blur + Liquid Glass rims.
  - Leaves media (`ImageView`, `VideoView`, `SurfaceView`, `TextureView`, `WebView`) crisp and untouched, and cleanly restores every view when toggled off.
- **Live In-App Liquid Glass Controls** (via draggable Liquid Glass droplet button or 3-finger tap):
  - **One-Tap iOS 26 Presets**: `iOS Clear`, `iOS Dark`, `iOS Tinted`, `Ultra Crystal`, and `Frost Classic`.
  - **Live Sliders**: Backdrop blur (`0–160 px`), lens refraction (`0–100%`), specular rim glow (`0–100%`), surface tint density (`0–100%`), and wallpaper brightness (`-60%` to `+30%`).
  - **Zero-Lag Lock Screen Wallpaper Engine** (plus custom wallpaper image picker) or **Live Android 12+ Compositor Blur**, plus `LG2` / `FG1` clipboard config export/import.

## License

GNU General Public License v3.0 ([LICENSE](LICENSE))
