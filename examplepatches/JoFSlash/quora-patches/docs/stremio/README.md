# Stremio patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Stremio](https://play.google.com/store/apps/details?id=com.stremio.one) Android app, applied with
[Morphe](https://morphe.software).

Works with Stremio <!-- VERSIONS_START -->1.6.13<!-- VERSIONS_END --> on Android 5 or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official Stremio first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Stremio from [APKPure](https://apkpure.com/stremio/com.stremio.one), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 2 patches. Supported Stremio versions: 1.6.13.

<details>
<summary><b>Privacy</b> (2)</summary>

Trackers and permissions. They change nothing you see.

| Patch | Default | What it does |
| --- | --- | --- |
| Block tracking | on | Turns off Google Analytics for Firebase and the Facebook SDK's automatic events. |
| Remove unneeded permissions | on | Removes the permissions that only serve ads: the advertising ID and Android's ad services. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Stremio is a trademark of its owner. This project isn't affiliated with Smart Code or Morphe.
