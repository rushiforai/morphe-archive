# Threads X0R — Reverse Engineering & Ecosystem Research (`com.instagram.barcelona` `457.0.0.57.74`)

## 1. Target APK Anatomy (Verified Statically)

| Property | ARM64 (`arm64-v8a`) | x86_64 (`x86_64`) |
| :--- | :--- | :--- |
| Package Name | `com.instagram.barcelona` | `com.instagram.barcelona` |
| Official Version Name | `457.0.0.57.74` | `457.0.0.57.74` |
| Official Version Code | `512708498` | `512708510` |
| Distribution Format | Official Meta-signed Split XAPK (3 modules) | Official Meta-signed Split XAPK (3 modules) |
| Min / Target SDK | `minSdk 28` / `targetSdk 37` (`compileSdk 37`) | `minSdk 28` / `targetSdk 37` (`compileSdk 37`) |
| Stock XAPK SHA-256 | `2fc689721fa6754ee7eaf50a1314e8f3493ae398aa6c367c971531fbf8df9464` | `d801002d09fa812a413bb0e602d332e63a04945fb2ecfff0189400b3db368334` |
| DEX Structure | 20 original DEX files (`143,344–143,351` classes) | 20 original DEX files (`143,351` classes) |
| Main Entry Activity | `com.instagram.barcelona.mainactivity.BarcelonaActivity` (extends `com.instagram.base.activity.IgFragmentActivity`) | Same |

### Verified Bytecode Hook Anchors (Zero Hardcoded `LX/*` Profiles)
Every single one of the **67** Threads X0R patches resolves targets dynamically via structural fingerprints, Pando TreeJNI field hashes, string anchors, or framework call-site scans:

1. **Feed Page & Post Filtering (`FeedPageFilterPatch` + `FilterFeedPostsPatch` + `HideFeedTrendsPromoPatch`)**:
   - Intercepts Threads' feed page parser (`text_post_app_timeline` / Pando item models) and hydrates typed getters dynamically by exact Java `String.hashCode()` Pando keys:
     - `TextPostAppInfo`: `is_ghost_post` (`0xa8337285`), `share_info` (`0x9568e10e`), `link_preview_attachment` (`0x7898ae5f`)
     - `ShareInfo`: `reposted_post` (`0x8b04e78d`), `quoted_post` (`0x49216117`), `quoted_attachment_post` (`0x603b4d65`)
     - `Media`: `gen_ai_detection_method` (`Media.A1f()` → `LX/9el;.BOG()Ljava/lang/String;`, filtering out GraphQL `Tree.getTypeName()` and `NONE`/`UNKNOWN`/`*_UNSPECIFIED` values), author `User` (`is_verified` hash)
   - Suppresses Trends / Topic clusters, Meta AI feed units, promo cards, and sponsored units across all 80 `LX/3AH;` feed unit types cleanly without empty list gaps.

2. **Quad-Layer DM Ghost Mode (`DmGhostModePatches.kt`)**:
   - **Hide Typing Indicator**: Resolves outgoing typing mutation dispatcher via `"BcnPublishTypingIndicatorEventMutation"` + `"slide_publish_typing_indicator_event_mutation"` (`V` return) and injects a fast `DmGhostMode.blockTypingIndicator()` guard.
   - **Hide Read Receipts (4 layers)**:
     1. `ChatRepository.A0a(String)` (`"mark_thread_read-"`): stops read receipts before `LX/8qu;` mutation enqueue.
     2. Slide read receipt processor (`"BcnMarkThreadReadMutationProcessor"`): locates the exact packed/sparse switch arm key inside coroutine `invokeSuspend`, traces the exact `$t` argument register passed to `<init>` to find the unique void processor (`LX/8qv;->EjH`), and invokes the Slide `LX/QmL;->E9G(null)` completion callback before returning early so `SendMutationManager` never stalls.
     3. Slide active-in-thread presence beacon (`"BcnMarkUserActiveInThreadProcessor"`, `LX/8xj;->EjH`): void guard invoking `LX/QmL;->E9G(null)` before `return-void`.
     4. Direct legacy seen dispatcher (`"mark_thread_seen-"`): void guard at method entry.

3. **Spoilers (Text + Media), Video Looping, Playback Speed & Audio Mode (`VideoPlaybackAndAudioPatches.kt`, `DisableVideoLoopingPatch.kt`)**:
   - **Auto-reveal spoilers**: Hooks text spoiler spans (`"SpanUtil::addSpoilerAnnotation"`), Pando `TreeJNI` media spoiler getters (`is_spoiler_media` `0xb71778d2`, `LX/1j7;->DYF`), AND direct GraphQL `is_spoiler_media` reads (`SpoilerReveal.revealMediaFlag*`), explicitly skipping `DraftsPreviewRepository` so user drafts stay untouched.
   - **Disable video looping**: Matches HeroPlayer `setLooping(Z)V` (`"HeroServicePlayer.setLooping"` + `"Set Looping"`) AND reroutes all 6 `android.media.MediaPlayer.setLooping(Z)V` calls to `VideoLooping.setMediaPlayerLooping`.
   - **Video playback speed**: Resolves `HeroServicePlayer.setPlaybackSpeedInternal(F)` (`LX/6Qf;.A1P`, anchored via `"HeroServicePlayer.setPlaybackSpeedInternal"`), `HeroServicePlayer.playInternal` (`LX/6Qf;.A1S`, anchored via `"HeroServicePlayer.playInternal"`), and `HeroManager.setPlaybackSpeed` (`LX/5zp;.A0U`, anchored via `"HeroManager.setPlaybackSpeed"`), plus wires `VideoPlayback.applyPlaybackSpeedInternal(Object, float)` stub directly to `LX/6Qf;.A1P`.
   - **Default video audio mode**: Hooks `HeroServicePlayer.setVolumeInternal(F)` (`LX/6Qf;.A1O`), `HeroServicePlayer.setVolume(F, String)` (`LX/6Qf;.A2d`), and all 6 `android.media.MediaPlayer.setVolume(FF)V` call sites via `VideoAudio.resolveVolume(Object, float)` and `VideoAudio.setMediaPlayerVolume` (supporting per-player `start_unmuted` with `WeakHashMap` tracking so manual tap-to-mute continues to work!).

4. **Default Home Feed, Upload Quality, Lossless EXIF/GPS Scrubber & Tab/Post Interactions (Wave 4)**:
   - **Default home feed (`DefaultHomeFeedPatch.kt`)**: Resolves `YourFeedsRepository.<init>` via `"barcelona_your_feeds"`, `"custom_default_feed_tab_id"`, `"following_feed"`, `"for_you_feed"`, `"ghost_posts"` and wraps initial default tab name/id reads with `DefaultFeedTab.overrideTabName` / `overrideTabId`.
   - **High-quality uploads & Lossless EXIF/GPS scrubber (`ThreadsMediaCreationPatches.kt`)**: Shared `threadsBitmapCompressPatch` reroutes all **104** `Bitmap.compress(CompressFormat, int, OutputStream)` sites once to `ThreadsMediaCreation.compressBitmap` (applying 100% JPEG quality and/or strict ITU-T T.81 allowlist EXIF/GPS/XMP/IPTC/COM/Motion-Photo scrubbing while preserving orientation & ICC profiles). `highQualityUploadsPatch` additionally hooks `high_quality_media_upload` static getter (`LX/Bnt;.A00`), and `stripUploadExifGpsPatch` reroutes **8** `android.media.ExifInterface` getters (`getAttribute*`, `getLatLong`, `hasThumbnail`, `getThumbnail*`) to a safe geometric-tag allowlist.
   - **Hide navigation tabs (`HideNavigationTabsPatch.kt`)**: Dynamically locates the bottom-bar tab loop lambda (`LX/1yB;.invoke`) via `"BdsBottomNavigationBar"` + `"BdsTabBarButton"`, hooks the tab `List` register (`v56`) right before `List.size()` with `HiddenTabs.filterTabs`, and wires `HiddenTabs.tabName(Object)` via `tabBadges()` — coexisting cleanly with `FloatingTabBarPatch` while unconditionally keeping `home_tab` and `my_profile_tab`.
   - **Hide engagement counts (`PostInteractionPatches.kt`)**: Structurally matches unified Compose UFI button renderer `LX/6tM;.A00` (called by Like `LX/6tI;.A00`, Reply `LX/6sL;.A05`, Repost `LX/6sL;.A04`, Share `LX/6sL;.A03 → LX/6vF`) and routes numeric count `p10` (`I`) and optional count text `p5` (`String`) through `EngagementCounts.filterCount*` while leaving accessibility label `p4` intact.
   - **Confirm before Like & Repost (`PostInteractionPatches.kt`)**: Hooks `LikeButtonWithMultiAccount` (`LX/6sL;.A01`, wrapping `onLikeClick` `Function0` `p8`) and `RepostButton` (`LX/6sL;.A04`, wrapping `onRepostClick` `Function0` `p3` while leaving `onLongClick` untouched). Uses `implementFunction0(ConfirmPostActions$ConfirmingAction)` + `WeakHashMap` identity caching for zero Compose recomposition churn and zero `kotlin-stdlib` dependency in `extensions/threads`.

5. **Window, Display, Conscious Usage Gate, Quick Profiles, 5-API HDR, Dual-Layer Haptics, Predictive Back & Security Hooks (`SecurityAndSystemPatches.kt`)**:
   - Hooks `IgFragmentActivity.attachBaseContext(Context)` for independent in-app UI font scaling (`80%–135%`), `IgFragmentActivity.onBackPressed()` AND Android 13+ Predictive Back (`OnBackInvokedCallback` via D8-outlined `DoubleBackExit.Api33BackGuard`) for Double-back to exit.
   - Relaxes `android:screenOrientation="unspecified"` + `android:resizeableActivity="true"` across all 16 non-camera browsing/modal/webview/URL/share/login activities.
   - Intercepts all 5 Android HDR boost APIs (`11` call sites) via `HdrClampHook`, `Window.setFlags`/`addFlags`/`SurfaceView.setSecure` via `WindowSecurityHook`, and `View.performHapticFeedback` (`33`) + all 7 `Vibrator.vibrate` overloads (`11`) via `HapticBlocker`.
   - Registers `ThreadsWindowController` (`Application.ActivityLifecycleCallbacks`) orchestrating pause-immune `PBKDF2WithHmacSHA256` (`100k`) + `BIOMETRIC_STRONG` App Lock, `SettingsDialog` `FLAG_SECURE` + `FLAG_KEEP_SCREEN_ON` + live Night Dimmer, HTTP/SOCKS5 proxy, and Wave 4's `ConsciousUsageGate` (local `yyyyMMdd` active-only 15s tick timer + 15m snooze, skipping while Settings open).
   - Built-in `QuickProfiles` applies curated 1-tap preset bundles (`Night reading (OLED)`, `Stealth privacy`, `Zen focus`) with atomic JSON `Undo` snapshot while strictly excluding `SENSITIVE_KEYS` (App Lock, Recents Shield, Screenshots, Proxy).

6. **Meta Redex DEX vs Android SDK `d8` (`R8 8.10.9-dev`)**:
   - Threads `457.0.0.57.74` ships Redex-optimized stock DEX files that trigger an internal `NullPointerException` inside SDK Build-Tools `36.0.0`'s `d8` when passed the unmodified stock `classes.dex`.
   - Bytecode verification uses a strict 4-layer pipeline: (1) Morphe `--validate`, (2) `dexdump -c` across **every single DEX file** (`22–23` DEXes, `0` failures), (3) `d8 --min-api 28` on all newly generated extension & modified-class DEXes (`0` errors), and (4) real on-device Android ART `cmd package compile -m verify -f` (`dex2oat`, `Success`) + live FIFO UI & Logcat verification.

---

## 2. Upstream Ecosystem Comparison

| Upstream Bundle | Patches | Target Version | License | Absorbed & Upgraded in `Threads X0R` (`67` Patches) |
| :--- | :---: | :--- | :--- | :--- |
| `SysAdminDoc/HushThreads` | 34 | `457.0.0.57.74` | GPL-3.0 | 100% parity (34/34, verified at `c031846` / `v0.0.19`) + 100% Vietnamese l10n (`649` entries) + `zaxor-threads://settings` deep link + dynamic accent UI + Quick Profiles + expanded categories (`Security`, `Display`) |
| `zeldrisho/morphe-patches` | 6 | `453.0.0.56.79` | GPL-3.0 | 100% parity (Hide ads, Remove AD_ID, Change package name, Change app name, Hide suggested users, Sanitize sharing links) — upgraded to `457.0.0.57.74` |
| `durgesh0505/chiggi_morphe_patches` | 4 | `434.0.0.41.74` | GPL-3.0 | 100% parity (Hide ads, Remove AD_ID, Change package name, Change app name) — upgraded to `457.0.0.57.74` |
| `MrxSiN/ThreadsHideAds` & `kareemlukitomo/morphe-patches` | — | Legacy | GPL-3.0 | Cross-checked ad-removal & feed-unit anchors |
| **Threads X0R Original Innovations** | **+33** | **`457.0.0.57.74`** | **GPL-3.0** | **Waves 1–3 (+24):** Quad-Layer DM Ghost Mode (4 Read Receipt layers + Typing), Feed Post Filter (Keywords/#/@/Regex/Reposts/Quotes/Links/AI/Ghost/Verified), Complete 80-Unit Feed Trends & Promo Filter, Hide Meta AI Prompts, Auto-Reveal Text & Media Spoilers, Dual-Layer Disable Video Looping, Custom Share Domain (`vxthreads.net`/`fixthreads.net`), UI-Only Hide Verified Badges, 6 Dark Theme Palettes, 9 Accent Colors (+ Material You), Pause-Immune Biometric + PBKDF2-SHA256 (`100k`) PIN App Lock, Recents Privacy Shield, Allow Screenshots Everywhere, Per-App HTTP/SOCKS5 Proxy & Live TCP Probe, 120Hz/90Hz Refresh Rate, 5-API SDR/HDR Clamp (`11` sites), OLED Night Dimmer & Warm Filter, Independent UI Font Scale, Keep Screen Awake, Dual-Layer View+Vibrator Haptics Blocker (`44` sites), 16-Activity Landscape & Split-Screen, API 33+ Predictive Back Double-Back Exit, Remove 8 Invasive Permissions, 12-Language Switcher (`649` VI strings), Session Filter Stats & NIO Symlink-Safe Cache Cleaner.<br>**Wave 4 (+9 + Quick Profiles):** Video Playback Speed (`0.5x–2.0x`), Default Video Audio Mode (`start_unmuted` / Always Unmuted / Always Muted), Default Home Feed (`Following` / `For you` / `Ghost posts`), High-Quality Photo Uploads (`high_quality_media_upload` + JPEG 100%), Lossless ITU-T T.81 Photo EXIF/GPS/XMP/IPTC/Motion-Photo Scrubber + Safe `ExifInterface`, Hide Navigation Tabs (Search/Create/Activity/Messages with Home+Profile protection & Floating Tab Bar coexistence), Hide Engagement Counts (Zen Mode), Confirm Before Like & Repost (Compose-identity-stable), Conscious Usage Gate & Daily Timer (`15–120m` + 15m snooze), plus 1-Tap **Quick Profiles** (*Night reading OLED*, *Stealth privacy*, *Zen focus* + atomic **Undo**). |
