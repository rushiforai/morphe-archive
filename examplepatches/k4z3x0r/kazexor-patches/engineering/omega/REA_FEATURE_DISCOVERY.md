# KazeXor Omega — Deep Static & Native REA Feature Discovery

- **Generated:** `2026-12-15T20:49:30Z`
- **Methodology:** SQLite DEX Class/Method/Field/String/Xref analysis (`scripts/rea_query.py`), JADX priority decompilation, Smali inspection, `AndroidManifest.xml` component & `<activity-alias>` extraction, and ELF `.so` JNI export scanning.

## Per-Cluster Target-APK REA Breakthroughs

### Cluster 1 — Meta & Social (`facebook`, `fblite`, `instagram`, `messenger`, `threads`)
- **Facebook `590.1.0.55.111` & Threads `459.0.0.50.69`:** Verified `BrowserLiteIntent.EXTRA_URI` URL passing across Meta in-app browser activities, `AppBadgingInitializer` + Vivo/iQOO `CHANGE_APPLICATION_NOTIFICATION_NUM` launcher badge clearing (Issues #246, #248), custom Meta `<permission>` coexistence collisions (`FB_APP_COMMUNICATION`, `receiver.permission.ACCESS`), `Analytics2` / `XAnalyticsHolder` telemetry loggers, and `LocationPluginImpl` guards.
- **Instagram `459.0.0.47.68`, Messenger `590.0.0.61.199`, Facebook Lite `542.0.0.7.103`:** Verified dynamic `PackageInfo.versionName` resolution (`459.0`), persistent surface/button declutter storage, QuickSnap media harvesting (#205), `InboxThreadPreviewDialogFragment` tap-stay safety (#168), and primary-DEX `ClassTracingLoggerFbLite` telemetry suppression.

### Cluster 2 — Media & Creative (`capcut`, `photos`, `netflix`, `soundcloud`, `spotify`)
- **CapCut `20.6.0`:** Verified free-tier default ending ('Epilogue') controls (`MultiTrackLayout->setNeedEpilogue(Z)V`, `ItemTrackLayout->setEpilogueEnable(Z)V`), `HubNativeAdLoader` / `HubInterstitialAdLoader`, `VibrateUtil` timeline scrub haptic spam, and `ExportActivity` thermal/awake scoping.
- **SoundCloud `2026.12.04-release`:** Verified `PlayAdFeatures` / `QueueStartAdRepository` / `PlayerAdsController`, ExoPlayer speed/pitch control, Android `Equalizer`/`BassBoost`/`LoudnessEnhancer` session binding, `?si=` share tracker stripping, waveform timed-comment declutter, and built-in `Sunset`/`Lavender` launcher icon aliases.
- **Spotify `9.2.8.2987`, Netflix `9.95.0`, Google Photos `8.4.0`:** Verified `v16..v255` single-register `ThreadLocal` `PackageManager` signature trust (`SpotifySignatureTrust`, Issue #179), multi-category SponsorBlock podcast segment skipping (#234), non-empty `HomeStructure` fallback guard, `PauseAdsVideoDataResult` V2 pause-ad suppression, and Android 15–18 edge-to-edge system navigation bar clearance (#174/#206).

### Cluster 3 — Community & Messaging (`locket`, `reddit`, `tinder`, `zalo`)
- **Locket Widget `2.5.0` (`vc 678`):** Discovered complete migration from React Native (`index.android.bundle`) + Glide (`LK6/f;`) to pure Native Kotlin, Jetpack Compose, Coil 3 (`coil3_disk_cache` with `2%` free-disk `RangesKt.coerceIn` clamp), OkHttp signed-byte (`iput-byte`) `Dispatcher` limits, `WidgetPushService`, `MediaActionSound->play(I)V`, and `classes2.dex` Media3 encoders — plus fixed the inverted `300,000 ms` (5-min) friend cache threshold to `604,800,000 ms` (7 days).
- **Reddit `2026.50.0` & Tinder `17.47.0`:** Verified unobfuscated `com.reddit.sharing.*` watermark/shortener handlers, screenshot & shake-to-report observers, local keyword/subreddit/flair feed filtering, Tinder `SuperLikeButton`/`BoostButtonView`/`GamepadPassButton` accidental-tap confirmation guards, inline `mi <-> km` dual-unit distance conversion, and `ShareProfileActivity` tracker stripping.
- **Zalo `26.12.01`:** Verified `184/184` host symbol matches (`0` missing classes) across all 50 clean-room patches.

### Cluster 4 — Navigation, Travel & Utility (`warp1111`, `booking`, `duolingo`, `maps`, `waze`)
- **1.1.1.1 WARP `6.38.12`:** Replaced restricted stubs with genuine TLS-verified `https://1.1.1.1/cdn-cgi/trace` POP `colo`/RTT diagnostics, accidental VPN disconnect confirmation, and direct launchers for Cloudflare's dormant/deep activities (`DiagnosticsActivity`, `DnsLogActivity`, `ManageBlockedAppsActivity`, `SplitTunnelRoutesActivity`, `TrustedNetworksActivity`, `FamiliesSettingsActivity`).
- **Booking `71.8`, Duolingo `6.108.3`, Waze `5.30.0.0`, Google Maps `26.49`:** Verified `MinimalistShareActivity` `aid`/`label`/`sid`/`srpvid` link cleaning, payment/3DS-safe scarcity declutter, 35-currency + VAT/city-tax calculator & Show-Taxi-Driver card, Duolingo `Config.getAppUpdateWall()Z` & `Rive`/`Lottie` motion comfort tamer + CJK/Arabic script magnifier, and Waze `AdsNativeManagerBase.showAdvertisementTakeoverJNI([B)V` guard + mirrored OLED Windshield HUD.
