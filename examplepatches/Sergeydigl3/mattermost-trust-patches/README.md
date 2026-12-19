# 👋🧩 Morphe Patches template

Template repository for Morphe Patches.

## ❓ About

Patches for apps I like.

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Sergeydigl3/mattermost-trust-patches

<a href="https://morphe.software/add-source?github=Sergeydigl3/mattermost-trust-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/Sergeydigl3/mattermost-trust-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Mattermost**](PATCHES.md#mattermost-commattermostrn) | 1 | — | [`com.mattermost.rn`](https://play.google.com/store/apps/details?id=com.mattermost.rn) |
| 2 | [**Mattermost Beta**](PATCHES.md#mattermost-beta-commattermostrnbeta) | 1 | — | [`com.mattermost.rnbeta`](https://play.google.com/store/apps/details?id=com.mattermost.rnbeta) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Mattermost Trust Patches by Sergeydigl3 are licensed under the [GNU General Public License v3.0](LICENSE)
