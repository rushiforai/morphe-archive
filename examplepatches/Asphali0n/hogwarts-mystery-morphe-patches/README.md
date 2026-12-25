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
- Use version 7.4.2 of the game. If needed, turn on Expert mode in Morphe Manager to select the APKM.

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
| Star rewards multiplier | Multiplies the reward chosen among three after each star of an activity. Option: a whole number from 1, with no upper limit (default 10). |
| Unlimited timer toffees | Regular, premium and add-time toffees are not used up. Opening a toffee screen tops up each kind to a minimum. Option: a whole number from 0, with no upper limit (default 1). |
| Maximum energy | Sets the maximum energy. Option: a whole number from 1, with no upper limit (default 100). |
| Change character gender | Switches your character to female or male when the game loads. The look is replaced by a random starter look. |
| No page consumption | Keeps your pages when you replay a Memory Book event or exchange pages for notebooks. Events can be started at any balance. |
| Immediate spell skip | Shows the skip button as soon as a spell has to be traced. Graded traces, where the game never offers it, are unchanged. |
| Friendship experience multiplier | Multiplies the friendship experience earned with characters by a whole number, from 1 with no upper limit (default 10). One gain stops at the maximum level or, after it, at one friendship reward. Romance experience is not changed. |
| Easier lesson minigames | Seven parts, each with its own setting: graded spell traces get the skip button, and skipping gives the best grade (this part includes "Immediate spell skip"); the Focus circle is about 4.5 times slower and the space between its two dotted circles, where a tap succeeds, is much wider; the green zone of the tapping bar covers 85% of it; card pairs stay visible; sorting accepts any side; Quidditch targets give the best grade for any hit, without Bludgers, barriers or order; the best answer to a question is shown in green, in lessons, dates, festivals and friendship activities. |
| Save export and import | Lets the companion app HM Sauvegarde export the game's account to a file and import it back, without root. |

<!-- PATCHES_START -->
> **[v1.17.1](https://github.com/Asphali0n/hogwarts-mystery-morphe-patches/releases/tag/v1.17.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**19 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Harry Potter: Hogwarts Mystery**](PATCHES.md#harry-potter-hogwarts-mystery-comtinycopotter) | 19 | `7.4.2` | [`com.tinyco.potter`](https://play.google.com/store/apps/details?id=com.tinyco.potter) |
<!-- PATCHES_END -->

## Status and warnings

- **In-game use on 7.4.2:** the repository owner reports having tested every patch of v1.14.0 in the game, except "Change character gender" (24 December 2026). This covers one setup; no detailed results were recorded. Most patches were ported from the 7.3.4 patches, which the original author tested on an emulator. The port was checked statically and in emulation: see [docs/hogwarts-mystery.md](docs/hogwarts-mystery.md), section "7.4.2 port".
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
