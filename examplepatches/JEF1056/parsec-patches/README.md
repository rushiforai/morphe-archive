# 👋🧩 JEF1056 Morphe patches

Morphe patch bundle for Parsec Android, by JEF1056.

## ❓ About

Parsec Android fixes: the video freeze fix from JEF1056/parsec-android-freeze-fix, as a Morphe bundle.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/JEF1056/parsec-patches

<a href="https://morphe.software/add-source?github=JEF1056/parsec-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/JEF1056/parsec-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Parsec**](PATCHES.md#parsec-tvparsecclient) | 1 | `3.150.097.05` | [`tv.parsec.client`](https://play.google.com/store/apps/details?id=tv.parsec.client) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UserXYZ Patches are licensed under the [GNU General Public License v3.0](LICENSE)
