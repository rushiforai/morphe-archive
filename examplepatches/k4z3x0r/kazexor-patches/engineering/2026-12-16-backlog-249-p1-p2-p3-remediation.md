# Engineering Checkpoint — User Feedback & Issue #249 Backlog Remediation

- **Date:** 2026-12-16
- **Branch:** `dev`
- **Parent Issue:** `#249`
- **Verification Gates:**
  - `./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --console=plain` → `PASS` (`964` tasks, `0` failures)
  - `python scripts/provenance_attribution_gate.py --strict` → `PASS` (`sources=1484`, `modified_by=0`, `patches=977`, `errors=0`, `warnings=0`)
  - `python scripts/localization_quality_gate.py` → `PASS` (`222` languages + `26` regional variants = `248` locales × `204` keys = `50,592` strings, `errors=0`, `warnings=0`)

---

## 1. Gmail Reports Status Matrix

| # | App | Summary | Status | Root Cause & Action Taken |
|---|---|---|---|---|
| 1 | Spotify | Fails to load content (`paused=true`, `0/91`, `'something went wrong'`) | `IMPLEMENTED` / `TESTED` | `SpoofSpotifySignaturePatch.kt` fell back to thread-local `spoofSigners` when `receiverReg == reg` or `>15` on `SigningInfo.getApkContentsSigners()`/`getSigningCertificateHistory()`. Now stages `receiverReg` prior to invocation (`spoofSignersStaged`) so `SELF_SIGNING_INFOS` resolves across threads; added atomic signature diagnostic counters (`sig_pkg`, `sig_info`, `sig_cert`, `sig_inst`) in `SpotifySignatureTrust.java` & `SpotifySettingsDialog.java` + unit test in `SpotifySuiteEngineTest.java`. |
| 2 | Maps | Waze traffic alert integration | `ALREADY IMPLEMENTED` | `MapsCommunityAlertsAndOfflineEngine.java` already provides live Waze GeoRSS alert fetching (`fetchLiveWazeAlertsAsync`), hazard/police/jam/ALPR parsing (`parseAlertsJson`), and 1-tap Waze-style hazard reporting. |
| 3 | YouTube TV | Aurora for Android TV | `BLOCKED` | `com.google.android.youtube.tv` uses C++/Starboard Cobalt (`libcobalt.so`) + Leanback HTML5/JS rather than Android DEX views/OkHttp. Research preserved in [`docs/research/youtube-tv-aurora-feasibility.md`](../docs/research/youtube-tv-aurora-feasibility.md). |
| 4 | Locket | Intermittent photo upload failure (`3072x3072` / `1627 KB`) | `IMPLEMENTED` / `TESTED` | Separated `lastPreviewGradedMs` from `lastCaptureCompressGradedMs` in `LocketPhotoProcessor.java`, added `1920px`/`1440px` safe cap & quality clamp in `compressNative241CapturedPhoto`, and guarded against redundant double-grading via `shouldSkipDraftRegrade` + length-aware draft key + unit test in `LocketPhotoProcessorTest.java`. |
| 5 | Locket | Missing camera & media features (Spotify, 3×3 grid, color tools) | `ALREADY IMPLEMENTED` | Verified `LocketWave15NativePatches.kt` & `LocketWave14ApexEngine.java` (`CAMERA_GRID_OVERLAY`, live filters, Spotify music integration) are present and wired. |
| 6 | Locket | Focus Peaking green corner guides | `ALREADY IMPLEMENTED` | `LIVE_FOCUS_PEAKING` labels and `Native241ViewfinderOverlayView` visibility gating (`!gridOn && !w14On`) verified; overlay draws on DecorView and never leaks into captured files. |
| 7 | Zalo | Repeated notifications after messages read (`Master Pause = true`) | `IMPLEMENTED` / `TESTED` | `ZaxorPrefs.setMasterPaused` now uses synchronous `.commit()` to eliminate persistence race; `NotificationCooldown.shouldSuppressDuplicateContent` suppresses identical re-posted alert bursts within 180s without dropping legitimate new messages (`NotificationCooldownTest.java`). |
| 8 | Zalo | Chat bubble text overflow on rounded corners | `IMPLEMENTED` / `TESTED` | Added `GlassBubbleDrawable.ensureCornerSafePadding(Rect, float)` in `ChatBubbleGlass.java` enforcing `0.42 * radiusPx` horizontal and `0.22 * radiusPx` vertical insets; unit test added in `ZaloRoundedBubbleOverflowTest.java`. |
| 9 | Zalo | Crash when opening conversation (Android 17) | `AWAITING USER VERIFICATION` | Audited `ZaloChatViewAnchor.hookAfterSuper` and `ChatScreenGlass.attachChat` (guarded with `try/catch`). Passes Robolectric/Gradle suite; awaiting real-device Android 17 verification. |
| 10 | Zalo | Custom emoji reaction `+` button unresponsive & dark picker | `IMPLEMENTED` / `TESTED` | See GitHub Issue `#252` below (`EmojiReactionDialog.java` overlay window token + backdrop fix). |
| 11 | Zalo | Call confirmation missing in chat bubbles | `ALREADY IMPLEMENTED` | `ConfirmBeforeCallPatch` + `ChatHeads` window token guard verified. |
| 12 | Zalo | Automatic incoming chat bubbles | `ALREADY IMPLEMENTED` | `AutoExpandBubbles` verified with notification/bubble permission checks. |
| 13 | Maps | Android Auto compatibility (`bfmd.A`) | `BLOCKED` | Non-root host signing certificate verification enforced by Android Auto (`com.google.android.projection.gearhead`); documented without bypassing host security. |
| 14 | Maps | Adaptive zoom & tilt based on driving speed | `ALREADY IMPLEMENTED` | Speed-based zoom (`<= 50 km/h` 3D tilt, `>= 80 km/h` zoom out) already implemented in `Maps` extension. |
| 15 | Maps | Route finding, nonstop loading & MicroG-RE sign-in (`#180`) | `AWAITING USER VERIFICATION` | `MapsGmsCore` bridge (`default = false`) must be selected during patching for `.x0r` clones, with Master Pause OFF and MicroG-RE Location/`GET_ACCOUNTS` enabled. |
| 16 | Instagram | Crash when entering Live (`457.0.0.55.73`) | `IMPLEMENTED` / `TESTED` | Moved `/live/`, `broadcast/`, `live_video`, `ig_live` early-return guard to the top of `InstagramHooks.shouldBlockRequestPath` before extended/Wave4 path blockers; regression test added in `InstagramHooksTest.java`. |
| 17 | Instagram | Additional customization (fonts, emojis) | `INVESTIGATING` | Tracked for future clean-room expansion in `InstagramPatchFeature`. |
| 18 | TikTok | Cannot view older videos (`48.1.3`) | `NOT_APPLICABLE` | TikTok is not among the 19 supported applications in `kazexor-patches`. |
| 19 | Photos | Account sign-in failure with MicroG-RE `7.6.0` | `ALREADY IMPLEMENTED` | `PhotosMicroGNotice.java` & `photosGmsCoreSupportPatch` (`default = false`) handle MicroG-RE variant detection and `Allow apps to find accounts` guidance. |
| 20 | CapCut | Internet connection error (`20.5.0`) | `ALREADY IMPLEMENTED` | Uncommitted `dev` additions (`VPN_PROXY_COMPATIBILITY`: `filterNetworkTransport` + `filterProxySystemProperty`) address VPN/AdGuard/proxy false-offline errors (`CapCutExtensionTest` passes). |
| 21 | SoundCloud | Copy Link improvements | `IMPLEMENTED` / `TESTED` | Added `SoundCloudLinkSanitizer.extractCleanUrlOnly` and wired `SoundCloudHooks.filterShareText` to strip promotional share copy when `CLEAN_TRACK_SHARE_URL` is active, preserving optional timestamp fragments (`SoundCloudExtensionTest.java`). |

---

## 2. Active GitHub Issues Highlights

- **#252 (Zalo — Custom emoji picker in bubbles + dark backdrop):** `IMPLEMENTED` / `TESTED`. Fixed `EmojiReactionDialog.show` (`resolveHostActivity`, `TYPE_APPLICATION_OVERLAY` before `dialog.show()` when invoked from non-Activity bubble contexts, `setBackgroundDrawableResource(transparent)` + `dimAmount` + `0xEC222938` translucent slate glass).
- **#242 (Zalo — MagicOS Quick Reply & ringing call permission lock regression in `dev.14`):** `IMPLEMENTED` / `TESTED`. Removed `android.requestPromotedOngoing` / `FLAG_ONGOING_EVENT` from `isRingingCall` and `hasInlineReply` notifications in `ZaloDynamicIsland.java`; updated `NotificationPauseTest.java`.
- **#248, #250, #247, #245, #243, #240, #234, #231, #230, #205, #204, #174, #172, #169, #107:** Verified `PASS` in Gradle + CI gates (`status: fixed-in-dev` / `IMPLEMENTED`).
- **#236 (Spotify Lossless FLAC):** `BLOCKED` (server-side entitlement / DRM boundary, excluded under non-root rules).
