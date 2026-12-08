# Artur Patches

A small, personal collection of [Morphe](https://morphe.software) patches for apps I use.

> These patches are not affiliated with or endorsed by the Morphe project.

## 🩹 Patches

<!-- PATCHES_START -->
> **[v1.5.0](https://github.com/artur9010/artur-morphe/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Anker Make**](PATCHES.md#anker-make-comoceanwingfdmprint) | 3 | `v5.1.0_9454` | [`com.oceanwing.FDMPrint`](https://play.google.com/store/apps/details?id=com.oceanwing.FDMPrint) |
| 2 | [**Glovo**](PATCHES.md#glovo-comglovo) | 5 | `2026.49.0` | [`com.glovo`](https://play.google.com/store/apps/details?id=com.glovo) |
<!-- PATCHES_END -->

Supported app version: **2026.49.0** (`com.glovo`, version code `430120`), distributed as an
**XAPK** on APKPure. The patches are pinned to this version and version code because Glovo's
classes are R8-obfuscated and their names change on every release.

The map is black in any re-signed build because Glovo's Google Maps API key is restricted to
Glovo's release signing certificate. The MicroG-RE patch avoids the key check by using MicroG-RE's
renderer instead of Google's. MicroG-RE uses its Mapbox (MapLibre) renderer with the live
OpenFreeMap style. Glovo's custom style and map type calls crash MicroG-RE's Mapbox renderer, so the
patch skips both (`setMapStyle` and `setMapType`) and lets Mapbox use its default style. MicroG-RE
must be installed and visible to the app; without it the original loader runs and the map stays
black rather than crashing.

**Requirements:** [MicroG-RE](https://github.com/MorpheApp/MicroG-RE) 7.0.0 or later, installed as
`app.revanced.android.gms`.

**Credits:** the MicroG-RE maps approach is based on the *MicroG-RE maps support* patch from
[RikoDEV/morphed-pl](https://github.com/RikoDEV/morphed-pl). That patch is **not** required and must
not be applied together with this one; this repository contains its own Glovo-specific version.

### Anker Make / eufyMake (`com.oceanwing.FDMPrint`)

Supported version: **v5.1.0_9454** (version code `9454`), XAPK from APKPure. Patches: remove the
fullscreen promotional popups shown over the home screen, disable telemetry (ShenCe/SensorsData and
the Firebase collection flags, push notifications keep working), and drop the file handler
registration that made the app appear in "Open with" for nearly every file type.

This app is **Flutter, and its DEX is packed by Ijiami (爱加密)**, so there is no Java code to patch:
the patches edit the manifest and string literals inside the Dart AOT snapshot (`libapp.so`). That
cannot be verified statically, so treat them as experimental, and note that re-signing may trip the
packer's own integrity checks.


## 📦 Usage

Add this source to Morphe Manager:

```
https://github.com/artur9010/artur-morphe
```

Or use the button below:

<a href="https://morphe.software/add-source?github=artur9010/artur-morphe">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Select the **XAPK** of the supported version (Glovo `2026.49.0` or Anker Make `v5.1.0_9454`) when
the manager asks for the original file. The base APK alone is not enough: the XAPK contains the ABI
and density splits and the manager needs the whole bundle.

## 🛠️ Building

The build uses the Morphe Gradle plugin and patcher, which are published to GitHub Packages and
require a GitHub personal access token with the `read:packages` scope.

1. Create a classic PAT with `read:packages` (no other scopes are needed).
2. Put it in `~/.gradle/gradle.properties` (never commit it):

   ```properties
   gpr.user=<your-github-username>
   gpr.key=<your-token>
   ```

3. The MicroG maps extension is compiled with `javac` and dexed with D8, not with AGP. Point
   Gradle at an Android SDK that has platform 36 in `local.properties` (gitignored):

   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```

4. Build the patch bundle:

   ```sh
   ./gradlew buildAndroid
   ```

   The result is `patches/build/libs/patches-<version>.mpp`. Apply it locally with Morphe
   Desktop, or load it directly in Morphe Manager from a file.

Checks (Android API level and patch list generation):

```sh
./gradlew check
./gradlew generatePatchesList
```

## 🔍 What the patch does

Glovo's feed is a backend-driven UI (BDUI). The backend sends typed components, the client
deserializes them into obfuscated classes and resolves each class to a renderer through a single
dispatcher:

```
Lnv9;->a(Lek6;)Lmi6;
```

The dispatcher already returns `null` for unknown components, and all callers treat a `null`
renderer as "render nothing". The patch prepends `instance-of` checks for the seven ad component
types (`ADS_BANNER`, `ADS_FEATURED_BANNER`, `ADS_ANIMATED_TEXT`, `ADS`, `ADS_COLOR`,
`ADS_ANIMATION`, `ADS_IMAGE`) and returns `null` for them.

The sticky ad bar is an action (`SHOW_ADS_STICKY_BAR` → `Lvrt;`) handled by the action dispatcher
`Laf;->a(Lec;Lnv9;)Lya;`, which already returns `null` for unknown actions. The ongoing order
screen adds `OngoingOrderAdsContainerFragment` from a single method
(`Lbj30;->f(Landroidx/fragment/app/b0;Lrzy;Lcul;J)V`); the
patch returns early, and the `wrap_content` container collapses.

No ads are removed by hiding views: the ad components never get a renderer, and the ad fragment
is never attached.

## 🧹 Scope

- The repository contains source code only. No APKs, XAPKs or other proprietary app artifacts
  are redistributed here.
- Only the patches listed above are maintained. Sponsored store tiles in search results are
  real store entries, not ad components, and are intentionally not touched.
- Because the target classes are obfuscated, a new Glovo release will usually need new class
  names. Open an issue with the exact version code if the patch stops applying.

## 📄 License

GPLv3. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
