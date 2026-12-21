# 👋🧩 Morphe Patches template

Template repository for Morphe Patches.

## ❓ About

Patches for apps I like.

> **Mission accomplished:** X 12.53 added native swipe to dismiss, so our swipe
> patches are retired (disabled in code, kept for possible revival). What remains:
> login token import/export, translate in text selection, duck other audio,
> ambient mode (back by request, issue #7), withheld bypass, and the Google Maps patch.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/richomeless/x-swipe-patch

<a href="https://morphe.software/add-source?github=richomeless/x-swipe-patch">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.8.6](https://github.com/richomeless/x-swipe-patch/releases/tag/v1.8.6)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**7 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 1 | `26.44.06.1006895251` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 2 | [**Twitter**](PATCHES.md#twitter-comtwitterandroid) | 6 | `12.53.0-prod.01` | [`com.twitter.android`](https://play.google.com/store/apps/details?id=com.twitter.android) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)

## 🙏 Credits

- **Bypass country withheld restrictions** is from the *X Withheld Bypass Patches* bundle by
  **MrTheenD** (GPLv3). Original bundle source field:
  <https://github.com/morpheapp/morphe-patches-template>. The patch and its default options are
  kept as published by the author.
