# Files by Google patches for Morphe

[![Latest release](https://img.shields.io/github/v/release/JoFSlash/morphe-patches?label=release)](https://github.com/JoFSlash/morphe-patches/releases/latest)
[![License](https://img.shields.io/github/license/JoFSlash/morphe-patches)](../../LICENSE)

Patches for the [Files by Google](https://play.google.com/store/apps/details?id=com.google.android.apps.nbu.files) Android app, applied with
[Morphe](https://morphe.software).

Works with Files by Google <!-- VERSIONS_START -->1.13615.1043354034.0-release<!-- VERSIONS_END --> on Android 8 or newer, without root.

## Before you install

The patched app is signed with a different key, so uninstall the official Files by Google first. That deletes the data it only
keeps on the phone. Things that check the app's signature, such as signing in with Google or showing Google's maps, may
not work in the patched app.

- **If Files by Google came with your phone, the patched app can't be installed.** On many phones (Pixel and other phones
  with Google's own apps) Files by Google is a system app. Android keeps the system app's signature even after you
  uninstall its updates or remove it for your user, so it refuses an app with the same name signed with another key.
- **Turn on "All files access" yourself.** A preinstalled Files by Google is allowed to read the storage from the start;
  the patched app is a normal app and isn't. If it shows no files, open Android settings > Apps > Files by Google >
  Permissions (or Special app access) > **All files access** (also called "Manage all files") and allow it. Allowing
  only photos and videos isn't enough.

## Install

1. Install Morphe Manager from [morphe.software](https://morphe.software).
2. Add this repository as a patch source: open
   [this link](https://morphe.software/add-source?github=JoFSlash/morphe-patches) on your phone.
3. Get a supported version of Files by Google from [APKPure](https://apkpure.com/files-by-google/com.google.android.apps.nbu.files), pick the file in Morphe Manager,
   then pick the patches you want.

See [Updating](../../README.md#updating) for new versions.

## Patches

<!-- PATCHES_START -->
Version 1.18.0, 1 patches. Supported Files by Google versions: 1.13615.1043354034.0-release.

<details>
<summary><b>Privacy</b> (1)</summary>

Trackers. They change nothing you see.

| Patch | Default | What it does |
| --- | --- | --- |
| Block tracking | on | Turns off Google Analytics for Firebase. |

</details>
<!-- PATCHES_END -->

## License

[GPLv3](../../LICENSE). Files by Google is a trademark of its owner. This project isn't affiliated with Google or Morphe.
