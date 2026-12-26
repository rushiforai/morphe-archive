<p align="center"><img src="assets/readme-banner.png" alt="YI Home Patches" width="900"></p>

# YI Home Patches

Independent, open-source patches for the Android YI Home app, compatible with [Morphe Manager](https://github.com/MorpheApp/morphe-manager).

A cleaner interface, a more flexible live-view player, and optional side-by-side installation. The project targets specific app builds rather than promising compatibility with every update.

[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-00a99a)](LICENSE)
[![GitHub release](https://img.shields.io/github/v/release/prat89/Yi-Home-Patches?include_prereleases)](https://github.com/prat89/Yi-Home-Patches/releases)

## Compatibility

| Component | Supported target |
| --- | --- |
| App | YI Home (Android, international) |
| Package | `com.ants360.yicamera.international` |
| App versions | `7.0.4_20261208034542` (461); `7.0.5_20261223112652` (462) |
| Patcher | 2.5.0; use a compatible, up-to-date Morphe Manager |
| Dark mode | Android 12 or later |
| Picture-in-Picture | Android 8 or later; single-camera preview and compatible devices |

Other YI Home builds, iOS, other camera apps and every camera model are not claimed to be supported. Leave compatibility checks enabled.

## Installation

<a href="https://morphe.software/add-source?github=prat89/Yi-Home-Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

**Releases:** the repository is public. Get the signed stable bundle from [GitHub Releases](https://github.com/prat89/Yi-Home-Patches/releases/latest). The maintainer confirmed the v0.2.3-dev.11 candidate works on-device; this is not exhaustive regression coverage or confirmation of a remote update. See the [v0.2.3 release notes](docs/RELEASE_NOTES_0.2.3.md). See the [release checklist](docs/RELEASE_TEST_CHECKLIST.md) and [publication review](docs/PUBLICATION_GATE.md).

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases) from its official releases.
2. In Manager, open **Sources → + → Remote**, then add this repository:

   `https://github.com/prat89/Yi-Home-Patches`

3. To receive development builds, enable **Pre-release patches** on this source. Leave it off for stable releases.
4. Select YI Home and use an original, compatible APK or complete split APK set that you are entitled to use. Enable Expert mode to choose optional patches.
5. Select the desired patches. Keep **Clone app** enabled for side-by-side installation. Do not combine it with another package-renaming patch.
6. Patch and install. If Android proposes replacing the stock app while Clone app is selected, cancel and report the issue. Sign in separately to the clone.

Alternatively, obtain the `.mpp` from [Releases](https://github.com/prat89/Yi-Home-Patches/releases) and add it as a local source. Remote sources can receive updates automatically; local sources require manual updates.

## Highlights

| Category | Features |
| --- | --- |
| General | Separate installation alongside the original app |
| Ads & Promotions | Local ad and promotional UI cleanup |
| Appearance & Interface | Dark mode, fewer promotional panels, simplified navigation |
| Video & Playback | Native resizable PiP, local pinch zoom, playback layout improvements, direct live quality requests, optional SD event auto-play, more reliable SD playback seeking and on-demand stream information |

See the [feature guide](docs/FEATURES.md) for all 16 patches, defaults and limitations.

## Screenshots

<p align="center">
  <img src="assets/promo/01-before-after.png" width="900" alt="Original and patched YI Home home screens">
</p>
<p align="center">
  <img src="assets/promo/02-light-and-dark.png" width="900" alt="Light and dark Account interface">
</p>
<p align="center">
  <img src="assets/promo/03-enhanced-live-view.png" width="900" alt="Local digital zoom, resizable picture-in-picture and stream information">
</p>
<p align="center">
  <img src="assets/promo/04-app-settings.png" width="900" alt="Original and patched App Settings in light and dark modes">
</p>

<p align="center">
  <img src="assets/promo/05-morphe-manager.png" width="900" alt="Signed Morphe source and 14 patches in four categories">
</p>

Screenshots from earlier versions, with personal data removed; they may show the former 14-patch catalog and earlier settings. Camera feeds and the PiP launcher background are illustrative replacements; new settings and dark-mode accents may differ from these examples. Actual availability depends on the device and supported app build.

## Patches list

The release automation generates the [patch catalog](https://github.com/prat89/Yi-Home-Patches/blob/main/patches-list.json) directly from the built bundle. See [development releases](https://github.com/prat89/Yi-Home-Patches/releases) for the newest signed builds.

## Morphe Settings

Patch-provided controls appear in a dedicated **Morphe Settings** section below the original **App Settings** on the same screen. Only the installed and initialized controls are displayed, and existing settings are preserved. When the corresponding patch is installed, **Auto-play SD card recordings** is available as a persistent switch in Morphe Settings. It defaults off even though the patch itself is selected by default. Turn it on to skip the extra View on SD Card step for eligible recordings; the native cloud and SD availability checks remain in place. During eligible SD autoplay transitions, the original-style camera loading screen and portrait player header are kept visually consistent while the selected recording is being opened. Turn autoplay off to restore the native event details and Delete action. **Fix SD card playback seeking** has its own persistent Morphe Settings switch (on by default), independent of autoplay; turn it off to restore stock SD seeking. Default Video Quality is an optional preference capped by native camera support.

## Important limitations

- Keep the original app installed and verify login, live view, notifications and recordings independently. A clone may have fresh local data and different signing or package identity; OAuth, notifications, billing and camera-specific features may behave differently.
- Quality patches are opt-in. They change the client-side live-quality selection behavior for direct connections; they do not establish any entitlement to subscription content. Results depend on device, connection and firmware; no claim of guaranteed 4K or access to paid services is made.
- Do not use a modified camera application as your only source of critical safety or security notifications.
- No original or patched YI Home APK, account credentials, or camera recordings are distributed here. You are responsible for using the software lawfully and in accordance with applicable terms.

## Reporting issues

Use [GitHub Issues](https://github.com/prat89/Yi-Home-Patches/issues). Include the exact app build, Manager/patcher version, Android version, selected patches, reproducible steps and sanitized logs. Do not share camera footage, account identifiers, tokens, Wi-Fi details or private addresses.

## Build from source

Use JDK 21 and the supplied Gradle wrapper. Configure access to Morphe's GitHub Packages registry locally when required (never commit your credentials).

```sh
./gradlew :patches:buildAndroid
```

Windows: `gradlew.bat :patches:buildAndroid`. Output: `patches/build/libs/patches-<version>.mpp` for the publication layout. See [contributing](CONTRIBUTING.md).

## License and credits

GPL-3.0, see [LICENSE](LICENSE). This project uses the Morphe patcher and build tooling. YI Home and Morphe are separate projects; this independent patch collection is not affiliated with either. Original app assets and trademarks belong to their respective owners.
