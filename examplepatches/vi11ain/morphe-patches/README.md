# vi11ain Patches

My personal patch arsenal 🥰

<a href="https://morphe.software/add-source?github=vi11ain/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add vi11ain Patches to Morphe" height="48">
</a>

## Install

1. Open the button above on Android, or add `https://github.com/vi11ain/morphe-patches` as a source in [Morphe Manager](https://morphe.software).
2. Select an original **Moovit 5.207.1.1819** APKM (`com.tranzmate`, arm64-v8a). The patches target this exact version. No Moovit APK is distributed here.
3. Install [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases). In **GmsCore support**, leave **MicroG package name** at `app.morphe.android.gms` for 8.x or select `app.revanced.android.gms` for 7.x. Maps-only mode is enabled by default.
4. Review the selection, patch and install. The package ID stays `com.tranzmate`. Android may reject an update signed with a different key. Back up any data you need before removing an existing installation.

For desktop patching, download the `.mpp` from the [latest release](https://github.com/vi11ain/morphe-patches/releases/latest). Keep the same signing key for subsequent updates.

## Patches

<!-- PATCHES_START -->
> **[v1.1.0](https://github.com/vi11ain/morphe-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Moovit**](PATCHES.md#moovit-comtranzmate) | 8 | `5.207.1.1819` | [`com.tranzmate`](https://play.google.com/store/apps/details?id=com.tranzmate) |
<!-- PATCHES_END -->

The defaults enable modern Places autocomplete, Android location, GmsCore support, telemetry blocking, removal of rating prompts and Unlock Moovit+. By default, the launcher shows **Moovit Morphe** and the blue and teal pin on black. In **Branding**, disable **Change app name** to keep the original label or **Change app icon** to keep the original icons. Disable **Change splash screen** to keep the orange launch screen. The local Moovit+ changes do not create a subscription or grant server-side access.

## Known issues

- Place autocomplete uses Google's Places API (New) by default. The configured API key must support it.
- Opening a route can return you to Home during a map style reload. See [MicroG-RE issue 440](https://github.com/MorpheApp/MicroG-RE/issues/440). Custom styles remain enabled.

See [device checks](docs/apps/moovit.md) before [reporting a problem](https://github.com/vi11ain/morphe-patches/issues/new/choose). Remove locations, account information, payment data and API keys from logs.

## Build

Use JDK 21 and an Android SDK with Platform 37 and Build Tools 36.0.0. Set `ANDROID_HOME` or configure `sdk.dir` in an untracked `local.properties`.

```sh
./gradlew clean :patches:generatePatchesList
python3 .github/scripts/generate_patches_readme.py vi11ain/morphe-patches main
```

On Windows use `.\gradlew.bat`. The Gradle task verifies the bundle, writes the catalog and places the MPP in `patches/build/libs/`. See [release instructions](docs/releasing.md) for publishing.

## Credits and license

Maintained by [vi11ain](https://github.com/vi11ain). Independent of Moovit and the Morphe project.

Based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template/tree/14c57f5) and [Morphe Patches Library](https://github.com/MorpheApp/morphe-patches-library). Parts of the Moovit patches were adapted from [kveld9 Extra Patches](https://codeberg.org/kveld9/kveld-extra-morphe-patches/src/commit/0c6bd5382ff8699cffb7e347f9606d3cec10524b). GmsCore and subscription support build on vi11ain’s earlier project. [ShindouAris](https://github.com/ShindouAris/morphe-patches) and [Adobo](https://github.com/jkennethcarino/adobo) inspired the location option and repository organization.

Distributed under [GPLv3](LICENSE). See [NOTICE](NOTICE) and [library notices](NOTICE-library).
