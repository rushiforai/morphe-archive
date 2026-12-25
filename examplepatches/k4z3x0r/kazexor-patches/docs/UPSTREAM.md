# Upstream Projects & Community Patch Bundles

> 2026-12-20 · See [component notices](MORPHE_NOTICES.md) and the [Locket review](LOCKET_PROVENANCE.md) for the current scope. Earlier assessments do not establish release clearance.

> **Scope:** Historical inventory. See the [current registry](provenance-registry.json) for the active catalog.
> **Companion Documents:** [`README.md`](../README.md#license) · [`docs/PROVENANCE_AUDIT.md`](PROVENANCE_AUDIT.md) · [`docs/LICENSE_COMPLIANCE.md`](LICENSE_COMPLIANCE.md) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) · [`NOTICE`](../NOTICE)

## 1. Framework & Shared Ecosystem Infrastructure

| Project | Repository | License | Role in KazeXor Patches |
| :--- | :--- | :--- | :--- |
| **Morphe Patcher** | https://github.com/MorpheApp/morphe-patcher | `GPL-3.0` | Core DEX/resource patcher SDK and `app.morphe.patches` Gradle plugin (`2.1.2`). |
| **Morphe Patches** | https://github.com/MorpheApp/morphe-patches | `GPL-3.0` | Universal patch patterns, compatibility schema, and release workflow conventions. |
| **MicroG-RE** | https://github.com/MorpheApp/MicroG-RE | `Apache-2.0` | Non-root GmsCore compatibility layer referenced by Google Photos, Google Maps, Spotify, and Zalo Drive/Maps backup. |
| **Liquid-Glass-Android** | https://github.com/QWEA0/Liquid-Glass-Android | `MIT` | Source for `LiquidGlassView.java` (Zalo) and, historically, `MessengerLiquidGlassView.java` (Messenger); `Copyright (c) 2025-2026 pandadog`. |
| **ClearURLs Rules** | https://github.com/ClearURLs/Rules | `LGPL-3.0` | Tracking-parameter taxonomy referenced by URL sanitizers. |
| **Unicode CLDR** | https://www.unicode.org/license.txt | `Unicode-3.0` | ISO 639 / BCP 47 language, script, and territory metadata for localization. |
| **SponsorBlock API** | https://sponsor.ajay.app | `CC BY-NC-SA 4.0` / `LGPL-3.0` | Optional runtime podcast segment API queried by Spotify podcast skipper. |
| **LRCLIB.net** | https://lrclib.net | `MIT` | Optional runtime synced lyrics API queried by Spotify Lyrics Studio. |

## 2. Four active applications · 211 patches

### Google Photos (`com.google.android.apps.photos` · `8.4.0.1038368332` · 35 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** Timeline SQL rewriting, clean feed, and DCIM/media hooks derived from credited GPL-3.0 community repos (@bed01b4c), combined with original KazeXor storage hygiene, EXIF HUD, viewer gestures, and MicroG-RE MDD bridge.
- **Attributed Upstream Repositories:** [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos), [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches), [lokesh-sparrow/loki-patches](https://github.com/lokesh-sparrow/loki-patches), [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)

The Photos launcher alias implementation also credits [Nezumi](https://github.com/Nezumi-2711/morphe-patches). See [implementation evidence](PROVENANCE_AUDIT.md).

### Locket Widget (2.6.2 and 2.6.0, 49 source patches, VERIFIED_UPSTREAM_DERIVED)
- Earlier releases contain work from toidicakhia and RyuuseiAkira. See [historical credits and scope](LOCKET_PROVENANCE.md). The [current feature lookup](../engineering/2026-12-20-locket-current-lineage.md) retains code from RyuuseiAkira under GPLv3.

- **KazeXor changes for 688:** Camera zoom stops and widget image styling use the stock camera and widget paths. The update also extends the local media Studio and revises PIN, JPEG and notification handling. See the [688 engineering checkpoint](../engineering/locket-688-dev-integration.md).

### Netflix (Android 15 clone launch failure reported, `com.netflix.mediaclient` · `9.96.1 build 16 74920` · 50 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** 10 playback/tamper/category patch & extension files derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0); native/kxguard/ (libkxguard.so), kazexor_genre_catalog.json, and player studios are original KazeXor implementations.
- **Attributed Upstream Repositories:** [semicoloncolonel/mobile-morphe-patches](https://github.com/semicoloncolonel/mobile-morphe-patches), [ajstrick81/morphe-androidtv-patches](https://github.com/ajstrick81/morphe-androidtv-patches)

### Zalo (`com.zing.zalo` · `26.12.01` · 79 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** Core Zalo foundation and MicroG/Drive/LiquidGlass components derived from GPL-3.0/MIT community repositories (commit efc20d2c, ef7fd346) combined with original KazeXor Vietnamese studios (VietQR, Bill Splitter, Local AES-256-GCM .kxv Vault, Privacy Mosaic, Aurora Hub). The Java audio capture session and portions of the recalled-message implementation retain Nezumi-2711 lineage through the initial Zalo import.
- **Attributed Upstream Repositories:** [Nezumi-2711/morphe-patches](https://github.com/Nezumi-2711/morphe-patches), [zeldrisho/morphe-patches](https://github.com/zeldrisho/morphe-patches), [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android), [PATCoder97/morphe-zalo-tp75](https://github.com/PATCoder97/morphe-zalo-tp75), [segfawlt/morphe-patches-zalo](https://github.com/segfawlt/morphe-patches-zalo), [MrZen287/zensetting-patches](https://github.com/MrZen287/zensetting-patches), [rustybrozen/anhpan-patches](https://github.com/rustybrozen/anhpan-patches), [mnhqngl/quang-patches](https://github.com/mnhqngl/quang-patches), [ElectroHeavenVN/morphe-patches](https://github.com/ElectroHeavenVN/morphe-patches)

- [File-level Zalo source and modification notes](PROVENANCE_AUDIT.md#zalo-source-and-modification-notes) identify the parts credited to MrZen287, Hồ Ngọc Đức and Jean Meeus and the changes made by KazeXor.

## 3. Historical Attributions (Removed Applications)

### Booking (`com.booking` · `71.8.1` · 20 patches · `VERIFIED_ORIGINAL`)
- **Provenance Summary:** Original KazeXor implementation targeting 71.8.1 (BookingTravelStudio 35-currency converter, VAT/tax calculator, full-screen Taxi Driver card, share URL sanitizer).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### 1.1.1.1 WARP (`com.cloudflare.onedotonedotonedotone` · `6.38.12` · 5 patches · `VERIFIED_ORIGINAL`)
- **Provenance Summary:** Original KazeXor implementation targeting 6.38.12 (Warp1111TraceStudio /cdn-cgi/trace POP inspector, accidental disconnect guard, OLED studio). Physical device verified.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### Duolingo (`com.duolingo` · `6.109.5` · 14 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 6.109.5 (DuolingoStudyStudio script magnifier, LoudnessEnhancer, Pomodoro HUD, ad/telemetry shield).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### Facebook (`com.facebook.katana` · `591.1.0.61.56` · 10 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 591.1.0.61.56 (non-clone permission coexistence, Vivo badge sync, BrowserLite router, telemetry guard).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### Facebook Lite (`com.facebook.lite` · `543.0.0.6.108` · 50 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 543.0.0.6.108 (primary-DEX telemetry shield, BrowserLite router, Reels/media/font studios).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### Messenger (`com.facebook.orca` · `590.0.0.61.199` · 200 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** Signature/media/MetaAI/PhotosPicker/LiquidGlass components derived from credited GPL-3.0 & MIT upstreams (restored from ef7fd346), combined with original KazeXor CapsulePillSpan recalled/edited message vault, View-Once resurrection, and Aurora Hub.
- **Attributed Upstream Repositories:** [SysAdminDoc/HushMessenger](https://github.com/SysAdminDoc/HushMessenger), [SysAdminDoc/HushFacebook](https://github.com/SysAdminDoc/HushFacebook), [andrewliang25/morphe-patches](https://github.com/andrewliang25/morphe-patches), [mnhqngl/quang-patches](https://github.com/mnhqngl/quang-patches), [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced), [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android)

### Google Maps (`com.google.android.apps.maps` · `26.50.01.1037654286` · 50 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** MapsVietmapWidget & MapsVietmapWidgetReader derived from ShindouAris/morphe-patches@c1c222e (GPL-3.0); core MapsPatchKernel, 5 Apex Navigation Labs, Smart GMS Router, and AMOLED Theme Engine authored independently by KazeXor.
- **Attributed Upstream Repositories:** [ShindouAris/morphe-patches](https://github.com/ShindouAris/morphe-patches), [MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)

### Instagram (`com.instagram.android` · `459.1.0.56.68` · 116 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 459.1.0.56.68 (ecosystem feature concepts credited in UPSTREAM.md). All 134 unimplemented DEFERRED_REGISTRATION stub patches removed.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### Threads (`com.instagram.barcelona` · `459.0.0.50.69` · 19 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 459.0.0.50.69 (6-activity BrowserLite router, location shield, lossless JPEG EXIF scrubber, Tigon media vault).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### Reddit (`com.reddit.frontpage` · `2026.50.0` · 18 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 2026.50.0 (RedditFeedFilterStudio offline keyword/flair filter, clean media download, /s/ URL sanitizer).
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### SoundCloud (`com.soundcloud.android` · `2026.12.04-release` · 11 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** SoundCloudHookEngine derived from GPL-3.0 SoundCloud community patches; SoundCloudAudioStudio (ExoPlayer speed/pitch, 5-band EQ, sleep timer) and link sanitizer authored by KazeXor.
- **Attributed Upstream Repositories:** [Allvoid/arsound](https://github.com/Allvoid/arsound), [longthree1/morphe-patches](https://github.com/longthree1/morphe-patches)

### Spotify (`com.spotify.music` · `9.2.8.2987` · 49 patches · `VERIFIED_UPSTREAM_DERIVED`)
- **Provenance Summary:** SpotifyHookEngine contains patterns adapted from credited GPL-3.0 Spotify Morphe repositories; Esperanto ad-slot interceptor, CMP in-app message blocker, SponsorBlock/LRCLIB bridges, and Audio DSP authored by KazeXor.
- **Attributed Upstream Repositories:** [spicetify/morphe-patches](https://github.com/spicetify/morphe-patches), [pablobaro/pablobaro-morphe-patches](https://github.com/pablobaro/pablobaro-morphe-patches), [sircoderin/morphe-patches](https://github.com/sircoderin/morphe-patches)

### Tinder (`com.tinder` · `17.47.0` · 14 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 17.47.0 (accidental Super-Like/Boost/Unmatch guard, mi<->km converter, share sanitizer). Physical device verified.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).

### Waze (`com.waze` · `5.30.0.0` · 18 patches · `VERIFIED_INDEPENDENT`)
- **Provenance Summary:** Independent KazeXor implementation targeting 5.30.0.0 (WazeWindshieldHudOverlay mirrored OLED HUD, AdsNativeManagerBase shield, geo: bridge). Physical device verified.
- **Upstream Code Derivation:** None (original or independent KazeXor implementation; community ecosystem ideas acknowledged in `README.md`).



Earlier repository revisions (`v1.93.0`, `v1.95.0`, `v1.96.0`, and the 2026-12-18 remediation removing unverified `Amazon Music` and `File Manager Plus`) included additional applications that have been removed from the active source tree and distributable `.mpp` bundles. Historical attributions remain preserved in [`NOTICE`](../NOTICE).

## Historical Locket attribution (2026-12-19)

Earlier KazeXor Locket releases drew on work from
https://github.com/toidicakhia/morphe-app-patches (Copyright (C) 2026 toidicakhia)
and https://github.com/RyuuseiAkira/locket-patches (Copyright (C) 2026 RyuuseiAkira).
KazeXor contributors modified the Locket implementation. This revision restores historical credits
and permits upstream names in source notices. Earlier downloads are unchanged. Prior claims of complete independence should
not be relied on. The scope of reuse in individual releases remains under review.
See the upstream notices, the GNU GPL in LICENSE and the historical record at
https://github.com/k4z3x0r/kazexor-patches/commit/262b1a14.
[Locket review and dated changes](LOCKET_PROVENANCE.md).

Zalo · 2026-12-20
-----------------

KazeXor credits https://github.com/Nezumi-2711/morphe-patches/tree/10a2e2032c0407a5118af7db40b1a570fe12828f
as an intermediate source for DriveBackupMicroGPatch.kt and ZaloMicroGSupport.java
from zeldrisho/morphe-patches, and for the Java port of LiquidGlassView.java
from QWEA0/Liquid-Glass-Android (MIT, Copyright (c) 2025-2026 pandadog).
