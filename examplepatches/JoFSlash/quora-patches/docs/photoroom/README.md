# Photoroom patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Photoroom](https://play.google.com/store/apps/details?id=com.photoroom.app) Android app, applied with
[Morphe](https://morphe.software).

Works with Photoroom <!-- VERSIONS_START -->2026.52.03 and 2026.51.02<!-- VERSIONS_END --> on Android 10 or newer, without root.

## Before you install

- **Signing in with Google needs MicroG-RE.** Google only signs in the app signed by its maker, so the patched
  app signs in through [MicroG-RE](https://github.com/MorpheApp/MicroG-RE/releases) instead of Google Play
  services (keep **GmsCore support** on). Install it and add your Google account to it (MicroG-RE settings >
  Accounts). The other ways to sign in work without it.
- **The patched app replaces the official one.** It is signed with a different key, so uninstall the official
  Photoroom first. That deletes the data it only keeps on the phone.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Photoroom from [APKPure](https://apkpure.com/photoroom/com.photoroom.app), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.19.0, 5 patches. Supported Photoroom versions: 2026.52.03, 2026.51.02.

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
<summary><b>App</b> (2)</summary>

| Patch | Default | What it does |
| --- | --- | --- |
| Fix Google services | on | Makes the home screen and signing in work in the patched app. Photoroom's Firebase key only accepts the official app's signature, so a patched app shows "An error occurred". |
| GmsCore support | on | Makes signing in with Google and push notifications work through MicroG-RE instead of Google Play services. A patched app can't sign in with Google through Play services, because it is no longer signed by its maker. Needs MicroG-RE installed, with your Google account added to it; without it, every other way to sign in still works. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Photoroom is a trademark of its owner. This project isn't affiliated with Artizans of Photo Video or Morphe.
