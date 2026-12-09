# PatchLab — YouTube 21.49.124 Major Update Architecture & New Patches

## 1. Target APK Validation

| Field | Verified Value |
|---|---|
| Package | `com.google.android.youtube` |
| Version Name | `21.49.124` |
| Version Code | `1561319576` |
| `minSdkVersion` / `targetSdkVersion` | `32` / `37` |
| Architectures | `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` |
| Signing Scheme | Google Inc. v3 + v3.1 + SourceStamp |
| v3.1 Signer SHA-256 | `5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6` |
| APKM SHA-256 | `e9705e8c0490a970b5abd6fdc9aa34265adf663e7989eeca674d37f017c56563` |

Backwards compatibility with `21.46.523` (`1561314016`) and `21.46.524` (`1561314026`) is preserved in `AppCompatibilities.kt`.

## 2. Compatibility Changes Identified in YouTube 21.49.124

1. **Removed legacy Views (`ClingTutorialView`, `ClingView`, `CompactYpcOfferModuleView`):**
   - `HidePromosAndPopupsPatch.kt` and `RemoveAdsPatch.kt` now guard those hooks with `classDefByOrNull(...) != null` so `21.46.x` continues hiding them while `21.49.124` patches cleanly without fingerprint failure.
2. **RxJava `BehaviorProcessor` (`StabilityAndStartupPatch.kt`):**
   - In `21.49.124`, `BehaviorProcessor` (`Lbxpx;`) exposes two zero-arg boolean methods (`bo()` and `bp()`) instead of one. `BehaviorProcessorFingerprint` now resolves `hasValue()` via its `IF_EQZ` + `INSTANCE_OF` + `INVOKE_STATIC` signature (compatible with both `21.46.x` and `21.49.124`).
3. **SponsorBlock SSL Stack Fix on Non-GMS Environments (`SponsorBlockHelper.kt` + `PatchLabHttp.java`):**
   - Limrun Android 15 verification caught `java.io.IOException: Blocked unpatched use of SSL stack` when calling raw `URL.openConnection()`. Routed SponsorBlock, Return YouTube Dislike, and AI Video Assistant HTTP connections through `PatchLabHttp.openConnection(URL)` (preferring YouTube's captured `CronetEngine` BoringSSL stack with a standard system `SSLContext("TLS")` fallback).
4. **APKM Native Merging (`morphe-cli` v2.6.3):**
   - Patching the original `.apkm` directly with Morphe Desktop v2.6.3 avoids the `0x10002` ARSCLib resource table overflow triggered by external APKEditor merging.

## 3. New & Redesigned Modules (29 Total YouTube Patches)

1. **Redesigned Native PatchLab Settings (`PatchLabMenu` + `PatchLabIcons` + `PatchLabPrefs`):**
   - 100% native Android views (no WebView, no emojis as icons), Roboto typography, Dark (`#1D1D1D` / `#252930` / `#A8C7FA`), AMOLED (`#000000`), and Light themes, custom accent colors, live accent-insensitive search bar, dynamic installed-patch visibility filtering, all 15 categories, safe v1→v2 preference migration, JSON export/import (strictly excluding credentials/API keys), and **Acerca de PatchLab** + Diagnostics screen.
2. **Return YouTube Dislike — Advanced Counters (`ReturnYouTubeDislikePatch.kt` + `RydEngine.java`):**
   - Async `GET https://returnyoutubedislikeapi.com/votes?videoId=VIDEO_ID` (zero Google account data or cookies sent), per-video local memory+disk cache with configurable TTL and cache clear, stale-request cancellation and in-flight deduplication, HTTP 400/404/429 rate-limit backoff, full numbers (`125.482`) and abbreviated (`125,5 K`) formatting, approval percentage, optional rating ratio bar, explicit "estimado · RYD" attribution, and honest "No disponible" fallback (never fake `0`).
3. **PatchLab Performance Engine (`PerformanceEnginePatches.kt` + `PerformanceEngine.java`):**
   - Four independent patches: **Memory optimization** (Glide memory cache & bitmap pool screen scaling + `onTrimMemory`), **CPU and battery optimization**, **Network optimization** (Cronet QUIC control, ad/telemetry QUIC hint pruning, connectivity change callbacks), and **Smart Buffer** (ExoPlayer `DefaultLoadControl` adaptive Wi-Fi vs Mobile Data buffer budgets). Centralized profiles: Battery Saver, Balanced (default), Maximum Performance, Custom.
4. **PatchLab Advanced Player (`AdvancedPlayerPatch.kt` + `AdvancedPlayerController.java`):**
   - Wi-Fi & Mobile Data quality memory, custom playback speeds (0.25x–4.0x), brightness/volume gesture helpers, configurable seek step, A-B segment loop, touch lock overlay, video-bound timestamped bookmarks, remembered playback position resume, configurable miniplayer mode, sleep timer (minutes or end-of-video), Skip Silence toggle, and Advanced Technical Stats HUD.
5. **PatchLab Advanced Audio Engine (`AdvancedAudioEnginePatch.kt` + `AudioEngine.java`):**
   - Hooks ExoPlayer `DefaultAudioSink` (`AudioTrack.getAudioSessionId()`) to attach native Android `Equalizer` (5–10 bands), `BassBoost`, and `LoudnessEnhancer` with anti-clipping headroom protection (+6 dB ceiling), stereo balance, audio profiles, Bluetooth output detection, and pure zero-overhead bypass when disabled.
6. **PatchLab Smart Feed & Personalization (`SmartFeedAndPersonalizationPatches.kt` + `SmartFeedEngine.java`):**
   - Keyword blocking, local channel blocking, hide watched videos, deduplicate repeated feed cards, hide mixes/community/live cards, advanced Shorts shelf filtering, custom feed profiles (`default`, `focus`, `study`), AMOLED `#000000` theme, accent customization, and credential-free JSON backup export/import.
7. **PatchLab AI Video Assistant (`AiVideoAssistantPatch.kt` + `AiVideoAssistant.java` + `AiSecurity.java`):**
   - Independent opt-in assistant (OFF until user configures & consents; zero edits to `extensions/ai-dj`), Android Keystore AES-256-GCM encrypted API keys, HTTPS enforcement with explicit LAN opt-in, Gemini / OpenAI / OpenRouter / OpenAI-compatible / Custom providers, Summary, Q&A, Smart Chapters with timestamp seek, Key Points, Study Notes, Translation, Bilingual Subtitles, Quizzes, Markdown export, local history, cache, and cancellation. Never fabricates video content when no transcript is available.
8. **Maintenance & Diagnostic Tools (`tools/` + `PatchLabDiagnostics.java`):**
   - `tools/fingerprint_validator.py`, `tools/regression_test_engine.py`, `tools/patch_dependency_manager.py`, `tools/crash_diagnostics.py`, `tools/performance_benchmark.py`, and `tools/build_recovery.py`, plus in-app sanitized crash diagnostics.
