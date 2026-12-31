# 👋🧩 Morphe Patches template

Template repository for Morphe Patches.

## ❓ About

Patches for apps I like.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/bensmithgb53/Morphe-patchess

<a href="https://morphe.software/add-source?github=bensmithgb53/Morphe-patchess">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.9.0](https://github.com/bensmithgb53/Morphe-patchess/releases/tag/v1.9.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**12 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Keep Notes**](PATCHES.md#keep-notes-comgoogleandroidkeep) | 2 | `5.26.501.02.90` | [`com.google.android.keep`](https://play.google.com/store/apps/details?id=com.google.android.keep) |
| 2 | [**Nutracheck**](PATCHES.md#nutracheck-comnutratechappandroid) | 1 | `14.6.0` | [`com.nutratech.app.android`](https://play.google.com/store/apps/details?id=com.nutratech.app.android) |
| 3 | [**Pixel Camera**](PATCHES.md#pixel-camera-comgoogleandroidgooglecamera) | 4 | `10.4.117.936816638.14` | [`com.google.android.GoogleCamera`](https://play.google.com/store/apps/details?id=com.google.android.GoogleCamera) |
| 4 | [**Quick IPTV Player**](PATCHES.md#quick-iptv-player-compappurajquickiptvplayer) | 5 | `2.4` | [`com.pappuraj.quickiptvplayer`](https://play.google.com/store/apps/details?id=com.pappuraj.quickiptvplayer) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)
