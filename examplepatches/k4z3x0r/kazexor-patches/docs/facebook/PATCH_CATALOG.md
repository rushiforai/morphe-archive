# Facebook X0R (`com.facebook.katana`) — Patch Catalog

**Target Official Stable APK:** `589.0.0.103.55` (`versionCode: 707827228`, `minSdk: 30`, `arm64-v8a`, 36 DEX)  
**Extension Module:** `:extensions:facebook` (`extensions/facebook.mpe`, Aurora X0R v2.1 UI, Meta Blue `#0866FF` accent)  
**Total Patches:** `53` (`1` base Settings Hub + `52` real zero-stub fail-fast features; `29` default-ON, `24` opt-in; **Wave M `+29` superset expansion**, zero hardcoded Redex `LX/*`)  
**Policy & Integrity Guarantee:** 100% non-root, 100% zero-stub (every single patch verified with real fail-fast bytecode/resource/runtime targets on `589.0.0.103.55`), zero hardcoded Redex (`LX/*`) class names, full Meta ecosystem coexistence (enforced by `FacebookExtensionSyncTest` & `ExtensionBridgeVerificationTest`).

## 1. Settings (1 Patch — Base Dependency)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Settings menu** | ON | — | Installs the Aurora X0R v2 `Facebook X0R` Settings Hub (`FacebookSettingsActivity`, `exported="false"`), internal non-`BROWSABLE` deep link (`zaxor-facebook://settings` on both `FbMainTabActivity` and enabled `LoginActivity` alias), launcher Dynamic Shortcut, `android:extractNativeLibs="true"`, hierarchy-walked `attachBaseContext` pre-ContentProvider bootstrap, bilingual VI/EN UI, 14 WCAG themes, Bento Ring Gauge, Quick Profiles + Undo, 64 KB / 128-key positive typed JSON backup, `AtomicBoolean` CrashGuard, and Diagnostics. |

## 2. Ads & Commercial Blockers (3 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Hide sponsored posts (Feed)** | ON | `hide_sponsored_posts` | Shared lazy null-safe `GraphQLFeedUnitEdge` static helper (`zaxorHidesEdge`) checking `needsFeedUnitInspection()` & exact category (`SPONSORED`, `PROMOTION`) before lazily inspecting `FBMultiAdsFeedUnit` at `FeedUnitCollectionManager.addNewEdgeToCollection` (including Redex-outlined delegates) with zero blank gaps. |
| **Hide sponsored stories** | ON | `hide_sponsored_stories` | Fail-fast pass-through returning the unmodified organic `ImmutableList` across all 4 verified `589.0.0.103.55` story bucket ad sources (`handling_inorganic_clash`, all `uninsertedMainAdsQueue` placement callers, `AdPaginatingBucketStaticInsertionDataSource.getBuckets`, `StoryViewerMidCardDataSource.getBuckets`). |
| **Block ad prefetch & Audience Network** | ON | `block_ad_prefetch` | Deduplicated, fail-fast void-method gating across all 7 verified kept background WorkManager ad-prefetch & ML ad-ranking jobs (`FeedAdsChannelBackgroundPrefetchInitializerAppJob`, `FeedAdsChannelEmergingSurfacePrefetchInitializerAppJob`, `ReelsAdsBackgroundPrefetchAppJob`, `StoryViewerAdsPrefetchAppInitializationController`, `StoryViewerAdsPrefetchController`, `NewsFeedAdCacheSyncInitializerAppJob`, `MlRankerAppJob`). |

## 3. Feed, Reels & AI Clean-Up (7 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Hide suggested & PYMK posts** | ON | `hide_suggested_posts` | Filters `ENGAGEMENT_QP`, `INJECTED_STORY`, `TRENDING`, `RECOMMENDED`, `SUGGESTED`, `PYMK`, `PEOPLE_YOU_MAY_KNOW` categories and 7 verified `FeedUnit` types (`PaginatedPeopleYouMayKnowFeedUnit`, `GroupsYouShouldJoinFeedUnit`, `ClientTriggeredQPFeedUnit`, etc.) at the shared feed funnel. |
| **Hide Reels in news feed** | ON | `hide_feed_reels` | Filters `FB_SHORTS` / `Reels` categories and `Shorts`/`Reels` inline feed shelves between friends' posts. |
| **Hide Meta AI & AI summaries** | ON | `hide_meta_ai` | Filters `META_AI`/`GEN_AI` categories and `XFBFBImplicitMetaAIFeedUnit`/`*MetaAI*` feed cards. |
| **Hide Stories tray in feed** | OFF | `hide_stories_tray` | Filters `StoriesTrayFeedUnit` & `DiscoverFeedUnit` at the shared feed funnel for a minimal posts-only feed (opt-in). |
| **Hide Memories & Throwback cards** | OFF | `hide_memories_cards` | Filters `ThrowbackPromotionFeedUnit`, `ThrowbackSectionHeaderFeedUnit`, `ThrowbackPermalinkStoryFeedUnit`, and `GoodwillThrowbackFeedUnit` at the shared feed funnel (opt-in). |
| **Block background-return feed refresh** | ON | `block_return_refresh` | Fail-fast entry guard on `maybeRefreshStalePost-REFRESH_FROM_NETWORK_AND_CLEAR_UI` and `onUserLeftApp runnable` so returning from background keeps your exact scroll position. |
| **Hide posts by custom keywords** | OFF | `hide_posts_by_keywords` | Cached comma-separated keyword filter on feed units managed live inside Aurora Hub (opt-in). |

## 4. Privacy & Anti-Tracking (5 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Block ad telemetry & Advertising ID** | ON | `block_ad_telemetry` | Fail-fast neutering of 6 verified ad telemetry/PrivacySandbox classes (`AdsScreenshotController`, `AppInstallTrackerScheduler`, `AppInstallService`, `LatStatusJob`, `PrivacySandboxCapabilitiesChecker`, `TestPACustomAudienceAppJob`), single-match ad-ID mutation senders, and a clean single row of nulls from `AttributionIdProvider$Impl.query`. |
| **Block screenshot & recording detection** | ON | `block_screenshot_detection` | Fail-fast guard on `ScreenshotContentObserver.onChange(boolean, Uri)` plus API-26-safe reflective bridging of Android 14/15 `Activity.registerScreenCaptureCallback` (`Object` param) and `WindowManager.add/removeScreenRecordingCallback` app-wide. |
| **Sanitize shared links (strip tracking)** | ON | `sanitize_sharing_links` | Branch-target-safe return rewriting on `ExternalShareTracker`, `sfnsn` appender, and `LiveStreamingShareDialogModel` using `Uri.getQueryParameter("u")` to unwrap `l.facebook.com/l.php` redirects and strip `mibextid`, `extid`, `sfnsn`, `fbclid`, `utm_*`, etc. |
| **Open web links in external browser** | ON | `open_links_externally` | Register-liveness-checked `invoke-static/range` hooks on `BrowserLiteDIActivity` & `BrowserLiteActivity` (`onCreate`/`onNewIntent`) redirecting safe external `http(s)` links (never internal Meta hosts, never self-looping, never while locked) to Android's default browser with trackers stripped. |
| **Allow screenshots on restricted screens** | OFF | `allow_screenshots` | Fail-fast `Window.addFlags`/`setFlags` and 1-for-1 `IPUT` → `setLayoutParamsFlags(LayoutParams, int)` rewriting (zero `VerifyError` risk) excluding all `Lapp/zaxor/` classes so Facebook screens can be captured without ever weakening X0R's own Recents Shield (opt-in). |

## 5. Display, Media & Navigation (2 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **Turn off blinding HDR brightness** | ON | `disable_hdr_brightness` | Fail-fast DEX rewrite of all `Window.setColorMode(I)V` and `Window.setDesiredHdrHeadroom(F)V` calls outside `Lapp/zaxor/` plus live window clamping in `FacebookWindowController` so HDR videos and Reels stay at comfortable SDR brightness. |
| **Liquid glass floating tab bar** | OFF | `liquid_glass_tab_bar` | Layout-safe frosted liquid-glass capsule styling on `FbMainTabActivity`'s bottom navigation bar (opt-in). |

## 6. System, Security & Coexistence (6 Patches)

| Patch Name | Default | Feature ID | Behavior |
| :--- | :---: | :--- | :--- |
| **AMOLED pure black dark theme** | ON | `amoled_dark_theme` | Build-time remapping of dark gray surface tokens in `res/values*/colors.xml` to pure `#000000` OLED black while preserving Light Mode (`[Build-time]` badge in Aurora Hub). |
| **OLED night dimmer & 120Hz refresh** | ON | `oled_dimmer_120hz` | In-window warm/dim OLED comfort scrim (with dusk-to-dawn auto-night, zero overlay permission, synced to dialogs) + resolution-matched 120Hz refresh mode selection. |
| **Biometric/PIN lock & Recents shield** | OFF | `biometric_app_lock` | Wave G API-30+ `BIOMETRIC_STRONG` + PBKDF2-HMAC-SHA256 (100k iters, async off-main-thread hashing, `char[]` zeroing, `Settings.Global.BOOT_COUNT` tamper-proof cross-reboot lockout) + `1000dp` opaque cover + Back trap + A11y sibling hiding + owned `FLAG_SECURE` Recents Shield (opt-in). |
| **Floating X0R pill & double-back guard** | ON | `floating_pill_back_guard` | Draggable in-window frosted `X0R` pill (hidden when locked, zero overlay permission, dynamic bounds) + fail-fast `FbMainTabActivity.onBackPressed()` double-Back guard strictly scoped to task root with empty fragment backstack. |
| **Coexist with Meta apps & restore trust** | ON | `coexist_meta_restore_trust` | Build-time fail-fast rename of shared Meta permissions (`FB_APP_COMMUNICATION`, `ACCESS`) in manifest + DEX to `app.zaxor.facebook.*`, own-UID-only fail-closed trust restoration (`PackageSignersFingerprint` + FBNS `PackageInfoUtil` `fbnsSignersOf`), and branch-safe x86+arm translated start skip (`CSE skip_app_inits: %s`). |
| **Install beside stock Facebook (Clone)** | OFF | `change_package_name` | Build-time side-by-side cloning (`com.facebook.katana.x0r`): expands relative `.Component` names, renames package, 5 Facebook-owned permissions, all 31 `<provider>` authorities, task affinities, push categories, launcher labels, records `clone_package` build default for `<clinit>` / `ContentProvider` startup, and rewrites DEX own-authority literals via `remapOwnAuthority`. |
