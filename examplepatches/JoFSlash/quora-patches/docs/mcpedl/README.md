# MCPEDL patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [MCPEDL](https://play.google.com/store/apps/details?id=com.overwolf.mcpedl) Android app, applied with
[Morphe](https://morphe.software).

Works with MCPEDL <!-- VERSIONS_START -->2.4.7<!-- VERSIONS_END --> on Android 12L or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official MCPEDL first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of MCPEDL from [APKPure](https://apkpure.com/mcpedl/com.overwolf.mcpedl), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 3 patches. Supported MCPEDL versions: 2.4.7.

<details>
<summary><b>Ads</b> (1)</summary>

Ads inside the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide ads | on | Stops the banners, native and full-screen ads from loading. Ads you start yourself for a reward still work. Paid features stay as they are. |

</details>

<details>
<summary><b>Privacy</b> (2)</summary>

Trackers and permissions. They change nothing you see.

| Patch | Default | What it does |
| --- | --- | --- |
| Block tracking | on | Turns off Google Analytics for Firebase. |
| Remove unneeded permissions | on | Removes the permissions that only serve ads: the advertising ID and Android's ad services. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). MCPEDL is a trademark of its owner. This project isn't affiliated with Overwolf or Morphe.
