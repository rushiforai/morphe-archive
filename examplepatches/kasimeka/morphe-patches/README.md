# morphe-patches

Patches for **Busuu** and **Google Photos** (plus opt-in **CIB Pay**) for use with [Morphe](https://morphe.software).

[![Build](https://img.shields.io/github/actions/workflow/status/kasimeka/morphe-patches/build.yml?style=for-the-badge&label=build)](https://github.com/kasimeka/morphe-patches/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/kasimeka/morphe-patches?style=for-the-badge&label=release)](https://github.com/kasimeka/morphe-patches/releases/latest)
[![License: GPLv3](https://img.shields.io/badge/License-GPLv3-green?style=for-the-badge)](LICENSE)

## Install

Tap [this link](https://morphe.software/add-source?github=kasimeka/morphe-patches) with Morphe Manager installed, or add `https://github.com/kasimeka/morphe-patches` as a remote source manually.

## Patches

### Busuu (`com.busuu.android.enc` · `32.44.1(1717099)`)
- **Enable Premium** (`ON`, option `premiumTier`: `PREMIUM` | `PREMIUM_PLUS`): unlocks client-side subscription gates. `PREMIUM` usually survives minor updates; `PREMIUM_PLUS` requires exact `32.44.1(1717099)`.

### Google Photos (`com.google.android.apps.photos` · `8.3.0.1032258758`)
Morphe Settings is pulled in automatically whenever a patch needs it.

| Patch | Default | Options | What it does |
|---|:---:|---|---|
| **Unlimited backup** | ON | `default-profile` (`auto` / `pixel-xl` / `pixel-5` / `original`) | Pixel XL/5 bytecode spoofing, Exynos `MediaFormat` fix, Made for You & local creation downloads (`Pictures/Google Photos`). |
| **GmsCore support** | ON | `package-name` (`app.morphe.android.apps.photos`, official, clone, custom) | Non-root MicroG/GmsCore support, push routing, dynamic links, avatar sync, Story fonts, Play Store update blocker, and AI/ML model auto-downloader (toggle in Morphe Settings). Disable for rooted Play Services installs. |
| **Storage toolkit** | ON | — | Free up Google storage (Safe Offload to `Pictures/GooglePhotos_Export` with `JobScheduler` background checks and local-original staging), Find duplicates, resumable export queue. |
| **AMOLED dark theme** | ON | — | True `#000000` dark surfaces. |
| **Timeline folder filter** | OFF | — | Allowlist/hide local folders in the main grid (defaults to stock Photos visibility). |
| **Custom branding** | OFF | `app-name`, `change-icon` (`true`) | Custom app label and icons. |

Notes: Real Pixel 8/9 Pro users need to switch *Backup Storage Profile* to **Original device** temporarily for cloud Video Boost. *"Free up space"* percentage shows local `/data` usage, not cloud quota. Internals live on the [Wiki](https://github.com/kasimeka/morphe-patches/wiki).

### CIB Pay (`com.emcrey.cibpay` · `1.0.1.0` / `55`) — local build only
Excluded from release bundles by default; build with `-PincludeCibPay=true` to include **Bypass security checks** (skips USB debugging / developer mode checks and no-ops DexGuard isolated RASP services).
Still doesn't get past server-side build integrity attestation, to run CIB/NBE/Visa Pay alongside ADBd use [kirizuku](github.com/kasimeka/kirizuku)'s Loopback start method instead, or any other start method with Hiding enabled.

## Building

A Nix dev shell pins the toolchain (JDK 21, Gradle 9, Android SDK `37.1` / build-tools `36.0.0`):

```sh
nix develop -c gradle :patches:test :patches:buildAndroid generatePatchesList
```

## Credits & License

Built on [MorpheApp](https://github.com/MorpheApp), [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches), [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [De-Vanced](https://github.com/RookieEnough/De-Vanced), and [Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit). Licensed under [GPLv3](LICENSE) with Morphe Section 7 notices in [NOTICE](NOTICE).
