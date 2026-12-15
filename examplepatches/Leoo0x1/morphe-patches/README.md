# 👋🧩 Leoo0x1 Morphe Patches

Morphe patches for apps I use.

## ❓ About

Patches for apps I like.

Currently one universal patch, **MicroG support**: it redirects Google Play services to
[microG RE](https://github.com/MorpheApp/MicroG-RE), so apps work on devices without Google
Play services (for example GrapheneOS). microG RE must be installed, with Cloud Messaging turned on
for push notifications. Every app that uses Play services needs its own patched APK, only the
patched app talks to microG.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Leoo0x1/morphe-patches

<a href="https://morphe.software/add-source?github=Leoo0x1/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/Leoo0x1/morphe-patches/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**24 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Discord**](PATCHES.md#discord-comdiscord) | 14 | `351.11 - Stable` | [`com.discord`](https://play.google.com/store/apps/details?id=com.discord) |
| 2 | [**Pixel Camera**](PATCHES.md#pixel-camera-comgoogleandroidgooglecamera) | 9 | `11.3.038.1034874806.21` | [`com.google.android.GoogleCamera`](https://play.google.com/store/apps/details?id=com.google.android.GoogleCamera) |
| 3 | [**Universal**](PATCHES.md#universal) | 1 | — | — |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Leoo0x1 Patches are licensed under the [GNU General Public License v3.0](LICENSE)
