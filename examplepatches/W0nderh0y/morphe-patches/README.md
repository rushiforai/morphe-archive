# 👋🧩 W0nderh0y Patches

Morphe patches for Flicker Meter and other apps I use.

## ❓ About

This repository contains my personal patches for use with [Morphe](https://morphe.software/).
The current patch set targets Flicker Meter (`com.contechity.flicker_meter`).

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/W0nderh0y/morphe-patches

<a href="https://morphe.software/add-source?github=W0nderh0y/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/W0nderh0y/morphe-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Flicker Meter**](PATCHES.md#flicker-meter-comcontechityflicker_meter) | 2 | `3.6.0` | [`com.contechity.flicker_meter`](https://play.google.com/store/apps/details?id=com.contechity.flicker_meter) |
<!-- PATCHES_END -->

## 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches `.mpp` file is found in `patches/build/libs/patches-*.mpp`
- Patch the `.mpp` file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

W0nderh0y Patches are licensed under the [GNU General Public License v3.0](LICENSE).
