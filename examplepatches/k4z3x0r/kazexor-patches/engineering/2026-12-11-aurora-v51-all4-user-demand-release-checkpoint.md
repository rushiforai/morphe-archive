# Engineering Checkpoint — Aurora X0R v5.1 & All-4-App Everyday User-Demand Upgrade (`2026-12-11`)

- **Target Release:** `v1.102.0` (`dev -> PR -> main`)
- **Portfolio Shape:** Preserved ultra-clean **71 Curated Flagship Suites** across **4 apps** (`Zalo 20 · Google Photos 19 · Locket Widget 18 · Netflix 14`) with **Catalogue Pro (`[N Features] • ...`)** descriptions — zero micro-patch bloat, zero Rule 35 violations, zero external collisions.

## 1. Universal Core Upgrades (`shared-ui` — Aurora X0R v5.1)
1. **`AuroraPresetProfiles.java`:** 1-Tap Smart Scenarios (`Stealth Privacy Max`, `OLED True-Black & 120Hz Smooth`, `Work & Focus Mode`, `Battery & Bandwidth Saver`) with automatic pre-change `.kxprof` snapshot capture and **1-Tap Undo Last Preset (Rollback)**, wired into `AuroraHubChrome.buildHeroDashboard` and registered with applied-gated per-app handlers across all 4 apps.
2. **`AuroraCrashFlightRecorder.java`:** Bounded 8-event toggle trail + rapid crash-loop detector (`>= 2` faults within `20s`) identifying the most recently enabled feature culprit with 1-tap per-feature isolation (`AppFeatureIsolator`) and PII-redacted appendix inside `AuroraHookHealth`.
3. **`AuroraUpdateRadar.java`:** 100% user-initiated opt-in manual release checker inside `AuroraSupportCenterDialog` (zero background pings, strict HTTPS `raw.githubusercontent.com` host allowlist, 32 KB cap, exact semver comparator).

## 2. Per-App Everyday User-Demand Upgrades (100% Clean-Room, Strictly `isApplied`/Bitmask Gated)
- **Zalo (`20` Suites):**
  - `ZaloPdfDocumentStudio.java`: Multi-photo (1–12) to watermarked A4 PDF binder using stock Android `PdfDocument` (color / high-contrast document scan / diagonal CCCD anti-fraud stamp) saving to `Downloads/ZaloX0R_Docs` + 1-tap share.
  - `ZaloLinkInspectorStudio.java`: Interactive SSRF-hardened HEAD-only redirect tracer (blocks loopback/RFC1918/link-local), Punycode/VN-brand phishing risk scorer, and tracking-param stripper (`fbclid`, `utm_*`, `gclid`, `zarsrc`, `si`, `igsh`, `spm`).
  - `ZaloQuickTallyAndDigestStudio.java`: 100% offline Vietnamese group-chat digest & money tally parser (`150k`, `1tr5`, `2.25tr`, `500.000đ`) + clean links, VN phone numbers, and `@mention`/urgent action items.
- **Google Photos (`19` Suites):**
  - Integrated Xiaomi-12T-Pro verified `PhotosUniversalMetadataEngine.java` + `PhotosGeoCaptureGuardian.java` (lossless GPS/EXIF/XMP across `JPEG/MP4/PNG/WebP/GIF` + Real-Time Auto-Geo Upload Interceptor + 24-bit Animated WebP muxer).
  - `PhotosHardwareVideoCompressor.java`: Pure Android `MediaExtractor` + `MediaCodec` + `MediaMuxer` target-MB video compressor (`<15 MB / <25 MB / <50 MB`, macroblock-16 aligned, zero FFmpeg bloat) with automatic lossless GPS/date re-injection via `PhotosUniversalMetadataEngine`.
- **Locket Widget (`18` Suites):**
  - `LocketFilmRecipeBook.java`: 8 Fujifilm-style curated analog film recipes directly tuning live Pro Color Tone sliders + CRC-32 verified `KXFILM1:` recipe code export/import.
  - `LocketCollagePosterStudio.java`: 100% offline HD collage poster generator (`Polaroid 2×2/3×3 Grid`, `9:16 Aesthetic Story`, `35mm Sprocket Film Strip`) saving to `Pictures/LocketX0R_Posters`.
  - `LocketSharpBurstEngine.java`: Pure-Java 3×3 Laplacian variance sharpness ranker comparing 2–8 recent shots to find the sharpest anti-shake pick.
- **Netflix (`14` Suites — 100% Widevine-L1 Safe):**
  - `NetflixQuoteStudyLab.java`: In-player 1-tap Slow Replay (`-3s @ 0.75x` + speed restore), 500-quote offline study deck with 6s A-B study window jump, and RFC-4180 Anki/Quizlet `.csv` flashcard export.
  - `NetflixPerTitleMemory.java`: Per-title LRU-200 saved player profiles (`Speed + Audio DSP Preset + Night Dim`) switchable in 1 tap.
  - `NetflixBingeAnalytics.java`: Rolling 14-day local watch-time buckets, 7-day Unicode bar sparkline, and midnight-safe bedtime cutoff countdown badge.

## 3. Observed Verification Results
| Check | Status | Observed Evidence |
| :--- | :---: | :--- |
| Gradle 5-Module Tests + API 26 + `.mpp` Build | **PASS** | `:extensions:{zalo,photos,locket,netflix}:test`, `:patches:test`, `:patches:checkAndroidApi` (0 API 26 violations), `:patches:buildAndroid` (`patches-1.101.1.mpp`, `11,964,930` B), `57s` |
| All 9 Strict CI Quality Gates | **PASS** | `9/9 PASS` (`prod_files=866`, `sources=862`, `modified_by=0`, `patches=71`, `blockers=0`, `errors=0`, `warnings=0`, `scripts_unittest=36/36`) |
| Morphe CLI `--validate` (All 4 Real Stock `.apks`) | **PASS** | `Zalo 26.12.01` (16 patches + Clone), `Photos 8.3.0.1035852144` (Recommended + Clone + GmsCore + Icons), `Locket 1.247.3` (Recommended), `Netflix 9.95.0` (Recommended) — `0` failures (`71s`) |
| `zipalign -p 4` + `apksigner` v3 Verify (2 Clones) | **PASS** | `zalo-clone-signed.apk` (`129,116,825` B) & `photos-clone-signed.apk` (`75,202,147` B) both `Verified using v3 scheme: true` |
| Physical Device Live Smoke Test (`49d8c506` Xiaomi 12T Pro, Android 15 / SDK 35, `arm64-v8a`, non-root) | **PASS** | Installed side-by-side (`com.google.android.apps.photos.x0r` `PID=25839`, `com.zing.zalo.clone` `PID=26122`), both cold-launched cleanly beside untouched stock apps, `FATAL_MATCHES=0` |
| Live Runtime Smoke for Locket & Netflix | **NOT_RUN** | Stock `com.locket.Locket` & `com.netflix.mediaclient` intentionally untouched on user device per Rule 21; validated statically via Morphe `--validate`, R8, AnimalSniffer API 26, and full JUnit suites |
