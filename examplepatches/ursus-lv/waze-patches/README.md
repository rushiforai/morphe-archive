# 🧩 ursus-lv patches

Android app patches for use with Morphe. This is not an official Morphe project, and it is not affiliated with Waze or Google.

## ❓ About

Currently has patches for Waze: map controls, a map style editor, saved themes, any audio app in the audio player, Google sign-in and more. Each patch supports only the Waze version it lists.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/ursus-lv/waze-patches

<a href="https://morphe.software/add-source?github=ursus-lv/waze-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/ursus-lv/waze-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**11 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Waze**](PATCHES.md#waze-comwaze) | 11 | `5.30.5.0`, `experimental 5.30.0.0`, `5.29.5.0` | [`com.waze`](https://play.google.com/store/apps/details?id=com.waze) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 🙏 Credits

- "Any audio app" follows the ideas of [pomee4/waze-audio-patches](https://github.com/pomee4/waze-audio-patches)
  and [Forsigh/waze-patches](https://github.com/Forsigh/waze-patches), both licensed under GPLv3.

## 📜 License

ursus-lv patches are licensed under the [GNU General Public License v3.0](LICENSE)
