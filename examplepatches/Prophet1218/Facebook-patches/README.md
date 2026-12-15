# Facebook Patches

Personal patches for Morphe Manager.

## ❓ About

Liquid glass patches for Facebook and Messenger: the same glass tab bar as the Lucent, Iris and Vitra apps.
Made to be used together with [Hushfacebook](https://github.com/SysAdminDoc/Hushfacebook) and
[HushMessenger](https://github.com/SysAdminDoc/HushMessenger).

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/Prophet1218/Facebook-patches

<a href="https://morphe.software/add-source?github=Prophet1218/Facebook-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Patch Facebook with both sources: everything you use from Hushfacebook, plus `Liquid glass tab bar` from here.
In Hushfacebook's settings turn off `Rounded tab bar` and `Glass tab bar`; this bar takes their place.
Keep `See-through bars` on, so every page runs under the glass.

Messenger: patch it with HushMessenger plus `Liquid glass tab bar` from here, in the same Morphe Manager as Facebook.
In HushMessenger's settings turn on `Floating tab bar` (so the chats run under the bar) and leave `See-through tab bar` off.

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.3.0](https://github.com/Prophet1218/Facebook-patches/releases/tag/v1.3.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Facebook**](PATCHES.md#facebook-comfacebookkatana) | 1 | `589.0.0.103.55`, `588.0.0.42.55` | [`com.facebook.katana`](https://play.google.com/store/apps/details?id=com.facebook.katana) |
| 2 | [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 1 | `590.0.0.61.199`, `588.1.0.66.98` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

Facebook Patches are licensed under the [GNU General Public License v3.0](LICENSE)
