# Upstream Projects & Community Patch Bundles

> **Scope:** Complete, URL-verified upstream attribution and research inspiration directory for all **19 applications** currently distributed in KazeXor Patches (**911 modular patches**, `100%` Clean-Room with `modified_by = 0` across all source files), separated cleanly from third-party libraries and historical removed-app attributions.  
> **Companion Documents:** [`README.md`](../README.md#license) · [`docs/PROVENANCE.md`](PROVENANCE.md) · [`THIRD_PARTY_NOTICES.md`](../THIRD_PARTY_NOTICES.md) · [`NOTICE`](../NOTICE) · [`engineering/omega/UPSTREAM_RESEARCH_MATRIX.md`](../engineering/omega/UPSTREAM_RESEARCH_MATRIX.md)

---

## 1. Framework & Shared Ecosystem Infrastructure

| Project | Repository | License | Role in KazeXor Patches |
| :--- | :--- | :--- | :--- |
| **Morphe Patcher** | https://github.com/MorpheApp/morphe-patcher | `GPL-3.0` | Core DEX/resource patcher SDK and `app.morphe.patches` Gradle plugin (`2.1.2`). |
| **Morphe Patches** | https://github.com/MorpheApp/morphe-patches | `GPL-3.0` | Universal patch architecture patterns (Play Store auto-update lock, link sanitization, non-root UX concepts) and release workflow template. |
| **MicroG-RE** | https://github.com/MorpheApp/MicroG-RE | `Apache-2.0` | Non-root GmsCore compatibility layer referenced by Google Photos, Google Maps, Spotify, and Zalo Drive/Maps backup. |

---

## 2. Active 19-Application Clean-Room Portfolio (`modified_by = 0`)

Strictly following the guidance and standards set by the **Morphe Admins & Maintainers**, KazeXor references only high-level user-facing feature concepts and engineers every bytecode hook, structural DEX fingerprint, and runtime studio **100% clean-room from scratch** (`modified_by = 0`, zero copied third-party code, zero `X0R` Morphe patch prefixes, zero external name collisions enforced by `PatchNameOriginalityTest` and `provenance_attribution_gate.py --strict`). We sincerely thank the **Morphe Admins & Maintainers** and the open-source authors below for ecosystem guidance and feature inspiration.

### 1. 1.1.1.1 WARP (`com.cloudflare.onedotonedotonedotone` · `6.38.12` · 5 patches)
- **Original Clean-Room Engineering:** `Warp1111TraceStudio` (live standard-TLS `https://1.1.1.1/cdn-cgi/trace` HTTP RTT, 55+ IATA POP `colo` city decoder, WARP mode & protocol inspector), 1-tap Split-Tunnel / Trusted Wi-Fi / Families DNS / Android Private DNS Command Deck, Accidental VPN Disconnect Confirmation Guard, `AuroraBackExitGuard`, and OLED Display Studio.
- **Acknowledgements:** Cloudflare public `/cdn-cgi/trace` diagnostic specification and **Morphe Admins & Maintainers**.

### 2. Booking (`com.booking` · `71.8` · 8 patches)
- **Original Clean-Room Engineering:** `BookingTravelStudio` (offline 35-currency converter, VAT/city-tax/resort-fee total-stay calculator, `m² <-> sq ft` converter, reception screen-awake boost, and full-screen local-script **Show Taxi Driver** address card), `MinimalistShareActivity` `aid`/`label`/`sid`/`srpvid` link sanitizer, payment/3DS-safe scarcity declutter, and survey/marketing popup shield.
- **Acknowledgements:** **ClearURLs Rules** (`LGPL-3.0`), browser price-transparency extension concepts, and **Morphe Admins & Maintainers**.

### 3. CapCut (`com.lemon.lvoverseas` · `20.6.0` · 6 patches)
- **Original Clean-Room Engineering:** Free-tier timeline default-ending (`MultiTrackLayout.setNeedEpilogue(false)`) & confirmation-dialog controls, broadcast/social SMPTE / TikTok / Reels / Shorts Safe-Zone Studio, scoped `ExportActivity` keep-awake + `>= 42°C` battery thermal alert + completion haptic pulse, `VibrateUtil` scrub haptic silencer, local `.ZIP` draft metadata archiver, and `HubNativeAdLoader` / splash ad shield.
- **Acknowledgements:** **[@kveld9](https://codeberg.org/kveld9/kveld-extra-morphe-patches)**, **[@durgesh0505](https://github.com/durgesh0505/chiggi_morphe_patches)**, and **Morphe Admins & Maintainers** for high-level ad/ending UX inspiration.

### 4. Duolingo (`com.duolingo` · `6.108.3` · 8 patches)
- **Original Clean-Room Engineering:** `DuolingoStudyStudio` (`100%–145%` non-compounding CJK/Arabic/Devanagari script magnifier, `LoudnessEnhancer` listening speech booster, draggable Pomodoro focus timer HUD), 16-activity commercial ad & upsell interstitial shield, `RiveAnimationView` / `LottieAnimationView` motion comfort tamer, keyboard typing preference helper, and `SentryAndroid` telemetry firewall.
- **Acknowledgements:** **[@hyzor](https://github.com/hyzor/hyzor-morphe-patches)**, **[@hxreborn](https://github.com/hxreborn/morphe-patches)**, **DuoStrength / Duolingo browser accessibility scripts** (high-level learner UX inspiration), and **Morphe Admins & Maintainers**.

### 5. Facebook (`com.facebook.katana` · `590.1.0.55.111` · 10 patches)
- **Original Clean-Room Engineering:** Non-clone Meta Family `<permission>` Coexistence (`.kazexor.fb`), Vivo/iQOO & OEM Launcher Zero-Badge Sync (`AppBadgingInitializer` + `AuroraOemBadgeSync`, `#248`), `BrowserLiteIntent.EXTRA_URI` external browser router & tracker cleaner, Tigon Network & `MediaStore` HD Media Vault, 10 built-in `LoginActivity.*` `<activity-alias>` launcher icons, and 8 native feed/video/data-saver settings launchers.
- **Acknowledgements:** **[@SysAdminDoc](https://github.com/SysAdminDoc/HushFacebook)**, **[@andrewliang25](https://github.com/andrewliang25/morphe-patches)**, **[@RookieEnough](https://github.com/RookieEnough/De-Vanced)**, **[@Just-a-lurker](https://github.com/Just-a-lurker/facebook-morphe-patches)**, **[@Prophet1218](https://github.com/Prophet1218/Facebook-patches)**, **[@meridianfresco](https://github.com/meridianfresco/morphe-meta-patches)**, and **Morphe Admins & Maintainers**.

### 6. Facebook Lite (`com.facebook.lite` · `542.0.0.7.103` · 50 patches)
- **Original Clean-Room Engineering:** Primary-DEX `ClassTracingLoggerFbLite` / `ClassCoverageLogger` telemetry shield, `BrowserLiteIntent.EXTRA_URI` external link routing & tracker stripping, Reels seek/download/font studio, and Meta coexistence.
- **Acknowledgements:** **[@SysAdminDoc](https://github.com/SysAdminDoc/HushFacebook)**, **[@andrewliang25](https://github.com/andrewliang25/morphe-patches)**, **[@RookieEnough](https://github.com/RookieEnough/De-Vanced)**, and **Morphe Admins & Maintainers**.

### 7. Google Maps (`com.google.android.apps.maps` · `26.49.00.1032234246` · 50 patches)
- **Original Clean-Room Engineering:** 5 Apex Navigation Labs (OLED Windshield HUD, G-Force/Auto-SOS, Offline TSP 2-Opt Route Optimizer, Geo-Fence Arrival Alarm, GNSS L5 Skyplot + Tunnel DR), Smart GMS Location Router (`#84`), Live Material 3 AMOLED Theme Engine (`#85`), structural gRPC `Metadata` identity bridge, `SurveyActivity` post-super dismissal, RFC 5870 `geo:` coordinate converter, ElevenLabs TTS bridge, and C5/BYD/Android Auto enhancements.
- **Acknowledgements:** **[@bearinmindcat](https://github.com/bearinmindcat/morphe-patches)**, **[@johninnld](https://gitlab.com/johninnld/nl-morphe-patches)**, **[@ShindouAris](https://github.com/ShindouAris/morphe-patches)**, **[@v1rtu0s](https://github.com/v1rtu0s/morphe-googlemaps-blitzer)**, **[@fangkampanat](https://github.com/fangkampanat/google-maps-automotive-patches)**, **[@svenit](https://github.com/svenit/duoauto-patches)**, **[@kennyric](https://github.com/kennyric/byd-maps-patches)**, **[@darkfakinaway69](https://github.com/darkfakinaway69/byd-app-morphe-patches)**, **[@thititongumpun](https://github.com/thititongumpun/c5-patches)**, **[@Dan1elTheMan1el](https://github.com/Dan1elTheMan1el/Morphe-Patches)**, **[@shuili1013](https://github.com/shuili1013/Maps-AA-AnyMode-Morphe)**, **[@selim-durmus](https://github.com/selim-durmus/ungoogled-maps-local-enhancements)**, **[@bartlomiejfornalczyk](https://github.com/bartlomiejfornalczyk/morphe-patches)**, **[@richomeless](https://github.com/richomeless/x-swipe-patch)**, **[@rhubarbshoelaces](https://github.com/rhubarbshoelaces/morphe-patches)**, **[@hyperstown](https://github.com/hyperstown/maps-patches)**, and **Morphe Admins & Maintainers**.

### 8. Google Photos (`com.google.android.apps.photos` · `8.4.0.1038368332` · 35 patches)
- **Original Clean-Room Engineering:** Protected `Days / Weeks / Months` grid-zoom pill declutter (`#174`), Android 15–18 edge-to-edge system navigation bar clearance (`#206`), DCIM camera backup scope controls, Creations & Locked Folder compatibility, Phenotype labs, and independent local media scanner.
- **Acknowledgements:** **[@Akash-Sriram](https://github.com/Akash-Sriram/morphe-google-photos)**, **[@lokesh-sparrow](https://github.com/lokesh-sparrow/loki-patches)**, **[@kasimeka](https://github.com/kasimeka/morphe-patches)**, **[@bearinmindcat](https://github.com/bearinmindcat/morphe-patches)**, **[@RookieEnough](https://github.com/RookieEnough/De-Vanced)**, **[@rushiforai](https://github.com/rushiforai/morphe-patches)**, **[@ineednotitle](https://github.com/ineednotitle/Proteus-Patches)**, **[@mjyoke1111](https://github.com/mjyoke1111/gphotos-ultimate)**, **[@hmy0901](https://github.com/hmy0901/GPhotos-MediaScanner)**, and **Morphe Admins & Maintainers**.

### 9. Instagram (`com.instagram.android` · `459.0.0.47.68` · 250 patches)
- **Original Clean-Room Engineering:** Ghost Story/DM/Live/Instants/Active-Status suite, persistent surface & button layout declutter, QuickSnap / Instants CDN vault (`#205`), Force SDR Anti-HDR Brightness Guard, JPEG EXIF/GPS upload stripper, Reels Conscious Gate & scroll lock, Following-first startup, and dynamic version HUD.
- **Acknowledgements:** **[@SysAdminDoc](https://github.com/SysAdminDoc/HushGram)**, **[@crimera](https://github.com/crimera/piko)**, **[@aic0d3r](https://github.com/aic0d3r/oxbow)**, **[@Sayan201](https://github.com/Sayan201/jellyfinsta-morphe)**, **[@brosssh](https://github.com/brosssh/morphe-patches)**, **[@southstar21dev](https://github.com/southstar21dev/southstar21-patches)**, **[@ineednotitle](https://github.com/ineednotitle/Proteus-Patches)**, **[@xboyrex](https://github.com/xboyrex/rex-ig-lite)**, **[@hemk651](https://github.com/hemk651/meta-patches)**, **[@FoxxoOwO](https://github.com/FoxxoOwO/foxxo-patches)**, **[@WaggBR](https://github.com/WaggBR/Wagg13Patch_Morphe)**, **[@iAmGodKiller](https://github.com/iAmGodKiller/M3-Redesign)**, **[@SoCuul](https://github.com/SoCuul/SCInsta)**, and **Morphe Admins & Maintainers**.

### 10. Locket Widget (`com.locket.Locket` · `2.5.0` · 100 patches)
- **Original Clean-Room Engineering:** Native Kotlin `2.5.0` Jetpack Compose Settings bridge, free-space-aware Coil 3 `768 MiB` persistent image cache (`resolveCoil3DiskCacheBytes`), live-toggleable signed-byte OkHttp concurrency boost, 7-day friend profile cache optimization, `WidgetPushService` notification privacy & per-friend mute suite, silent `MediaActionSound` shutter, decoupled Media3 video encoder tuning, and 22+ interactive Camera/LUT/Photobooth/Wrapped studios.
- **Acknowledgements:** **[@RyuuseiAkira](https://github.com/RyuuseiAkira/locket-patches)** and **Morphe Admins & Maintainers**.

### 11. Messenger (`com.facebook.orca` · `590.0.0.61.199` · 200 patches)
- **Original Clean-Room Engineering:** Liquid Glass Neon `CapsulePillSpan` Recalled/Edited Message Vault & archived View-Once photo resurrection, Vivo/iQOO stale launcher dot cleaner (`#246`), compact Overview card layout (`#241`), `InboxThreadPreviewDialogFragment` tap-stay protection (`#168`), ad-attribution link cleaner, and 18+ interactive privacy/chat studios.
- **Acknowledgements:** **[@SysAdminDoc](https://github.com/SysAdminDoc/HushMessenger)**, **[@anhtuan1402](https://github.com/anhtuan1402/aqua-patches)**, **[@RookieEnough](https://github.com/RookieEnough/De-Vanced)**, **[@Just-a-lurker](https://github.com/Just-a-lurker/messenger-morphe-patches)**, **[@rushiforai](https://github.com/rushiforai/morphe-patches)**, **[@Prophet1218](https://github.com/Prophet1218/Facebook-patches)**, **[@mnhqngl](https://github.com/mnhqngl/quang-patches)**, and **Morphe Admins & Maintainers**.

### 12. Netflix (`com.netflix.mediaclient` · `9.95.0 build 3 74836` · 50 patches)
- **Original Clean-Room Engineering:** W^X 16 KB BTI/PAC `libkxguard.so` (Widevine L1 preserved), structural V2 `PauseAdsVideoDataResult` pause-ad shield, CLv2 telemetry blocker, MX-Player brightness/volume/seek gestures, A-B loop, WCAG subtitle backdrop, Cinema Audio DSP, and `NetflixGenreCatalog`.
- **Acknowledgements:** **[@semicoloncolonel](https://github.com/semicoloncolonel/mobile-enhancement-patches)**, **[@ajstrick81](https://github.com/ajstrick81/morphe-androidtv-patches)**, **[@BakaUsopp](https://github.com/BakaUsopp/GodUsopp)**, and **Morphe Admins & Maintainers**.

### 13. Reddit (`com.reddit.frontpage` · `2026.50.0` · 8 patches)
- **Original Clean-Room Engineering:** `RedditFeedFilterStudio` (offline keyword/regex/subreddit/flair/domain filter + local user tags), clean unwatermarked media download, `/s/` share URL sanitizer & `old.reddit.com` / `vxreddit.com` host rewriter, AutoModerator one-shot collapser, and screenshot-popup / shake-to-report silencer.
- **Acknowledgements:** **Reddit Enhancement Suite (`RES`)**, **RedditEnhancer** browser extension, ReVanced/Morphe Reddit community concepts, and **Morphe Admins & Maintainers**.

### 14. SoundCloud (`com.soundcloud.android` · `2026.12.04-release` · 8 patches)
- **Original Clean-Room Engineering:** `SoundCloudAudioStudio` (Media3 `ExoPlayerImpl` `0.5x–2.5x` speed & pitch controller, non-root 5-band `Equalizer` / `BassBoost` / `LoudnessEnhancer`, 20s logarithmic fade-out sleep timer, `Classic` / `Sunset` / `Lavender` `<activity-alias>` icon switcher), audio/queue/banner ad shield, `?si=` share tracker cleaner + `#t=` timestamp sharing, waveform comment declutter, and stream repost filter.
- **Acknowledgements:** **[@Allvoid](https://github.com/Allvoid/arsound)**, **[@2kshoka](https://github.com/2kshoka/morphe-patches)**, **[@johninnld](https://gitlab.com/johninnld/nl-morphe-patches)**, and **Morphe Admins & Maintainers**.

### 15. Spotify (`com.spotify.music` · `9.2.8.2987` · 49 patches)
- **Original Clean-Room Engineering:** High-register (`v16..v255`) `ThreadLocal`-staged `SpotifySignatureTrust` (`#179`), non-empty `ProtobufList` Home fallback guard (`#179`), multi-category SponsorBlock podcast skipper with 1-tap `UNDO` pill (`#234`), 4-RPC Esperanto ad-slot interceptor, 4 Mega Hidden Labs, Sub-Bass/Vinyl/Reverb DSP, LRCLIB synced lyrics, and Bluetooth Multipoint loop guard.
- **Acknowledgements:** **[@pablobaro](https://github.com/pablobaro/pablobaro-morphe-patches)**, **[@spicetify](https://github.com/spicetify/morphe-patches)**, **[@sircoderin](https://github.com/sircoderin/morphe-patches)**, **[@DesmondNdunda](https://github.com/DesmondNdunda/Nightwave)**, **[@dunecache](https://github.com/dunecache/oyasumi-patches)**, **[@farbener](https://github.com/farbener/shuffle-plus-spotify)**, **[@sujaan13](https://github.com/sujaan13/spotify-scroll-lock-patches)**, **[@miercolesv](https://github.com/miercolesv/miercolesv-patches)**, **Spicetify**, **SponsorBlock**, **LRCLIB.net**, and **Morphe Admins & Maintainers**.

### 16. Threads (`com.instagram.barcelona` · `459.0.0.50.69` · 8 patches)
- **Original Clean-Room Engineering:** 6-activity external browser router (`BrowserLiteIntent.EXTRA_URI` + `l.threads.com` / `?xmt=` unwrapper), `LocationPluginImpl` precise-location shield, clipboard auto-sanitizer, lossless JPEG `APP1`/`COM` EXIF/GPS scrubber, and Tigon high-res media vault.
- **Acknowledgements:** **[@SysAdminDoc](https://github.com/SysAdminDoc/HushThreads)**, **[@crimera](https://github.com/crimera/piko)**, and **Morphe Admins & Maintainers**.

### 17. Tinder (`com.tinder` · `17.47.0` · 8 patches)
- **Original Clean-Room Engineering:** Accidental Super-Like, Boost, Pass/Like & Unmatch Confirmation Shield, inline `mi <-> km` dual-unit distance converter, full profile bio expand & quick-copy, `ShareProfileActivity` tracker sanitizer, Sentry shake-to-feedback silencer, and upsell modal declutter.
- **Acknowledgements:** **[@WaggBR](https://github.com/WaggBR/Wagg13Patch_Morphe)** and **Morphe Admins & Maintainers** for high-level accidental-swipe safety & declutter UX concepts.

### 18. Waze (`com.waze` · `5.30.0.0` · 8 patches)
- **Original Clean-Room Engineering:** `WazeWindshieldHudOverlay` (mirrored `scaleX(-1f)` `#000000` OLED Night Windshield HUD, `>= 43.0°C` battery thermal guard, orbital burn-in pixel shift), `AdsNativeManagerBase.showAdvertisementTakeoverJNI` shield, `waze.com/ul?ll=` -> RFC 5870 `geo:` universal map bridge, and transient audio-ducking clarity router.
- **Acknowledgements:** **[@Johnnycyan](https://github.com/Johnnycyan/waze-morphe-patches)** and **Morphe Admins & Maintainers**.

### 19. Zalo (`com.zing.zalo` · `26.12.01` · 50 patches)
- **Original Clean-Room Engineering:** Pure-Java `JavaAudioCaptureSession` call recorder (`#6`), user-owned Google Drive backup UI restoration (`#27`), `QuickCommentView` register-safe hooks (`#22`/`#30`), Anti-Phishing/Punycode Guard, Entity Extractor, OCR/VietQR, Inline Message Translator, Protected Chat Freedom, Per-Chat Stealth Rules, and OLED Night Dimmer.
- **Acknowledgements:** **[@Nezumi-2711](https://github.com/Nezumi-2711/morphe-patches)**, **[@zeldrisho](https://github.com/zeldrisho/morphe-patches)**, **[@MrZen287](https://github.com/MrZen287/zensetting-patches)**, **[@ElectroHeavenVN](https://github.com/ElectroHeavenVN/morphe-patches)**, **[@anhtuan1402](https://github.com/anhtuan1402/aqua-patches)**, **[@rustybrozen](https://github.com/rustybrozen/anhpan-patches)**, **[@segfawlt](https://github.com/segfawlt/morphe-patches-zalo)**, **[@mnhqngl](https://github.com/mnhqngl/quang-patches)**, **[@PATCoder97](https://github.com/PATCoder97/morphe-zalo-tp75)**, **[@amarinne](https://github.com/amarinne/zalo-patch)**, **[@longkrichamp-sketch](https://github.com/longkrichamp-sketch/ZaloX)**, **[@ncdai](https://github.com/ncdai/zadark)** (*ZaDark*, `MPL-2.0`), and **Morphe Admins & Maintainers**.

---

## 3. Third-Party Libraries & Datasets

| Project | Repository / URL | License | Usage |
| :--- | :--- | :--- | :--- |
| **ClearURLs Rules** | https://github.com/ClearURLs/Rules | `LGPL-3.0` | Tracking-parameter taxonomy referenced by clean-room URL sanitizers across all 19 apps. |
| **SponsorBlock API** | https://sponsor.ajay.app | `CC BY-NC-SA 4.0` / `LGPL-3.0` | Public crowdsourced podcast segment API queried optionally by Spotify `PodcastSponsors`. |
| **LRCLIB.net** | https://lrclib.net | `MIT` | Open synced lyrics lookup optionally queried by Spotify Lyrics Studio. |
| **Unicode CLDR** | https://www.unicode.org/license.txt | `Unicode-3.0` | ISO 639 / BCP 47 language, script, and territory metadata for the 63-language full-sentence & 222-language Hub chrome localization registry. |

---

## 4. Historical Attributions (Removed Applications)

Earlier repository revisions (`v1.93.0`, `v1.95.0`, `v1.96.0`) contained additional applications (such as Discord, Chess.com, Gmail, TikTok, WhatsApp, Telegram, Twitter/X, Gboard, Brave, Lightroom, Alight Motion, InShot, and YouTube variants) that were permanently removed from the active source tree and `.mpp` bundles by repository owner directive. Full historical records remain preserved in [`NOTICE`](../NOTICE).
