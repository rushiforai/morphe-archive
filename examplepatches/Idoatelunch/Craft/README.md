# Craft — Creative Patches

**Creative Android patches compatible with [Morphe](https://github.com/MorpheApp).**

Originally created for NeoFilm, Craft brings FilmCraft and SongCraft together in a single Morphe patch source, with more apps planned.

**[Add Craft to Morphe](https://morphe.software/add-source?github=Idoatelunch/Craft)** · [Installation guide](docs/INSTALLATION.md) · [Download v1.5.0](https://github.com/Idoatelunch/Craft/releases/download/v1.5.0/patches-1.5.0.mpp)


> [!IMPORTANT]
> Unlike other repos, **EVERY** patch and app is tested both in an Android emulator and A Samsung Galaxy A35.


> [!NOTE]
> SongCraft's patches (Spotify) is intended to be patched with other sources (like spicetify) but wasn't tested with any. things might break if patched with other sources.

**[Craft v1.5.0](https://github.com/Idoatelunch/Craft/releases/tag/v1.5.0)** (released December 19, 2026) introduces SongCraft for Spotify and retains the eight existing FilmCraft photography patches. No unfinished NeoFilm feature changes are included. **New NeoFilm patch update coming soon!**

## FilmCraft vs. SongCraft

| | FilmCraft | SongCraft |
|---|---|---|
| Target app | NeoFilm — Vintage Film Camera | Spotify |
| Focus | Photography, film effects and camera customization | On-device audio downloads and local playback via Mornye |
| Supported version(s) | 1.6.5 (52), 1.6.6 (53), 1.7.1 (55) | 9.2.4.2644 (148916300) |
| Minimum Android | 8.0 / API 26 | 7.0 / API 24 (declared minimum) |
| Input | XAPK | APK with ARM64-v8a support |
| Selectable patches | 8 | 2 |
| Experimental targets | No | No |
| Main in-app entry | Settings → FilmCraft | SongCraft tab |
| Included in Craft | Existing v1.4.0 photography features | Introduced in v1.5.0 |
| Guide | [FilmCraft user guide](docs/USER_GUIDE.md) | [SongCraft guide](docs/SONGCRAFT.md) |

Both products use the same release bundle; choose the patches for your target app in Morphe. Only the exact listed builds are supported. A declared minimum or non-experimental target is not a guarantee of testing on every device. Craft does not grant NeoFilm Pro/VIP or Spotify Premium entitlements.

## Moving from FilmCraft to Craft

The existing GitHub repository was renamed from `Idoatelunch/NeoFilm-patches` to [`Idoatelunch/Craft`](https://github.com/Idoatelunch/Craft). Historical releases and tags remain in the same repository. Existing installed patched apps are not automatically changed.

Existing Morphe sources were reported to update automatically after the rename, and the updated community catalog is available. If your source already loads v1.5.0 and shows both apps, you do not need to add it again. Old raw GitHub metadata URLs may stop working in the future; if your source shows **Metadata N/A** or remains on v1.4.0, follow these migration steps:

1. Open Morphe and add the **Craft — Creative Patches** source from its catalog or use [Add Craft to Morphe](https://morphe.software/add-source?github=Idoatelunch/Craft). You can also enter `Idoatelunch/Craft` using Morphe's remote-source controls.
2. Confirm that the source loads v1.5.0 and lists both NeoFilm and Spotify.
3. If **Bring new apps** is disabled, open the source's **Apps** list and enable Spotify (which may show a **New** badge).
4. Remove the old FilmCraft / NeoFilm-patches source only after confirming that the replacement works. Do not uninstall NeoFilm or clear its data to migrate a source.

## Download and documentation

- [Craft releases](https://github.com/Idoatelunch/Craft/releases) — the unified v1.5.0 asset is [`patches-1.5.0.mpp`](https://github.com/Idoatelunch/Craft/releases/download/v1.5.0/patches-1.5.0.mpp); the historical [v1.4.0 FilmCraft release](https://github.com/Idoatelunch/Craft/releases/tag/v1.4.0) remains available.
- [Installation, source migration and data protection](docs/INSTALLATION.md)
- [Compatibility](docs/COMPATIBILITY.md) · [Testing](docs/TESTING.md) · [Changelog](CHANGELOG.md)

Use only authorized app installations and audio you have permission to download. Craft does not distribute NeoFilm or Spotify APKs, or preconfigure third-party download providers.

---

## FilmCraft

**More creative control for NeoFilm — Vintage Film Camera.**

FilmCraft is an independent, unofficial collection of eight photography and customization patches compatible with [Morphe](https://github.com/MorpheApp). It adds original film looks, realistic aging effects and practical camera controls, with everyday controls available in-app.

FilmCraft is a hobby project built through vibe coding (AI-assisted development) and tested on a real Android device.

**FilmCraft (v1.4.0 feature baseline retained in Craft v1.5.0) · NeoFilm 1.6.5 (52), 1.6.6 (53) & 1.7.1 (55) · Android 8.0 or newer · New NeoFilm patch update coming soon!**

### Features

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

### Make every frame your own

#### Color Lab

**Amber Dusk · Rain Glass · Soft Jade · Dune Print · Silver Salt**

Find FilmCraft in the native Camera and Darkroom film selectors. Fine-tune your look in **Settings → FilmCraft → Color Lab**, or save it to one of three recipe slots.

#### Analog imperfections

Choose Subtle, Authentic or Expired film. Start with Authentic at 50% intensity and adjust each effect independently.

![Comparison of Analog profiles and individual effects](docs/images/analog-profiles.png)

Illustration generated from FilmCraft's synthetic rendering test.

### FilmCraft compatibility

| FilmCraft | NeoFilm | Android |
|---|---|---|
| 1.5.0 (Craft) / 1.4.0 | 1.6.5 (52), 1.6.6 (53), 1.7.1 (55) | 8.0+ (API 26+) |
| 1.3.0 | 1.6.5 (52) | 8.0+ (API 26+) |

NeoFilm 1.6.5 (build 52), 1.6.6 (build 53) and 1.7.1 (build 55) are supported in FilmCraft 1.4.0 and Craft 1.5.0. Other versions are not supported.

FilmCraft includes an internal PairIP startup compatibility dependency adapted from Doom's project, applied automatically whenever any FilmCraft patch is enabled on NeoFilm rather than listed as a separate selectable patch. In testing, the re-signed app stopped at a Google Play licensing prompt without that component. A changed signing identity can affect Google Play licensing and purchases, including Restore Purchases. The photography features do not unlock NeoFilm Pro or VIP entitlements.

### Getting started with FilmCraft

For the full photography experience in an authorized installation, the eight customization features are designed to work together. Open **NeoFilm → Settings → FilmCraft** to configure them. Color Lab is optional (off by default). Color Lab, Analog imperfections, Free-only mode and remembered preferences can be switched off there; feedback and export controls are adjustable. The settings panel and hardware diagnostics do not have master off switches. See the [FilmCraft user guide](docs/USER_GUIDE.md).

---

## SongCraft

**A Mornye-powered on-device audio downloader integrated into Spotify.** No separate Mornye app, Python process or hosted server is required. SongCraft is independent and unofficial; it does not include audio sources or unlock Spotify Premium.

| Patch | Default | What it adds |
|---|---|---|
| Built-in song downloads via Mornye | On | A SongCraft tab with a queue, provider management and settings; track, album and playlist menu actions; browser-based sign-in; and Local Files integration for audio you are authorized to save. |
| SongCraft Spotify Dev clone | Off | An optional separate package (`com.spotify.music.filmcraftdev`) and app label for side-by-side testing with stock Spotify. |

SongCraft uses a native ARM64 engine. Completed audio is saved through Android MediaStore, normally under `Music/SongCraft/`, and appears together in Spotify's **Your Library → Local Files**. Mapping local audio back into individual catalog tracks or playlists is not implemented. No third-party provider registry or extension is bundled; provider availability, trust and rights are the user's responsibility.

**Spotify 9.2.4.2644 (build 148916300) · ARM64 · Android 7.0+ (declared minimum).** The maintainer reported prior testing on a Galaxy A35 and an Android 15 ARM64 emulator. The integrated bundle passed Linux CI and Spotify patching checks; the exact final hardware build and fresh NeoFilm regression run were not recorded at the preparation checkpoint. See [testing](docs/TESTING.md).

A modified app can affect account access and service compatibility; keep your official installation separate when appropriate, do not assume a re-signed build is safe for an important account, and follow the relevant service terms. The SongCraft tab replaces the Premium navigation tab, not the underlying Premium entitlement or native Premium download controls.

[SongCraft user guide](docs/SONGCRAFT.md) · [Technical architecture](spotify/README.md)

---

## License and credits

Craft is licensed under [GPL-3.0](LICENSE). See [NOTICE](NOTICE) and [SongCraft notices](spotify/NOTICE) for Morphe, Doom's Morphe Patches, Mornye (LGPL-3.0-only), Spicetify Android Morphe Patches (GPL-3.0-or-later), librespot and shannon (MIT), and other upstream attribution. Craft is not affiliated with ZERO dev, Spotify, Morphe or Mornye. The original applications are not distributed by this project.
