# Upstream Projects & Community Patch Bundles

> **Scope:** Transparent upstream attribution directory for all **18 active applications** (**847 verified patches**, **340 attributed upstream-derived source files**).  
> **Companion Documents:** [`README.md`](../README.md#license) · [`docs/PROVENANCE_AUDIT.md`](PROVENANCE_AUDIT.md) · [`docs/LICENSE_COMPLIANCE.md`](LICENSE_COMPLIANCE.md) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) · [`NOTICE`](../NOTICE)

## 1. Framework & Shared Ecosystem Infrastructure

| Project | Repository | License | Role in KazeXor Patches |
| :--- | :--- | :--- | :--- |
| **Morphe Patcher** | https://github.com/MorpheApp/morphe-patcher | `GPL-3.0` | Core DEX/resource patcher SDK and `app.morphe.patches` Gradle plugin (`2.1.2`). |
| **Morphe Patches** | https://github.com/MorpheApp/morphe-patches | `GPL-3.0` | Universal patch patterns, compatibility schema, and release workflow conventions. |
| **MicroG-RE** | https://github.com/MorpheApp/MicroG-RE | `Apache-2.0` | Non-root GmsCore compatibility layer referenced by Google Photos, Google Maps, Spotify, and Zalo Drive/Maps backup. |
| **Liquid-Glass-Android** | https://github.com/QWEA0/Liquid-Glass-Android | `MIT` | Active derivative base for `LiquidGlassView.java` (Zalo) and `MessengerLiquidGlassView.java` (Messenger); `Copyright (c) 2025-2026 pandadog`. |
| **ClearURLs Rules** | https://github.com/ClearURLs/Rules | `LGPL-3.0` | Tracking-parameter taxonomy referenced by URL sanitizers. |
| **Unicode CLDR** | https://www.unicode.org/license.txt | `Unicode-3.0` | ISO 639 / BCP 47 language, script, and territory metadata for localization. |
| **SponsorBlock API** | https://sponsor.ajay.app | `CC BY-NC-SA 4.0` / `LGPL-3.0` | Optional runtime podcast segment API queried by Spotify podcast skipper. |
| **LRCLIB.net** | https://lrclib.net | `MIT` | Optional runtime synced lyrics API queried by Spotify Lyrics Studio. |

## 2. Active 18-Application Attribution Directory

### 1. Booking (`com.booking` · `71.8.1` · 20 patches · `VERIFIED_ORIGINAL`)
- **Provenance Summary:** Original KazeXor implementation targeting 71.8.1 (BookingTravelStudio 35-currency converter, VAT/tax calculator, full-screen Taxi Driver card, share URL sanitizer).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 2. 1.1.1.1 WARP (`com.cloudflare.onedotonedotonedotone` · `6.38.12` · 5 patches · `VERIFIED_ORIGINAL`)
- **Provenance Summary:** Original KazeXor implementation targeting 6.38.12 (Warp1111TraceStudio /cdn-cgi/trace POP inspector, accidental disconnect guard, OLED studio). Physical device verified.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 3. Duolingo (`com.duolingo` · `6.109.5` · 14 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 6.109.5 (DuolingoStudyStudio script magnifier, LoudnessEnhancer, Pomodoro HUD, ad/telemetry shield).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 4. Facebook (`com.facebook.katana` · `591.1.0.61.56` · 10 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 591.1.0.61.56 (non-clone permission coexistence, Vivo badge sync, BrowserLite router, telemetry guard).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 5. Facebook Lite (`com.facebook.lite` · `543.0.0.6.108` · 50 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 543.0.0.6.108 (primary-DEX telemetry shield, BrowserLite router, Reels/media/font studios).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 6. Messenger (`com.facebook.orca` · `590.0.0.61.199` · 200 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** Signature/media/MetaAI/PhotosPicker/LiquidGlass components derived from credited GPL-3.0 & MIT upstreams (restored from ef7fd346), combined with original KazeXor CapsulePillSpan recalled/edited message vault, View-Once resurrection, and Aurora Hub.
- **Attributed Upstream Repositories:** [SysAdminDoc/HushMessenger](https://github.com/SysAdminDoc/HushMessenger), [SysAdminDoc/HushFacebook](https://github.com/SysAdminDoc/HushFacebook), [andrewliang25/morphe-patches](https://github.com/andrewliang25/morphe-patches), [mnhqngl/quang-patches](https://github.com/mnhqngl/quang-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android)

### 7. Google Maps (`com.google.android.apps.maps` · `26.50.01.1037654286` · 50 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** MapsVietmapWidget & MapsVietmapWidgetReader derived from ShindouAris/morphe-patches@c1c222e (GPL-3.0); core MapsPatchKernel, 5 Apex Navigation Labs, Smart GMS Router, and AMOLED Theme Engine authored independently by KazeXor.
- **Attributed Upstream Repositories:** [ShindouAris/morphe-patches](https://github.com/ShindouAris/morphe-patches), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)

### 8. Google Photos (`com.google.android.apps.photos` · `8.4.0.1038368332` · 35 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** Timeline SQL rewriting, clean feed, and DCIM/media hooks derived from credited GPL-3.0 community repos (@bed01b4c), combined with original KazeXor storage hygiene, EXIF HUD, viewer gestures, and MicroG-RE MDD bridge.
- **Attributed Upstream Repositories:** [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), [lokesh-sparrow/loki-patches](https://github.com/lokesh-sparrow/loki-patches), [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)

### 9. Instagram (`com.instagram.android` · `459.1.0.56.68` · 116 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 459.1.0.56.68 (ecosystem feature concepts credited in UPSTREAM.md). All 134 unimplemented DEFERRED_REGISTRATION stub patches removed.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 10. Threads (`com.instagram.barcelona` · `459.0.0.50.69` · 19 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 459.0.0.50.69 (6-activity BrowserLite router, location shield, lossless JPEG EXIF scrubber, Tigon media vault).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 11. Locket Widget (`com.locket.Locket` · `2.6.0` · 50 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor Native 2.6.0 implementation built from scratch for `com.locket.Locket` (versionCode 684): pure Kotlin/Compose/CameraX/OkHttp3/Firebase DEX hooks, Aurora v6.0 Control Hub, lossless JPEG EXIF scrubber, Nimbus/AppsFlyer/Sentry blockers, and 55+ offline localization. All legacy Hermes HBC v96 and upstream-derived Locket files were completely removed.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 12. Netflix (`com.netflix.mediaclient` · `9.96.1 build 16 74920` · 50 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** 10 playback/tamper/category patch & extension files derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0); native/kxguard/ (libkxguard.so), kazexor_genre_catalog.json, and player studios are original KazeXor implementations.
- **Attributed Upstream Repositories:** [semicoloncolonel/mobile-morphe-patches](https://github.com/semicoloncolonel/mobile-morphe-patches), [ajstrick81/morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)

### 13. Reddit (`com.reddit.frontpage` · `2026.50.0` · 18 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 2026.50.0 (RedditFeedFilterStudio offline keyword/flair filter, clean media download, /s/ URL sanitizer).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 14. SoundCloud (`com.soundcloud.android` · `2026.12.04-release` · 11 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** SoundCloudHookEngine derived from GPL-3.0 SoundCloud community patches; SoundCloudAudioStudio (ExoPlayer speed/pitch, 5-band EQ, sleep timer) and link sanitizer authored by KazeXor.
- **Attributed Upstream Repositories:** [Allvoid/arsound](https://github.com/Allvoid/arsound), [longthree1/morphe-patches](https://github.com/longthree1/morphe-patches)

### 15. Spotify (`com.spotify.music` · `9.2.8.2987` · 49 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** SpotifyHookEngine contains patterns adapted from credited GPL-3.0 Spotify Morphe repositories; Esperanto ad-slot interceptor, CMP in-app message blocker, SponsorBlock/LRCLIB bridges, and Audio DSP authored by KazeXor.
- **Attributed Upstream Repositories:** [spicetify/morphe-patches](https://github.com/spicetify/morphe-patches), [pablobaro/pablobaro-morphe-patches](https://github.com/pablobaro/pablobaro-morphe-patches), [sircoderin/morphe-patches](https://github.com/sircoderin/morphe-patches)

### 16. Tinder (`com.tinder` · `17.47.0` · 14 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 17.47.0 (accidental Super-Like/Boost/Unmatch guard, mi<->km converter, share sanitizer). Physical device verified.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 17. Waze (`com.waze` · `5.30.0.0` · 18 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 5.30.0.0 (WazeWindshieldHudOverlay mirrored OLED HUD, AdsNativeManagerBase shield, geo: bridge). Physical device verified.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 18. Zalo (`com.zing.zalo` · `26.12.02` · 65 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** Core Zalo foundation and MicroG/Drive/LiquidGlass components derived from GPL-3.0/MIT community repositories (commit efc20d2c, ef7fd346) combined with original KazeXor Vietnamese studios (VietQR, Bill Splitter, Local AES-256-GCM .kxv Vault, Privacy Mosaic, Pure-Java Call Recorder, Aurora Hub).
- **Attributed Upstream Repositories:** [Nezumi-2711/morphe-patches](https://github.com/Nezumi-2711/morphe-patches), [zeldrisho/morphe-patches](https://github.com/zeldrisho/morphe-patches), [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android), [PATCoder97/morphe-zalo-tp75](https://github.com/PATCoder97/morphe-zalo-tp75), [segfawlt/morphe-patches-zalo](https://github.com/segfawlt/morphe-patches-zalo), [MrZen287/zensetting-patches](https://github.com/MrZen287/zensetting-patches), [rustybrozen/anhpan-patches](https://github.com/rustybrozen/anhpan-patches), [mnhqngl/quang-patches](https://github.com/mnhqngl/quang-patches), [ElectroHeavenVN/morphe-patches](https://github.com/ElectroHeavenVN/morphe-patches)

## 3. Historical Attributions (Removed Applications)

Earlier repository revisions (`v1.93.0`, `v1.95.0`, `v1.96.0`, and the 2026-12-18 remediation removing unverified `Amazon Music` and `File Manager Plus`) included additional applications that have been removed from the active source tree and distributable `.mpp` bundles. Historical attributions remain preserved in [`NOTICE`](../NOTICE).
