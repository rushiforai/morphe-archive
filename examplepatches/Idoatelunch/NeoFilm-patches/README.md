# FilmCraft

**More creative control for NeoFilm — Vintage Film Camera.**

FilmCraft is an independent, unofficial collection of eight photography and customization patches compatible with [Morphe](https://github.com/MorpheApp). It adds original film looks, realistic aging effects and practical camera controls, with everyday controls available in-app.

FilmCraft is a hobby project built through vibe coding (AI-assisted development) and tested on a real Android device.

**FilmCraft v1.4.0 · NeoFilm 1.6.5 (52), 1.6.6 (53) & 1.7.1 (55) · Android 8.0 or newer**

## Features

| Feature | What it adds |
|---|---|
| FilmCraft Color Lab | Five original film stocks in Camera and Darkroom, adjustable strength, warmth and fade, and three local recipe slots. |
| Analog imperfections | Subtle, Authentic and Expired film profiles, with independent levels for color drift, dust and fibers, edge patina and vignette. |
| FilmCraft settings | Configure installed features live, save preferences automatically and reset FilmCraft settings independently. |
| Free-only mode | Hide unavailable premium controls, locked presets, redundant badges and leftover gaps without unlocking paid features. |
| Customize camera feedback | Adjust shutter volume, pitch, reload sounds and haptics. |
| Custom export filenames | Choose filename templates, export albums and JPEG quality. |
| Remember camera preferences | Retain zoom and flash settings between launches. |
| Camera hardware info | View and copy a report of Camera2 hardware capabilities. |

## Make every frame your own

### Color Lab

**Amber Dusk · Rain Glass · Soft Jade · Dune Print · Silver Salt**

Find FilmCraft in the native Camera and Darkroom film selectors. Fine-tune your look in **Settings → FilmCraft → Color Lab**, or save it to one of three recipe slots.

### Analog imperfections

Choose Subtle, Authentic or Expired film. Start with Authentic at 50% intensity and adjust each effect independently.

![Comparison of Analog profiles and individual effects](docs/images/analog-profiles.png)

Illustration generated from FilmCraft's synthetic rendering test.

## Compatibility

| FilmCraft | NeoFilm | Android |
|---|---|---|
| 1.4.0 | 1.6.5 (52), 1.6.6 (53), 1.7.1 (55) | 8.0+ (API 26+) |
| 1.3.0 | 1.6.5 (52) | 8.0+ (API 26+) |

NeoFilm 1.6.5 (build 52), 1.6.6 (build 53) and 1.7.1 (build 55) are supported in FilmCraft 1.4.0. Other versions are not supported.

FilmCraft includes an internal PairIP startup compatibility dependency adapted from Doom's project, applied automatically whenever any FilmCraft patch is enabled on NeoFilm rather than listed as a separate selectable patch. In testing, the re-signed app stopped at a Google Play licensing prompt without that component. A changed signing identity can affect Google Play licensing and purchases, including Restore Purchases. The photography features do not unlock NeoFilm Pro or VIP entitlements.

## Getting started

**[FilmCraft releases](https://github.com/Idoatelunch/NeoFilm-patches/releases)** — v1.4.0.

- [Installation and data protection](docs/INSTALLATION.md)
- [Feature guide](docs/USER_GUIDE.md)
- [Compatibility](docs/COMPATIBILITY.md)
- [Changelog](CHANGELOG.md)

For the full photography experience in an authorized installation, the eight customization features are designed to work together. Open **NeoFilm → Settings → FilmCraft** to configure them. Color Lab, Analog imperfections, Free-only mode and remembered preferences can be switched off there; feedback and export controls are adjustable. The settings panel and hardware diagnostics do not have master off switches.

## License and credits

FilmCraft is licensed under [GPL-3.0](LICENSE). See [NOTICE](NOTICE) for upstream attribution, including the Morphe project and Doom's Morphe Patches. FilmCraft is not affiliated with ZERO dev or Morphe. NeoFilm itself is not distributed by this project.
