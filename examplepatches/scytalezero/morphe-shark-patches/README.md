# scytalezero SharkClean patches

Community patch bundle for SharkClean (`com.sharkninja.shark`), tested with version 6.32.0 (APKM).

The default patches shorten the robot launch animation without removing its startup callback, show a centered loading spinner while the app starts, and select Google Play as the installer-source spoof. The spinner changes only the launch appearance; it does not accelerate authentication or dashboard loading. Tested on a device with SharkClean 6.32.0. Other versions are not supported.

This is an independent patch bundle, not affiliated with SharkNinja or the Morphe project. No SharkClean APK or signing keys are distributed in this repository. Patch your own original APKM; repackaging changes the app signature and may require uninstalling the original app (back up data first).

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/scytalezero/morphe-shark-patches

<a href="https://morphe.software/add-source?github=scytalezero/morphe-shark-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/scytalezero/morphe-shark-patches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**SharkClean**](PATCHES.md#sharkclean-comsharkninjashark) | 3 | `6.32.0` | [`com.sharkninja.shark`](https://play.google.com/store/apps/details?id=com.sharkninja.shark) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

scytalezero SharkClean patches are licensed under the [GNU General Public License v3.0](LICENSE)
