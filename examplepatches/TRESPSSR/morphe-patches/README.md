# 🧩 TRESPSSR Patches

Personal patch bundle compatible with [Morphe](https://morphe.software).

## ❓ About

Standalone patches repository providing a custom **`Disable MobileAds Initialization`** patch for **Battery Guru** (`2.5.1.3`, `versionCode=750` standalone APK) alongside GPLv3-adapted privacy, ad-removal, CrashGuard-removal, and APK cleanup patches from [`sjshb57/Morphe-Patches`](https://github.com/sjshb57/Morphe-Patches).

- **No license/subscription bypass** and **no locale stripping** are included.
- Intended to work cleanly as an independent Morphe Manager source.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager: `https://github.com/TRESPSSR/morphe-patches`

<a href="https://morphe.software/add-source?github=TRESPSSR/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/TRESPSSR/morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**10 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Battery Guru**](PATCHES.md#battery-guru-compaget96batteryguru) | 10 | `2.5.1.3` | [`com.paget96.batteryguru`](https://play.google.com/store/apps/details?id=com.paget96.batteryguru) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches `.mpp` file is found in `patches/build/libs/patches-*.mpp`
- Patch using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager on Android.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 🙏 Credits

- Upstream Battery Guru ad-removal, CrashGuard, analytics/crash reporting, update check, premium icon, APK cleanup, and manifest cleanup patches are adapted under GPLv3 from [`sjshb57/Morphe-Patches`](https://github.com/sjshb57/Morphe-Patches).
- Repository structure and CI workflow based on [`MorpheApp/morphe-patches-template`](https://github.com/MorpheApp/morphe-patches-template).

## 📜 License

TRESPSSR Patches are licensed under the [GNU General Public License v3.0](LICENSE).
