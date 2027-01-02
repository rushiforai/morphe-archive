# FlipSide

Patches for **FlipSide** (`com.dinoster.flipside`, "FlipSide: Cover Screen Player" on Google Play),
versions `1.6`, `1.7.1`, `2.0`, `2.1.1` and `2.1.3`, as an APKS bundle (APKCube) or merged APK.

## Patches

Every patch is on by default. Morphe Manager groups them by category.

| Category | Patch | What it does |
|---|---|---|
| Premium | Premium unlock | Unlocks premium on your phone: every locked widget style, preset and feature, with no three-day trial limit. The patched app also opens normally instead of closing on Google Play's license check. |
| Theme | Themed icon | Adds the themed (monochrome) app icon of Android 13 and later, which follows the wallpaper colors. |

## Install

The Play Store app must be uninstalled first: it is signed with another key. Uninstalling resets
the app's settings, so note your presets before switching.

## Build

See the [repo README](../../README.md).

## Test on desktop

With [morphe-desktop](https://github.com/MorpheApp/morphe-cli/releases) (needs Java 21):

```bash
java -jar morphe-desktop-2.2.0-all.jar patch -p patches/build/libs/patches-<version>.mpp -o flipside-patched.apk <FlipSide 2.1.3 APKS>
```

## Getting the APK

Download the `2.1.3` APKS from APKCube by hand. Morphe Manager's own lookup only knows APKMirror
and Uptodown pages.
