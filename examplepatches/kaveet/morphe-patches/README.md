# 🧩 Kaveet's Patches

Morphe patches that remove marketing from Ring.

## ❓ About

Unofficial patches that hide Neighbors, Shop Deals and promotional cards in the Ring app. Not affiliated with Morphe, Ring or Amazon.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/kaveet/morphe-patches

<a href="https://morphe.software/add-source?github=kaveet/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/kaveet/morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Ring**](PATCHES.md#ring-comringapp) | 3 | `3.120.0` | [`com.ringapp`](https://play.google.com/store/apps/details?id=com.ringapp) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Kaveet's Patches are licensed under the [GNU General Public License v3.0](LICENSE)
