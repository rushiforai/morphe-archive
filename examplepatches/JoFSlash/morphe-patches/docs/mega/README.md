# MEGA patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [MEGA](https://play.google.com/store/apps/details?id=mega.privacy.android.app) Android app, applied with
[Morphe](https://morphe.software).

Works with MEGA <!-- VERSIONS_START -->16.16(263310231)(c5321e722c)<!-- VERSIONS_END --> on Android 9 or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official MEGA first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of MEGA from [APKPure](https://apkpure.com/mega/mega.privacy.android.app), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.19.1, 5 patches. Supported MEGA versions: 16.16(263310231)(c5321e722c).

<details>
<summary><b>Ads</b> (1)</summary>

Ads inside the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide ads | on | Stops Google's ads from loading, also the ones you watch for a reward, and opens files from shared links without asking you to watch an ad first. Paid features stay as they are. |

</details>

<details>
<summary><b>Interface</b> (2)</summary>

What pops up in the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide promo banners | on | Hides the cards on Home that advertise MEGA's other products, such as MEGA VPN and the password manager. |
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

[GPLv3](../../LICENSE). MEGA is a trademark of its owner. This project isn't affiliated with Mega Limited or Morphe.
