# 👋🧩 Tweakbox Patches

Tweakbox patches for Android apps, for use with Morphe.

## ❓ About

A collection of patches to customize Android apps, for use with Morphe Manager or Morphe Desktop.


### How to use these patches

Click the button below to add this source in Morphe Manager (supports both `main` stable and `dev` pre-release channels):

<a href="https://morphe.software/add-source?github=kryptobolt07/tweakbox-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

- **Stable (`main`):** Default after adding the source, or manually add `https://github.com/kryptobolt07/tweakbox-patches` in Morphe Manager / Morphe Desktop.
- **Pre-release (`dev`):** Open the **Tweakbox Patches** source card in Morphe Manager and enable **Pre-release patches** (and **Experimental app versions** for experimental targets), or manually add `https://github.com/kryptobolt07/tweakbox-patches/tree/dev`. Reddit patches are selected by default except for the optional dev diagnostics patch.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.8.0](https://github.com/kryptobolt07/tweakbox-patches/releases/tag/v1.8.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**15 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Reddit**](PATCHES.md#reddit-comredditfrontpage) | 14 | `2026.50.0`, `2026.49.0` | [`com.reddit.frontpage`](https://play.google.com/store/apps/details?id=com.reddit.frontpage) |
| 2 | [**XYZ app**](PATCHES.md#xyz-app-comexampleapp) | 1 | `2.0.0`, `1.0.2` | [`com.example.app`](https://play.google.com/store/apps/details?id=com.example.app) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

### 🧑‍💻 Contributing

Contributors and coding agents start with [AGENTS.md](AGENTS.md). Setup is in [docs/guides/development.md](docs/guides/development.md), the build-and-verify workflow (`npm run check`, `./gradlew buildAndroid`, `scripts/patch-apk.sh`) is in [docs/guides/verify-loop.md](docs/guides/verify-loop.md), and patch rules are in [docs/guides/patch-conventions.md](docs/guides/patch-conventions.md).

## 📜 License

Tweakbox Patches are licensed under the [GNU General Public License v3.0](LICENSE)
