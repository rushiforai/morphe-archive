# HMA Premium Patches

[Morphe](https://morphe.software) patches for [Hide My Android](https://www.hidemyandroid.com/en/).

> Independent community project. Not written by the Morphe project — only compatible with it.

## Patches

| Patch | What it does |
|---|---|
| **Unlock premium** | Pins the app's premium flag: license validation, the offline decision, every write to the flag and its default value are forced to `true`. Because the expiry check lives in native code, this also removes the time limit. |
| **Keep original signature** | Keeps the original v2 signature. The app sends its signing certificate digest to the license server, so not looking re-signed matters. Can be turned off if installation misbehaves. |

Both are enabled by default.

## Patch list

<!-- PATCHES_START -->
> **[v1.0.1](https://github.com/ilker-binzet/hma-premium-patches/releases/tag/v1.0.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Hide My Android**](PATCHES.md#hide-my-android-comwowsoftwarehidemyandroid) | 2 | `1.8.7`, `1.9.0` | [`com.wowsoftware.hidemyandroid`](https://play.google.com/store/apps/details?id=com.wowsoftware.hidemyandroid) |
<!-- PATCHES_END -->

## How to add

[![Add to Morphe](https://img.shields.io/badge/Add%20to-Morphe-5c6bc0)](https://morphe.software/add-source?github=ilker-binzet/hma-premium-patches)

Or in Morphe Manager: **Connect → add a patch source** and enter `https://github.com/ilker-binzet/hma-premium-patches`.

## Usage

1. Get the original APK (out-of-store builds: `https://app.hidemyandroid.com/api/app/download-latest`).
2. In Morphe Manager pick the APK and apply **Unlock premium** from this source.
3. Install it. The app is an Xposed module: enable it in Vector/LSPosed with its own package and `system` in scope, otherwise it stays on the "Xposed is not active" screen.

Install mode: if the signature cannot be kept, **root mount** gives the cleanest result (it overlays the stock app, so data and signature stay intact).

## Supported versions

`1.8.7`, `1.9.0` — developed and verified on these versions.

The app ships often and obfuscates its code (`nb/k.c` → `pb/m.c` between releases). A new version may not match until the supported version list and fingerprints are updated.

## Limits (honest list)

- **Premium is server-side.** This patch pins a local flag; features that need an account/server (e.g. Cloud Profiles) do not unlock. It is not a full crack.
- **No native `.so` patching.** If capability checks are also enforced in native code, some protection features stay unchanged.
- **The Xposed requirement** is not solved by patching.
- No root required, but root mount is recommended.

## Development

Template: [morphe-patches-template](https://github.com/MorpheApp/morphe-patches-template) · API: [morphe-patcher/docs](https://github.com/MorpheApp/morphe-patcher/tree/main/docs)

```bash
./gradlew buildAndroid        # patches/build/libs/patches-*.mpp
./gradlew generateSigningKey  # morphe-signing.pub + morphe-signing.key (put the key into a secret)
```

Patch source: `patches/src/main/kotlin/app/hma/patches/premium/`.

Work happens on `dev`; merging into `main` cuts a release (Conventional Commits).

## License

GPLv3 plus the Morphe NOTICE addition. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

