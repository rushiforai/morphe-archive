# 🎨 Firefox Accent Patches

[Morphe](https://morphe.software) patches for **Firefox for Android** that replace its purple accent color.

- **Material You**: on Android 12+ the accent, backgrounds, surfaces, the homepage and the page loading
  background follow the system palette (wallpaper colors or the colors picked in the system settings),
  like the system settings do: backgrounds take the same tones as the system settings (the Material
  surface colors on Android 16+), cards take the system card color, the search engine button the color
  of the toolbar, and the menu notification dot takes the accent. No re-patching after a wallpaper change: tap
  **Settings → Customize → Update colors** and, once confirmed, Firefox restarts with the new colors.
  The **Material You colors** switch next to it turns this off (applied by the same button).
  When the system colors change while Firefox runs, a popup offers the same restart.
- **Palette picker**: **Settings → Customize → Colors** picks another palette for Firefox alone, like the
  color picker of Android 17: one row of colors (two colors of the wallpaper, the colors of the devices
  and the other colors), and the **color strength** (neutral, soft, bright, bold). The preset colors
  are read from the system, the ones its own picker shows (on Pixel devices); other devices get the
  presets of Android. **Follow system**, on
  by default, keeps the palette of the system; picking a color or a strength turns it off.
  Its colors are generated the way Android generates the system ones (Material Color Utilities, with the
  color spec of the Android version), and the screen previews them. After **Apply**, a dialog asks
  before the restart that applies them; on Cancel nothing is saved and the choice stays in the screen.
- The settings are translated into every language Firefox has.
- **Any color**: on older Android versions, or with system colors turned off, the original Firefox
  colors by default, or a color of your choice (presets or any `#RRGGBB`). The lightness of every tone
  of the Firefox palette is kept, so contrast in the light, dark and private themes stays as Firefox
  designed it.

Restarting closes private tabs, as quitting Firefox does. The colors of Firefox's interface are read once,
when it starts, so they cannot change while it runs.

## ❓ How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/RainbowGravity/firefox-accent-patches

<a href="https://morphe.software/add-source?github=RainbowGravity/firefox-accent-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Morphe Manager → **Add patch source** → **Remote** → paste the repository URL.
Then pick Firefox and the **Custom accent color** patch.

Use a full Firefox APK, for example the official one from
[archive.mozilla.org](https://archive.mozilla.org/pub/fenix/releases/)
(`fenix-<version>.multi.android-arm64-v8a.apk`).

## ⚙️ Options

| Option | Default | Description |
|---|---|---|
| `systemColors` | `true` | Android 12+: take the colors from the system palette (Material You), and add the switch and the "Update colors" button to Settings → Customize |
| `accentColor` | `#764EDD` | Color for Android < 12 or with system colors off. The default keeps the original Firefox colors; presets or any `#RRGGBB` |
| `tintSurfaces` | `true` | Also recolor backgrounds, surfaces, the homepage gradient and the private mode background |
| `keepPurpleTabGroup` | `true` | Keep the colors of tab groups as they are |

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/RainbowGravity/firefox-accent-patches/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Firefox**](PATCHES.md#firefox-orgmozillafirefox) | 1 | `162.0` | [`org.mozilla.firefox`](https://play.google.com/store/apps/details?id=org.mozilla.firefox) |
<!-- PATCHES_END -->

## 🧑‍💻 Development

- Build the patches file: `./gradlew buildAndroid` → `patches/build/libs/patches-*.mpp`
  (JDK 21 and the Android SDK, for the Java extension in `extensions/accent`, required).
- Apply locally with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop):
  `java -jar morphe-desktop-*-all.jar patch --patches patches/build/libs/patches-*.mpp firefox.apk`
- Releases are created by GitHub Actions with semantic-release:
  a `feat:` or `fix:` commit on `main` creates a release, on `dev` a pre-release.

Tested with Firefox 162.0 (`org.mozilla.firefox`). Newer versions are marked experimental:
if Mozilla changes the color palette, the patch fails with a clear message and the APK is not changed.

## 📜 License

GPLv3, see [LICENSE](LICENSE) and [NOTICE](NOTICE). Not affiliated with Mozilla or Morphe.
`extensions/accent` includes [Material Color Utilities](https://github.com/material-foundation/material-color-utilities)
(Apache License 2.0, see `extensions/accent/MCU-LICENSE`).
Firefox is a trademark of the Mozilla Foundation.
