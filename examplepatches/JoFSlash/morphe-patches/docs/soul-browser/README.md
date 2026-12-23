# Soul Browser patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Soul Browser](https://play.google.com/store/apps/details?id=com.mycompany.app.soulbrowser) Android app, applied with
[Morphe](https://morphe.software).

Works with Soul Browser <!-- VERSIONS_START -->1.4.86<!-- VERSIONS_END --> on Android 12L or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official Soul Browser first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Soul Browser from [APKPure](https://apkpure.com/soul-browser/com.mycompany.app.soulbrowser), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 3 patches. Supported Soul Browser versions: 1.4.86.

<details>
<summary><b>Ads</b> (1)</summary>

Ads inside the app.

| Patch | Default | What it does |
| --- | --- | --- |
| Hide ads | on | Stops Google's ads from loading, also the ones you watch for a reward. Paid features stay as they are. |

</details>

<details>
<summary><b>Privacy</b> (1)</summary>

Permissions.

| Patch | Default | What it does |
| --- | --- | --- |
| Remove unneeded permissions | on | Removes the permissions that only serve ads: the advertising ID and Android's ad services. |

</details>

<details>
<summary><b>Web</b> (1)</summary>

| Patch | Default | What it does |
| --- | --- | --- |
| Fix dark web pages | on | Makes "Dark mode" darken web pages in the patched app. The WebView doesn't darken them for the patched app, so Soul Browser darkens them itself, as it does on older WebViews. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Soul Browser is a trademark of its owner. This project isn't affiliated with Soul Soft or Morphe.
