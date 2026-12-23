# Simkl Lists patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Simkl Lists](https://play.google.com/store/apps/details?id=com.simkl.lists) Android app, applied with
[Morphe](https://morphe.software).

Works with Simkl Lists <!-- VERSIONS_START -->1.6.1<!-- VERSIONS_END --> on Android 8 or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official Simkl Lists first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Simkl Lists from [APKPure](https://apkpure.com/simkl/com.simkl.lists), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 2 patches. Supported Simkl Lists versions: 1.6.1.

<details>
<summary><b>Interface</b> (1)</summary>

What pops up in the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide rating prompts | on | Stops Google Play's "rate this app" window from opening inside the app. |

</details>

<details>
<summary><b>Privacy</b> (1)</summary>

Trackers. They change nothing you see.

| Patch | Default | What it does |
| --- | --- | --- |
| Block tracking | on | Turns off Google Analytics for Firebase. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Simkl Lists is a trademark of its owner. This project isn't affiliated with Simkl or Morphe.
