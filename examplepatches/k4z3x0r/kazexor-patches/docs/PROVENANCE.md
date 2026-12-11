# KazeXor Patches — Provenance, Originality & Classification Ledger

> **Focused 4-App Portfolio:** **4 Applications · 71 Curated Flagship Suites · 4 Extension Modules + `shared-ui` + `native/kxguard/`** (`0` upstream-modified Kotlin/Java/C sources, `0` prebuilt third-party binaries, `0/71` exact patch-name collisions across 332 tracked external repos; 100% clean-room KazeXor)  
> **Upstream Repository Directory:** [`docs/UPSTREAM.md`](UPSTREAM.md) · **Legal Notices:** [`NOTICE`](../NOTICE) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md)

This document records the code-level provenance audit of every retained module in KazeXor Patches. It distinguishes independently developed KazeXor code from attributed open-source derivatives and framework infrastructure, and records the permanent removal of all 15 overlapping third-party app suites (`953` patches removed) plus 30 earlier consolidated apps.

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
| **Zalo** *(20-patch flagship suite · consolidated from 141, 0 feature loss + 8 exclusive studios)* | `ZaloFlagshipSuites.kt`, `ZaloVietQrStudio.java`, `ZaloBillSplitterStudio.java`, `ZaloCalendarMeetingExtractor.java`, `ZaloSmartCacheSweeper.java`, `ZaloPrivacyMosaicStudio.java`, `ZaloLocalKxvVault.java`, `ZaloWorkQuietSchedule.java`, `ZaloCommandStudiosDeck.java`, `ZaloI18n.java`, `PrismBackdropSampler.java`, `PrismOpticsRenderer.java`, `ZaloMicroGSupport.java`, `MapsMicroG.java`, `JavaAudioCaptureSession.java` | Consolidated `141 -> 20` curated zero-overlap flagship suites (`15` default ON, `5` opt-in OFF), permanently removed experimental S3 `MediaVaultPatch`, added 8 exclusive offline VN studios (45+ VN Bank VietQR CRC-16, Group Bill Splitter + VietQR, Zero-Perm Calendar Meeting Extractor, Schedule-Linked VIP-Skip Auto-Reply, Safe Cache Sweeper, Privacy Mosaic & CCCD Stamp, Local AES-256-GCM `.kxv` Vault + Decoy PIN, Work Quiet Schedule & VIP), upgraded Hub to Aurora X0R v5.0 Spatial Glass. | `PASS` (Gradle + `ZaloExclusiveStudiosTest` + `ZaloPrismGlassTest` + `ZaloExtensionSyncTest`) |
| **Locket Widget** *(18-patch flagship suite · consolidated from 132, 0 feature loss)* | `LocketFlagshipSuites.kt`, `Wave9HermesRewriter.kt`, `LocketUsernameLookup.java`, `LocketAccentColorEngine.java`, `LocketMediaListenerService.java`, `ProCameraStudioPatch.kt`, `CustomLut3DStudioPatch.kt`, `BurstPhotoboothPatch.kt`, `ProColorToneStudioPatch.kt`, `LocketWrappedStatsPatch.kt`, `StoryCardStudioPatch.kt`, `VipWidgetStudioPatch.kt`, `AppIconStudioPatch.kt` | Consolidated `132 -> 18` zero-overlap flagship suites (`16` default ON, `2` opt-in OFF) preserving all 130 live `LocketPatchFeature` controls, upgraded Hub & Studio dialogs to Aurora X0R v5.0 Spatial Glass with Safe Mode, Hook Health & `.kxprof` backup. | `PASS` (Gradle + `LocketCleanRoomTest` + `ExtensionSyncTest`) |
| **Netflix** *(14-patch flagship suite · consolidated from 71, 0 feature loss + clean-room `libkxguard.so`)* | `NetflixFlagshipSuites.kt`, `native/kxguard/`, `NetflixPolicyBinder.kt`, `NetflixGenreCatalog.java`, `kazexor_genre_catalog.json` (263 genres / 12 groups), `NetflixAutoSkipper.java`, `NetflixRotationLock.java`, `NetflixPlayerToolbox.java` | Consolidated `71 -> 14` zero-overlap flagship suites (`12` default ON, `2` opt-in OFF) preserving all 70 live `NetflixPatchFeature` controls, clean-room W^X 16 KB BTI/PAC AArch64 `libkxguard.so`, upgraded `NetflixSettingsDialog` & `NetflixPlayerToolbox` to Aurora X0R v5.0 Spatial Glass with Safe Mode, Hook Health & `.kxprof` backup. | `PASS` (Gradle + `test_kxguard_host.c` + `NetflixCleanRoomTest` + `NetflixExtensionSyncTest`) |
| **Google Photos** *(19-patch flagship suite · 38 live controls · 18 Studios)* | `PhotosPatchKernel.kt`, `PhotosDeviceProfileEngine.java`, `PhotosCleanShareProvider.java`, `PhotosStorageHygieneEngine.java`, `PhotosPerceptualHygieneEngine.java`, `PhotosMotionPhotoEngine.java`, `PhotosTimestampAndFrameEngine.java`, `PhotosLocalVaultEngine.java`, `PhotosMediaConverterEngine.java`, `PhotosBackupHealthMonitor.java`, `PhotosTimelineSqlRewriter.java`, `PhotosViewerGesturesController.java`, `PhotosVideoPlaybackController.java`, `PhotosExifHudController.java`, `PhotosBottomNavController.java`, `PhotosIconManager.java` | Consolidated `34 -> 19` zero-overlap flagship patches (`0` real features lost) while shipping **15 host-version-immune clean-room engines** inside 18 Quick Studios: Auto-Scrub EXIF/GPS Share, Motion Photo MP4 Extractor & Ultra HDR Gainmap Lab, 3-zone SHA-256 + Offline Perceptual dHash/Laplacian Blur Cleaner + API 30+ System Trash, Batch EXIF Date Fixer & Film Frame Studio, Portable AES-256-GCM `.kxv` Vault, HEIC→JPEG & Lossless Video Trimmer, Live 4K Backup & MicroG Health Monitor, Timeline Filter v2, 6 Vector Adaptive Icons, MX Viewer Gestures, Video Speed/Hold-2x/Loop/Autoplay Guard, Live EXIF HUD, Bottom Nav Customizer, and Smart Video Backup Cap. | `PASS` (Gradle + `35/35` Photos JUnit + `PhotosExtensionSyncTest` + `PatchNameOriginalityTest`) |

---

## 3. Class B & C — Retained Prebuilt Binary, Framework & Historical Inspiration Attribution

All `31` previously upstream-derived Kotlin/Java source files across Zalo, Google Photos, Netflix, and Locket Widget, plus the previously bundled `libnfkill.so` native binary and `PatchListGenerator.kt` template, have been completely replaced by clean-room KazeXor implementations (`modified_by=0`, `0` third-party prebuilt binaries verified by `scripts/provenance_attribution_gate.py --strict` and `NetflixExtensionSyncTest`). Full ecosystem research inspirations and historical attributions are preserved transparently below and in [`docs/UPSTREAM.md`](UPSTREAM.md):

| Application | Retained Prebuilt / Ecosystem Reference | Clean-Room KazeXor Replacement & Consolidation |
| :--- | :--- | :--- |
| **Zalo** (`20p` flagship · `141 -> 20`) | Ecosystem research references (`Nezumi-2711/morphe-patches`, `zeldrisho/morphe-patches`, etc.; `QWEA0/Liquid-Glass-Android` replaced; S3 `MediaVaultPatch` removed) | Consolidated `141 -> 20` flagship suites (`0` feature loss); purged experimental S3 overlap in favor of Local AES-256 `.kxv` Vault + Decoy PIN; added VietQR 45+ VN Bank Guard, Privacy Mosaic & CCCD Studio, Work Quiet Schedule & VIP Bypass, and Aurora X0R v5.0 Spatial Glass Hub. |
| **Locket Widget** (`18p` flagship · `132 -> 18`) | Ecosystem research references (`RyuuseiAkira/locket-patches`, `toidicakhia/morphe-app-patches`) | Consolidated `132 -> 18` flagship suites (`0` feature loss); unified duplicate `NotificationListenerService`; clean-room `Wave9HermesRewriter`, `LocketUsernameLookup`, `LocketAccentColorEngine`, and Aurora X0R v5.0 Spatial Glass Hub. |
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
