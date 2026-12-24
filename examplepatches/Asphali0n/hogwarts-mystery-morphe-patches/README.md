# Hogwarts Mystery patches for Morphe

[![Release](https://img.shields.io/github/v/release/Asphali0n/hogwarts-mystery-morphe-patches)](https://github.com/Asphali0n/hogwarts-mystery-morphe-patches/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/Asphali0n/hogwarts-mystery-morphe-patches/release.yml?label=build)](https://github.com/Asphali0n/hogwarts-mystery-morphe-patches/actions/workflows/release.yml)
[![License](https://img.shields.io/github/license/Asphali0n/hogwarts-mystery-morphe-patches)](LICENSE)

Experimental quality of life patches for **Harry Potter: Hogwarts Mystery** (`com.tinyco.potter`), for use with Morphe. This is the only app supported.

## Add this source to Morphe

[Add this source to Morphe](https://morphe.software/add-source?github=Asphali0n/hogwarts-mystery-morphe-patches), or add the repository manually in Morphe Manager (Sources → +):

```
https://github.com/Asphali0n/hogwarts-mystery-morphe-patches
```

## Requirements

- **Game version 7.4.2 (7040200) only, except for "Save export and import", which accepts any version.** Every other patch checks the package version and the SHA-256 of `libpotter.so`, and refuses any other build.
- The **full original APKM** from APKMirror (`com.tinyco.potter_7.4.2-7040200_3arch_7dpi_…_apkmirror.com.apkm`), not an APK pulled from a phone or modified by another tool.
- An ARM64 phone or an x86-64 emulator. ARMv7 is not supported.
- The target is marked experimental: in Morphe Manager, enable experimental app versions for this source. If needed, turn on Expert mode to select the APKM.

## Patches

All patches are opt-in.

| Patch | Effect |
|---|---|
| No energy consumption | Actions keep their displayed cost but do not debit energy. Option: one point per tap (default) or the game's tap setting. |
| Skip local quest waits | Ends the local countdown of an eligible quest through its normal expiry path. Objective cooldowns and event schedules still apply. |
| Faster lesson feedback | Shortens the pauses after Focus minigames and lesson banners. |
| Faster action feedback | Action button feedback goes from 0.3 s to 0.125 s. |
| Faster interaction fades | Shortens the pause and fade after an action. Option: Normal, Fast or Very Fast. |
| Faster dialogue text | Dialogue text appears at 100 characters per second. |
| Quicker reward reveals | Shortens three pauses in the reward reveal screen. |
| Quicker outfit previews | Halves the camera transition when changing clothes. |
| Hide automatic paid greeting | Hides the automatic paid greeting and two starter offers. The shop stays available. |
| Full health in duels | Your health stays at its maximum in duels and turn-based fights. Damage numbers still appear. |
| Star rewards multiplier | Multiplies the reward chosen among three after each star of an activity. Option: a whole number from 1 to 1000 (default 10). |
| Unlimited timer toffees | Regular, premium and add-time toffees are not used up. Opening a toffee screen tops up each kind to a minimum. Option: a whole number from 0 to 100 (default 1). |
| Save export and import | Lets the companion app HM Sauvegarde export the game's account to a file and import it back, without root. |

<!-- PATCHES_START -->
> **[v1.8.0](https://github.com/Asphali0n/hogwarts-mystery-morphe-patches/releases/tag/v1.8.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**13 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Harry Potter: Hogwarts Mystery**](PATCHES.md#harry-potter-hogwarts-mystery-comtinycopotter) | 13 | `experimental 7.4.2` | [`com.tinyco.potter`](https://play.google.com/store/apps/details?id=com.tinyco.potter) |
<!-- PATCHES_END -->

## Status and warnings

- **In-game use on 7.4.2:** the repository owner plays with the 12 patches of v1.6.0 enabled. "Unlimited timer toffees" is newer and has not been run in the game. This is regular use on one setup, not a separate test of each patch. Most patches were ported from the 7.3.4 patches, which the original author tested on an emulator. The port was checked statically and in emulation: see [docs/hogwarts-mystery.md](docs/hogwarts-mystery.md), section "7.4.2 port".
- **Your save:** the patched app has a different signature, so the official app must be uninstalled first. Link your save to a Google or Facebook account beforehand. Test on a disposable device or emulator first.
- **Your account:** modifying the game client most likely breaks Jam City's terms of service and may lead to sanctions. Use at your own risk.
- The two hidden starter offers are identified by campaign IDs that come from the server. They may no longer be served.

## Updating to a new game version

"Save export and import" needs no port. The other patches edit `libpotter.so` at fixed offsets. For them, every game update needs a new port: new hashes, new offsets and recomputed position-dependent bytes. The method used for 7.4.2 is described in [docs/hogwarts-mystery.md](docs/hogwarts-mystery.md).

## Building

```
./gradlew :patches:buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`. Releases are built and published by GitHub Actions from `main` (semantic-release): use `feat:` or `fix:` commit messages to publish a new version.

## Credits and license

Based on [Dudek's Morphe Patches](https://github.com/dawidd612/dudeks-morphe-patches) by dawidd612 (v1.40.2), modified as described in [NOTICE](NOTICE). Licensed under the [GNU GPL v3](LICENSE).

This project is not affiliated with Morphe, Jam City, Portkey Games or Warner Bros.
