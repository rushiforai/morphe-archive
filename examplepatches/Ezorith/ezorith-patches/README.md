# 🧩 Ezorith's Patches

## ❓ About

### Microsoft Bing

Fixes for Bing's daily live wallpaper:

- **Remove wallpaper watermark**: shows the image without the Bing logo in the bottom-right corner.
- **Center wallpaper**: centers the image horizontally instead of aligning it to the left edge.
- **Always show today's image**: shows Bing's image of the day, instead of cycling back through
  the past week's images.
- **Morphe Settings**: adds Morphe Settings to Bing's settings, under Advanced, with an on/off
  switch for each of the patches above, so you can turn them off without patching again.

After patching, set Bing as your live wallpaper again so it downloads a fresh image.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Ezorith/ezorith-patches

<a href="https://morphe.software/add-source?github=Ezorith/ezorith-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.2.0](https://github.com/Ezorith/ezorith-patches/releases/tag/v1.2.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Microsoft Bing**](PATCHES.md#microsoft-bing-commicrosoftbing) | 4 | `34.7.441217022` | [`com.microsoft.bing`](https://play.google.com/store/apps/details?id=com.microsoft.bing) |
<!-- PATCHES_END -->

## 🧑‍💻 Development

- Make all changes on the `dev` branch and use semantic commits (`feat:`, `fix:`, `chore:`).
  `feat:` and `fix:` commits create pre-releases; merge `dev` into `main` (no squash) for a stable release.
- Releases are created only by [release.yml](.github/workflows/release.yml). Do not edit generated files
  (`patches-list.json`, `patches-bundle.json`, `PATCHES.md`, `CHANGELOG.md`) by hand.
- See the [patcher documentation](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md).

### ✅ Checking the patches against a real APK

`verifyPatch` applies the patches to an APK with the Morphe patcher and writes the patched APK.
It is a local check and is not part of the patches file.

```
./gradlew :patches:verifyPatch -Papk=path/to/base.apk -Pout=path/to/patched.apk
```

Use it after an app update to confirm the fingerprints still match.

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  or Morphe Manager like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Ezorith's Patches are licensed under the [GNU General Public License v3.0](LICENSE).
Ezorith's Patches is an independent project, compatible with Morphe. It is not made by or affiliated
with the Morphe project or the makers of the patched apps.
