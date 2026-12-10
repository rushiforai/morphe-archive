# Zax Morphe Patches

Custom [Morphe](https://morphe.software) patches for **YouTube Music** (Pixel Now Playing support) and **Instagram** (local Story viewer alerts).

## Adding to Morphe Manager

1. Open **Morphe Manager → Sources → + → Remote**.
2. Paste this repository URL: `https://github.com/zax4r0/zax-morphe-patches`
3. Enable **Settings → Patching → Expert mode** to combine these patches with official Morphe / Piko patches when patching an app.

<!-- PATCHES_START -->
> **[v1.0.2](https://github.com/zax4r0/zax-morphe-patches/releases/tag/v1.0.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 1 | `447.0.0.55.81` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
| 2 | [**YouTube Music**](PATCHES.md#youtube-music-comgoogleandroidappsyoutubemusic) | 2 | `9.35.54` | [`com.google.android.apps.youtube.music`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.music) |
<!-- PATCHES_END -->

### Building locally

- Run `./gradlew buildAndroid`
- The built `.mpp` bundle is in `patches/build/libs/patches-*.mpp`

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
