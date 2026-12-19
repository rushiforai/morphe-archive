<p align="center"><img src="assets/readme-banner.svg" alt="Widgetify Patches" width="900"></p>

# Widgetify Patches

Independent, open-source patches for the Android Widgetify app, compatible with [Morphe Manager](https://github.com/MorpheApp/morphe-manager).

**A familiar app. A new look. Back on Android 16+.**

Restore web widget pinning and refresh on newer Android versions, with optional Midnight Aurora styling, ad removal and other improvements.

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-a78bfa)](LICENSE)
[![GitHub release](https://img.shields.io/github/v/release/prat89/Widgetify-Patches)](https://github.com/prat89/Widgetify-Patches/releases)

## Compatibility

| Component | Supported target |
| --- | --- |
| App | Widgetify (Android) |
| Package | `com.binarysmith.webclipwidget.ad` |
| App version | `1.9.28.10a` (2810) |
| Patcher | 2.9.0; use a compatible, up-to-date Morphe Manager |
| Android compatibility | Android 16+ targeted; maintainer acceptance on Android 17 (API 37) |
| Enhanced widget appearance | Android 12+ |

Other app builds, Android versions, launchers and websites are not universally verified. Leave compatibility checks enabled.

## Installation

<a href="https://morphe.software/add-source?github=prat89/Widgetify-Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

**Current status:** signed stable [v1.0.0](https://github.com/prat89/Widgetify-Patches/releases/tag/v1.0.0) is published. Local MPP validation and Android 17 device acceptance passed. Remote source import still requires device verification.

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases) from its official releases.
2. Open **Sources → + → Remote** and add:

   `https://github.com/prat89/Widgetify-Patches`

3. Obtain the original Widgetify **1.9.28.10a** XAPK from a trusted source; see [Original app](#original-app).
4. Select Widgetify, choose your patches, and enable **Clone package** for isolated side-by-side installation. Do not combine package-renaming patches.
5. Patch and install. Back up existing sources; do not uninstall a working installation just to test the patches.
6. Verify pinning, resize, manual and scheduled refresh.

Alternatively, download the MPP from [Releases](https://github.com/prat89/Widgetify-Patches/releases) and import as a local source. Local sources require manual updates.

## Highlights

| 01 General | Description | Default |
| --- | --- | --- |
| Android 16+ compatibility | Restores pinning and refresh, including scrolling widgets. | On |
| Clone package | Installs as a separate app with its own data. | Off |
| Modern Android compatibility | Optional migration to target SDK 35; verify background behavior on your device. | Off |
| Remove ads | Removes native ad banners and related lifecycle calls. | On |
| Secure WebView | Optional stricter WebView settings; some sites may stop working. | Off |

| 02 Appearance | Description | Default |
| --- | --- | --- |
| Enhanced widget appearance | Optional subtitle and widget appearance customization. | Off |
| Modern UI | Midnight Aurora styling, modern globe-and-scissors icon, refreshed dialogs and menus. | On |
| Start screen cleanup | Cleaner startup hub with updated help and download links. | On |

## Screenshots

Screenshots from the patched Widgetify clone running on Android 17.

| Start screen | Default Settings |
| :---: | :---: |
| <img src="docs/media/start-screen.jpg" width="300" alt="Widgetify start screen"> | <img src="docs/media/default-settings.jpg" width="300" alt="Midnight Aurora default settings"> |

| Widget menu | Global menu |
| :---: | :---: |
| <img src="docs/media/widget-menu.jpg" width="300" alt="Widget context menu"> | <img src="docs/media/global-menu.jpg" width="300" alt="Global menu"> |

## Patches list

The [generated patch catalog](patches-list.json) describes the eight public patches. The [bundle manifest](patches-bundle.json) provides the release download and signing public key.

## Why this project exists

Widgetify by BinarySmith is a much-loved app for turning selected parts of web pages into home-screen widgets. The last known original release, 1.9.28.10a, dates to June 2023. According to [AppBrain](https://www.appbrain.com/app/widgetify/com.binarysmith.webclipwidget.ad) and [Chrome-Stats](https://chrome-stats.com/d/com.binarysmith.webclipwidget.ad), it disappeared from Google Play in February 2025. Users upgrading to Android 16 have encountered compatibility problems.

In August 2025, BinarySmith announced a planned successor, Web Crop Widget, in the [Widgetify Support listing](https://play.google.com/store/apps/details?id=com.binarysmith.widgetifySupport). As of 17 December 2026, we have not found a confirmed public release of the successor. An earlier attempt by this project's maintainer to contact the original developer went unanswered. The reasons for the original app's removal and the current status of its development remain unknown.

Widgetify Patches is an independent effort to keep the familiar original app usable, not an official successor. Full credit for the original app goes to BinarySmith.

## Original app

The original Widgetify 1.9.28.10a is listed at [APKPure](https://apkpure.net/widgetify/com.binarysmith.webclipwidget.ad) (also [APKPure.com](https://apkpure.com/widgetify/com.binarysmith.webclipwidget.ad)). This is a third-party download source, not a distribution operated or verified by this project. Verify the file's provenance and version before patching. The [original Manual & FAQ](https://www.binarysmith.com/app/WebClipWidget/manual-en.html) remains available.

## Important limitations

Only the specified original version is targeted. Other versions, launchers, Android builds and websites may behave differently. Battery management and website changes can affect widget updates. Secure WebView does not guarantee complete security. Do not share logs or widget exports that contain private URLs, tokens, scripts, headers or credentials. This project distributes patches and their source, not original or patched APKs.

## Reporting issues

Use [GitHub Issues](https://github.com/prat89/Widgetify-Patches/issues). Include app version, Android version, launcher, Manager/patcher version, selected patches and steps to reproduce. Remove private URLs, credentials and other sensitive data from logs.

## Build from source

- `bash build.sh` (Linux/Termux) or `Build-WidgetifyPatches.ps1` (Windows).
- `python3 tools/verify_public_scope.py` verifies the eight production declarations and six modules.
- `for f in tools/test_*.sh; do bash "$f" || exit; done` runs the supplied JVM test doubles.
- See [device acceptance checklist](docs/DEVICE-ACCEPTANCE.md) and [release preparation](docs/RELEASE-PREPARATION.md).

## License and credits

Original Widgetify by BinarySmith. Built with the Morphe patching ecosystem. Independent, unofficial project; no affiliation or endorsement is implied. The original patch code in this repository is licensed under [GPL-3.0-only](LICENSE). See [NOTICE](NOTICE) for upstream branding terms and credits. This license does not cover the original Widgetify APK, third-party services or their assets.
