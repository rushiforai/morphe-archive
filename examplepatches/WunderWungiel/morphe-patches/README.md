# Wunder's patches

Personal-use [Morphe](https://morphe.software) patches for apps I use.

<a href="https://morphe.software/add-source?github=WunderWungiel/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches

<!-- PATCHES_START -->
> **[v1.7.3](https://github.com/WunderWungiel/morphe-patches/releases/tag/v1.7.3)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**3 patches** across **3 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Habit Tracker - Flame**](PATCHES.md#habit-tracker---flame-comaurastreaktracker) | 1 | `1.15.2` | [`com.aura.streaktracker`](https://play.google.com/store/apps/details?id=com.aura.streaktracker) |
| 2 | [**SAFE Intercom**](PATCHES.md#safe-intercom-plsafeintercom) | 1 | `2.0.0.6528` | [`pl.safe.intercom`](https://play.google.com/store/apps/details?id=pl.safe.intercom) |
| 3 | [**StepsApp**](PATCHES.md#stepsapp-comstepsappgmbhstepsapp) | 1 | `6.20.0` | [`com.stepsappgmbh.stepsapp`](https://play.google.com/store/apps/details?id=com.stepsappgmbh.stepsapp) |
<!-- PATCHES_END -->

## Install

Download the `.mpp` bundle from the releases page and import it in Morphe Manager through **Sources → + → Local**, or add this repository as a remote source. For automatic bundle updates and remote source setup, see [release setup](docs/releases.md).

For each app, select a lawfully acquired, complete original of the listed **ARM64 build**. Use an APK containing the required code, resources and native libraries, or a complete XAPK/APKM that Morphe can merge. A base APK missing its native split is insufficient. The archive format alone does not establish compatibility: exact content checks still apply, and another distribution of the same version may contain different bytes. Manager can help search for the declared app version; if it cannot find the exact build, select your original from storage.

Keep the same app signing key for subsequent updates. Manager manages its own signing key for apps patched on the phone.

## Build

Requirements: JDK **27**, Bash, curl and sha256sum. The first build downloads dependencies and a SHA-256 pinned Morphe Desktop release. No Android SDK or original app archive is required.

```sh
./gradlew build
```

The Desktop/Manager bundle is written to `patches/build/libs/morphe-patches-<version>.mpp`. Run `./gradlew generatePatchesList` to build the bundle and generate the catalog from it.

## Development

Sources use the `io.github.wunderwungiel.patches` namespace. Under `patches/src/main/kotlin/io/github/wunderwungiel/patches/`, `stepsapp/`, `flame/` and `safeintercom/` own their app-specific patches and compatibility data, `shared/native/` owns the native patch engine and primitives, and `util/` contains catalog generation. Tests mirror these packages. Injected Java helpers live in `patches/src/stepsappRuntime/java/` and `patches/src/safeintercomRuntime/java/` under the same namespace. App packages depend on shared code rather than importing another app's implementation.

- [Release automation and sources](docs/releases.md)
- [Adding support for another app build](docs/updating-app-support.md)
- [StepsApp analysis and validation](docs/stepsapp-analysis.md)
- [Flame analysis and validation](docs/flame-analysis.md)
- [SAFE Intercom analysis and validation](docs/safe-intercom-analysis.md)

Keep app archives and signed outputs outside the repository. Private signing material belongs in ignored `.local/signing/`; preserve both the keystore and its password.

## License

Licensed under the [GNU General Public License v3.0](LICENSE). [NOTICE](NOTICE) retains the upstream Morphe project notice. This repository is for personal use only.
