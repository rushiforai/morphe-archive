# PatchLab App Updates & YouTube for Android TV 8.05.300 [Experimental] — Verification Report

- **Date:** 2026-12-13
- **Build Environment:** Local VPS (Ubuntu 24.04 x86_64, OpenJDK 21, Android SDK 35 / build-tools 35.0.0, Kotlin 2.5.0, Morphe CLI 2.7.0)
- **Active Limrun Instances After Runs:** **0**

## 1. Updated Target Compatibility & Summary

| App | Package | Target Version | Version Code | Min SDK | Experimental | Patches Applied | Signature (`apksigner`) |
|---|---|---|---:|---:|:---:|---:|---|
| **YouTube** | `com.google.android.youtube` | `21.49.128` | `1561319616` | 29 | No | 25/25 default (29/29 all) | Verified (minSdk 29) |
| **YouTube Music** | `com.google.android.apps.youtube.music` | `9.50.51` | `95051240` | 29 | No | 15/15 default (16/16 all) | Verified (minSdk 29) |
| **YouTube for Android TV** | `com.google.android.youtube.tv` | `8.05.300` | `805300320` | 29 | **Yes (`isExperimental = true`)** | 13/13 default | Verified (minSdk 29) |

## 2. Improvements Shipped

### YouTube (`21.49.128`, backwards-compatible with `21.49.124` / `21.46.x`)
- **R8-resilient fingerprints (`Fingerprints.kt`, `DisableAnalyticsPatch.kt`):** Removed hardcoded `name = "a"` from `FirebaseCollectionToggleFingerprint` (now matches `(Z)V`) and `LogSamplerEnabledFingerprint` (now matches `()Z` on `LogSamplerImpl`).
- **Coordinated telemetry trigger blocking:** Added `YouTubeLogSamplerTriggerFingerprint` matching `LogSamplerImpl.nativeTriggerCoordination` to block coordinated native telemetry sampling.
- **Manifest telemetry hardening (`DisableAnalyticsPatch.kt`):** Added `firebase_analytics_collection_enabled="false"`, `firebase_analytics_collection_deactivated="true"`, `google_analytics_adid_collection_enabled="false"`, `google_analytics_ssaid_collection_enabled="false"`, `google_analytics_default_allow_ad_personalization_signals="false"`, `android.net.http.EnableTelemetry="false"`, and disabled `AppMeasurementReceiver`, `AppMeasurementService`, `AppMeasurementJobService`, `LifeboatReceiver`, and `PhenotypeUpdateBackgroundBroadcastReceiver`.
- **CPU/battery & startup optimization (`PerformanceEnginePatches.kt`, `PerformanceEngine.java`):** Added `YouTubePrimesNativeCrashSidecarFingerprint` (`Primes-nativecrash-sidecar`) to skip spawning the high-priority Primes native-crash sidecar thread at startup, and expanded Cronet QUIC ad/telemetry host filtering (`google-analytics.com`, `fundingchoicesmessages.google.com`, etc.).

### YouTube Music (`9.50.51`, backwards-compatible with `9.47.53`)
- **LogSamplerImpl 9.50.51 fix & complete blocking (`DisableAnalyticsAndTelemetryPatch.kt`):** Fixed `MusicLogSamplerTriggerFingerprint` to match by `nativeTriggerCoordination` (`c()V` -> `d()V` in `9.50.51`), added register-safe `MusicLogSamplerEnabledFingerprint` (`c()Z`) hooking right before `return`, and made `MusicFirebaseCollectionToggleFingerprint` match `(Z)V` without hardcoded method names.
- **Manifest telemetry hardening (`DisableAnalyticsAndTelemetryPatch.kt`, `OptimizeStartupAndBatteryPatch.kt`):** Set `firebase_analytics_collection_enabled="false"` alongside `firebase_analytics_collection_deactivated="true"` and `android.net.http.EnableTelemetry="false"`.
- **Network & Cronet optimization (`OptimizeNetworkAndQuicPatch.kt`):** Expanded `BLOCKED_QUIC_HINT_HOSTS` and added `MusicCronetTelemetryListenerFingerprint` to skip per-request Cronet `RequestFinishedInfo` telemetry listeners when Network/QUIC optimization is enabled.
- **AI DJ — Signature Experience v3.1 (`extensions/ai-dj/`, `AiDjSignaturePatch.kt`):**
  - **Concurrency & Audio Reliability (`DjOrchestrator.java`, `DjAudioMixer.java`, `DjAudioEngine.java`, `DjCore.java`):** Fixed single-threaded `timerPool` starvation during DJ speech (dispatched blocking playback onto `speechPool` so `monitorSessionTick()`, smooth cross-fades, and track handoffs continue running during pre-transition intros), added generation-fenced anti-stuck-ducking in `DjAudioMixer`, added automatic `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` fallback when 0 in-process tracks are bound, added leading/trailing TTS silence trimming, 24-bit PCM & 32-bit IEEE Float WAV decoding, playback-head-aware Bluetooth drain, and accurate position-based listen-completion tracking.
  - **Brain, Prefetch & Same-Origin Key Sharing (`DjSecurity.java`, `VoiceProviderManager.java`, `LlmProviderConfig.java`, `DjOrchestrator.java`):** Wired `share_brain_key_voice` strictly for same-vendor/same-origin providers (Gemini ↔ Gemini, OpenAI ↔ OpenAI), fixed Gemini URL normalization (`resolvedEndpointUrl()` & `resolvedModelsListUrl()`), enabled zero-latency pre-transition TTS prefetch even without a configured LLM Brain, enforced language checks on anti-repetition regens, guaranteed `"Hablar ahora"` never falls back to silence, and enriched mood/time-aware local host scripts.
  - **Console, Pill & Settings UX (`DjConsoleSheet.java`, `DjSettingsDialog.java`, `DjUiController.java`, `DjBrandViews.java`):** Expanded the DJ console mood selector to all 8 moods (`Auto`, `Fiesta`, `Chill`, `Noche`, `Entreno`, `Viaje`, `Enfoque`, `Nostalgia`), added `"Indicación al DJ"` free-form prompt bar with quick suggestions, transformed the primary action button into active **`Detener voz`** while speaking (and pill long-press stops speech when speaking), added live engine subtitle & `⚡ Lista` prefetch badge, exposed 1-tap LLM provider presets (Gemini, OpenAI, Claude, DeepSeek, OpenRouter, Groq, Mistral, Together, Ollama, LM Studio, vLLM), exposed Brain Fallback + `"Probar JSON"` in advanced settings, and added the shared-key toggle.

### YouTube for Android TV (`8.05.300`) — Marked **Experimental** (`isExperimental = true`)
Marked experimental in `AppCompatibilities.youtubeTv()` (`AppTarget(isExperimental = true)`) and tagged `[Experimental]` across all 13 patches:
1. **PatchLab TV core & settings** (`Settings`) — Native DEX extension (`patchlab-youtubetv-ext.dex`, `56.8 KB`), `window.PatchLabTV` bridge via `JavascriptInjectorImpl`, `WebContentsObserverProxy` hooks, and native D-Pad `PatchLabTvSettingsDialog` with `EXPERIMENTAL` badge, category sections, Reset Defaults, and trigger via `MENU` / `SETTINGS` / `INFO` / `PROG_BLUE` / `F12` **or Long-Press `BACK`** (for minimalist Chromecast/Google TV remotes).
2. **Remove ads** (`Ads`) — Strips ads across `JSON.parse`, `Response.json`, `Response.text`, `XMLHttpRequest.responseText`, and SSR globals (`ytInitialPlayerResponse` / `ytInitialData`) + active video ad-skip failsafe.
3. **SponsorBlock** (`SponsorBlock`) — 7 configurable categories (`sponsor`, `selfpromo`, `intro`, `outro`, `interaction`, `preview`, `music_offtopic`) + optional **DeArrow** clean crowd-sourced titles via CORS-free native `PatchLabTvHttp`.
4. **Return YouTube Dislike** (`Interaction`) — Native CORS-free HTTPS lookups injecting formatted dislike counts onto TV Dislike buttons.
5. **Video codec & HDR override** (`Video`) — Hooks `HTMLMediaElementExtension.canPlayType` to choose `Auto`, `VP9 (No AV1)`, `H.264 / AVC`, or `SDR (No HDR)`.
6. **Hide Shorts and promos** (`Layout`) — Hides Premium upsells/mealbars/surveys and adds Shorts hiding toggle.
7. **Background playback** (`Playback`) — Keeps audio active by suppressing background freeze, blur, and visibility-hidden transitions.
8. **Skip startup splash screen** (`Performance`) — Removes `Shell_loadSplashScreenWebContents` and sets `cobalt.ENABLE_SPLASH_SCREEN=false`.
9. **Optimize performance and memory** (`Performance`) — Tunes Chrobalt `getJavaSwitches()` (QUIC, mmap font cache, 64 MB HTTP cache, memory eviction).
10. **Disable analytics and telemetry** (`Privacy`) — Blocks `AdvertisingId.refresh()`, suppresses `CrashAnnotatorImplFirstParty`, strips `AD_ID`, sets `EnableTelemetry=false`, disables background telemetry receivers.
11. **Allow screenshots and screen recording** (`Interaction`) — Clears secure flag on `VideoSurfaceView`.
12. **Allow install on phones and tablets** (`Misc`) — Sets `android.software.leanback` `required="false"`.
13. **Change package name** (`Misc`) — Side-by-side install under `app.patchlab.android.youtube.tv`.

## 3. Final Verification Results (Limrun Android 15 + Bytecode + V8)

### YouTube `21.49.128` (`app.patchlab.android.youtube`) — Limrun Android 15 (SDK 35)
- **Cold Start:** `525 ms` · **PSS Memory:** `465,790 KB` (~5.7 MB lower than pre-hardening build) · **Fatal Crashes:** `0`
- **Live Logcat Verified:** `I FA: App measurement deactivated via the manifest`, `PerformanceEngine v2 initialized`, `Primes-nativecrash-sidecar` not spawned, `PatchLab-Spoof: VISIONOS_1.06`, `PatchLab-RYD` inline dislike pill (`20,182,738` likes / `453,551` dislikes), `PatchLab-SB` active.

### YouTube Music `9.50.51` (`app.patchlab.android.apps.youtube.music`) + AI DJ v3.1 — Limrun Android 15 (SDK 35) & JVM Unit Tests
- **Cold Start:** `480 ms` (v3.1 run; `359 ms` baseline) · **PSS Memory:** `296,768 KB` · **Fatal Crashes:** `0`
- **JVM Unit Tests (`AiDjJvmTest`):** PASS — silence trimming (`1200ms -> 569ms`), 16-bit/24-bit PCM & 32-bit IEEE Float WAV decoding, broadcast DSP across all 4 cabin styles, perceptual dB ramp, non-pumping sidechain hold/release, 15x multithreaded `duckForSpeech` vs `restoreImmediately` concurrency race test, and Gemini/Groq/OpenRouter URL normalization.
- **Live Logcat & UI Verified on Limrun Android 15:** `I FA: App measurement deactivated via the manifest`, `PatchLabMusic` + MicroG-RE `gservices` OK, floating **AI DJ** pill opened redesigned 8-mood console (`Auto`, `Fiesta`, `Chill`, `Noche`, `Entreno`, `Viaje`, `Enfoque`, `Nostalgia`), `"Indicación al DJ"` dialog with suggestion chips, live ducking mix test passed (`Mezcla OK (3175 ms) · Ducking: 24% → Restaurado: 100%`), and Settings opened cleanly with `"Preset rápido de proveedor"` and `"Compartir clave API entre Cerebro y Voz"`.

### YouTube for Android TV `8.05.300` (`app.patchlab.android.youtube.tv`) `[Experimental]`
- **Morphe Metadata & Bytecode Audit:** PASS — `list-patches -x` confirms `isExperimental = true`; 13/13 patches applied; 10/10 `PatchLabTvPrefs` gates and `HTMLMediaElementExtension.canPlayType -> filterCanPlayType` verified via `dexdump`.
- **V8 Runtime Integration Tests (`PatchLabTvScript` v2):** PASS — SSR (`ytInitialPlayerResponse`) & XHR ad stripping, DeArrow title replacement, SponsorBlock `preview` skip, RYD badge (`420K`), and `1.25x` playback speed all passed.
- **Limrun Android 15 Live Extension Harness:** PASS — `EXPERIMENTAL` badge, category headers, SponsorBlock sub-toggles, DeArrow, Reset Defaults rendered cleanly via `KEYCODE_MENU`; all 4 `filterCanPlayType` modes (`auto`, `vp9`, `h264`, `no_hdr`) passed (`CODEC_TESTS_PASS=true`); Chrobalt switches applied; live Android 15 HTTPS calls to SponsorBlock, RYD, and DeArrow succeeded with **0 HTTP errors** and **0 crashes**.
- **Emulator ABI Note:** Google ships YouTube for Android TV `8.05.300` as 32-bit `armeabi-v7a` only, while Limrun cloud emulators (`limdroid_x86_64_only`) are 64-bit only (`abilist=x86_64,arm64-v8a`), so full native `libchrobalt.so` validation remains pending on physical Android TV / `armeabi-v7a` hardware (reflected by `isExperimental = true`).
