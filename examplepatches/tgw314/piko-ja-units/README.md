# piko-ja-units

A Morphe patch bundle with a single patch for the X app (NewX): abbreviated
counts (likes, views, followers, …) are formatted with Japanese units
(万, 億, 兆) instead of K, M and B.

The patch is not tied to specific X app versions. It locates the shared count
formatter by fingerprint, so it keeps working across app updates as long as
that formatter's shape does not change; if it does change, patching fails
rather than silently patching the wrong method.

### How to use

Add this repository as an additional patch source in Morphe Manager, alongside
piko, and enable **NewX: Japanese number units** when patching X. Click the
button below, or manually add this repo url: https://github.com/tgw314/piko-ja-units

<a href="https://morphe.software/add-source?github=tgw314/piko-ja-units">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.0.4](https://github.com/tgw314/piko-ja-units/releases/tag/v1.0.4)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**NewX**](PATCHES.md#newx-comtwitterandroid) | 1 | — | [`com.twitter.android`](https://play.google.com/store/apps/details?id=com.twitter.android) |
<!-- PATCHES_END -->

### Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## License

piko-ja-units is licensed under the [GNU General Public License v3.0](LICENSE).
