# Craft project status

## Current release — Craft v1.5.0

Craft — Creative Patches is the umbrella for FilmCraft (NeoFilm) and SongCraft (Spotify). The [unified v1.5.0 release](https://github.com/Idoatelunch/Craft/releases/tag/v1.5.0), published December 19, 2026, carries the eight existing FilmCraft features and two SongCraft patches (Mornye audio integration and optional dev clone); unfinished NeoFilm feature updates remain outside this release.

- NeoFilm source and extension: `patches/`, `extensions/`; SongCraft source, extension, bridge and native engine: `spotify/`.
- Supported targets: NeoFilm 1.6.5 (52), 1.6.6 (53), 1.7.1 (55), and Spotify 9.2.4.2644 (148916300, ARM64).
- The [December 19 integration CI](https://github.com/Idoatelunch/Craft/actions/runs/50514552177) passed; see [testing](docs/TESTING.md) for prior reported runtime results and outstanding exact-build regressions.
- The existing repository is now `Idoatelunch/Craft`. The [installation guide](docs/INSTALLATION.md) explains how to migrate a Morphe source without deleting installed app data. See [release readiness](docs/RELEASE_READINESS.md) and [releases](https://github.com/Idoatelunch/Craft/releases) for the release history and publication status.

## FilmCraft historical release — v1.4.0

FilmCraft v1.4.0 was released on December 6, 2026. The [stable release](https://github.com/Idoatelunch/Craft/releases/tag/v1.4.0) includes the eight photography and customization patches and targets NeoFilm 1.6.5 (build 52), 1.6.6 (build 53), and 1.7.1 (build 55), on Android 8.0 or newer.

- The [December 6 CI build and Android API 26 check](https://github.com/Idoatelunch/Craft/actions/runs/47631088971) and [release workflow](https://github.com/Idoatelunch/Craft/actions/runs/47631155842) succeeded.
- The maintainer reported successful personal-device testing on 1.6.5 and 1.6.6, and a working 1.7.1 implementation after UI compatibility fixes. Individual feature checks were not separately logged.
- The v1.3.0 baseline had reported successful exercised features, the 50% Analog reset, a same-key upgrade preserving data, and clean installation of its final candidate. Those historical results do not independently establish the same outcomes on every v1.4.0 target.
- Purchase and Restore Purchases behavior, detailed per-feature regressions, other devices, and performance measurements remain incompletely verified. The maintainer reports having public distribution permission; the authorization itself was not independently reviewed.
- NeoFilm versions other than the three listed above are not supported by v1.4.0.

See the [user guide](docs/USER_GUIDE.md), [installation and data protection](docs/INSTALLATION.md), [compatibility](docs/COMPATIBILITY.md), [testing](docs/TESTING.md), and [release checklist](docs/RELEASE_READINESS.md).
