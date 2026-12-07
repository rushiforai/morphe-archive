# Instagram X0R — Complete Patch Catalog (95 Verified Non-Root Patches)

All 95 patches target `com.instagram.android` (verified on official Meta-signed stable `457.0.0.55.73`, `minSdk 28`, 100% Non-Root). Every default-enabled patch (91 patches) plus all 4 opt-in patches (95/95 total) pass strict `morphe-cli --validate`, `apksigner verify`, `dexdump -c` on all 36 emitted DEX files, and an emitted-DEX forensic audit confirming **122 distinct host→extension targets**, **912 total call sites**, **17/17 populated bytecode stubs**, and **0 silent 0-hit hooks**.

## 1. Setup & Coexistence (7 patches: 3 default, 4 opt-in)

| Patch Name | Default | Runtime / Build | Mechanism |
|---|---|---|---|
| **Install beside Meta apps** | Yes | Build-time | Namespaces `FB_APP_COMMUNICATION`, `RECEIVER_ACCESS`, and `RECEIVE_ADM_MESSAGE` (`protectionLevel=signature`) in manifest & DEX so patched Instagram installs cleanly alongside Messenger, Facebook, and Threads. |
| **Restore trust on re-signed builds** | Yes | Build-time | Own-certificate-only SHA-256 verification (`isOwnCertificate` / `areBothOwnCertificate`, single active signer via `getApkContentsSigners()`). |
| **Remove build expired popup** | Yes | Toggleable Live | Hooks the Redex-pooled `snooze_expiration_lockout_manager` handler (`shouldBypassBuildExpiry`, 1x verified in 457) and Tigon build-expiry endpoints. |
| **Disable Play Store auto-updates** | Opt-in | Build-time | Bumps manifest `versionCode` to `2147483647` while rewriting `InstagramSignature.getOriginalVersionCode()` and spoofing `PackageInfo.versionCode` / `getLongVersionCode()` strictly for self. |
| **Clone Instagram side-by-side** | Opt-in | Build-time (`clonePackageName`, `cloneAppName`) | Expands relative `.Component` names, renames package/authorities/permissions and safe package literals so `com.instagram.x0r` installs beside stock Instagram (`0` shared app providers/permissions). |
| **microG and GmsCore support** | Opt-in | Build-time | Injects `SPOOFED_PACKAGE_NAME`/`SIGNATURE` metadata and redirects `com.google.android.gms` / `c2dm` strings for de-Googled Android devices. |
| **Custom app name** | Opt-in | Build-time (`appName`) | Overrides launcher `android:label` cleanly in `AndroidManifest.xml` during finalize. |

## 2. Settings & Power Tools (5 patches)

| Patch Name | Default | Mode | Mechanism |
|---|---|---|---|
| **Settings menu** | Yes | Option: `defaultLanguage` (`auto`/`vi`/`en`) | Injects `InstagramSettingsActivity` (no `BROWSABLE` exposure), `Ig4aAppComponentFactory` exact-allowlist cold-start bypass, Obsidian Aurora Glass Hub, floating `⚙ X0R` pill, Settings banner, localized dynamic shortcut, Master Pause, CrashGuard Safe Mode, allowlisted JSON backup/restore, live lock-free session protection counters, and GPL-3.0 §0 Licenses modal. |
| **Unlock internal Developer Options** | Yes | Toggleable (Restart) | Hooks the static `(UserSession)Z` internal employee/developer gate (`isDeveloperOptionsUnlocked`, 1x verified in 457). |
| **Runtime MobileConfig override engine** | Yes | Toggleable Live | Hooks `__fbt_null__` MobileConfig getters (`Z`, `String`, `J`, `D` — 28 call sites) with register-clobber guards and atomic volatile JSON override map swap. |
| **Media and ExoPlayer cache cleaner** | Yes | Tool (Live) | Measures and clears app caches asynchronously on bounded 2-thread `IO_POOL` with canonical symlink protection. |
| **Offline usage insights** | Yes | Tool (Live) | Tracks persisted `yyyyMMdd` foreground minutes, sessions, and live protection counters (ads/trackers/ghost/links/media) entirely on-device. |

## 3. Privacy & Ghost Mode (18 patches)

| Patch Name | Default | Mechanism |
|---|---|---|
| **View stories anonymously** | Yes | Hooks `PendingReelSeenStateStore`, `reel_media_owner_id`, and Tigon `/media/seen` endpoints. |
| **View live streams anonymously** | Yes | Entry-level heartbeat request suppression (`shouldHoldLiveHeartbeat` returning `Unit.INSTANCE` — zero `COROUTINE_SUSPENDED` hang) + Tigon live join/heartbeat beacons. |
| **Hide DM read receipts** | Yes | Intercepts `IGDirectItemSeenMutation`, records local seen IDs at `mark_thread_seen-`, reconciles inbox unread state locally, and gates Tigon `/seen`. |
| **Auto-mark DM read after reply** | Yes | Hooks `DirectThreadFragment.sendTextMessage` to open a 1500ms one-shot read-receipt window on reply. |
| **Hide typing indicator** | Yes | Blocks `indicate_activity` bytecode (excluding extension classes) & Tigon endpoints. |
| **Hide active online status** | Yes | One-sided `PresenceWriteRequest.<init>` spoof (`ACTIVE` → `IDLE` via `spoofPresenceStatus`, preserving others' green dots) + Tigon `/presence/`. |
| **View Instants anonymously** | Yes | Blocks `IGQuickSnapUpdateSeenStateMutation`. |
| **View disappearing DM media anonymously** | Yes | Paired with the KeepInChat engine + Tigon `direct_v2/visual_threads` seen/replay/screenshot beacons. |
| **Block feed and Reels watch history** | Yes | Drops Tigon `clips/write_seen_state`, `feed/seen`, and `watch_time` beacons. |
| **Block screenshot and recording detection** | Yes | Hooks `FileObserver`, `ContentObserver`, Android 14+ `registerScreenCaptureCallback`, and Tigon screenshot endpoints. |
| **Allow screenshots everywhere** | Yes | Redirects `Window.setFlags`/`addFlags` (`INVOKE_SUPER`/`_RANGE` safe) with bidirectional App Lock `FLAG_SECURE` Shield precedence. |
| **Sanitize sharing links** | Yes | Redirects `ClipData.newPlainText`, `ClipboardManager.setPrimaryClip`/`setText`, `Intent.createChooser`, Share `Bundle`, and permalink builders (`cleanPermalink`), stripping host-scoped trackers + IG 450+ rotating 4-letter base64 share IDs while preserving YouTube `?t=`, search `?s=`, and auth paths. |
| **Custom sharing domain** | Yes | Rewrites copied/shared non-auth `instagram.com` links to validated custom embed domains (`kkinstagram.com`, `ddinstagram.com`, etc.) — strictly exempts `/accounts/`, `/challenge/`, `/oauth/`, `/consent/`, `/session/`. |
| **Open links in external browser** | Yes | Hooks `BrowserLiteInMainProcessIGActivity.onCreate`/`onNewIntent` (`redirectInAppBrowserOnCreate`/`redirectInAppBrowser`) + `startActivityChecked`, unwrapping `l.instagram.com` (rejecting >2-hop redirectors & FQDN dot tricks), preserving `IABAdsContext`/`EXTRA_POST_DATA`/all internal Meta domains, and resolving a non-Instagram browser package to prevent self-relaunch loops. |
| **PIN app lock and recents shield** | Yes | PBKDF2-HMAC-SHA256 (100,000 iters, 16B `SecureRandom` salt, `MessageDigest.isEqual`, persisted 5-attempt exponential lockout, enforced even in Safe Mode) opaque lock overlay across both Instagram and `InstagramSettingsActivity` + `FLAG_SECURE` Recents shield. |
| **Per-app HTTP and SOCKS5 proxy** | Yes | Installs a non-root JVM `ProxySelector` configurable via the Security & Proxy modal (secrets excluded from JSON backups). |
| **Confirm before following** | Yes | Prompts bilingual VI/EN confirmation (`holdFollow` + populated `viewOfFollow`/`statusOfFollow`/`usernameOfFollow`/`replayFollow` stubs) before new follows; skips redundant follow-review sheet ONLY within a 1500ms armed window after explicit confirmation so anti-scam warnings stay intact. |
| **Do not save recent searches** | Yes | Intercepts recent-search persistence writers (`shouldSkipRecentSearchSave`, 2x verified in 457) so typed searches stay private. |

## 4. Ads & Meta AI (10 patches)

- **Hide Feed and inline sponsored ads**, **Hide Reels, Stories, and Explore ads**, **Hide suggested posts and netego units**, **Hide paid partnership posts** (verified 457 Pando hash `is_paid_partnership`), **Remove Meta AI and Muse everywhere**, **Hide AI-labeled content** (verified 457 Pando hashes `is_ai_generated` / `gen_ai_detection_method`), **Hide Edits badges and Plus promos** (`filterEditsHeaderLabels` stripping `BASEL_*` header labels + QuickPromotion), **Skip ad-data consent reminders**, **Hide shopping tags and promos**, **Hide turn-on-notifications prompts** — wired across `FeedItem` JSON parser, `Media` field parser (with `onMediaParseStart`/`End` on all parser shapes & ThreadLocal depth guard), Ad-Pod gate, `"hatch"` share target filter, `QuickPromotion` gate, Pando `LiveTreeJNI` boolean filter, and Tigon network layer.

## 5. Feed & Distraction-Free (10 patches)

- **Following-only Home feed** (in-place void `setFollowingHeader(Map)`), **Hide Home feed completely** (`filterFeedMedia` 3x + `filterHomeFeedItem` 1x + Tigon), **Hide Reels cards inside Home feed**, **Hide Explore recommendation grid** (parse-level `shouldHideExploreGrid` emptying `sectional_items` and clearing `more_available`/`auto_load_more_enabled` so Explore never spins forever), **Hide Stories tray on Home**, **Hide suggested stories in tray**, **Hide comments everywhere** (sheet blocker + visibility-widened UFI state builder), **Hide like counts** (verified 457 inverted Pando hashes `like_and_view_counts_disabled` / `hide_like_and_view_counts` → `Boolean.TRUE`), **Disable double-tap to like** (`shouldBlockDoubleTapLike` 4x + `filterDoubleTapAction` 1x across Feed, Reels, comments, and DM), **Confirm before liking** (bilingual VI/EN confirmation via `holdFeedLike`/`holdReelLike`/`holdCommentLike` with boolean `ZZ` signatures and populated replay stubs).

## 6. Reels Controls (7 patches)

- **Disable Reels completely**, **Stop endless Reels scrolling** (`ViewPager2` input lock + pager gate), **Keep screen on while playing video** (`setKeepScreenOnBridge` 17x + `onKeepScreenOnHelper` 1x), **Conscious Gate and Focus Lock** (persisted daily usage, crisp non-blurred gate with 15-min snooze, 24h cooldown Focus Lock), **Stop video looping** (entry-level `filterVideoLooping` on concrete `setLooping(Z)V` targets — zero `kRegTypeZero` register risk), **Disable video autoplay** (`VideoAutoplayChecker` `filterVideoAutoplay` 2x + `IgVideoPlayerImpl.playInternal` tap-window `shouldHoldAutoplayStart` 1x + `onTouchDispatch` 1x), **Start Reels and Stories with sound** (`ClipsViewerFragment` + `ReelViewerFragment` exit-of-`onCreate` / `onPause` / `onResume` sound controller respecting manual mute).

## 7. Stories Controls (4 patches)

- **Disable Story swipe-up reply**, **Inspect hidden Story mentions** (`ReelViewerFragment.onCurrentActiveItemBound` local mention logger), **Hide profile Story Highlights** (`ProfileHeaderBinderGroup` `shouldKeepProfileHighlights` 1x + Tigon), **Stop Story auto-advance** (timer hold `shouldHoldStoryAdvance` 1x).

## 8. Direct Messages (7 patches)

- **Keep DM scroll position on reply** (`DirectThreadScrollBottomIntoViewportLayoutHelper.afterLayoutChildren` + `markReplySentForScroll` 2500ms window), **Hide Notes tray in Direct inbox** (`useComposeInbox` 3x + `filterInboxSections` stripping `TRAY` 1x + Tigon), **Disable Vanish Mode swipe-up** (`RefreshableNestedScrollingParent.setRefreshingDistance`), **Unlimited replay for View Once media** (full KeepInChat engine: `rewriteVisualMediaViewMode` + `restoreStoredViewMode` disk-cache serializer + `onDirectMessageParsed` 4x with 6 populated stubs & weak-identity `ReferenceQueue` map immune to Kotlin `data class` `hashCode()` mutation), **Hide suggested accounts in DMs** (Tigon ranked/suggested recipients filter), **Direct-only focus mode** (Tigon + `filterTabs` + `startTab`), **Confirm before calling** (bilingual VI/EN confirmation via `holdCall` with `Z` signature & populated `replayCall` stub).

## 9. Media, Instants & Creation (9 patches)

- **Download Posts, Reels, and Stories HD** (`MediaOptionsOverflowHelper`, `ReelOptionsOverflowHelper`, `ClipsOrganicMoreOptionsHelper` `clipsOption`/`addDownloadToList`/`shouldAllowClipsDownload`, Scoped Storage `MediaStore` `IS_PENDING` 1→0 + orphan cleanup + strict HTTPS Meta CDN allowlist excluding `*.instagram.com`/non-443/userinfo across `<= 3` hops + `Content-Type` validation + 250 MB cap), **View and save HD profile pictures** (`UserDetailFragment` + avatar long-press), **Save Instants to gallery and vault** (`QuickSnapRoomDbAccessor` `noteInstantMedia` 1x + vault), **External downloader handoff** (Posts/Stories/Reels/DM Voice handoff), **High-quality photo and Story uploads** (full-DEX `compressBitmap` 22x at 100% JPEG + `high_quality_media_upload` `shouldForceHighQualityUpload` 1x), **Preserve post caption draft fix** (register-liveness-verified Compose draft saver gated on `isActive(PRESERVE_POST_CAPTION)`), **Passive follower snapshot tracker** (`onFollowRowBound` 1x after `check-cast FollowRowState` with thread-safe synchronized snapshot diff), **Download DM voice notes and media** (`offerDirectSave` 1x + `saveDirectVoice` 1x + 4 populated stubs `extractVoiceAudioUrl`/`extractVoiceViewMode`/`hasPlainDirectMedia`/`extractDirectVisualMedia`, saving voice notes to `Music/Instagram X0R` via Scoped Storage `MediaStore.Audio.Media` with 32 MB cap & ephemeral defense-in-depth), **Strip photo EXIF and GPS on upload** (`setPlatformExifAttribute` 4x stripping GPS/camera EXIF tags on `android.media.ExifInterface` + strict allowlist ITU-T T.81 JPEG scrubber on `compressBitmap` 22x stripping `APP1`/non-ICC `APP2`/`APP11`/`APP13`/`COM` and post-`EOI` Motion Photo trailers while preserving `APP0`/`APP2 ICC_PROFILE`/`APP14`).

## 10. Appearance & Display (11 patches)

- **True AMOLED pure-black theme** (`X0rAmoledOverlay` dynamic XML style overlay + `BasePrismColors`/`V2` `composeBlack` 2x + `NoteBubbleView` `filterAmoledColor` 1x), **Custom Accent Color Studio** (`ColorData` `tintAccentColor` 2x + live hub/pill/banner tinting), **Liquid Glass navigation bar** (reversible pill styling + `getEnforceTextureView` `Z`-verified), **Customize bottom navigation tabs** (`filterTabs` + `startTab`), **Force SDR display mode** (`Window.setColorMode` static bridge 6x), **High refresh rate display lock** (reversible `preferredDisplayModeId`), **AMOLED night dimmer and blue filter** (reversible touch-transparent tint), **Custom Home header text** (reversible action bar title replacement), **Suppress noisy refresh error toasts** (`Toast` subclass `show()` gate, off by default), **Hide Threads button on profiles** (`ProfileActionBar` builder entry `filterProfileActionButtons` 1x + populated `profileButtonIconId` stub resolving `instagram_app_threads*` dynamically + bio chip `shouldHideThreadsButton` 1x), **Allow landscape and split-screen** (`setRequestedOrientationBridge` 19x unpinning portrait locks cleanly).

## 11. Telemetry & System (7 patches)

- **Block Analytics2 and AD_ID trackers**, **Disable background diagnostics bloat**, **Force clean notification grouping** (`applyNotificationBuilder` 8x + `beforeNotify` 18x = 26 void call sites), **Reduce background wake-ups** (Tigon prefetch/sync gate), **Hide Repost and clutter action buttons** (`filterRepostButtonState` 1x + `shouldHideRepostAction` 1x + Pando `can_repost`/`can_viewer_reshare`), **Disable in-app haptic feedback** (`performHapticBridge` 218x + `performHapticBridgeFlags` 1x), **Double-back to exit** (`shouldConsumeBackExit` 1x with Fragment back-stack inspection so in-app Back navigation stays 1-tap while root screen prompts double-back).
