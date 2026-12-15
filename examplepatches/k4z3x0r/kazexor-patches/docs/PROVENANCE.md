# KazeXor Patches — Provenance, Originality & Classification Ledger

> **Focused 8-App Portfolio:** **8 Applications · 524 Modular Studio & Feature Patches · 8 Extension Modules + `shared-ui` + `native/kxguard/`** (`0` upstream-modified Kotlin/Java/C sources, `0` prebuilt third-party binaries)  
> **Upstream Repository Directory:** [`docs/UPSTREAM.md`](UPSTREAM.md) · **Legal Notices:** [`NOTICE`](../NOTICE) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md)

This document records the code-level provenance audit of every retained module in KazeXor Patches. It distinguishes independently developed KazeXor code from attributed open-source references and framework infrastructure, documents honest historical exposure where prior community solutions were studied before clean-room re-architecture, and records the permanent removal of 44 overlapping/consolidated third-party apps (Google Maps was independently re-architected from scratch as a clean-room suite).

---

## 1. Classification Taxonomy

| Class | Meaning | Distribution Eligibility |
| :---: | :--- | :--- |
| **A** | **Independently developed KazeXor implementation** — original architecture, user problem, and source code authored in this repository. | Eligible |
| **B** | **Attributed derivative with substantial improvements** — derived from GPL-3.0-compatible community work, credited with upstream repository links, and substantially modified (zero hardcoded R8/Redex names, live toggles, structural bug fixes, API 26+ / D8 safety hardening, policy curation). | Eligible |
| **C** | **Legitimately reused framework infrastructure** — Morphe Patcher toolchain, MicroG-RE integration, and third-party libraries/datasets used under their original licenses. | Eligible |
| **D** | **Overlapping multi-app bundles, unjustified copies, or minor derivatives** — overlapping community apps or code without independent differentiation. | **Excluded / Removed** |
| **E** | **Unknown or insufficiently verified provenance** — unlicensed (`NONE`/`NOASSERTION`) or unverified origin. | **Excluded / Removed** |

---

## 2. Class A — Independently Developed KazeXor Infrastructure & Flagship Implementations

### 2.1 Shared Cross-App Platform (`shared-ui/` & `patches/.../shared/`)

| Component | Source Evidence | Problem Solved & Original Implementation | Verification Status |
| :--- | :--- | :--- | :--- |
| **Aurora X0R v5.0 Spatial Glass & Pro Weapons** | `AuroraGraphics.java`, `AuroraComponents.java`, `AuroraHubChrome.java`, `AuroraSafeMode.java`, `AuroraHookHealth.java`, `AuroraProfileBackup.java`, `AuroraThemeStudioDialog.java` | Unified live-toggleable in-app control hub across all 4 apps without root: `0.25x` AGSL `RuntimeShader`, API 31+ backdrop blur, Dual When ON/OFF cards, 1-Tap Safe Mode, Live Hook Health & CrashGuard Telemetry, Portable `.kxprof` CRC-32 Profile Backup (strict secret stripping), and 14 WCAG 2.2 AA themes. | `PASS` (`AuroraProWeaponsTest`, `AuroraDesignSystemTest`, `aurora_performance_gate.py`, AnimalSniffer API 26) |
| **222-Language Offline Localization Engine** | `AuroraGlobalStrings.java` (8,790 LOC), `AuroraLocaleRegistry.java` (293 LOC), `AuroraLocaleSearchEngine.java` (270 LOC), `AuroraLanguagePackManager.java` (243 LOC), `AuroraI18n.java` (474 LOC) | Translates Patch Settings across 222 distinct languages + 26 regional/script variants (248 locales, 17 RTL, 50,592 strings) with diacritic-free multi-script offline search, BiDi isolation (`\u2066...\u2069`), and strict host-app locale isolation. References Unicode CLDR metadata (Unicode License v3). | `PASS` (`localization_quality_gate.py --strict`, `translation_review_gate.py`, 0 errors) |
| **Smart Support Center & `AuroraRedactor`** | `AuroraSupportCenterDialog.java` (1,074 LOC), `AuroraDiagnosticReport.java` (935 LOC), `AuroraRedactor.java` (218 LOC) | Offline-capable crash/exit diagnostics (`ApplicationExitInfo` API 30+), Safe Recovery Mode, TXT/JSON/ZIP export, and linear `O(N)` regex-safe PII/token/cookie scrubber with zero background telemetry. | `PASS` (`support_center_gate.py --strict` 4/4 apps, `test_diagnostic_processor.py`) |
| **D8 `RETURN_VOID` Register Safety Guards** | `patches/src/main/kotlin/app/zaxor/patches/shared/ReturnVoidSafety.kt` (96 LOC), `ReturnHookSafety.kt` (33 LOC) | Statically inspects DEX instruction register liveness to prevent D8/R8 parameter-register clobbering (`VerifyError`) when injecting hooks before `RETURN_VOID`. | `PASS` (`ReturnVoidSafetyTest.kt`, `verify_return_hooks_audit.py --strict`) |

### 2.2 Independently Developed Application Modules

| Application | Original KazeXor Source Files | Independent Technical Contribution | Verification Status |
| :--- | :--- | :--- | :--- |
| **Google Maps** *(49 modular patches · 100% clean-room rebuild)* | `MapsPatchKernel.kt`, `MapsApiIdentityBridge.java`, `MapsThemeAndShapeEngine.java`, `MapsCommunityAlertsAndOfflineEngine.java`, `MapsWindshieldHudProjector.java`, `MapsCornerAndGForceTelemetryEngine.java`, `MapsRouteStopOptimizerAndCorridorEngine.java`, `MapsGeoFenceAndDestinationWakeAlarmEngine.java`, `MapsGnssSatelliteAndTunnelDeadReckoningEngine.java`, `MapsX0RSettingsActivity.java` | Independently architected 49-patch suite (`0` copied upstream code): Smart GMS Location Service Router fixing Android 14–17 MicroG-RE BAL blocks (`#84`), Live Material 3 AMOLED Dynamic Surface Engine & Better Offline Maps (`+10y` `OfflineManifest` SQLite expiry guard, `#85`), 3-layer Play Protect `UncertifiedDeviceActivity` guard, 5 Apex Labs, VietMap Live widget bridge, and Aurora X0R v5.1 Hub. | `PASS` (Gradle + `MapsApiIdentityBridgeTest` + `MapsNewProFeaturesTest` + `MapsExtensionSyncTest` + Morphe CLI + Android 15 device `49d8c506`) |
| **Zalo** *(61 modular patches · 8 exclusive VN studios)* | `ZaloFlagshipSuites.kt`, `ZaloVietQrStudio.java`, `ZaloBillSplitterStudio.java`, `ZaloCalendarMeetingExtractor.java`, `ZaloSmartCacheSweeper.java`, `ZaloPrivacyMosaicStudio.java`, `ZaloLocalKxvVault.java`, `ZaloWorkQuietSchedule.java`, `ZaloCommandStudiosDeck.java`, `ZaloI18n.java`, `PrismBackdropSampler.java`, `PrismOpticsRenderer.java`, `ZaloMicroGSupport.java`, `MapsMicroG.java`, `JavaAudioCaptureSession.java` | 61 modular Studio & Feature patches with 8 exclusive offline VN studios (45+ VN Bank VietQR CRC-16, Group Bill Splitter, Inline Chat Calc, Pure-Java Call Recorder, PrismGlass Cauchy AGSL, Punycode/CCCD Shield, Local AES-256-GCM `.kxv` Vault + Decoy PIN, Anti-Recall Vault, Smart Call Shield), upgraded to Aurora X0R v5.1. | `PASS` (Gradle + `ZaloExclusiveStudiosTest` + `ZaloPrismGlassTest` + `ZaloExtensionSyncTest`) |
| **Locket Widget** *(65 modular patches · Pure Native 2.2.3)* | `LocketFlagshipSuites.kt`, `LocketNative223ConfigBridge.java`, `Wave9HermesRewriter.kt`, `LocketUsernameLookup.java`, `LocketAccentColorEngine.java`, `LocketMediaListenerService.java`, `ProCameraStudioPatch.kt`, `CustomLut3DStudioPatch.kt`, `BurstPhotoboothPatch.kt`, `ProColorToneStudioPatch.kt`, `LocketWrappedStatsPatch.kt`, `StoryCardStudioPatch.kt`, `VipWidgetStudioPatch.kt`, `AppIconStudioPatch.kt` | Upgraded to Pure Native Kotlin `2.2.3` (`O(1)` `LocketNative223ConfigBridge` + 138 live bilingual `LocketPatchFeature` controls + 22 creative studios + D8/ART clobber-guarded RC hook), upgraded to Aurora X0R v5.1. | `PASS` (Gradle + `LocketWave12EnginesTest` + `LocketWave13EnginesTest` + `ExtensionSyncTest`) |
| **Netflix** *(72 modular patches · clean-room `libkxguard.so`)* | `NetflixFlagshipSuites.kt`, `native/kxguard/`, `NetflixPolicyBinder.kt`, `NetflixGenreCatalog.java`, `kazexor_genre_catalog.json` (382 genres / 12 groups), `NetflixAutoSkipper.java`, `NetflixRotationLock.java`, `NetflixPlayerToolbox.java` | 72 modular Studio & Feature patches + clean-room W^X 16 KB BTI/PAC AArch64 `libkxguard.so` (Widevine L1 intact), external/dual `.srt/.vtt` subtitles, `[CC/SDH]` cleaner, Anti-Spoiler blur, IMDb/Fansub chip, 5-Band Cinema EQ, and Aurora X0R v5.1. | `PASS` (Gradle + `test_kxguard_host.c` + `NetflixCleanRoomTest` + `NetflixExtensionSyncTest`) |
| **Google Photos** *(35 consolidated patches · 56 live features · 8.3.0 · 32 Studios)* | `PhotosPatchKernel.kt`, `PhotosWave25EcosystemApexPatches.kt`, `PhotosWave26SignatureApexPatches.kt`, `PhotosCreationsArchiveEngine.java`, `PhotosWave26SignatureEngine.java`, `PhotosDeviceProfileEngine.java`, `PhotosMicroGMddBridge.java`, `PhotosCleanShareProvider.java`, `PhotosStorageHygieneEngine.java`, `PhotosPerceptualHygieneEngine.java`, `PhotosMotionPhotoEngine.java`, `PhotosTimestampAndFrameEngine.java`, `PhotosLocalVaultEngine.java`, `PhotosMediaConverterEngine.java`, `PhotosBackupHealthMonitor.java`, `PhotosTimelineSqlRewriter.java`, `PhotosViewerGesturesController.java`, `PhotosVideoPlaybackController.java`, `PhotosExifHudController.java`, `PhotosBottomNavController.java`, `PhotosIconManager.java` | 35 consolidated patches (all 56 live features preserved) verified on `8.3.0.1035852144` (`52801743`) with zero hardcoded R8, 3-Layer Play Protect Guard (`#173`), Smart Backup Grace Window, Quick Share Profiles, Filename-to-EXIF Date/GPS Restorer, Immich/WebDAV NAS Bridge, Smart Screenshot Auto-Expiry, `PhotosMicroGMddBridge` + Proactive AI/MDD Prefetcher, Pro AI Video Boost & Relighting, Local Face Clustering, RAW Retention & Locked Folder Guard, Restore Creations Archive, Floating Pill Dock & Story Typography, External SD & USB OTG Bridge, and 32 Quick Studios. | `PASS` (Gradle + `113/113` Photos JUnit + `PhotosExtensionSyncTest` + Morphe CLI `35/35` + `12/12` DEX + Android 15 device `49d8c506`) |

---

## 3. Class B & C — Retained Prebuilt Binary, Framework & Historical Inspiration Attribution

All `31` previously upstream-derived Kotlin/Java source files across Zalo, Google Photos, Netflix, and Locket Widget, plus the previously bundled `libnfkill.so` native binary and `PatchListGenerator.kt` template, have been completely replaced by clean-room KazeXor implementations (`modified_by=0`, `0` third-party prebuilt binaries verified by `scripts/provenance_attribution_gate.py --strict` and `NetflixExtensionSyncTest`). Full ecosystem research inspirations and historical attributions are preserved transparently below and in [`docs/UPSTREAM.md`](UPSTREAM.md):

| Application | Retained Prebuilt / Ecosystem Reference | Clean-Room KazeXor Replacement & Consolidation |
| :--- | :--- | :--- |
| **Zalo** (`20p` flagship · `141 -> 20`) | Ecosystem research references (`Nezumi-2711/morphe-patches`, `zeldrisho/morphe-patches`, etc.; `QWEA0/Liquid-Glass-Android` replaced; S3 `MediaVaultPatch` removed) | Consolidated `141 -> 20` flagship suites (`0` feature loss); purged experimental S3 overlap in favor of Local AES-256 `.kxv` Vault + Decoy PIN; added VietQR 45+ VN Bank Guard, Privacy Mosaic & CCCD Studio, Work Quiet Schedule & VIP Bypass, and Aurora X0R v5.0 Spatial Glass Hub. |
| **Locket Widget** (`65p` flagship · `2.4.1`) | 100% clean-room KazeXor architecture (`modified_by=0`; `RyuuseiAkira/locket-patches` historical HBC reference) | Consolidated flagship suites (`0` feature loss); unified duplicate `NotificationListenerService`; clean-room `Wave9HermesRewriter`, `LocketNative223ConfigBridge`, `LocketUsernameLookup`, `LocketAccentColorEngine`, and Aurora X0R v5.1 Spatial Glass Hub. |
| **Netflix** (`14p` flagship · `71 -> 14`) | Ecosystem research references (`semicoloncolonel/mobile-morphe-patches`, `ajstrick81/morphe-androidtv-patches`; legacy `libnfkill.so` & `hidden_genres.tsv` permanently replaced) | Consolidated `71 -> 14` flagship suites (`0` feature loss); replaced prebuilt `libnfkill.so` with clean-room W^X 16 KB BTI/PAC `libkxguard.so`; structured JSON genre catalog; clean-room `NetflixPolicyBinder` and Aurora X0R v5.0 Spatial Glass Hub. |
| **Google Photos** (`19p` flagship · `38` live controls) | Ecosystem research references (`Akash-Sriram/*`, `bearinmindcat/morphe-patches`, `lokesh-sparrow/loki-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `hmy0901/GPhotos-MediaScanner`) | Consolidated overlapping patches (`34 -> 19`) with zero real feature loss; built 9 original clean-room engines (`PhotosCleanShareProvider`, `PhotosStorageHygieneEngine`, Blocklist+MediaStore `PhotosTimelineSqlRewriter`, 6 Vector Adaptive Icons, MX Viewer Gestures, Media3/ExoPlayer Video Speed/Loop/Autoplay Guard, Live EXIF HUD, Bottom Nav Customizer, Smart Video Backup Cap) alongside wait-free `PhotosDeviceProfileEngine`. |

---

## 4. Class C — Reused Framework & Third-Party Libraries

- **Morphe Toolchain (`GPL-3.0`):** `MorpheApp/morphe-patcher` (`app.morphe.patches` Gradle plugin `2.1.2`) and `@MorpheApp/changelog` semantic-release plugin (catalog serialization replaced by clean-room `PatchCatalogExporter.kt`).
- **Clean-Room Native Guard (`GPL-3.0`, KazeXor Original):** `patches/src/main/resources/netflix/native/arm64-v8a/libkxguard.so` (built reproducibly from `native/kxguard/kxguard.c`, `kx_a64_reloc.h`, `kx_policy.h` via `native/kxguard/build_kxguard.py`; 16 KB `PT_LOAD`-aligned, BTI/PAC/RELRO/BIND_NOW, zero permanent `RWX` pages).
- **MicroG-RE (`Apache-2.0`):** `MorpheApp/MicroG-RE` integration for side-by-side non-root Google services on Google Photos and Zalo Drive/Maps backup.
- **Third-Party Reference Taxonomies:** `ClearURLs/Rules` (`LGPL-3.0`) and Unicode CLDR metadata (`Unicode-3.0`).

---

## 5. Class D & E Removals & Portfolio Consolidation (`v1.92.0` – `v1.96.0`)

To eliminate overlapping third-party app bundles, inflated patch counts, copied code, and policy-violating implementations, the following removals were permanently executed:

1. **15 Overlapping Community Apps Deleted (`v1.96.0`, `-953` patches):** Removed **CapCut** (`79p`), **Chess.com** (`61p`), **Discord** (`60p`), **Duolingo** (`11p`), **Facebook** (`169p`), **Facebook Lite** (`9p`), **Gmail** (`20p`), **Google Maps** (`107p` + `maps-car`), **Instagram** (`58p`), **Messenger** (`85p`), **SoundCloud** (`79p`), **Spotify** (`69p`), **Threads** (`73p`), **TikTok** (`20p`), and **Tinder** (`53p`) — along with all 16 extension modules, 7 resource directories, per-app docs, and legacy scraped registry dumps — after cross-checking against the live 777-bundle `morphe-patches.software` catalog so KazeXor does not duplicate or outrank dedicated original community authors.
2. **30-App Earlier Consolidation (`9147003e` & `1d30613d`):** Removed 29 applications in `v1.93.0` plus InShot in `v1.95.0`.
3. **Policy-Violating & Copied Patch Purges (`edb3b886`):** Removed Google Photos `photosSpoofFeaturesPatch`, all 12 copied `capcut/pro/` files, and all previously present View-Once/screenshot/paywall bypasses.
4. **Unlicensed (`NONE`/`NOASSERTION`) Exclusion:** Enforced programmatically by `scripts/feature_gap_gate.py --strict` via a positive SPDX license allowlist (`GPL-3.0`, `LGPL-3.0`, `MIT`, `Apache-2.0`, `BSD-2/3-Clause`, `ISC`, `CC0-1.0`).


### Spotify X0R Suite — 47 Clean-Room Patches (2026-12-13)
- Target: `com.spotify.music` `9.2.8.2987` (`minAPI24`, SHA-256 `E1E2008E305724928F16DB980CCE2FDEA03B6BC4AD3A4747C1CA89C60D7FCD9F`).
- Sources: `patches/src/main/kotlin/app/zaxor/patches/spotify/**` (47 modular patches) and `extensions/spotify/src/main/java/app/zaxor/extension/spotify/**` (integrating `shared-ui` Aurora X0R v5.1).
- Origin: 100% clean-room original KazeXor engineering from first-principles DEX/resource analysis of stock `9.2.8.2987` (`dexlib2` + `aapt2`). No third-party Spotify patch source code, fingerprints, or algorithms were copied or translated; zero patch name collisions across all 242 external entries in `docs/FEATURE_GAP_MATRIX.json` (verified by `SpotifyPatchLogicTest`); zero raw reflection; zero root/Xposed APIs; zero payment/DRM/entitlement bypasses.
- External dependencies: Morphe patcher/framework (`GPL-3.0`, build-time), KazeXor `shared-ui` Aurora X0R v5.1 (`GPL-3.0`, first-party), standard Android API 26+ SDK classes (`AudioManager`, `AudioDeviceCallback`, `AudioEffect`, `SensorManager`, `Window.Callback`, `ShortcutManager`), and test-only `junit:junit:4.13.2` (`EPL-1.0`) + `org.json:json:20240303` (`JSON License`).

### Messenger X0R Suite — 151 Clean-Room Patches (2026-12-13)
- Target: `com.facebook.orca` `590.0.0.61.199`.
- Sources: `patches/src/main/kotlin/app/zaxor/patches/messenger/**` and `extensions/messenger/src/main/java/app/zaxor/extension/messenger/**` (integrating `shared-ui` Aurora X0R v5.1).
- Origin: 100% clean-room original KazeXor engineering (`modified_by=0`, zero copied upstream Kotlin/Java/XML sources, zero root/Xposed APIs).

### Instagram X0R Suite — 42 Clean-Room Patches (2026-12-13)
- Target: `com.instagram.android` `458.0.0.58.163`.
- Sources: `patches/src/main/kotlin/app/zaxor/patches/instagram/**` and `extensions/instagram/src/main/java/app/zaxor/extension/instagram/**` (integrating `shared-ui` Aurora X0R v5.1).
- Origin: 100% clean-room original KazeXor engineering (`modified_by=0`, zero copied upstream Kotlin/Java/XML sources, zero root/Xposed APIs).
