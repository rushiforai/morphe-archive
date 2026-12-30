# 1DM patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [1DM](https://play.google.com/store/apps/details?id=idm.internet.download.manager) Android app, applied with
[Morphe](https://morphe.software).

Works with 1DM <!-- VERSIONS_START -->21.0<!-- VERSIONS_END --> on Android 12L or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official 1DM first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of 1DM from [APKPure](https://apkpure.com/1dm/idm.internet.download.manager), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.19.1, 4 patches. Supported 1DM versions: 21.0.

<details>
<summary><b>Ads</b> (2)</summary>

Ads inside the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide 1DM+ banner | on | Hides the app's own banner at the bottom that asks you to install 1DM+, and the room kept for it. |
| Hide ads | on | Stops the banners, native and full-screen ads from loading. Ads you start yourself for a reward still work. Paid features stay as they are. |

</details>

<details>
<summary><b>Privacy</b> (2)</summary>

Permissions.

| Patch | Default | What it does |
| --- | --- | --- |
| Block Clearcut logs | on | Stops the Clearcut (Firelog) logs that Google's libraries in the app send to Google, such as push delivery events. Push messages still arrive. |
| Remove unneeded permissions | on | Removes the permissions that only serve ads: the advertising ID and Android's ad services. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). 1DM is a trademark of its owner. This project isn't affiliated with Vicky Bonick or Morphe.
