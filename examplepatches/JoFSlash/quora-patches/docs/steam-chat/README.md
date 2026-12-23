# Steam Chat patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Steam Chat](https://play.google.com/store/apps/details?id=com.valvesoftware.android.steam.friendsui)
Android app, applied with [Morphe](https://morphe.software).

Works with Steam Chat <!-- VERSIONS_START -->1.1<!-- VERSIONS_END --> on Android 8 or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official Steam Chat first, or turn on **Clone app**
to install it next to the official one. Steam Guard is in the Steam app, not in this one, and isn't touched.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Steam Chat from
   [APKPure](https://apkpure.com/steam-chat/com.valvesoftware.android.steam.friendsui), pick the file in Morphe
   Manager, then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.17.1, 5 patches. Supported Steam Chat versions: 1.1.

<details>
<summary><b>Look</b> (1)</summary>

How the app looks.

| Patch | Default | What it does |
| --- | --- | --- |
| Black theme | on | Makes the dark gray backgrounds of the app black. Bars, fields and borders stay a very dark gray, so they can still be told apart. |

</details>

<details>
<summary><b>Privacy</b> (3)</summary>

What the app sends and what it may use.

| Patch | Default | What it does |
| --- | --- | --- |
| Block error reports | on | Stops the app from sending reports about its own errors to Valve. |
| Hide typing | off | Doesn't tell a friend that you are typing a message to them. You still see when they type. |
| Remove unneeded permissions | on | Removes the permissions the chat doesn't need: the phone's state, changing system settings and the Google Play install referrer. The camera, microphone, photos and notifications stay. |

</details>

<details>
<summary><b>App</b> (1)</summary>

Installing next to the official app.

| Patch | Default | What it does |
| --- | --- | --- |
| Clone app | off | Changes the package name, so the patched app installs next to the official Steam Chat app instead of replacing it. Push notifications and chat links may not work in the clone. Options: Package name, App name. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Steam is a trademark of Valve Corporation. This project isn't affiliated with Valve or Morphe.
