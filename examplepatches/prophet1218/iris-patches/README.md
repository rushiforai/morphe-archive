# Iris Patches

Personal patches for Morphe Manager.

## ❓ About

Liquid glass patches for Instagram: the same glass tab bar as the Iris, Lucent and Vitra apps.

- **Liquid glass tab bar**: the bottom tab bar becomes a floating bar of liquid glass (blur,
  refraction at the edges, edge light that takes the colour of what is behind it) with a spring
  capsule that magnifies the icons under it while pressed. It collapses to a small glass circle
  while you scroll down and comes back when you scroll up. Instagram's red dots stay red and follow
  Instagram live. Home gets a fixed, full-width glass header and status bar with the same glass.
  Profile, search and messages stay as Instagram made them.
- **Glass over videos**: videos play on a TextureView instead of a SurfaceView, so the glass bars
  refract videos too (on Reels as well) instead of looking solid over them.

The glass with refraction needs Android 13 or newer; older versions get a frosted bar.

### Safety

If anything in the glass bar fails, Instagram's own bar comes back. If the patch's own code makes
Instagram crash, the next start turns the refraction off, and after one more such crash the glass
bar. A new Instagram version starts again with full glass. Errors of the patch are written to
`Download/iris_glass_error.txt`.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Prophet1218/Iris-patches

<a href="https://morphe.software/add-source?github=Prophet1218/Iris-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.6.0](https://github.com/Prophet1218/Iris-patches/releases/tag/v1.6.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 2 | `459.0.0.47.68`, `457.0.0.55.73` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Iris Patches are licensed under the [GNU General Public License v3.0](LICENSE)
