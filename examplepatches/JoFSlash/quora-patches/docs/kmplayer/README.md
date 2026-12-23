# KMPlayer patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [KMPlayer](https://play.google.com/store/apps/details?id=com.kmplayer) Android app, applied with
[Morphe](https://morphe.software).

Works with KMPlayer <!-- VERSIONS_START -->46.04.235<!-- VERSIONS_END --> on Android 7 or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official KMPlayer first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of KMPlayer from [APKPure](https://apkpure.com/kmplayer/com.kmplayer), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 2 patches. Supported KMPlayer versions: 46.04.235.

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

[GPLv3](../../LICENSE). KMPlayer is a trademark of its owner. This project isn't affiliated with PANDORA.TV or Morphe.
