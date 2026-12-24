<div align="center">

# 🧩 Roveridev Patches

Ad and tracking removal, dark mode and interface tweaks for Android apps, for use with [Morphe](https://morphe.software).

[![Latest release](https://img.shields.io/github/v/release/GabrielCR99/roveridev-morphe-patches?style=for-the-badge&label=Release&color=2F81F7&logo=github&logoColor=white)](https://github.com/GabrielCR99/roveridev-morphe-patches/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/GabrielCR99/roveridev-morphe-patches/total?style=for-the-badge&label=Downloads&color=3FB950&logo=github&logoColor=white)](https://github.com/GabrielCR99/roveridev-morphe-patches/releases)
[![Stars](https://img.shields.io/github/stars/GabrielCR99/roveridev-morphe-patches?style=for-the-badge&label=Stars&color=E3B341&logo=github&logoColor=white)](https://github.com/GabrielCR99/roveridev-morphe-patches/stargazers)

<a href="https://morphe.software/add-source?github=GabrielCR99/roveridev-morphe-patches" title="Add this source to Morphe">
  <img alt="Add to Morphe" src="https://img.shields.io/badge/Morphe-Add%20this%20source-00A8FF?style=for-the-badge" height="32"/>
</a>

[Patches](#-patches) · [Installing](#-installing) · [Building](#%EF%B8%8F-building) · [Requests](#-requests) · [Disclaimer](#%EF%B8%8F-disclaimer) · [License](#-license)

</div>

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/GabrielCR99/roveridev-morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Shopee**](PATCHES.md#shopee-comshopeebr) | 8 | `3.85.37` | [`com.shopee.br`](https://play.google.com/store/apps/details?id=com.shopee.br) |
<!-- PATCHES_END -->

## 📲 Installing

Click **Add this source** above, or add this repository's URL to Morphe Manager by hand:
https://github.com/GabrielCR99/roveridev-morphe-patches

Then pick an app in Manager and patch it. Use the original APK from the Play Store, in a version
the patch list supports. Patches that keep the app's sign-in working check that the APK carries
the developer's own signature, and refuse an APK that was already modified.

Releases are signed: Manager checks each new release against this repository's key.

## 🛠️ Building

You need Java 21 and the Android SDK (`ANDROID_HOME`, or `sdk.dir` in `local.properties`).

```bash
./gradlew :patches:buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`. Add it to Morphe Manager as a local
source, or patch with [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop).
Run `buildAndroid` last: the other build tasks write a bundle without the Android code, which
Manager shows with no patches.

Patches live in `patches/src/main/kotlin/app/roveridev/patches/<app>/`, and their Android code in
`extensions/<app>/`. Code that several apps use is in the `shared` packages.
See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more.

## 💬 Requests

Found a bug, or want a patch or an app? [Open an issue](https://github.com/GabrielCR99/roveridev-morphe-patches/issues/new/choose).
For a bug, say which app version and which patches you used.

## ⚠️ Disclaimer

These patches are not affiliated with, endorsed by, or connected to the developers of the apps they
modify. App names and trademarks belong to their owners. The patches change only the copy of an app
on your own device, and you use them at your own risk: apps can change at any time, and a patched
app may stop working until the patches are updated.

## 📜 License

Roveridev Patches are licensed under the [GNU General Public License v3.0](LICENSE).
Built from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template); see [NOTICE](NOTICE).
