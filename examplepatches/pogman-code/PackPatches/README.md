# 👋🧩 PackPatches

Morphe patches for [Deliveries Package Tracker](https://play.google.com/store/apps/details?id=de.orrs.deliveries) (`de.orrs.deliveries`).

## ❓ About

Fixes for Deliveries Package Tracker 6.0.2.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/pogman-code/PackPatches

<a href="https://morphe.software/add-source?github=pogman-code/PackPatches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.3.0](https://github.com/pogman-code/PackPatches/releases/tag/v1.3.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**10 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Deliveries**](PATCHES.md#deliveries-deorrsdeliveries) | 10 | `6.0.2` | [`de.orrs.deliveries`](https://play.google.com/store/apps/details?id=de.orrs.deliveries) |
<!-- PATCHES_END -->

### 🛠️ Building locally

Requirements: JDK 21 and the Android SDK.

| Environment variable | Required | Use |
|---|---|---|
| `JAVA_HOME` | yes | JDK 21 |
| `ANDROID_HOME` | yes | Android SDK, used to build the extension |
| `DELIVERIES_APK` | for tests | Path to the original `base.apk` of Deliveries 6.0.2 (from the APKMirror `.apkm` bundle, which is a zip). The APK is copyrighted and is not in the repository. Without it, the patch tests are skipped. |

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Run the tests with `./gradlew :patches:test`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

PackPatches are licensed under the [GNU General Public License v3.0](LICENSE)
