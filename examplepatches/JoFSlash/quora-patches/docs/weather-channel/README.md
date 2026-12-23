# The Weather Channel patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [The Weather Channel](https://play.google.com/store/apps/details?id=com.weather.Weather) Android app, applied with
[Morphe](https://morphe.software).

Works with The Weather Channel <!-- VERSIONS_START -->16.33.0<!-- VERSIONS_END --> on Android 9 or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official The Weather Channel first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of The Weather Channel from [APKPure](https://apkpure.com/weather-channel/com.weather.Weather), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 4 patches. Supported The Weather Channel versions: 16.33.0.

<details>
<summary><b>Ads</b> (1)</summary>

Ads inside the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide ads | on | Stops the banners, native and full-screen ads from loading. Ads you start yourself for a reward still work. Paid features stay as they are. |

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
| Block tracking | on | Turns off Google Analytics for Firebase, Crashlytics' crash reports, the Facebook SDK's automatic events and AppsFlyer. |
| Remove unneeded permissions | on | Removes the permissions that only serve ads: the advertising ID and Android's ad services. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). The Weather Channel is a trademark of its owner. This project isn't affiliated with The Weather Company or Morphe.
