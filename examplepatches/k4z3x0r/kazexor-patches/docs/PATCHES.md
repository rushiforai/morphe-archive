# KazeXor Patches — Supported Application Guide

> **Catalog Source:** [`patches-list.json`](../patches-list.json) · **4 Applications / 4 Package Channels · 408 Patches**  
> **Complete Per-Patch Reference:** [`PATCHES.md`](../PATCHES.md) (auto-generated on every release from `patches-list.json`)  
> **Provenance & Originality Breakdown:** [`docs/PROVENANCE.md`](PROVENANCE.md) · [`docs/UPSTREAM.md`](UPSTREAM.md)

This guide summarizes the **4 applications** currently included in the KazeXor Patches distribution bundle, their provenance classification, declared target versions, and where to find per-app catalogs and test records.

## Classification Legend

- **A — Original (KazeXor):** Independently developed KazeXor platform or feature implementation.
- **A + B — Original + Improved Derivative:** Combines substantial independently developed KazeXor features/studios with heavily refactored, attributed upstream GPL-3.0 patches.
- **B — Improved Derivative:** Adapted from attributed open-source community bundles with structural hardening (zero hardcoded R8/Redex names, live ON/OFF switches, Aurora X0R v4.0 integration, policy curation, and API 26+ / D8 safety verification).

## Shared Platform Infrastructure (All 4 Applications)

| Module | Source Path | Classification | Capabilities |
| :--- | :--- | :---: | :--- |
| **Aurora X0R v4.0 UI & Theme Studio** | `shared-ui/src/main/java/app/zaxor/aurora/` | **A** | `0.25x` AGSL `RuntimeShader` with Android 8–12 fallback, `AuroraPerformanceGovernor`, 14 WCAG 2.2 AA themes, `X0R1` CRC32 share codes, live OS theme sync. |
| **Offline 222-Language Localization Engine** | `shared-ui/` (`AuroraGlobalStrings.java`, `AuroraLocaleRegistry.java`, `AuroraLocaleSearchEngine.java`) | **A** *(CLDR v3 data)* | 222 distinct languages + 26 regional/script variants = 248 locales (17 RTL), 50,592 CI-validated Patch Settings strings, BiDi isolation, host-app locale isolation. |
| **Smart Support & Diagnostics Center** | `shared-ui/` (`AuroraSupportCenterDialog.java`, `AuroraDiagnosticReport.java`, `AuroraRedactor.java`) | **A** | API 30+ `ApplicationExitInfo` crash log, Safe Recovery Mode, linear `O(N)` PII/token redaction, TXT/JSON/ZIP diagnostic exports, zero background telemetry. |
| **D8 Return-Hook Safety Guards** | `patches/src/main/kotlin/app/zaxor/patches/shared/` | **A** | `ReturnVoidSafety.kt` and `ReturnHookSafety.kt` register-clobber guards preventing ART `VerifyError`s before `RETURN_VOID` hooks. |

## Currently Distributed Applications (4 Apps · 408 Patches)

| Application | Package | Patches | Declared Target Version | Classification | Detailed Docs |
| :--- | :--- | ---: | :--- | :---: | :--- |
| **Zalo** | `com.zing.zalo` | 142 | `26.12.01` | **A + B** | [Catalog](zalo/RESEARCH_AND_CATALOG.md) · [Tests](zalo/TEST_MATRIX_AND_NON_ROOT.md) · [All Patches](../PATCHES.md#zalo-comzingzalo) |
| **Locket Widget** | `com.locket.Locket` | 133 | `1.247.3` | **A + B** | [All Patches](../PATCHES.md#locket-widget-comlocketlocket) |
| **Netflix** | `com.netflix.mediaclient` | 74 | `9.95.0 build 3 74836` | **A + B** | [Tests](netflix/TEST_RESULTS.md) · [All Patches](../PATCHES.md#netflix-comnetflixmediaclient) |
| **Google Photos** | `com.google.android.apps.photos` | 59 | `8.3.0.1035852144` | **B + A** | [Catalog](photos/PATCH_CATALOG.md) · [Tests](photos/TEST_RESULTS.md) · [All Patches](../PATCHES.md#google-photos-comgoogleandroidappsphotos) |

## Removed Applications (Historical Consolidation)

To keep KazeXor Patches focused strictly on deeply engineered suites without duplicating or outranking dedicated single-app community bundles on Morphe, **45 applications** were permanently removed from the source tree and distributed `.mpp` bundle across three consolidations:

- **15 overlapping community apps removed in `v1.96.0`:** CapCut, Chess.com, Discord, Duolingo, Facebook, Facebook Lite, Gmail, Google Maps, Instagram, Messenger, SoundCloud, Spotify, Threads, TikTok, and Tinder.
- **30 applications removed earlier in `v1.93.0` (`9147003e`) and `v1.95.0` (`1d30613d`, InShot):** 1.1.1.1, Alight Motion, Brave Browser, CamScanner, Candy Crush Saga, Deezer, Gboard, InShot, KineMaster, Lightroom Mobile, LINE, Netflix Android TV, PicsArt, Pinterest, Reddit, Remini, Snapchat, Subway Surfers, Telegram, TikTok Lite, Truecaller, Twitch, VSCO, WhatsApp, X (Twitter), and YouTube (Kids / TV / Unplugged / VR).

Removed applications are absent from `patches-list.json` and distributed `.mpp` artifacts; historical attributions are preserved transparently in [`docs/UPSTREAM.md`](UPSTREAM.md#4-historical-attributions-removed-applications) and [`NOTICE`](../NOTICE).
