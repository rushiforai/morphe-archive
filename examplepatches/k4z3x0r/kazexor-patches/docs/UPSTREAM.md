# Upstream Projects & Community Patch Bundles

> **Scope:** Complete, URL-verified upstream attribution directory for the **8 applications** currently distributed in KazeXor Patches (`Messenger`, `Netflix`, `Locket Widget`, `Zalo`, `Google Maps`, `Spotify`, `Google Photos`, and `Instagram` — **463 patches**, `100%` Clean-Room with `modified_by=0` across all source files), separated cleanly from third-party libraries and historical removed-app attributions.  
> **Companion Documents:** [`README.md`](../README.md#license) · [`docs/PROVENANCE.md`](PROVENANCE.md) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) · [`NOTICE`](../NOTICE)

All active upstream links below were verified live against GitHub on `2026-12-12`.

---

## 1. Framework & Shared Ecosystem Infrastructure

| Project | Repository | License | Role in KazeXor Patches |
| :--- | :--- | :--- | :--- |
| **Morphe Patcher** | https://github.com/MorpheApp/morphe-patcher | `GPL-3.0` | Core DEX/resource patcher SDK and `app.morphe.patches` Gradle plugin (`2.1.2`). |
| **Morphe Patches** | https://github.com/MorpheApp/morphe-patches | `GPL-3.0` | Universal patch architecture patterns (Play Store auto-update disable, link sanitization, audio/video/display UX concepts) and release workflow template. |
| **MicroG-RE** | https://github.com/MorpheApp/MicroG-RE | `Apache-2.0` | Non-root GmsCore compatibility layer referenced by Google Photos, Google Maps, and Zalo Drive/Maps backup. |

---

## 2. Current 8-Application Clean-Room Portfolio (`modified_by = 0`)

### Instagram (`com.instagram.android` — 31 patches · 100% Clean-Room KazeXor)

- **Origin:** Independently reverse-engineered and authored from scratch for stock `com.instagram.android` `458.0.0.58.163` / `457.0.0.55.73`. Zero copied upstream Kotlin/Java/XML sources (`modified_by=0`).
- **Original KazeXor Innovations:** Aurora X0R v5.1 Hub, Ghost Story / Ghost DM Read-Receipt / Stealth Typing, Feed/Reels/Explore declutter & ad filters, Reels playback & audio controls, Clean Share Tracking URLs (`igsh`/`utm_*`), Zero Advertising ID guard, PBKDF2 PIN lock, HTTP/SOCKS5 proxy router, and side-by-side clone support.

### Spotify (`com.spotify.music` — 40 patches · 100% Clean-Room KazeXor)

- **Origin:** Independently reverse-engineered and authored from scratch on stock `com.spotify.music` `9.2.8.2987` (`149442989`). Zero copied upstream Kotlin/Java/XML sources (`modified_by=0`, `0` name collisions across 16+ Spotify Morphe repos).
- **Original KazeXor Innovations:** Register-isolated `zaxorBootstrap`, zero-reflection `ProtobufList` Home/Browse section filter, Smart Sleep Timer Pro, per-device BT/wired volume profiles, Ear Health ceiling, 5-Band EQ Studio, offline track notes & timestamp vault, Local Quick-Pins, True Black OLED Audio Surface, PBKDF2 PIN lock, and Aurora X0R v5.1 Hub.

### Messenger (`com.facebook.orca` — 111 patches · 100% Clean-Room KazeXor)

- **Origin:** Independently engineered and clean-room re-architected for stock `com.facebook.orca` `590.x` (`modified_by=0`, `0` third-party copyrights, `0` name collisions across 44 live Morphe repos). Legacy third-party glass helpers were replaced by KazeXor's Android `RenderNode`/`RenderEffect` Aurora Glass Engine, and all reflection paths were migrated to `AuroraReflectCache`.

### Google Maps (`com.google.android.apps.maps` — 48 patches · 100% Clean-Room KazeXor)

- **Origin:** Re-architected from scratch after removing the legacy overlapping Maps bundle in `v1.96.0`. Zero copied upstream Kotlin/Java/XML sources (`modified_by=0`, verified by `MapsExtensionSyncTest` and `provenance_attribution_gate.py --strict`).
- **Original KazeXor Innovations:** 5 Apex Labs (OLED Windshield HUD, G-Force/Lean/Sprint/Auto-SOS, Offline TSP 2-Opt Route Optimizer, Offline Geo-Fence Arrival Alarm, GNSS L5 Skyplot + Tunnel DR), Smart GMS Location Service Router (`#84`), Live Material 3 AMOLED Dynamic Surface Engine & Better Offline Maps (`#85`), 3-layer Play Protect Uncertified guard, and Aurora X0R v5.1 Hub.

### Zalo (`com.zing.zalo`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **Nezumi Zalo Patches** | https://github.com/Nezumi-2711/morphe-patches | `GPL-3.0` | Core Zalo patch suite, settings base, call recording, rich text, media saving, Chat File Keeper, non-ChatRow recalled timestamps, MicroG Maps bridge | Replaced native JNI call capture with pure-Java `JavaAudioCaptureSession` (`#6`); fixed `QuickCommentView.R6` `VerifyError` & Mini Chat bitmask-delta touch bounds (`#22`/`#30`); added original Phishing/Punycode Guard, Entity Extractor, OCR/VietQR, OLED Night Dimmer, and Aurora X0R v4.0. |
| **zeldrisho Morphe Patches** | https://github.com/zeldrisho/morphe-patches | `GPL-3.0` | Google Drive / microG backup, expired media access, backup age-limit removal, promo filter, telemetry hardening | Added Android 13–15 foreground OAuth consent launcher & `onActivityResult(1003)` recovery (`#27`). |
| **PATCoder97 Zalo TP75** | https://github.com/PATCoder97/morphe-zalo-tp75 | `GPL-3.0` | Zalo feature parity references | Integrated into Aurora X0R live switches. |
| **rustybrozen anhpan-patches** | https://github.com/rustybrozen/anhpan-patches | `GPL-3.0` | High video quality compression override | Exposed as live toggle inside Aurora X0R. |
| **segfawlt Zalo Patches** | https://github.com/segfawlt/morphe-patches-zalo | `GPL-3.0` | Zalo UI and chat behavior research | Integrated with structural zero-R8 hooks. |
| **MrZen287 zensetting-patches** | https://github.com/MrZen287/zensetting-patches | `GPL-3.0` | Call-ended toast suppression | Integrated as reversible live switch. |
| **mnhqngl quang-patches** | https://github.com/mnhqngl/quang-patches | `GPL-3.0` | Google Photos picker package redirect | Expanded into 4-surface `WallCommentPhotoPicker` (Wall, Profile, Image comment, New Post — `#20`). |
| **ElectroHeavenVN morphe-patches** | https://github.com/ElectroHeavenVN/morphe-patches | `GPL-3.0` | Zalo internals & story view research | Clean-room structural integration. |

### Locket Widget (`com.locket.Locket`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **RyuuseiAkira locket-patches** | https://github.com/RyuuseiAkira/locket-patches | `GPL-3.0` | HBC v96 patch engine foundation, Gold/camera/privacy/history/widget suite, biometric lock, bulk save, chat export | Consolidated into single-pass offset-free HBC v96 session; added 22 interactive Camera/Color/LUT/Photobooth/Wrapped/Story Card studios and empirical HEVC-to-AVC upload transcoding. |
| **toidicakhia morphe-app-patches** | https://github.com/toidicakhia/morphe-app-patches | `GPL-3.0` | Prior community reference (all overlapping KazeXor source files subsequently re-architected clean-room; forbidden Keep deleted Lockets permanently purged) | Clean-room `Wave9HermesRewriter`, TTL-cached JSON-tree `LocketUsernameLookup`, WCAG-contrast `LocketAccentColorEngine`, single-pass HBC v96 session, `#32` zoom freeze fix, and Aurora X0R v4.0 live toggles. |

### Netflix (`com.netflix.mediaclient`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **semicoloncolonel mobile-morphe-patches** | https://github.com/semicoloncolonel/mobile-morphe-patches | `GPL-3.0` | Prior community reference (legacy prebuilt `libnfkill.so`, `hidden_genres.tsv`, and all Kotlin/Java hooks permanently replaced by KazeXor's clean-room `native/kxguard/` -> `libkxguard.so`, `NetflixPolicyBinder`, `NetflixGenreCatalog` / `kazexor_genre_catalog.json`, `NetflixAutoSkipper`, and `NetflixRotationLock`) | Built clean-room W^X 16 KB BTI/PAC `libkxguard.so` (zero `And64InlineHook`, zero lingering `RWX` pages, Widevine L1 preserved) + MX-Player gestures, A-B loop, WCAG subtitle backdrop, Cinema Audio DSP, thermal refresh governor, and Aurora X0R v4.0. |
| **ajstrick81 morphe-androidtv-patches** | https://github.com/ajstrick81/morphe-androidtv-patches | `GPL-3.0` | Netflix network fingerprint minimization research | Integrated into mobile privacy toggles. |

### Google Photos (`com.google.android.apps.photos`)

| Upstream Project | Repository | License | Related Patches / Reuse | KazeXor Improvements |
| :--- | :--- | :--- | :--- | :--- |
| **Akash-Sriram Photos Bundles** | [Akash-Sriram/morphe-patches](https://github.com/Akash-Sriram/morphe-patches) · [Akash-Sriram/morphe-google-photos](https://github.com/Akash-Sriram/morphe-google-photos) | `GPL-3.0` | Prior community research reference (all Kotlin/Java modules clean-room re-architected in `PhotosPatchKernel.kt`, `PhotosDeviceProfileEngine.java`, and finite-state lexical `PhotosTimelineSqlRewriter.java`) | Pruned 21 bloat/heuristic patches (`55 -> 34`); replaced legacy removed spoofing with wait-free `PhotosDeviceProfileEngine` (`Auto 4K XL` default + `Media3`/`ExoPlayer`/`WorkManager` hardware codec isolation, `#66`); built clean-room SQLite lexical tokenizer rewriter, lossless ITU-T T.81 JPEG EXIF/GPS scrubber, zero-scratch ART hooks, PBKDF2-100k App Lock, and Aurora X0R v4.0. |
| **bearinmindcat morphe-patches** | https://github.com/bearinmindcat/morphe-patches | `GPL-3.0` | Hide AI/promos, telemetry cleanup, MicroG-RE compatibility | Unified under Aurora X0R v4.0 live switches. |
| **lokesh-sparrow loki-patches** | https://github.com/lokesh-sparrow/loki-patches | `GPL-3.0` | Camera folder classification & side-by-side coexistence references | Retained non-entitlement folder & coexistence improvements; superseded legacy Pixel XL spoofing with clean-room generation-isolated `PhotosDeviceProfileEngine` (`#66`). |
| **RookieEnough / rushiforai / hmy0901** | [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced) · [rushiforai/morphe-patches](https://github.com/rushiforai/morphe-patches) · [hmy0901/GPhotos-MediaScanner](https://github.com/hmy0901/GPhotos-MediaScanner) | `GPL-3.0` | DCIM folder backup control, selected account persistence, independent media scanner | Unified into zero-scratch ART hooks and Aurora X0R v4.0 live toggles. |

---

## 3. Third-Party Libraries & Datasets

| Project | Repository / URL | License | Usage |
| :--- | :--- | :--- | :--- |
| **Liquid-Glass-Android** *(Historical — replaced)* | https://github.com/QWEA0/Liquid-Glass-Android | `MIT` | Previously adapted in Zalo navigation chrome; permanently replaced by KazeXor's clean-room `PrismBackdropSampler`, `PrismOpticsRenderer` (`KAZEXOR_PRISM_AGSL`), and `FrostedGlassSurface`. |
| **ClearURLs Rules** | https://github.com/ClearURLs/Rules | `LGPL-3.0` | Tracking-parameter taxonomy referenced by clean-room URL sanitizers. |
| **Unicode CLDR** | https://www.unicode.org/license.txt | `Unicode-3.0` | ISO 639 / BCP 47 language, script, and territory metadata for the 222-language localization registry. |

---

## 4. Historical Attributions (Removed Applications)

The following **45 applications** existed in earlier repository commits and were **permanently removed** from the source tree and distributed `.mpp` bundles (`29` in `v1.93.0` `9147003e`, `1` InShot in `v1.95.0` `1d30613d`, and `15` overlapping community suites in `v1.96.0`). Their historical attributions are retained solely for Git-history transparency:

- **Removed in `v1.96.0` (15 overlapping suites):**
  - **Facebook & Facebook Lite** (`SysAdminDoc/HushFacebook`, `andrewliang25/morphe-patches`, `RookieEnough/De-Vanced`, `Just-a-lurker/facebook-morphe-patches`, `Prophet1218/Facebook-patches`, `SapitoSucio/FroggoMorphePatches`, `meridianfresco/morphe-meta-patches`, `sonnytf/patches`)
  - **Messenger** (`SysAdminDoc/HushMessenger`, `Just-a-lurker/messenger-morphe-patches`, `RookieEnough/De-Vanced`, `rushiforai/morphe-patches`, `C10udburst/MessengerEx`, `YMGPwcca/FacebookGoodies`)
  - **Instagram & Threads** (`SysAdminDoc/HushGram`, `SysAdminDoc/HushThreads`, `crimera/piko`, `Sayan201/jellyfinsta-morphe`, `SatanMerde/D-moniakPatches`, `Prophet1218/iris-patches`, `southstar21dev/southstar21-patches`, `aic0d3r/oxbow`, `brosssh/morphe-patches`, `durgesh0505/chiggi_morphe_patches`, `MrxSiN/ThreadsHideAds`, `kareemlukitomo/morphe-patches`, `Templarian/MaterialDesign`)
  - **Discord** (`fyfixCOM/fifix`, `Kevz-ozz/Bettercord-Patches`, `VenusIsJaded/Venus-Patches`, `JAPofc/japatch`, `lildanlid1/Cordly`, `uta-a/cadence`, `jrddupont/discord-patches`)
  - **Google Maps** (`johninnld/nl-morphe-patches`, `bearinmindcat/morphe-patches`, `v1rtu0s/morphe-googlemaps-blitzer`, `fangkampanat/google-maps-automotive-patches`, `fangkampanat/gmaps-patches`, `ShindouAris/morphe-patches`, `Dan1elTheMan1el/Morphe-Patches`, `selim-durmus/ungoogled-maps-local-enhancements`, `shuili1013/Maps-AA-AnyMode-Morphe`)
  - **SoundCloud** (`Allvoid/arsound`, `2kshoka/morphe-patches`, `johninnld/nl-morphe-patches`, `longthree1/morphe-patches`, `V4n1X/morphe-patches`, `kondratjev/morphe-patches`, `hhgddd184-pixel/morphe-patches-sc`)
  - **Spotify** (`spicetify/morphe-patches`, `pablobaro/pablobaro-morphe-patches`, `sircoderin/morphe-patches`, `sujaan13/spotify-scroll-lock-patches`, `farbener/shuffle-plus-spotify`, `DesmondNdunda/Nightwave`, `dunecache/oyasumi-patches`, `menipdf-svg/Spotify-patch`, `miercolesv/miercolesv-patches`)
  - **Chess.com** (`ImNoammm/Noams-Morphe-Patches`, `hyzor/hyzor-morphe-patches`, `PrathxmOp/Prathxm-Patches`, `quwi26/Quwis-Patches`, `official-stockfish/Stockfish`, `lichess-org/chess-openings`, Lichess Puzzle DB)
  - **CapCut** (`kveld9/kveld-extra-morphe-patches`, `durgesh0505/chiggi_morphe_patches`)
  - **Tinder** (`WaggBR/Wagg13Patch_Morphe`, `Kirby1997/morphe-patches`, `AWTMODS/AWT-Patches`)
  - **Gmail** (`bearinmindcat/morphe-patches`, `Mlkem/Morphe`)
  - **TikTok** (`SysAdminDoc/hushfeed`, `icysymmetra/tiktok-patches-for-morphe`)
  - **Duolingo** (`hyzor/hyzor-morphe-patches`, `hxreborn/morphe-patches`)
- **Removed in `v1.93.0` & `v1.95.0` (30 apps):** Gboard, WhatsApp, YouTube (Kids / TV / Unplugged / VR), Telegram, Candy Crush Saga, Twitter / X, Twitch, LINE, Truecaller, CamScanner, Brave Browser, Reddit, TikTok Lite, Pinterest, Snapchat, VSCO, Deezer, PicsArt, 1.1.1.1, Alight Motion, InShot, Lightroom, Remini, KineMaster, Subway Surfers, and Netflix Android TV (full historical list preserved in [`NOTICE`](../NOTICE)).
