# Patapon888's Morphe patches

Patches for [Morphe](https://morphe.software) for Google Daydream, Nova Launcher, Bejeweled Classic, Fruit Ninja Classic and Best Fiends.

## Use

In Morphe Manager or Morphe Desktop, Press [Here](https://morphe.software/add-source?github=patapon888/morphe-patches) or add this repository as a patch source:

```
https://github.com/patapon888/morphe-patches
```

Or download the `.mpp` file from the [latest release](https://github.com/patapon888/morphe-patches/releases/latest).

## Patches

| App | Package | Version | Patches |
|---|---|---|---|
| Google VR Services | `com.google.vr.vrcore` | 1.23.265693388 | DuskDream (VR Services) |
| Daydream | `com.google.android.vr.home` | 1.23.190812026 | DuskDream (Daydream) |
| Daydream Keyboard | `com.google.android.vr.inputmethod` | 1.23.190812016 | DuskDream (Keyboard) |
| YouTube VR | `com.google.android.apps.youtube.vr` | 1.28.63 | DuskDream (YouTube VR) |
| Nova Launcher | `com.teslacoilsw.launcher` | 9.0.5 | Enable Prime, Open in bubble (requires root) |
| Bejeweled Classic | `com.ea.gp.bej3` | 4.0.0 (19300) | Unlock game modes, Remove purchases and ads, Remove boosters, Classic mode layout, Language setting and more |
| Fruit Ninja Classic | `com.halfbrick.fruitninja` | 3.39.6 (91050600) | Remove Halfbrick+ check, Offline mode, Skip startup video, Remove rating prompts, Disable debug logging, Disable tracking, Loop events |
| Best Fiends | `com.Seriously.BestFiends` | 12.0.1 (2102100630) | Offline mode |

The full list with descriptions is in [`patches-list.json`](patches-list.json).

### DuskDream

Runs Google Daydream on any arm64 phone without root. Patch all three Daydream apps and YouTube with the same bundle: they must share a signature. Google sign-in goes through [MicroG RE](https://github.com/MorpheApp/MicroG-RE) 8.0.0 or newer. Re-signed apps cannot be installed over Google-signed ones, so uninstall the originals first (this deletes their data).

### Fruit Ninja Classic

Makes the paid Fruit Ninja Classic play like the original offline game: no Halfbrick+ pop-up or video, no sign-in, privacy or rating pop-ups, and it works without network access, also on a first start. The save stays on the phone; it isn't synced to Halfbrick's servers. Disable tracking takes away the network access altogether, so no analytics or crash reports are sent. Events come from the calendar bundled with the app; with Loop events it starts again once it is over, so events keep rotating offline (patch a newer app version to get its newer events). The weekly leaderboards are online only and are hidden. The patches edit the arm64-v8a game library, so patch the full app (base and splits, as an APKM) for an arm64 phone. Re-signed apps cannot be installed over the Play Store one, so uninstall it first (this deletes the save; back it up if you can), unless signature checks are disabled on the phone (CorePatch, for example), in which case it installs over it and keeps the save.

### Best Fiends

Offline mode makes the game run without ever using the network, even with Wi-Fi on. Ads, real-money purchases, cloud save, tournaments and team events don't work, and the buttons that need an account are hidden.

- **Gold shop:** every row is free. VIP is sold for gold in the shop from level 10 and works offline.
- **Fortune wheel** (from level 13): no video ads. One free spin per day without VIP, available again at 00:00 UTC, or two spins every 10 minutes with VIP.
- **Events** (from level 5): a new solo event starts every 3 days: Garden Glory, Minutia's Most Wanted, Brittle's Space Race, Golden Wheel Race, Rising Rewards (Dina) and Multi Wheel (CiCi). After the sixth they start over, with fresh progress and rewards. The dates come from the clock of the phone, and the goals and rewards were made up for this patch.

Both arm64-v8a and armeabi-v7a are patched. Re-signed apps cannot be installed over the Play Store one, so uninstall it first (this deletes the local progress).

### Daydream catalog

The Daydream discovery and store pages read [`store/store.json`](store/store.json), with pictures in [`store/icons`](store/icons). Each collection is a row in discovery; each app needs a `package`, `title`, `icon_url` (foreground) and `background_url`. Changes go live for everyone as soon as they are pushed to `main`.

## Build

```
./build.sh <version>
```

Needs a JDK 17+, python3, the Android SDK (build-tools 36.0.0, platform android-36), kotlinc, `morphe-patcher-2.9.0.jar` (Maven Central `io.github.morpheapp:morphe-patcher`) and Morphe Desktop 2.8.0 (`morphe-desktop-2.8.0-all.jar`, for the patcher's dependencies). Set `ANDROID_SDK`, `KOTLINC`, `MORPHE_PATCHER` and `MORPHE_CLI` to their locations. The bundles need Morphe Patcher 2.9.0 or newer (Morphe Manager 2.11.0 / Morphe Desktop 2.7.0 or newer). The script writes `build/patches-<version>.mpp` and regenerates `patches-list.json` and `patches-bundle.json`.

The native code of the Best Fiends events and fortune wheel is in [`events.c`](patches/patapon888/morphe/patches/bestfiends/offline/events.c). After a change, run `python3 patches/patapon888/morphe/patches/bestfiends/offline/build.py` (needs clang, ld.lld and binutils) before `build.sh`; it regenerates `OfflineEventCode.kt`.

## License

[GPLv3](LICENSE)
