# Madusha's Android Patches

A multi-app patch bundle for **Morphe Manager 2.10.1+**, focused on privacy, ad and telemetry removal, compatibility fixes, client-side features, and power-user tools.

## Use this bundle

Add the source to Morphe Manager:

<a href="https://morphe.software/add-source?github=madushas/morphe-patches-custom">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or add `https://github.com/madushas/morphe-patches-custom` manually. Download the `.mpp` asset only from this repository's GitHub releases; it is a patch bundle, not an APK.

You must supply your own original APK/APKS/APKM/XAPK packages. This repository does not distribute app packages, account data, decompiled apps, or patched APKs.

Patch descriptions distinguish client-side changes from server-enforced limits. A patch that changes a local flag or UI does not claim to unlock a server-validated entitlement.

## Patches

<!-- PATCHES_START -->
> **[v1.0.2](https://github.com/madushas/morphe-patches-custom/releases/tag/v1.0.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**85 patches** across **13 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Glassdoor**](PATCHES.md#glassdoor-comglassdoorapp) | 5 | `13.16.0`, `13.15.1` | [`com.glassdoor.app`](https://play.google.com/store/apps/details?id=com.glassdoor.app) |
| 2 | [**Hutch**](PATCHES.md#hutch-comomobioetisalatone) | 4 | `4.4.1` | [`com.omobio.etisalatone`](https://play.google.com/store/apps/details?id=com.omobio.etisalatone) |
| 3 | [**Jooble**](PATCHES.md#jooble-joobleorg) | 3 | `1.49.0`, `1.47.0` | [`jooble.org`](https://play.google.com/store/apps/details?id=jooble.org) |
| 4 | [**Material Capsule**](PATCHES.md#material-capsule-compryshedkomtisland) | 4 | `17.3` | [`com.pryshedko.mtisland`](https://play.google.com/store/apps/details?id=com.pryshedko.mtisland) |
| 5 | [**MyDialog**](PATCHES.md#mydialog-netomobiodialogsc) | 12 | `18.7.0`, `18.6.5` | [`net.omobio.dialogsc`](https://play.google.com/store/apps/details?id=net.omobio.dialogsc) |
| 6 | [**Nike Run Club**](PATCHES.md#nike-run-club-comnikeplusgps) | 6 | `4.80.0`, `4.80.1` | [`com.nike.plusgps`](https://play.google.com/store/apps/details?id=com.nike.plusgps) |
| 7 | [**Pdb**](PATCHES.md#pdb-pdbapp) | 13 | `2.135.1` | [`pdb.app`](https://play.google.com/store/apps/details?id=pdb.app) |
| 8 | [**Pluralsight**](PATCHES.md#pluralsight-compluralsight) | 3 | `2026.11.05` | [`com.pluralsight`](https://play.google.com/store/apps/details?id=com.pluralsight) |
| 9 | [**Runna**](PATCHES.md#runna-comrunbuddyprod) | 7 | `8.63.0` | [`com.runbuddy.prod`](https://play.google.com/store/apps/details?id=com.runbuddy.prod) |
| 10 | [**Shima+ Dynamic Island**](PATCHES.md#shima-dynamic-island-compiyushisland) | 4 | `0.5.1` | [`com.piyush.island`](https://play.google.com/store/apps/details?id=com.piyush.island) |
| 11 | [**Skillshare**](PATCHES.md#skillshare-comskillshareskillshare) | 4 | `5.4.81` | [`com.skillshare.Skillshare`](https://play.google.com/store/apps/details?id=com.skillshare.Skillshare) |
| 12 | [**Strava**](PATCHES.md#strava-comstrava) | 7 | `490.15`, `486.11`, `486.9` | [`com.strava`](https://play.google.com/store/apps/details?id=com.strava) |
| 13 | [**We Love Deals**](PATCHES.md#we-love-deals-comthinawelovedeals) | 3 | `1.2.0` | [`com.thina.welovedeals`](https://play.google.com/store/apps/details?id=com.thina.welovedeals) |
| 14 | [**Universal**](PATCHES.md#universal) | 10 | — | — |
<!-- PATCHES_END -->

Full patch and supported-version details are generated in [`PATCHES.md`](PATCHES.md), with app-specific limitations in [`docs/`](docs/).

## Build

Requirements include JDK 21, an Android SDK, and a GitHub token with `read:packages` for the Morphe registry.

```bash
export GITHUB_ACTOR="<github-user>"
export GITHUB_TOKEN="<read-packages-token>"

./gradlew :patches:generatePatchesList --no-daemon
./gradlew :patches:buildAndroid --no-daemon
```

`buildAndroid` must be the **last** Gradle task before inspecting or publishing the bundle: later JAR builds can remove its DEX payload. The output is `patches/build/libs/patches-<version>.mpp`.

Run checks with `./gradlew :patches:check --no-daemon`, then verify that the final `.mpp` contains `classes.dex` and the expected extension payload. See [`docs/BUILDING.md`](docs/BUILDING.md).

## Contribute

See [`CONTRIBUTING.md`](CONTRIBUTING.md) for patch conventions, commit scopes, private-fixture testing, release notes, and the public-repository privacy rules.

## Credits and license

Built on the prior work of [ReVanced](https://github.com/ReVanced), [Morphe](https://github.com/MorpheApp), and credited community patch authors. This is an independent bundle and is not authored or endorsed by MorpheApp.

Released under [GPLv3](LICENSE), with the additional conditions in [`NOTICE`](NOTICE).
