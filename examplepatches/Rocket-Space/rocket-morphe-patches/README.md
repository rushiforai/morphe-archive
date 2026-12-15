# Rocket Patches

> [!WARNING]
> **If patching fails with `ArchiveException: Error reading LFH ...`, the APK you picked is
> corrupt: download it again from APKMirror.**
> For Samsung Keyboard 5.9.50.48 (arm64-v8a, nodpi) the exact file is:
> MD5 `c8f7c99b5c5f804de598ec192411b638`, SHA-1 `dcb99de6eab8f6e633ad75eafc03910df78b7812`.
> Check it with `bash check-apk.sh your.apk` or `unzip -t your.apk`.

Morphe patch source for **Samsung Keyboard on Honor (MagicOS)** and other non-One UI ROMs.

## Patches

- **Rocket: Honor (MagicOS) support** - makes Samsung Keyboard usable off One UI: One UI
  framework stand-ins, system-access shims, language pack downloads and voice input gating.
- **Enable non-One UI ROM support** - the underlying support patch.
- **Change package name** - installs the keyboard beside the system one.
- **Disable telemetry**, **No GIF tracking**, **Always incognito** and the rest of the Samsung
  Keyboard patches from the source.

## Supported app

- `com.samsung.android.honeyboard` (Samsung Keyboard) **5.9.50.48**, plus the 5.9.40.x and
  5.9.30.x builds listed in the patch.

Predictive text needs the per-language pack Samsung normally downloads from its store. The
patch enables that download on Honor, but the pack is not inside the APK: on a clean install
open Samsung Keyboard settings → **Idiomas y tipos** → **Administrar idiomas** and download the
language once. Typing works without it; word suggestions do not.

## Install

Add this repository as a patch source in Morphe Manager:

```
https://morphe.software/add-source?github=Rocket-Space/rocket-morphe-patches
```

or add `github.com/Rocket-Space/rocket-morphe-patches` in the Remote tab. Then pick Samsung
Keyboard, choose **Rocket: Honor (MagicOS) support**, patch and install.

The patched keyboard is meant to be used on a non-One UI ROM. Samsung's own speech service
does not exist outside One UI; voice input uses Google voice typing through the spacebar
long-press.

## Build

Requirements: Java 21+, Android SDK (for the extension), Gradle wrapper included.

```
./gradlew :patches:buildAndroid
```

The signed bundle is written to `patches/build/libs/`.

## Troubleshooting

### `ArchiveException: Error reading LFH ... libOPUS.so`

This is a corrupt input APK (a truncated or partially written download), not a patch
failure: the patcher cannot even open the ZIP. Re-download Samsung Keyboard from APKMirror,
with a download manager that does not preallocate or resume, and verify it:

```
unzip -t SamsungKeyboard.apk
```

A healthy APK ends with `No errors detected in compressed data`. The entry named in the
error (`libOPUS.so`) is just the first damaged one; it is unrelated to GIPHY, telemetry or
the Honor patch.

## License and credits

GPL-3.0. See `LICENSE` and `NOTICE`.

This repository is a modified fork of
[bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), which is
itself based on Morphe Patches and the prior work of ReVanced. Modifications by
[Rocket-Space](https://github.com/Rocket-Space), 2026.

No Samsung proprietary APK, language pack or other Samsung binary is distributed here.
