# JB Patches

Targeted Android app compatibility fixes, distributed as a third-party bundle for Morphe Manager and Morphe Desktop. This project is independent of Morphe and the patched applications.

## Current status

OmeTV 605120 (arm64-v8a, minimum SDK 32) is the supported target. The matching implementation was tested on-device: the native Settings row opens the filter dialog, All/Female/Male and skip-toast preferences survive app restarts, and the user confirmed matching works. Reboot persistence has not been tested.

## Install

Add https://github.com/nataphonk/jb-patches in Morphe Manager, then select **Client-side gender filter** for the matching OmeTV APK/XAPK.

[Add to Morphe Manager](https://morphe.software/add-source?github=nataphonk/jb-patches) · [Stable releases](https://github.com/nataphonk/jb-patches/releases/latest)

Open OmeTV Settings and select **Client-side filters**, below Language. Choose All, Female or Male and optionally enable skip toasts. Female is the initial default. This uses reported metadata and the ordinary Next action; it cannot guarantee gender, shorten server matchmaking delays, or provide a server-side filter. Unknown gender stops matching when a filter is enabled. All accepts unknown metadata too.

Root mount installs must allow module mounts for `omegle.tv` in KernelSU's per-app profile. Root permission for the app is unnecessary. Enabling module unmounting makes it run the stock APK.

Azar patches have been removed from this bundle. Existing patched installations are not automatically restored by a bundle update. APKs, app data and signing keys are not distributed here.

See [implementation and validation](docs/ometv-client-filter.md). Only the exact target is supported; new app versions require fresh inspection.

## Patches

<!-- PATCHES_START -->
> **[v2.0.0](https://github.com/nataphonk/jb-patches/releases/tag/v2.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**OmeTV**](PATCHES.md#ometv-omegletv) | 1 | `605120` | [`omegle.tv`](https://play.google.com/store/apps/details?id=omegle.tv) |
<!-- PATCHES_END -->

## Development

Use Java 21 and the official Morphe template build:

```sh
./gradlew :patches:buildAndroid
```

GitHub Packages authentication is required by the upstream build dependencies. CI uses its repository-scoped `GITHUB_TOKEN`; do not commit credentials. Android-ready bundles are built into `patches/build/libs/`. A plain JVM JAR renamed to `.mpp` is insufficient for Android.

Apply the bundle to a legally obtained matching APK with Morphe Desktop's `--validate` option. Inspect the result report and validation log; an exit code alone does not prove validation succeeded. Then disassemble every DEX from each APK with baksmali and run the regression check:

```sh
python3 tools/verify_ometv_patch.py original-smali-dir patched-smali-dir
```

Develop on `dev`, use semantic commits, and publish through the existing release workflow. Do not manually edit generated patch metadata or upload replacement release files.

## License

[GPL v3](LICENSE). Upstream attribution and trademark conditions are retained in [NOTICE](NOTICE).
