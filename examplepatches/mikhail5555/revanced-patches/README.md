# Marktplaats and Pepper patches

Patches for personal use, in one bundle for [Universal Patch Manager](https://github.com/Jman-Github/universal-patch-manager) (UPM) with its Morphe plugin, or [Morphe](https://morphe.software).

## Patches

**Marktplaats 16.23.0** (`nl.marktplaats.android`)

| Patch | On by default | What it does |
| --- | --- | --- |
| Hide Topadvertenties | yes | Hides top ads and their unlabelled copies |
| Hide Dagtoppers | yes | Hides listings paid to the top for a day |
| Hide business ads | yes | Hides Admarkt listings, except on the business's own page |
| Hide listings with opvalstickers | yes | Hides listings with a paid sticker or "Moet nu weg" |
| Hide banners | yes | Removes banners and sponsored blocks |
| Sort newest first | yes | Newest first, unless you pick another order |
| Fix notifications | yes | Push notifications in the patched app |
| Show maps with MicroG-RE | yes | Maps through [Morphe's MicroG](https://github.com/MorpheApp/morphe-microg/releases) 7 or newer. Does nothing without it |
| Use your own Google Maps key | no | The alternative for maps. Turn off the MicroG-RE patch for this |
| Hide reserved listings | no | Hides "Gereserveerd" |
| Block words and sellers | no | Hides listings by word or seller name |

**Pepper.com 7.09.02** (`com.tippingcanoe.peppernl`)

| Patch | On by default | What it does |
| --- | --- | --- |
| Disable update prompt | yes | No update prompt at startup |

## Install

1. Add `https://github.com/mikhail5555/revanced-patches` as a patch source in UPM, or import the `.mpp` file from [`bundle/`](bundle).
2. Patch the original app, never one that is already patched.

UPM reads `patches-bundle.json`, which points to the newest file in `bundle/`. It does that without logging in, so the repository has to stay public.

## Build and test

This runs on Linux, with JDK 21, Python 3, `unzip` and these tools:

| Variable | Set it to |
| --- | --- |
| `MORPHE` | `morphe-desktop-2.8.0-all.jar` from [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop/releases/tag/v2.8.0) |
| `D8` | `lib/jadx-1.5.1-all.jar` from the [jadx](https://github.com/skylot/jadx/releases/tag/v1.5.1) zip |
| `KOTLINC` | `bin/kotlinc` from the [Kotlin 2.5.0](https://github.com/JetBrains/kotlin/releases/tag/v2.5.0) compiler zip |
| `APKTOOL` | the jar of [Apktool 2.11.1](https://github.com/iBotPeaches/Apktool/releases/tag/v2.11.1) |
| `DEX2JAR` | the unpacked folder of [dex2jar 2.4](https://github.com/pxb1988/dex2jar/releases/tag/v2.4) |
| `MICROG_APK` | optional, for all map tests: the APK of [Morphe's MicroG 8](https://github.com/MorpheApp/morphe-microg/releases) |

```sh
export MORPHE=~/tools/morphe-desktop-2.8.0-all.jar   # and the others

./build.sh                                # makes build/patches-<version>.mpp
test/test.sh Marktplaats.apk Pepper.apk   # patches the apps and tests the result, takes minutes
test/test.sh --tests-only                 # quick, after changing only the tests
```

After changing a patch, run the first two again. Use the original APKs of the versions above. The Pepper one is optional. They are not in this repository.

The Marktplaats tests run the app's own, patched code against a fake server:

| Test | Checks |
| --- | --- |
| `SearchTest` | loading pages, order, totals, sorting and errors |
| `FilterTest` | what each patch hides, and the homepage |
| `NotificationTest` | the certificate that is sent when registering for notifications |
| `MapsTest` | whether maps come from MicroG-RE or Google |

For Pepper there is only a check that the patch applies. What is drawn on screen and the real servers are not tested, so try changes on a phone too.

How the code works and how to update it for a new app version: see [AGENT.md](AGENT.md).

## Credits

- The hiding rules follow [Cleanplaats](https://github.com/Aron220/Cleanplaats).
- The MicroG-RE maps patch follows [andrewliang25/morphe-patches](https://github.com/andrewliang25/morphe-patches).
- Built with the [Morphe patcher](https://github.com/MorpheApp/morphe-patcher).

License: GPL-3.0. Not affiliated with Marktplaats or Pepper.
