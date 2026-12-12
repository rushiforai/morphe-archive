# 🧩 NoPro200's Patches

[Morphe](https://morphe.software) patches by NoPro200.

## ❓ About

Patches for apps I like.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/NoPro200/Morphe-Patches

<a href="https://morphe.software/add-source?github=NoPro200/Morphe-Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

> [!WARNING]
> **Use at your own risk.** These patches are unofficial and not affiliated with the app developers. Back up your data before patching, and expect things to break after app updates.

## 🌿 Branches

`main` carries stable releases. `dev` is the development branch and produces prereleases; Morphe Manager can follow it if you want patches early.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.3.6](https://github.com/NoPro200/Morphe-Patches/releases/tag/v1.3.6)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**7 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Carly — OBD2 car scanner**](PATCHES.md#carly--obd2-car-scanner-comivinibmwhatlite) | 6 | `50.08` | [`com.iViNi.bmwhatLite`](https://play.google.com/store/apps/details?id=com.iViNi.bmwhatLite) |
| 2 | [**Universal**](PATCHES.md#universal) | 1 | — | — |
<!-- PATCHES_END -->

## 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches `.mpp` file is found in `patches/build/libs/patches-*.mpp`
- Patch the `.mpp` file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

NoPro200's Patches are licensed under the [GNU General Public License v3.0](LICENSE)
