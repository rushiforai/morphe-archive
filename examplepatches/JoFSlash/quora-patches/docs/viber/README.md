# Viber patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Viber](https://play.google.com/store/apps/details?id=com.viber.voip) Android app, applied with
[Morphe](https://morphe.software).

Works with Viber <!-- VERSIONS_START -->29.9.0.0<!-- VERSIONS_END --> on Android 12L or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official Viber first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Viber from [APKPure](https://apkpure.com/viber/com.viber.voip), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 3 patches. Supported Viber versions: 29.9.0.0.

<details>
<summary><b>Privacy</b> (2)</summary>

Trackers and permissions. They change nothing you see.

| Patch | Default | What it does |
| --- | --- | --- |
| Block tracking | on | Turns off Google Analytics for Firebase, Crashlytics' crash reports, the Facebook SDK's automatic events and Adjust. |
| Remove unneeded permissions | on | Removes the permissions that only serve ads: the advertising ID and Android's ad services. |

</details>

<details>
<summary><b>App</b> (1)</summary>

| Patch | Default | What it does |
| --- | --- | --- |
| Fix push notifications | on | Makes messages and calls show up while Viber is closed. Viber's Firebase key only accepts the official app's signature, so a patched app never gets a push token. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Viber is a trademark of its owner. This project isn't affiliated with Rakuten Viber or Morphe.
