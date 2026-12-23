# DarkBytePatches

Custom Morphe patches.

## ❓ About

Morphe patches for Android apps.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager: `https://github.com/darkbyteprojects/darkbyte-patches`

<a href="https://morphe.software/add-source?github=darkbyteprojects/darkbyte-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add DarkBytePatches" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.5.0](https://github.com/darkbyteprojects/darkbyte-patches/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**7 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Dainik Bhaskar**](PATCHES.md#dainik-bhaskar-comaktadainikbhaskaractivity) | 3 | `17.4.0` | [`com.ak.ta.dainikbhaskar.activity`](https://play.google.com/store/apps/details?id=com.ak.ta.dainikbhaskar.activity) |
| 2 | [**Divya Bhaskar**](PATCHES.md#divya-bhaskar-comaktadivyabhaskaractivity) | 4 | `17.4.0` | [`com.ak.ta.divya.bhaskar.activity`](https://play.google.com/store/apps/details?id=com.ak.ta.divya.bhaskar.activity) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches `.mpp` file is found in `patches/build/libs/patches-*.mpp`
- Patch the `.mpp` file using Morphe tools like any other patch bundle.

## 📜 License

DarkByte Patches are licensed under the [GNU General Public License v3.0](LICENSE)
