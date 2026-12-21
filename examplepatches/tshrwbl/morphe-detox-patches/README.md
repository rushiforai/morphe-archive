# Detox Patches

Intentional friction patches compatible with [Morphe](https://morphe.software/).

## ❓ About

Anti-QoL patches that add deliberate friction to popular Android apps to help reduce screen time, inspired by the *Atomic Habits* framework for breaking bad habits (make it invisible, unattractive, difficult, and unsatisfying).

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/tshrwbl/morphe-detox-patches

<a href="https://morphe.software/add-source?github=tshrwbl/morphe-detox-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/tshrwbl/morphe-detox-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **0 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Universal**](PATCHES.md#universal) | 1 | — | — |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Detox Patches are licensed under the [GNU General Public License v3.0](LICENSE)
