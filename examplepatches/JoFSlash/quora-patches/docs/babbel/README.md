# Babbel patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Babbel](https://play.google.com/store/apps/details?id=com.babbel.mobile.android.en) Android app, applied with
[Morphe](https://morphe.software).

Works with Babbel <!-- VERSIONS_START -->22.27.1 and 22.27.0<!-- VERSIONS_END --> on Android 10 or newer, without root.

## Before you install

- **Signing in with Google needs MicroG-RE.** Google only signs in the app signed by its maker, so the patched
  app signs in through [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases) instead of Google Play
  services (keep **GmsCore support** on). Install it and add your Google account to it (MicroG-RE settings >
  Accounts). The other ways to sign in work without it.
- **The patched app replaces the official one.** It is signed with a different key, so uninstall the official
  Babbel first. That deletes the data it only keeps on the phone.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Babbel from [APKPure](https://apkpure.com/babbel/com.babbel.mobile.android.en), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.18.0, 4 patches. Supported Babbel versions: 22.27.1, 22.27.0.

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
| Block tracking | on | Turns off Google Analytics for Firebase, Crashlytics' crash reports and Adjust. |
| Remove unneeded permissions | on | Removes the permissions that only serve ads: the advertising ID and Android's ad services. |

</details>

<details>
<summary><b>App</b> (1)</summary>

| Patch | Default | What it does |
| --- | --- | --- |
| GmsCore support | on | Makes signing in with Google and push notifications work through MicroG-RE instead of Google Play services. A patched app can't sign in with Google through Play services, because it is no longer signed by its maker. Needs MicroG-RE installed, with your Google account added to it; without it, every other way to sign in still works. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Babbel is a trademark of its owner. This project isn't affiliated with Babbel or Morphe.
