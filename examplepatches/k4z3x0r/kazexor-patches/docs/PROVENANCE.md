# KazeXor Patches — Provenance, Originality & Classification Ledger

> **Focused 4-App Portfolio:** **4 Applications · 408 Patches · 4 Extension Modules + `shared-ui`**  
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
| **Aurora X0R v4.0 Design System** | `shared-ui/src/main/java/app/zaxor/aurora/AuroraGraphics.java` (1,120 LOC), `AuroraComponents.java` (1,289 LOC), `AuroraThemeStudioDialog.java` (1,143 LOC), `AuroraPerformanceGovernor.java` (186 LOC), `AuroraConfig.java` (1,166 LOC) | Provides a unified, live-toggleable in-app control hub across all 4 apps without root or Xposed: `0.25x` quarter-resolution AGSL `RuntimeShader` with zero-allocation `RadialGradient` fallback on Android 8–12, GPU blur driver probe for Android 17+, 14 WCAG 2.2 AA themes, thermal/frame-budget governor, and `X0R1` CRC32 theme share codes. | `PASS` (`:shared-ui:test`, `aurora_performance_gate.py`, AnimalSniffer API 26, Android 15 physical QA) |
| **222-Language Offline Localization Engine** | `AuroraGlobalStrings.java` (8,790 LOC), `AuroraLocaleRegistry.java` (293 LOC), `AuroraLocaleSearchEngine.java` (270 LOC), `AuroraLanguagePackManager.java` (243 LOC), `AuroraI18n.java` (474 LOC) | Translates Patch Settings across 222 distinct languages + 26 regional/script variants (248 locales, 17 RTL, 50,592 strings) with diacritic-free multi-script offline search, BiDi isolation (`\u2066...\u2069`), and strict host-app locale isolation. References Unicode CLDR metadata (Unicode License v3). | `PASS` (`localization_quality_gate.py --strict`, `translation_review_gate.py`, 0 errors) |
| **Smart Support Center & `AuroraRedactor`** | `AuroraSupportCenterDialog.java` (1,074 LOC), `AuroraDiagnosticReport.java` (935 LOC), `AuroraRedactor.java` (218 LOC) | Offline-capable crash/exit diagnostics (`ApplicationExitInfo` API 30+), Safe Recovery Mode, TXT/JSON/ZIP export, and linear `O(N)` regex-safe PII/token/cookie scrubber with zero background telemetry. | `PASS` (`support_center_gate.py --strict` 4/4 apps, `test_diagnostic_processor.py`) |
| **D8 `RETURN_VOID` Register Safety Guards** | `patches/src/main/kotlin/app/zaxor/patches/shared/ReturnVoidSafety.kt` (96 LOC), `ReturnHookSafety.kt` (33 LOC) | Statically inspects DEX instruction register liveness to prevent D8/R8 parameter-register clobbering (`VerifyError`) when injecting hooks before `RETURN_VOID`. | `PASS` (`ReturnVoidSafetyTest.kt`, `verify_return_hooks_audit.py --strict`) |

### 2.2 Independently Developed Application Modules

| Application | Original KazeXor Source Files | Independent Technical Contribution | Verification Status |
| :--- | :--- | :--- | :--- |
| **Zalo** *(Original modules within 142-patch suite)* | `PhishingLinkGuardPatch.kt`, `ChatEntityExtractorPatch.kt`, `ImageOcrPatch.kt`, `OledNightDimmerPatch.kt`, `ChatScreenGlassPatch.kt`, `ConversationGlassMenuPatch.kt`, `JavaAudioCaptureSession.java` | SSRF-hardened `HEAD`-only phishing/Punycode link guard; offline bank STK / phone / tracking-code entity extractor; on-device image OCR & VietQR decoder; zero-overlay-permission OLED Night Dimmer; floating Liquid Glass chat classifier with inline drag-reorder; pure-Java call audio capture (`#6`). | `PASS` (Gradle + `ZaloExtensionSyncTest` + `JavaAudioCaptureSessionTest` + `ChatHeadActionTest`) |
| **Locket Widget** *(Original studios within 133-patch suite)* | `ProCameraStudioPatch.kt`, `CustomLut3DStudioPatch.kt`, `BurstPhotoboothPatch.kt`, `ProColorToneStudioPatch.kt`, `LocketWrappedStatsPatch.kt`, `StoryCardStudioPatch.kt`, `VipWidgetStudioPatch.kt`, `AppIconStudioPatch.kt`, `NoCropGalleryFitPatch.kt`, AVC video transcoder (`123f177b`) | Interactive Camera Studio Pro (15 GPU filters, 3D LUT `.cube` loader, Burst Photobooth, RGB Ring Light, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), empirical HEVC-to-AVC upload transcoding, offline Wrapped statistics & Memories Heatmap, 9:16 Story Card Studio, and VIP Widget Studio. | `PASS` (Gradle + 35+ Locket JUnit suites incl. `HermesHbc96Test` & `VideoUploadPatchTest`) |
| **Netflix** *(Original studios within 74-patch suite)* | MX-Player gesture controller, A-B loop engine, WCAG subtitle backdrop studio, Cinema Audio DSP, Smart 120Hz Browse / 60Hz Playback thermal governor, translucent orientation guards | Independently developed playback ergonomics, subtitle/audio studios, and thermal refresh governor preserving Widevine L1 and 16 KB ELF compliance. | `PASS` (Gradle + `NetflixExtensionSyncTest` + Morphe CLI `9.95.0 build 3 74836`) |
| **Google Photos** *(Original privacy/lock utilities within 59-patch suite)* | Lossless ITU-T T.81 JPEG EXIF/GPS scrubber, zero-scratch ART hook guards, PBKDF2-100k App Lock, Aurora X0R v4.0 hub | Privacy-focused non-spoofing utilities with zero Pixel hardware or unlimited-storage entitlement bypasses. | `PASS` (Gradle + `PhotosExtensionSyncTest` + `PhotosExtensionLogicTest`) |

---

## 3. Class B — Attributed Derivatives with Substantial KazeXor Improvements

Where patches within the 4 retained apps build on GPL-3.0-compatible upstream work, KazeXor explicitly credits the original repositories ([`docs/UPSTREAM.md`](UPSTREAM.md)) and documents the substantial engineering changes made here:

| Application | Primary Upstream Origins | Specific Upstream Limitations Addressed | Substantial KazeXor Modifications & Evidence |
| :--- | :--- | :--- | :--- |
| **Zalo** *(Core hooks within `142p`)* | `Nezumi-2711/morphe-patches`, `zeldrisho/morphe-patches`, `PATCoder97/morphe-zalo-tp75`, `rustybrozen/anhpan-patches`, `segfawlt/morphe-patches-zalo`, `MrZen287/zensetting-patches`, `mnhqngl/quang-patches`, `ElectroHeavenVN/morphe-patches`, `QWEA0/Liquid-Glass-Android` (MIT) | Native JNI call recording caused crashes (`#6`); `QuickCommentView.R6` D8 register clobber caused `VerifyError` (`#22`); exact-equality overlay flags froze Chat Heads (`#30`); Android 13–15 muted microG OAuth consent notifications (`#27`). | Replaced native audio JNI hook with pure-Java `JavaAudioCaptureSession` (`#6`); fixed `R6` `VerifyError` and bitmask-delta `ChatHeadAction` (`#22`/`#30`); added foreground resumed-Activity OAuth consent launch (`#27`) + 4-view `WallCommentPhotoPicker` (`#20`) + original security/OCR/dimmer modules. |
| **Locket Widget** *(Core hooks within `133p`)* | `RyuuseiAkira/locket-patches`, `toidicakhia/morphe-app-patches` | Multiple independent HBC passes and version-pinned bytecode offsets increase patch time and drift risk; photo-mode zoom stalled CameraX YUV streams (`#32`); HEVC uploads failed on some feeds. | Unified into a single-pass offset-free HBC v96 session with live toggles, fixed `#32` zoom freeze & clamp, added empirical HEVC-to-AVC upload transcoding (`123f177b`), and layered 22 interactive KazeXor camera/analytics studios. |
| **Netflix** *(Base hooks within `74p`)* | `semicoloncolonel/mobile-morphe-patches`, `ajstrick81/morphe-androidtv-patches` | Base bundle lacked unified in-app settings, thermal refresh scaling, translucent orientation safety, and verified 16 KB ELF alignment for Android 15–18. | Preserved Widevine L1 intact; verified 16 KB `PT_LOAD` ELF alignment on `libnfkill.so`; expanded with MX-Player swipe gestures, A-B loop, WCAG subtitle backdrop, Cinema Audio DSP, thermal refresh governor, and Aurora X0R v4.0. |
| **Google Photos** (`59p`) | `Akash-Sriram/morphe-patches`, `Akash-Sriram/morphe-google-photos`, `bearinmindcat/morphe-patches`, `lokesh-sparrow/loki-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `hmy0901/GPhotos-MediaScanner` | Upstream Photos bundles center on Pixel hardware/unlimited-storage spoofing; v8.3 timeline SQL queries required safer rewriting; zero-scratch ART hooks failed verification. | Purged `photosSpoofFeaturesPatch` completely (`edb3b886`); hardened v8.3 `PhotosTimelineSqlRewriter`, zero-scratch ART hooks, lossless ITU-T T.81 JPEG EXIF/GPS scrubber, PBKDF2-100k App Lock, and Aurora X0R v4.0. |

---

## 4. Class C — Reused Framework & Third-Party Libraries

- **Morphe Toolchain (`GPL-3.0`):** `MorpheApp/morphe-patcher` (`app.morphe.patches` Gradle plugin `2.1.2`), `MorpheApp/morphe-patches` architectural patterns, and `@MorpheApp/changelog` semantic-release plugin.
- **MicroG-RE (`Apache-2.0`):** `MorpheApp/MicroG-RE` integration for side-by-side non-root Google services on Google Photos and Zalo Drive/Maps backup.
- **Third-Party Libraries & Data:** `QWEA0/Liquid-Glass-Android` (`MIT`), `ClearURLs/Rules` (`LGPL-3.0`), and Unicode CLDR metadata (`Unicode-3.0`).

---

## 5. Class D & E Removals & Portfolio Consolidation (`v1.92.0` – `v1.96.0`)

To eliminate overlapping third-party app bundles, inflated patch counts, copied code, and policy-violating implementations, the following removals were permanently executed:

1. **15 Overlapping Community Apps Deleted (`v1.96.0`, `-953` patches):** Removed **CapCut** (`79p`), **Chess.com** (`61p`), **Discord** (`60p`), **Duolingo** (`11p`), **Facebook** (`169p`), **Facebook Lite** (`9p`), **Gmail** (`20p`), **Google Maps** (`107p` + `maps-car`), **Instagram** (`58p`), **Messenger** (`85p`), **SoundCloud** (`79p`), **Spotify** (`69p`), **Threads** (`73p`), **TikTok** (`20p`), and **Tinder** (`53p`) — along with all 16 extension modules, 7 resource directories, per-app docs, and legacy scraped registry dumps — after cross-checking against the live 777-bundle `morphe-patches.software` catalog so KazeXor does not duplicate or outrank dedicated original community authors.
2. **30-App Earlier Consolidation (`9147003e` & `1d30613d`):** Removed 29 applications in `v1.93.0` plus InShot in `v1.95.0`.
3. **Policy-Violating & Copied Patch Purges (`edb3b886`):** Removed Google Photos `photosSpoofFeaturesPatch`, all 12 copied `capcut/pro/` files, and all previously present View-Once/screenshot/paywall bypasses.
4. **Unlicensed (`NONE`/`NOASSERTION`) Exclusion:** Enforced programmatically by `scripts/feature_gap_gate.py --strict` via a positive SPDX license allowlist (`GPL-3.0`, `LGPL-3.0`, `MIT`, `Apache-2.0`, `BSD-2/3-Clause`, `ISC`, `CC0-1.0`).
