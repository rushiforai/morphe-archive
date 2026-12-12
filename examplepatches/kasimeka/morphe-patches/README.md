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

#### How this differs from [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos)
- **Native, crash-resumable Storage Toolkit (replaces WebView userscript):** `Akash-Sriram` still runs `google_photos_toolkit.user.js` inside a WebView; we replaced it with a native Kotlin engine backed by an atomic on-disk session ledger and foreground service, so large offloads survive app kills, reboots, and network drops without losing state or re-doing completed work.
- **Uploads that actually finish & preserve metadata:** Safe Offload drives Photos' own `StartBackgroundUpload` scheduler (works even with Auto Backup off), uses adaptive batching and throttle backoff so uploads don't stall, copies albums/favourites/archive state onto the free re-upload, and verifies the quota-free copy in Photos' database before trashing the original.
- **Local-original staging (undoes Storage Saver & saves bandwidth):** Before downloading from Google, exports check `local_media` and `MediaStore` (exact `dedup_key`, then filename + capture timestamp ±2s) and verify size and rotation-aware resolution—copying full-quality local files directly instead of downloading compressed Storage Saver cloud copies.
- **Battery-friendly background verification:** Safe Offload rechecks use Android `JobScheduler` (`2m–4m` network-constrained window, no WakeLock held between ticks) instead of bare `Thread.sleep` loops, keeping queues moving across Doze and process kills without draining battery.
- **Scalable, persistent Find duplicates:** Compare `100`–`5,000`, **All photos**, or a custom limit (up to 50k) in 32-item chunks with live progress and cancel; caches 64-bit dHashes instead of bitmaps to keep heap usage low; keeps running scans and results alive when you leave the page; lets you switch `Keep` rules live without rescanning.

<details>
<summary>Technical rigour, UX polish &amp; maintainability</summary>

- **Architecture & maintainability:** Extension rewritten from Java into modular Kotlin vertical slices with pure functional policy cores and JVM unit tests; dynamic bytecode binding for `ManualBackup` & `DedupKey` (zero hardcoded obfuscated names); strict single-match fingerprint validation (`validate = true`, zero patching warnings on Photos 8.3); fail-loud `TimelineFilterPatch`.
- **Native Material 3 UX & contrast fixes:** Rebuilt Storage toolkit & Find duplicates with tonal cards, dropdowns, two-line radio pickers, and clear primary actions; fixed dialog button contrast globally across all 24 dialogs; switched `InternalActivity` to `Theme.Photos` (removes the empty 56dp ActionBar chin above Morphe Settings); stock-matching defaults for Timeline folder filter.
- **Cohesive patches & lean toolchain:** Folded Story fonts and AI models into `GmsCore support`, Exynos fix and local creations into `Unlimited backup`; removed vendored jars (resolves `app.morphe` from GitHub Packages), stripped unused dependencies (`androidx.core`, `hiddenapibypass`, `okhttp`, `protobuf`, npm/semantic-release), and wired CI + Renovate.

</details>

Notes: Real Pixel 8/9 Pro users need to switch *Backup Storage Profile* to **Original device** temporarily for cloud Video Boost. *"Free up space"* percentage shows local `/data` usage, not cloud quota. Internals live on the [Wiki](https://github.com/kasimeka/morphe-patches/wiki).

### CIB Pay (`com.emcrey.cibpay` · `1.0.1.0` / `55`) — local build only
Excluded from release bundles by default; build with `-PincludeCibPay=true` to include **Bypass security checks** (skips USB debugging / developer mode checks and no-ops DexGuard isolated RASP services).
Still doesn't get past server-side build integrity attestation, to run CIB/NBE/Visa Pay alongside ADBd use [kirizuku](github.com/kasimeka/kirizuku)'s Loopback start method instead, or any other start method with Hiding enabled.

## Building

Requires JDK 21 and Android SDK `37.1` / build-tools `36.0.0` (also pinned in `flake.nix`):

```sh
./gradlew :patches:test :patches:buildAndroid generatePatchesList
```

## Credits & License

Built on [MorpheApp](https://github.com/MorpheApp), [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches), [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [De-Vanced](https://github.com/RookieEnough/De-Vanced), and [Google-Photos-Toolkit](https://github.com/xob0t/Google-Photos-Toolkit). Licensed under [GPLv3](LICENSE) with Morphe Section 7 notices in [NOTICE](NOTICE).
