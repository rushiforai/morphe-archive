# Firefox-Enhanced
A modified version of Firefox made for mostly personal use.

## About

Patches for apps I like.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Eziscar/Firefox-Enhanced

<a href="https://morphe.software/add-source?github=Eziscar/Firefox-Enhanced">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.5](https://github.com/Eziscar/Firefox-Enhanced/releases/tag/v1.2.5)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**51 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Firefox**](PATCHES.md#firefox-orgmozillafirefox) | 25 | `experimental 162.0.3`, `experimental 161.0.1` | [`org.mozilla.firefox`](https://play.google.com/store/apps/details?id=org.mozilla.firefox) |
| 2 | [**Firefox Nightly**](PATCHES.md#firefox-nightly-orgmozillafenix) | 26 | — | [`org.mozilla.fenix`](https://play.google.com/store/apps/details?id=org.mozilla.fenix) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)
