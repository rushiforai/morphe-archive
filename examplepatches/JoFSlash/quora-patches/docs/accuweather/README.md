# AccuWeather patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [AccuWeather](https://play.google.com/store/apps/details?id=com.accuweather.android) Android app, applied with
[Morphe](https://morphe.software).

Works with AccuWeather <!-- VERSIONS_START -->21.2.3-1-rc and 21.2.2-1-rc<!-- VERSIONS_END --> on Android 10 or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official AccuWeather first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of AccuWeather from [APKPure](https://apkpure.com/accuweather/com.accuweather.android), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 4 patches. Supported AccuWeather versions: 21.2.3-1-rc, 21.2.2-1-rc.

<details>
<summary><b>Ads</b> (1)</summary>

Ads inside the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide ads | on | Stops Google's ads from loading, also the ones you watch for a reward. Paid features stay as they are. |

</details>

<details>
<summary><b>Interface</b> (1)</summary>

What pops up in the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide rating prompts | on | Stops Google Play's "rate this app" window from opening inside the app. |

</details>

<details>
<summary><b>Privacy</b> (2)</summary>

Trackers and permissions. They change nothing you see.

| Patch | Default | What it does |
| --- | --- | --- |
| Block tracking | on | Turns off Google Analytics for Firebase and Crashlytics' crash reports. |
| Remove unneeded permissions | on | Removes the permissions that only serve ads: the advertising ID and Android's ad services. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). AccuWeather is a trademark of its owner. This project isn't affiliated with AccuWeather or Morphe.
