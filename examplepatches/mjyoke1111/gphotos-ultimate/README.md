<div align="center">

<img src="docs/assets/brand/banner.png" alt="G Photos Ultimate — Morphe patch bundle for Google Photos" width="100%" />

# G Photos Ultimate

**Stock Google Photos by default. Unlimited backup out of the box. Every power tool opt-in, live, reversible.**

<p>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases/latest"><img src="https://img.shields.io/github/v/release/mjyoke1111/gphotos-ultimate?style=for-the-badge&label=release&color=22D3EE" alt="Latest release" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/releases"><img src="https://img.shields.io/github/downloads/mjyoke1111/gphotos-ultimate/total?style=for-the-badge&label=downloads&color=34D399" alt="Total downloads" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-A78BFA?style=for-the-badge" alt="GPL-3.0" /></a>
  <a href="https://github.com/mjyoke1111/gphotos-ultimate/stargazers"><img src="https://img.shields.io/github/stars/mjyoke1111/gphotos-ultimate?style=for-the-badge&color=FBBF24" alt="Stars" /></a>
</p>

<p>
  <a href="https://morphe.software/add-source?github=mjyoke1111/gphotos-ultimate&name=G%20Photos%20Ultimate">
    <img src=".github/assets/add-to-morphe.svg" alt="Add G Photos Ultimate to Morphe Manager" height="44" />
  </a>
</p>

<p>
  <a href="https://buymeacoffee.com/mjyoke1111"><img src="https://img.shields.io/badge/Buy%20me%20a%20coffee-FFDD00?style=for-the-badge&logo=buymeacoffee&logoColor=black" alt="Buy me a coffee" /></a>
  <a href="https://mjyoke1111.github.io/gphotos-ultimate/"><img src="https://img.shields.io/badge/project%20site-live-f59e0b?style=for-the-badge" alt="Project site" /></a>
  <a href="https://github.com/mjyoke1111/mjyoke-morphe-patches"><img src="https://img.shields.io/badge/all%20sets-one%20source-7C3AED?style=for-the-badge" alt="MJYOKE1111 Patches" /></a>
</p>

</div>

## Supported builds

Google Photos `8.0.0` – `8.4.0` · 22 patches.

## Install

Tap **Add to Morphe** above, or paste this into **Morphe Manager → Sources → Add remote**:

```
github.com/mjyoke1111/gphotos-ultimate
```

Pick the complete stock APKM, enable what you want, patch, install.

## What you get

- **Unlimited backup** with Pixel spoofing, plus DCIM and folder backup control
- **Timeline filter** and library power tools for large libraries
- **Phenotype flag manager** with snapshots and restore
- **Full-Speed** background network, Backup Health and Storage Rescue
- **Handling** — USB media scanner, EXIF scrubbing, telemetry removal
- **Look** — AMOLED theme and custom branding

Full list: [`PATCHES.md`](PATCHES.md).

## Performance & Reliability Hardening

- **Hot-path regex & allocation fixes**: Hoisted 17 per-call `Pattern.compile(...)` calls across `StorageScanner.parseDateFromFilename` (4), `PhotosModelSeeder` (7, including inside manifest parsing loops), and `LocalCreationDownloader` (6, including recursive feature extraction); replaced `String.format("%02x", ...)` in `CdnAssetDownloader.calculateSha1` with a zero-allocation nibble lookup table.
- **Bounded LRU caches & thread safety**: Bounded static caches in `StorageScanner` (`PATTERN_CACHE`, `TABLE_EXISTS_CACHE`, `TABLE_COLUMN_CACHE`), `LocalCreationDownloader` (6 media/WSF maps with `WeakHashMap` + bounded LRU and deadlock-free key snapshotting), and `GooglePhotosAccountAvatar` (`RES_ID_CACHE`, synchronized weak view sets, `volatile` lifecycle flag, and `try/finally` `HttpURLConnection.disconnect()` cleanup).
- **Crash-guard hardening**: Added `ThreadLocal` re-entrancy guards, `Throwable` containment, self-delegation protection, and `volatile` handler publication in `SessionLogManager` and `PhotosModelSeeder`.
- **Verified results**: Full Gradle release build + R8 + AnimalSniffer + `patches-1.2.0.mpp` (`BUILD SUCCESSFUL`), **17 / 17** Gradle JUnit tests (`PonytailGPhotosAuditTest` + `BytecodeAndGmsTests`), **531 / 531** offline regression checks (`security` + `fixes` + `ultimate`), **3.35x** faster filename date parsing (`109.79 ms -> 32.81 ms`, 20k calls), and **174.72x** faster SHA-1 hex conversion (`652.35 ms -> 3.73 ms`, 100k hashes).

## Honest scope

The project site carries the feature matrix, screenshots and verification notes, and the repo
keeps an explicit shipped-versus-planned list. Nothing is claimed as working unless it was tested.

## Documentation

[Patch catalog](PATCHES.md) · [Changelog](CHANGELOG.md) · [Attribution](ATTRIBUTION.md) ·
[Architecture](ARCHITECTURE.md) · [Security](SECURITY.md) ·
[Issues](https://github.com/mjyoke1111/gphotos-ultimate/issues)

<br/>

<p align="center"><a href="https://buymeacoffee.com/mjyoke1111"><b>☕ Buy me a coffee</b></a></p>
