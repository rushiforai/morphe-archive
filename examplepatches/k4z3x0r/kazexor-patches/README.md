# KazeXor Patches

Non-root Android patch bundle compatible with [Morphe](https://morphe.software), focused on **4 Android applications** (**Zalo**, **Locket Widget**, **Netflix**, and **Google Photos** — `408` patches).

[Add to Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches) · [Patch Guide](docs/PATCHES.md) · [Full Patch Catalog](PATCHES.md) · [Provenance & Originality](docs/PROVENANCE.md) · [Upstream Bundles](docs/UPSTREAM.md) · [Third-Party Notices](THIRD_PARTY_NOTICES.md)

## Overview

KazeXor Patches is a focused GPL-3.0 Morphe patch suite built on top of our original non-root Android extension platform (`shared-ui/`). To avoid duplicating or inflating patch counts over single-app community repositories, all 15 overlapping third-party app suites (Facebook, Messenger, Instagram, Threads, TikTok, Discord, Google Maps, SoundCloud, Spotify, Chess.com, CapCut, Tinder, Gmail, Duolingo, and Facebook Lite) were permanently removed. The bundle now focuses strictly on:

- **Independently developed KazeXor platform modules (`shared-ui/`):** Aurora X0R v4.0 adaptive UI & Theme Studio, offline **222-language (248-locale / 17-RTL)** Patch Settings localization engine, linear `O(N)` PII-redacting Smart Support & Diagnostics Center, and shared D8 `RETURN_VOID` bytecode safety guards (`patches/.../shared/`).
- **Deep KazeXor application suites (Zalo, Locket Widget, Netflix, and Google Photos):** Combining original KazeXor engineering (on-device Zalo security/OCR/VietQR/OLED dimmer & pure-Java call audio capture; Locket Camera Studio Pro with 3D LUT `.cube`, Photobooth, Dual-Cam PiP, AVC transcoding & offline Wrapped; Netflix Widevine-L1-safe MX gestures, A-B loop, custom subtitle engine, Cinema Audio DSP & thermal refresh governor; Google Photos lossless ITU-T T.81 JPEG EXIF scrubber, zero-scratch ART hooks & PBKDF2-100k App Lock) with credited GPL-3.0 community foundations.
- **Reused Morphe framework infrastructure:** `MorpheApp/morphe-patcher`, `MorpheApp/morphe-patches` patterns, and `MorpheApp/MicroG-RE` integration.

For complete per-patch entries see [`PATCHES.md`](PATCHES.md); for code-level provenance classification see [`docs/PROVENANCE.md`](docs/PROVENANCE.md); for the full repository attribution ledger see [`docs/UPSTREAM.md`](docs/UPSTREAM.md).

## What Makes KazeXor Different

1. **Unified Shared Platform (`shared-ui/`, 20 Java modules / ~20.5k LOC):** All 4 apps share the independently developed **Aurora X0R v4.0** settings engine: quarter-resolution (`0.25x`) AGSL `RuntimeShader` chrome with zero-allocation fallback on Android 8–12 (`AuroraGraphics.java`), thermal/frame-budget throttling (`AuroraPerformanceGovernor.java`), `X0R1` CRC32 theme share codes, an offline **222-language (+26 regional variants = 248 locales, 17 RTL)** Patch Settings localization engine (`AuroraGlobalStrings.java`, `AuroraLocaleSearchEngine.java`), and an in-app **Smart Support & Diagnostics Center** with linear `O(N)` PII/token scrubbing (`AuroraRedactor.java`).
2. **Original Per-App Capabilities:**
   - **Zalo:** SSRF-hardened `HEAD`-only phishing/Punycode guard, offline bank/phone/tracking entity extractor, on-device OCR & VietQR decoder, zero-overlay-permission OLED Night Dimmer, floating Liquid Glass chat classifier, and pure-Java call audio capture (`#6`).
   - **Locket Widget:** 22 original interactive studios including Camera Studio Pro (15 GPU filters, 3D LUT `.cube` loader, Burst Photobooth, RGB Ring Light, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), empirical HEVC-to-AVC upload transcoding, offline Wrapped/Memories Heatmap, 9:16 Story Card Studio, and single-pass offset-free HBC v96 engine.
   - **Netflix:** Widevine-L1-safe MX-Player swipe gestures, A-B loop, WCAG custom subtitle backdrop, Cinema Audio DSP, Smart 120Hz Browse / 60Hz Playback thermal governor, per-app SOCKS5/HTTP proxy, and verified 16 KB ELF-aligned `libnfkill.so`.
   - **Google Photos:** Policy-clean non-spoofing suite with lossless ITU-T T.81 JPEG EXIF/GPS scrubber, zero-scratch ART hooks, v8.3 `PhotosTimelineSqlRewriter` hardening, PBKDF2-100k App Lock, and MicroG-RE compatibility (all Pixel hardware/unlimited-storage spoofing removed).
3. **Zero-R8 Structural Hardening & Bytecode Safety:** Shared `ReturnVoidSafety.kt` and `ReturnHookSafety.kt` guards prevent D8 register-clobber `VerifyError`s before `RETURN_VOID` hooks; `ExtensionBridgeVerificationTest` validates every Kotlin-to-`.mpe` DEX bridge call; and `AnimalSniffer` enforces Android API 26 compatibility across the compiled `.mpp` bundle.
4. **Strict Non-Root & Policy Boundaries:** No root (`su`, Magisk, KernelSU, LSPosed/Xposed), no invasive permissions (`SYSTEM_ALERT_WINDOW`, `WRITE_SETTINGS`, `QUERY_ALL_PACKAGES`, `MANAGE_EXTERNAL_STORAGE`), no Widevine DRM or Play Billing bypasses, and no Google Photos Pixel entitlement spoofing.

## Original and Improved Patches

| Application | Feature | Origin | Unique contribution |
| :--- | :--- | :--- | :--- |
| **All 4 Apps (`shared-ui`)** | Aurora X0R v4.0 Hub, 222-language (248-locale / 17-RTL) offline UI, `AuroraRedactor` diagnostics & `ReturnVoidSafety` / `ReturnHookSafety` | **Original (KazeXor)** | Independently built cross-app UI, `0.25x` AGSL renderer, thermal governor, offline locale search, PII scrubber, and D8 return-hook register guards (`shared-ui/`, `patches/.../shared/`). |
| **Zalo** | Phishing/Punycode guard (`HEAD`-only SSRF-safe), offline entity extractor, image OCR + VietQR decoder, zero-overlay OLED Night Dimmer, floating Liquid Glass chat classifier, pure-Java call capture | **Original (KazeXor)** + **Improved derivative** | Independently developed security/OCR/dimmer/classifier suites; refactored core Zalo hooks from `Nezumi-2711/morphe-patches` & `zeldrisho/morphe-patches` with pure-Java audio capture (`#6`), Mini Chat bitmask-delta touch fix (`#22`/`#30`), 4-view photo picker (`#20`), and foreground microG OAuth recovery (`#27`). |
| **Locket Widget** | Camera Studio Pro (15 GPU filters, 3D LUT `.cube`, Burst Photobooth, RGB Ring Light, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), AVC upload transcoding, offline Wrapped & Heatmap | **Original (KazeXor)** + **Improved derivative** | Independently developed camera/studio/analytics extensions; upgraded `RyuuseiAkira/locket-patches` & `toidicakhia/morphe-app-patches` into a single-pass offset-free HBC v96 engine with live toggles and 35+ JUnit suites. |
| **Netflix** | Widevine-L1-safe MX-Player swipe gestures, A-B loop, custom subtitle engine, Cinema Audio DSP, Smart 120Hz Browse / 60Hz Playback governor, per-app SOCKS5/HTTP proxy | **Original (KazeXor)** + **Improved derivative** | Independently developed playback ergonomics, subtitle/audio studios, and thermal refresh governor atop `semicoloncolonel/mobile-morphe-patches` tamper/playback base, with verified 16 KB ELF-aligned `libnfkill.so`. |
| **Google Photos** | Lossless ITU-T T.81 JPEG EXIF/GPS scrubber, zero-scratch ART hooks, v8.3 `PhotosTimelineSqlRewriter` hardening, PBKDF2-100k App Lock, Aurora X0R v4.0 hub | **Improved derivative** + **Original utilities** | Policy-clean suite (Pixel spoofing permanently removed) combining KazeXor EXIF/privacy/lock utilities with attributed v8.3 SQL/DCIM/MicroG-RE foundations from community Photos bundles. |

## Supported Applications

The table below reflects the **4 applications** currently distributed in `patches-list.json` and is automatically synced on release. Browse full patch descriptions and options in [`PATCHES.md`](PATCHES.md) or the categorized guide in [`docs/PATCHES.md`](docs/PATCHES.md).

<!-- PATCHES_START -->
> **[v1.96.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.96.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**408 patches** across **4 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 59 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 2 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 133 | `1.247.3` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 3 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 74 | `9.95.0 build 3 74836` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 4 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 142 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

## Installation

1. Open **Morphe Manager → Sources → `+`** and add `https://github.com/k4z3x0r/kazexor-patches` (or tap [Add to Morphe](https://morphe.software/add-source?github=k4z3x0r/kazexor-patches)).
2. Obtain an unmodified stock APK matching the declared version in [Supported Applications](#supported-applications) (e.g., from Google Play or APKMirror).
3. Select the app in Morphe Manager, choose your desired patches, tap **Patch**, and install the output APK (no root required). Optional features can be toggled live inside the in-app **Aurora X0R** settings screen.
4. *(Optional)* Verify release bundle provenance with GitHub CLI:
   ```bash
   gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches
   ```

## Release Channels

- **`main` (Stable):** Production `.mpp` releases published from reviewed `dev -> main` pull requests.
- **`dev` (Development / Pre-Release):** Active integration branch where all new changes, documentation updates, bug fixes, and pre-release (`v*-dev.N`) builds land first. Unreleased commits on `dev` are **not** included in the latest stable `.mpp` bundle until the `dev -> main` pull request is merged.

## Development Workflow

All development changes target the **`dev`** branch (or short-lived `feature/*`, `fix/*`, `docs/*` branches merged into `dev`). Direct development commits and force pushes to `main` are prohibited. Pushing changes to `dev` automatically opens or updates a `dev -> main` pull request via `.github/workflows/open_pull_request.yml`. Stable releases are promoted by merging that pull request into `main`, preferentially after a 24–48 hour validation window on `dev` (shorter only for justified urgent bug fixes).

## Testing and Compatibility

Every change is validated through Gradle compilation, JUnit/Robolectric unit tests (`./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`), `ExtensionBridgeVerificationTest`, `AnimalSniffer` Android API 26 verification, and automated CI static/security/localization/bytecode gates. When official stock APKs are available locally, patches are additionally validated with Morphe CLI `--validate`, `dexdump -c`, `apksigner`, and physical ARM64 Android 15 ART testing (`scripts/art_verify_gate.py`).

**Limitations:** Not every app/version/Android-API combination can be hardware-tested on every commit; compatibility tables report declared targets, and unversioned experimental fallbacks may break when upstream apps change obfuscation or server checks. Server-side integrity checks (such as Google OAuth SHA-1 checks) are preserved rather than bypassed.

## Contributions and Feedback

- **Bug reports & feature requests:** Use the repository [Issue templates](https://github.com/k4z3x0r/kazexor-patches/issues/new/choose) or export a redacted diagnostic bundle from the in-app **Aurora X0R → Support Center**.
- **Security issues:** Report privately via [GitHub Security Advisories](https://github.com/k4z3x0r/kazexor-patches/security/advisories/new) (see [`.github/SECURITY.md`](.github/SECURITY.md)).
- **Pull requests:** Target `dev` and follow [`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md) and [`AGENTS.md`](AGENTS.md). When fixing or improving a patch that originated in an upstream Morphe bundle, prefer contributing improvements upstream via pull request whenever independent maintenance would cause unnecessary fragmentation.

## License

Copyright © 2026 **k4z3x0r** ([`k4z3x0r/kazexor-patches`](https://github.com/k4z3x0r/kazexor-patches)). Licensed under the **GNU General Public License v3.0** ([`LICENSE`](LICENSE)) with additional **GPL-3.0 §7(b) & §7(c)** attribution and branding terms in [`NOTICE`](NOTICE).

If you use, fork, extract code from, or redistribute any part of this repository, you **must**:

1. **Credit the source:** Visibly attribute and link back to **`KazeXor Patches` (`https://github.com/k4z3x0r/kazexor-patches`)** in your `README`, `NOTICE`, distribution/release page, and in-app About/Legal notices (`GPL-3.0 §5(d), §7(b)`).
2. **Preserve all legal notices & headers:** Keep [`LICENSE`](LICENSE), [`NOTICE`](NOTICE), [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md), and every file-level `Copyright` / `SPDX` header intact (`GPL-3.0 §4, §7(b)`).
3. **Disclose modifications & keep it GPL-3.0:** Clearly mark modified files (`GPL-3.0 §5(a)`) and publish the complete corresponding source code under **GNU GPL-3.0** (`GPL-3.0 §5(c), §6`).
4. **Respect project branding:** Do not use `KazeXor`, `KazeXor Patches`, `Aurora X0R`, or `Morphe` as the name/branding of forks or derivative works (`GPL-3.0 §7(c)`).

Failure to comply with these terms automatically terminates license rights under **GPL-3.0 §8**.
