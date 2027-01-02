# TikTok 48.4.2 test plan and evidence

BlueIT 1.5.1 supports the **global single APK** for TikTok 48.4.2 and 46.7.3. Split packages, TikTok Lite and other regional variants have not been tested.

## BlueIT 1.5.1

[Run 53010235232](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/53010235232) tested 1.5.1-dev.12. All ten jobs passed. The three emulator configurations each passed 38 function checks, 27 flag checks and six tool checks. The API 35 upgrade test covered 46.7.3 to 48.4.2.

On a Galaxy A56 running TikTok 48.4.2, Morphe installed the candidate with 43 BlueIT patches and one Morphe patch without warnings. We checked watch history on first open, after scrolling and on two return visits. Across 198 recorded frames, the grid showed no inverted covers or white loading flash. The date filter stayed dark and its Apply button remained visible. Repost bubbles and the repost list were also checked on the same device during the 1.5.1 test cycle.

## BlueIT 1.5.0

[Run 52587611664](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52587611664) tested 1.5.0-dev.88. All ten jobs passed after rerunning two emulator jobs that failed during startup. The six optional tools are listed in the [tools guide](blueit-tools.md). All 43 BlueIT patches and two Morphe extras passed isolated checks. Each of the three emulator configurations passed 38 function checks. The API 35 upgrade test covered 46.7.3 to 48.4.2.

On a Galaxy A56 with TikTok 48.4.2, Morphe installed the candidate with 43 BlueIT patches and one Morphe patch without warnings. We verified the account label in the feed and search player, including the transition to and from the keyboard. In the theme editor, the creator name and date were individually selectable. Voice replies and transcripts used dark backgrounds. The audio waveform had low contrast in the tested dark theme.

The following report and per-patch table document the earlier 1.4.0 release.

## Candidate 1.2.3-dev.484253

[Run 52328827195](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52328827195) passed all ten jobs. The isolated patch names match all 39 entries in the coverage table below. The full 48.4.2 builds applied 38 selections with the Manager development profile and 39 with the stable desktop profile. Both resolved 295 extension calls to 110 targets and all 28 host members.

Both the API 35 upgrade from 46.7.3 and the clean API 37 installation passed launch and foreground UI checks. Each emulator passed 38 function fixtures and 27 feature-flag checks across eight sections. The bundle manifest declares Patcher 2.9.1. On a physical Galaxy A56, Manager used Patcher 2.10.0-dev.3 and applied the 38 selected patches with no warnings. See the [physical theme comparisons](theme-48.4.2-audit.md) for what was observed on the phone and which checks remain open.

## Reproduce the run

Run the [acceptance workflow](../.github/workflows/tiktok_48_4_2.yml) manually on the selected revision. It builds the Android patch bundle with JDK 21, runs the unit tests and generates the catalog from source. It checks the package, version, SHA-256 and signing certificate of the original APK before patching. The two APK hashes are in the [README](../README.md#acceptance-fixtures). The original signing certificate SHA-256 is `9041803e91bcb814b4b4399fb5c85a91640b755e5e8ba76813814bf4cf2ab5ba`.

- The combined profile enables all 37 BlueIT patches, including all three opt-ins. It also enables **Change installer source** with the value `com.android.vending` and **Disable Play Store updates** from Morphe 2.8.0. The workflow checks Morphe Desktop 2.9.0 results for failed or missing patches.
- The separate 38-patch profile enables the 37 BlueIT patches and **Disable Play Store updates** from Morphe 2.9.0-dev.3 on a clean API 37 emulator. Desktop 2.10.0-dev.1 uses Patcher 2.10.0-dev.2. Manager 2.14.0-dev.2 uses Patcher 2.10.0-dev.3. Only a physical-device run can establish the outcome on One UI.
- Each of the 39 top-level selections is also applied to a fresh copy of the 48.4.2 APK with its required dependencies. These isolated checks verify the patcher's result and the output archive. The device test runs the combined build.
- The DEX check compares the original and patched APK per caller and validates new calls to native TikTok methods, including obfuscated targets. It also examines calls from the assembled application into the TikTok extension. Each referenced method must exist, be public and match the invocation kind and argument register count.
- For the device test, the runner installs the combined ARM64 APK on a clean Android 15 Google APIs emulator with hardware acceleration. It uses a temporary test certificate for both the app and its instrumentation. The test checks a cold launch, foreground UI, process stability and crash/ANR events. The internal test opens the BlueIT activity directly. The original TikTok settings shortcut still needs a manual check.
- No login, public post, message or purchase is involved. Only the patch bundle, generated patch list and test reports are retained as artifacts. The TikTok binary, test key and virtual device are disposable.

## First-frame crash regression

The original 48.4.2 port called a missing `PlayerController.setSpeed(F)V` on the first frame. The speed patch now reads the single virtual float setter invoked by `BaseListFragmentPanel.onFeedSpeedSelectedEvent`. It captures the actual argument at that call and reuses the same target on the next first frame. The [APK comparison](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52294092953) found `setSpeed(F)V` on 46.7.3 and `LIZ(F)V` on 48.4.2. The patch stops if this call is missing or ambiguous. The logger also avoids accessing incomplete debug settings during secondary-process preferences initialization.

To verify on a physical device, start a video, wait for the first frame, select a non-default speed and change clips twice. Confirm the speed and check for fresh app crash entries. A successful cold start without video playback does not cover this path.

## What changed

The three Following filters read the installed list backing field (`items` or `mItems`) without recursively invoking its patched getter. The native Following fixture checks empty batches, a rule change and wrapper identity. Both feed getters run their filters before reading the backing field. Tests cover fixed-size and unmodifiable lists, including the first return value, subsequent reads and the unchanged source collection. The filters defer settings access until the app context is available. Feed and Following API matches account for the newer method shapes. The settings entry, gesture handlers, comment translation, clear display events, feature flag readers, sticker saves and theme selection have updated targets. The inbox theme matcher selects the older signature on 46.7.3. The [48.4.2 media model](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52282689563) uses `h264PlayAddrValue` and `playAddrValue`. The source selector caches the slots for the installed version and retains the original field names for 46.7.3. The video fixture checks highest quality, 720p and both explicit playback sources through TikTok's `Aweme.getVideo()`. Version 1.4.0 promotes 48.4.2 to a stable target.

## Per-patch coverage

The [catalog run](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52280027950) verified all 39 individual selections and both full catalogs. In the 48.4.2 build the DEX checker resolved 298 calls to 110 distinct BlueIT methods. Its ordinary cold launch passed. Installing the subsequent test copy failed because adding the test DEX changed the checksums in its optional ART profile. The test-copy builder now omits that stale profile. The ordinary Morphe output retains its regenerated profile.

The [stock comparison](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52277773281) reached the same new-user screen on both original and patched builds. That run's external instrumentation later timed out. The current workflow checks an in-place 46.7.3 to 48.4.2 upgrade with both APKs signed by one temporary key. It then installs a fresh, separate test copy with a test entry point in startup code. The probe is absent from the source bundle. See the latest workflow's device log for the actual pass counts.

The [updated 48.4.2 device run](https://github.com/BlueDragon4251/tiktok-patches-for-morphe/actions/runs/52282959805/job/161688172239) passed the same-key upgrade, launch, all 27 status checks and 35 function fixtures. A TikTok onboarding window interrupted the section tour in that run. The UI checks now wait for a focused settings activity and a resumed, visible fragment before inspecting each page. The harness never responds to a consent prompt.

The columns identify assertions in [BlueITProbe.java](../scripts/tiktok/instrumentation/BlueITProbe.java). A status flag shows that the patch registered itself. A fixture exercises code with synthetic input. A dash means no dedicated assertion in that category. Neither column establishes that a server-driven action works on a real account.

| Patch | Status field prefix | Fixture | Still needs a real-world check |
|---|---|---|---|
| Advanced feed filter | `advancedFeedFilter` | `feed_keywords`, `native_feed_getter`, `native_follow_getter`, `readonly_fyp_getter`, `readonly_follow_getter` | Check a real For You batch and a Following batch with different filters. |
| Always show publish date | `alwaysShowPublishDate` | `publish_date_gate` | Compare the date on two real posts. |
| Automatic clear display | `automaticClearDisplay` | `automatic_clear_policy` | Wait for the delay and scroll twice. |
| BlueIT Service | — | `preferences` | Open the menu through the TikTok settings row and restart. |
| Copy comments without username | `copyCommentsWithoutUsername` | `copy_comment` | Copy an actual comment and inspect the clipboard. |
| Custom offline videos limit | — | `offline_limit` | Confirm the custom value in the offline videos dialog. |
| Diagnostic tools | `diagnostics` | `diagnostic_buffer`, `diagnostic_categories` | Verify the local report on a fresh test installation. |
| Disable login requirement | — | — | Check logged-out browsing when TikTok presents a gate. |
| Disable long-press quick share | `disableLongPressQuickShare` | `quick_share` | Hold Share on a video and release without sending. |
| Disable screen capture detection | — | — | Observe capture behavior on owned test content. |
| Download quality selector | `advancedDownloads` | `native_video_quality` | Compare resolution on a multi-resolution post. |
| Downloads | `download` | `comment_filename`, `video_filename`, `photo_filename` | Save a permitted clip and a comment sticker to the gallery. |
| Enable Live search | `liveSearch` | `live_search` | Open the LIVE drawer and search. |
| Enable non-personalized search | `nonPersonalizedSearch` | `search_mode` | Inspect the mode selected for a real search. |
| Feature Gate Lab | — | `gate_passthrough` | Check a supported feature flag and restore its default. |
| Feature Gate Recorder | `featureGateRecorder` | `feature_recorder_delta` | Enable Learn mode and check that new observations appear. |
| Feed filter | `feedFilter` | `feed_bounds` | Confirm view and like filters on real posts. |
| Feed tab navigation | `feedNavigation` | `tab_selection` | Verify top and bottom tabs after reopening the app. |
| Fix Google login | — | — | Sign in with a dedicated test account on a Play-enabled device. |
| Gesture remapper | `gestureRemapper` | `gestures` | Check remapped taps and holds on a playing clip. |
| Hide CAPTCHA popups | `captchaPopupSuppression` | — | Confirm that account and sign-in verification remain available. |
| Hide already seen videos | `seenVideoFilter` | `seen_threshold` | Reopen the feed after watching a permitted test clip. |
| Hide floating promotions | `promotionalBanners` | `promotions` | Compare visibility on a feed where a promotion is present. |
| Hide quick comment reactions | `hideCommentQuickReactions` | `comment_reactions` | Open the comment input and inspect the emoji row. |
| Hold-and-slide 2x lock | `longPressSpeedLock` | `speed_lock` | Hold, slide and release during playback. |
| Open external links directly | `externalBrowser` | `story_link_selection` | Inspect the browser handoff on a trusted profile link. |
| Original Photo Mode downloader | `originalPhotoModeDownloader` | — | Compare the saved photo to an owned source image. |
| Playback speed | — | `playback_speed` | Switch videos and confirm playback at the selected speed. |
| Remember clear display | — | `remember_clear` | Switch between videos after changing clear display. |
| Resume videos after scrolling | `resumeVideoAfterScroll` | `resume_policy` | Return to a clip and compare the playback position. |
| SIM spoof | `simSpoof` | — | Check that selecting a preset takes effect in the app on a test device. |
| Sanitize sharing links | — | `share_query` | Inspect a copied share URL without posting. |
| Show seekbar | — | `seekbar` | Drag the seekbar on a supported clip. |
| Show seekbar thumbnail | `seekbarThumbnail` | `seek_preview` | Compare preview frames at different playback positions. |
| Stop video looping | `stopVideoLooping` | `stop_loop` | Let a real clip reach its last frame. |
| Theme engine | `themeEngine` | `theme_palette`, `compose_palette` | Switch themes and inspect the inbox, chat, feed and settings. |
| Translate comments | `commentTranslation` | — | Translate a real comment and verify excluded languages. |
| Change installer source | — | — | Inspect the installer value returned to the installed application. |
| Disable Play Store updates | — | — | Inspect the update state on a device with Play Store. |
