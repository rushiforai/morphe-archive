# QuickEdit Patches

Patches for [QuickEdit Text Editor](https://www.apkmirror.com/apk/rhythm-software/quickedit-text-editor/) for use with Morphe Manager.

## About

This patch bundle targets QuickEdit Text Editor **1.12.13** (`versionCode 286`, package `com.rhmsoft.edit`):

- **Remove ads** — disables Google Mobile Ads initialization, UMP consent, and banner, interstitial, native and app-open ads; removes ad-related permissions, activities and metadata.
- **Remove telemetry** — disables Firebase Analytics, Crashlytics, Remote Config, Sessions and Installations, and Facebook Audience Network initialization.

Both patches are enabled by default.

### How to use these patches

Click the button below, or manually add this repo URL to Morphe Manager: https://github.com/Ashishsri2018/quickedit-patches

<a href="https://morphe.software/add-source?github=Ashishsri2018/quickedit-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Download the **APKM bundle** for QuickEdit Text Editor 1.12.13 (Android 7.0+), universal/nodpi variant, from APKMirror. Do not use split APKs or a different version.

## Patches list

<!-- PATCHES_START -->
> **[v1.0.2](https://github.com/Ashishsri2018/quickedit-patches/releases/tag/v1.0.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**QuickEdit Text Editor**](PATCHES.md#quickedit-text-editor-comrhmsoftedit) | 2 | `1.12.13` | [`com.rhmsoft.edit`](https://play.google.com/store/apps/details?id=com.rhmsoft.edit) |
<!-- PATCHES_END -->

## Building locally

- Run `./gradlew buildAndroid`
- The built bundle is found at `patches/build/libs/patches-*.mpp`
- Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or Morphe Manager

See `notes.md` for the reverse-engineering and verification notes.

## License

QuickEdit Patches are licensed under the [GNU General Public License v3.0](LICENSE).
