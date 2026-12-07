<p align="center">
  <img src=".github/assets/universal-icon.svg" width="128" alt="Universal Custom Patches icon">
</p>

# Universal Custom Patches

A universal patch source for [Morphe](https://morphe.software). The same patches can be
applied to many Android apps, with no package restriction.

<a href="https://morphe.software/add-source?github=likith007/UniversalCustomPatches&name=Universal%20Custom%20Patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Universal patches

| Patch | What it does |
|---|---|
| **Bypass developer options check** | Makes apps read `development_settings_enabled` as disabled. |
| **Bypass automatic time and time zone check** | Makes apps read `auto_time` and `auto_time_zone` as enabled. |
| **Hide mock location** | Makes app-owned `Location.isFromMockProvider()` and `Location.isMock()` checks report a real location. |
| **Bypass device checks** | Applies all three patches above in one step. |

These patches are unselected by default. Enable the ones you need for the app you are patching.

## Bizom Next convenience patch

| App | Package | Patch |
|---|---|---|
| Bizom Next 3.0.47.010 | `co.bizom.apps` | **Bizom Next: bypass device checks** |

This app-specific patch keeps the bypass that was verified on Bizom Next 3.0.47.010. It is
separate from the universal patches, which work on a best-effort basis for any app.

## Patch list

<!-- PATCHES_START -->
> **[v1.0.2](https://github.com/likith007/UniversalCustomPatches/releases/tag/v1.0.2)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**5 patches** across **1 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Bizom Next**](PATCHES.md#bizom-next-cobizomapps) | 1 | `3.0.47.010` | [`co.bizom.apps`](https://play.google.com/store/apps/details?id=co.bizom.apps) |
| 2 | [**Universal**](PATCHES.md#universal) | 4 | — | — |
<!-- PATCHES_END -->

## Build locally

Requirements:

- JDK 21
- A GitHub token with access to the Morphe Gradle plugin and patcher packages

Create `gradle.properties` in the project root if you need to provide credentials directly:

```properties
gpr.user=your-github-username
gpr.key=your-github-token
```

Then build the patch bundle:

```bash
./gradlew :patches:buildAndroid
```

The bundle is written to:

```text
patches/build/libs/patches-*.mpp
```

Import that `.mpp` into Morphe Desktop or Morphe Manager.

## Development notes

- Targets are found through stable Android APIs and setting names, not obfuscated class names.
- Universal patches do nothing when an app does not contain the targeted check.
- Keep changes on the `main` branch and use semantic commit messages. The release workflow
  creates the patch bundle and updates the generated patch list.

## License

Universal Custom Patches are licensed under the [GNU General Public License v3.0](LICENSE).
