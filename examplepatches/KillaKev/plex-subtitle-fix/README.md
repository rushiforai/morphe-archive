# Plex Subtitle Fix

A patch for the Plex Android app, for use with [Morphe](https://morphe.software). This is an
independent project and is not made by the Morphe project or by Plex.

## What it fixes

Plex's newer player only reserves 10 MiB for subtitle data. ASS subtitles with large embedded fonts,
common with anime, can be bigger than that. The title then stops with "Playback Error", and the log shows:

    [Demuxer] Stream discovery did not fit in the shared buffer.

**Increase subtitle size limit** raises the buffer to 32 MiB. If a Plex version already uses 32 MiB or
more, the patch leaves it alone.

Developed against Plex 2026.24.1. Other versions are marked experimental.

## How to use

Add `https://github.com/KillaKev/plex-subtitle-fix` as a patch source in Morphe Manager, or
[open it in Morphe](https://morphe.software/add-source?github=KillaKev/plex-subtitle-fix).

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/KillaKev/plex-subtitle-fix/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Plex**](PATCHES.md#plex-complexappandroid) | 1 | `2026.24.1` | [`com.plexapp.android`](https://play.google.com/store/apps/details?id=com.plexapp.android) |
<!-- PATCHES_END -->

## Building locally

Needs JDK 21. Run `./gradlew buildAndroid`. The patch file is written to `patches/build/libs/`.

## License

[GNU General Public License v3.0](LICENSE). Based on the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template), see [NOTICE](NOTICE).