<h1 align="center">ColorOS 17 Gboard Patches</h1>

<p align="center">
  Patches that turn Gboard into ColorOS 17's China ROM exclusive Breeno Keyboard.
</p>

<p align="center">
  <img src="assets/screenshots/preview.png" alt="ColorOS 17 Gboard Patches Preview" width="100%"/>
</p>

## Features

- **Frosted Glass & Blur** — Live background blur behind the keyboard with rounded top corners, seamless gesture bar, and dark/light/auto modes.
- **Contour Glow** — ColorOS 17 top and bottom edge lighting on the keyboard panel, keys, and toolbar buttons.
- **Dynamic Enter Button** — Follows your wallpaper color (Monet), or switch to preset/custom colors or normal key glass.
- **ColorOS Icons & Font** — Uses OPPO Sans / One Sans when available, custom font size, ColorOS-style outline icons, optional gradient Writing Tools icon, and spacebar waveform.
- **Full Sub-Panel Styling** — Matches the glass look across the toolbox menu, emoji/GIF/sticker tabs, text editing, clipboard, translate, voice bar, and one-handed mode.
- **Animations, Popups & Haptics** — Smooth key press spring animations, nearby key glow, clean monochrome key popups, and optional OPPO/OnePlus O-Haptics.
- **Built-in Settings** — Adds a **ColorOS 17 UI** page right inside Gboard Settings to tweak everything live.

## Installation (Morphe Manager)

1. Open **Morphe Manager** → **Patches** → **Add Source**.
2. Add `lunar-os/coloros17-gboard-patches` (or open [`https://morphe.software/add-source?github=lunar-os/coloros17-gboard-patches`](https://morphe.software/add-source?github=lunar-os/coloros17-gboard-patches) on your phone).
3. Select **Gboard** (`18.8.3.1022711984-release-arm64-v8a` XAPK recommended), make sure **ColorOS 17 UI & Glass** is checked, patch, and install.
   - **Package Rename** is enabled by default so it installs side-by-side without conflicting with preinstalled Gboard. Disable it if you're root-mounting or using `Gboard-patches`'s own Package Rename.
4. Open **Gboard Settings → ColorOS 17 UI** to customize.

## Compatibility

| Requirement | Support |
| --- | --- |
| **Gboard** | Tested on `18.8.3.1022711984-release-arm64-v8a` (XAPK); other versions supported experimentally |
| **Blur** | Android 12+ with cross-window blur enabled (falls back to solid glass otherwise) |
| **Contour & Spotlight Shaders** | Android 13+ GPU shaders (software fallback on older versions) |
| **O-Haptics** | OPPO / OnePlus devices with OPlus linear motor (optional, off by default) |

> Also works alongside [`jasonwu1994/Gboard-patches`](https://github.com/jasonwu1994/Gboard-patches) — just disable its `Frosted Glass` and `Rounded Keyboard Panel` patches when stacking both.

## Credits

- [Morphe](https://morphe.software/)
- [`jasonwu1994/Gboard-patches`](https://github.com/jasonwu1994/Gboard-patches)
- [`ItosEO/COUI-Kit`](https://github.com/ItosEO/COUI-Kit)
- [`syedarhamraza/one-dialer`](https://github.com/syedarhamraza/one-dialer)

## License

Licensed under the [GPLv3](LICENSE).
