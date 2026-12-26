# Project state

## M3.1 release candidate for v2.1.0

On December 22, 2026, the clean runtime commit `2fc62d413d6adefdc099fb8a9420c72b5896f078` passed `tools/workspace/verify-full.ps1 -Offline -RerunTests -RcVersion 2.1.0 -RunId m31-rc`. The candidate uses `release-2.1.0`. The published metadata remains at 2.0.3. Local evidence is in `validation/runs/m31-rc/summary.json` and `work/m31-rc/matrix.json`.

- Frozen MPP at `build/verification/m31-rc/patches-2.1.0.mpp` (718,526 bytes), SHA-256 `b2ffb10adc745edd206dd3682e9f18421a64606405aad607fcc9925a8fe8e409`.
- Embedded and standalone MPE match, SHA-256 `b1ea6e922bb7927cd28107b82fc8d77ed822848276cbbbd36d897a9891dbfa77`.
- Both JVM suites ran again, with 106 core and 265 extension tests passing and none skipped. All 132 keys in 14 locales, 16 release tests, 20 verification tests, 14 workspace tests, module boundaries, release bundle checks and the credential scan passed.
- The overlay acquires native drawing after the first visible caption commit, keeps ownership across ordinary gaps and relinquishes it on definitive layout failure. A later successful commit can reclaim it. Track cancellation disconnects off the UI thread. Same-language source switches retire old cues. Online results can survive seeks within the same source.
- Existing target track failures still fall back to the configured API. Missing third-language tracks still use automatic Google or Microsoft translation. See the [user guide](../README.md) for costs, privacy and upgrade behavior.

Desktop 2.7.0 applied Captions, Autoplay control, Mark as watched, Shorts autoplay and AI caption translator with official Morphe Patches 2.7.0 and the same frozen MPP. All four original APKs passed validation and unsigned rebuild without `--force`. DEX audits passed and every APK contained all 1,072 extension class descriptors. The absent, custom and existing-loopback settings fixtures also passed.

| YouTube | Rebuild | Settings XML | DEX classes | Duplicate classes | Missing extension classes |
| --- | --- | --- | ---: | ---: | ---: |
| 21.35.448 | Pass | 3/3 | 66,892 | 0 | 0 |
| 21.47.485 | Pass | 3/3 | 68,283 | 0 | 0 |
| 21.49.128 | Pass | 3/3 | 68,968 | 0 | 0 |
| 21.50.524 | Pass | 3/3 | 69,606 | 0 | 0 |

Device playback, live provider checks and remote release CI remain pending. After device acceptance, follow the [release gate](RELEASING.md#stable-release-gate) with a squash commit on dev. The unsquashed history calculates a major release.

## M3 baseline

Use [the compatibility matrix](COMPATIBILITY.md) for current targets. The Wave notes below describe past builds.

- M2 retired the official free primary mode, six private dependencies and the pump/Cronet interventions. Native captions remain visible until the independent overlay has usable output.
- M2.5.1 uses a cookie-free OkHttp client for Google GTX and direct Edge fallback. Secondary work is scoped to the active generation and source window. Diagnostics omit credentials.
- M3 targets official 2.7.0. Live caption preferences select Morphe, Android (including font scale) or local controls. Official native rendering may still require a restart because CaptionsActive caches startup flags.
- Non-visible sessions poll every 200 ms. Visible playback (including pause) retains 80 ms polling and immediate native callbacks. Hidden windows skip surface discovery. Stable visible Watch surfaces retain a two-second fallback scan plus layout and player invalidation.
- R8 shrinks OkHttp, Okio and Kotlin and relocates classes and synthetic helpers under the add-on namespace. The original APKs already define kotlin.jvm.functions.Function0. The extension DEX check rejects unrelocated library classes except the PublicSuffixDatabase family retained by OkHttp's resource rule. The client uses NO_COOKIES. Other add-ons shipping that family need a separate composition check. The official bundles share the synthetic R8 RecordTag with the add-on. The final audit rejects duplicate class definitions across all APK DEX files.

### Baseline evidence

Official tags 783e955f (dev.10) and 49148694 (release) differ in 566 files (+17,409 / −10,220). Caption changes concern publisher layers, native formatting, direction, viewport and the editor. Selection and output hooks did not change. Root DEX class definitions changed from 6,053 to 6,119 (−7/+73), youtube.mpe from 6,607 to 6,669 (−3/+65). The official MPP SHA-256 is 4675b30ebb182f081ef9ca307588721b3b9d56f1de9eb8bb11a4b059676cc5dc.

Device playback, live network behavior and Manager installation remain separate checks.

## Historical mirror sync work

- **Wave 0** upgraded the local toolchain to Gradle 9.9.4, `software.morphe.patches` 2.3.1 and Patcher 2.9.0. Morphe Desktop 2.7.0 and Manager 2.11.0 are the supported minimums for the candidate bundle.
- **Wave 1** adopted appearance option B. The AI overlay mirrors Morphe caption appearance when the host capability is present and exposes the mirrored settings in Morphe. The independent AI style remains available outside the mirrored mode.
- **Wave 2** completed the primary-track loop for #6499. Official logical-primary requests, committed native selection and revision-scoped Timed Text observation agree on the primary track. The second row follows the official bilingual preference and samples raw original or strictly matched authored tracks independently of AI pagination.
- **Wave 3** uses the portrait display orientation and the official ordinary viewport formula for Watch, including the 13sp floor. The third acquisition layer first consumes Morphe's matching published timed output. An official reservation receives 1.5 seconds to publish its first matching cue. A timeout closes the attempt for that playback selection. An unclaimed target can use the version-specific cancellable Morphe translator in playback-window batches. The strict fallback requires a matching generated rendition or explicit translation permission, preserves `tlang` and the original signed query, and makes one Cronet request with a translated-only cache. Caption or player changes revoke auxiliary publication. The AI primary stays independent of acquisition. With AI off, the bridge retains native selection and CC intent for immediate re-enabling and the flyout scans its marker in place.

### Wave 3 verification

The offline `wave3-final-candidate` run passed 93 translation-core and 206 extension JVM tests with zero failures, errors or skips. The 135-row pagination replay and the 135-row bilingual primary-line replay matched every expected row. The 49 Python contract tests, 14 locale catalogs, source and compiled package boundaries, 29 host ABI methods, Manager DEX packaging, published metadata check and credential scan passed. The final receipt and JUnit XML are under `validation/runs/wave3-final-candidate/`.

The frozen candidate is `build/verification/wave3-final-candidate/patches-2.0.3.mpp` (531,308 bytes), SHA-256 `a72dcd761e8ee52245ab4a9421cedfe6b854d32aa2661bba7b993ec111964b6d`. Desktop 2.7.0 used these same bytes to validate and rebuild both compositions. The inputs, reports and audit logs are under `work/upstream-2.6/wave3-composition/`.

| Official MPP on YouTube 21.35.448 | Desktop `--validate` and APK rebuild | Settings XML variants | `:patches:auditComposition` |
| --- | --- | --- | --- |
| 2.6.0 | Pass | 3 of 3 | Pass |
| 2.7.0-dev.6 | Pass | 3 of 3 | Pass |

The three independent settings fallback fixtures also passed with the frozen candidate. They cover an absent configuration, a custom configuration and an existing loopback allowance.

### Wave 4 device fixes and composition

Parsed original tracks survive selection revisions within the same video and player owner. Bilingual rows share the caption anchor, and bottom-control animation moves the measured stack by translation. Automatic placement uses the current native window when a trustworthy anchor is available and otherwise uses Watch, fullscreen and Shorts defaults. Engine shutdown cancels the AI gesture and removes its touch proxy before restoring the native window. The official text-size formula uses the short edge in all three modes.

The offline `wave4-device-fixes` verification passed 93 translation-core and 212 extension JVM tests with zero failures, errors or skips. Both 135-row replays had zero drift. The avoidance regression held the committed layouts and stack height across 11 animation frames with zero full-player invalidations. The touch regression verified immediate proxy removal, native sibling delivery after shutdown and unchanged saved position after cancellation.

| Official MPP | Original YouTube APK | Desktop validation | Settings XML | DEX audit |
| --- | --- | --- | --- | --- |
| 2.6.0 | 21.35.448 (stable) | Pass | 3 of 3 | Pass |
| 2.6.0 | 21.49.128 (experimental) | Pass | 3 of 3 | Pass |
| 2.7.0-dev.6 | 21.35.448 (stable) | Pass | 3 of 3 | Pass |
| 2.7.0-dev.6 | 21.50.523 (experimental) | Pass | 3 of 3 | Pass |

The initial matrix is recorded in `work/wave4-device-fixes/initial/matrix-summary.json`. Initial experimental probes used `--force` because the earlier add-on metadata did not list those targets. Desktop kept `--validate` enabled.

The final `wave4-device-fixes-final` offline verification passed 93 translation-core and 213 extension JVM tests, module boundaries, packaging and credential scanning. Desktop 2.7.0 repeated all four cases with `--validate --unsigned --save-original=OFF --exclusive` and the declared target list. The independent absent, custom and existing-loopback settings fixtures also passed.

The frozen candidate is `build/verification/wave4-device-fixes-final/patches-2.0.3.mpp` (533,031 bytes), SHA-256 `543f4fe51fbc9b064d057271a1e9955f79e4bb17b025664985359ab9ad0d6e02`. The build receipt and reports are under `validation/runs/wave4-device-fixes-final/`, and the composition evidence is under `work/wave4-device-fixes/final/`.

Native Android device playback remains pending.

### Wave 5 Shorts isolation, position memory and translation source

At `2075391`, `CaptionOverlay.ensureTouchProxy` (lines 2549–2557) removed the proxy when its host was the visual host. Both could resolve to `reel_player_overlay_root` in Shorts. `CaptionOverlay.beginDrag` (line 2442) called `requestDisallowInterceptTouchEvent(true)` only after a child received DOWN, leaving the initial dispatch visible to the player. Stock YouTube 21.35.448 binds `reel_player_overlay_root` to `mfu` and uses `shorts_player_view_container` in its creation editor. Stock Shorts `ReelWatchPagerViewPager.onInterceptTouchEvent` forwards the motion event to `asng.f` at DEX code-unit offset 14 before delegating to its parent. `asng.f` feeds `GestureDetector.onTouchEvent` at offset 4. The registered listener `mer.onLongPress` writes the pager's gesture flag `i` at offset 3. Player overlay code can also invoke its native callback from `arkx.onTouchEvent`. The inspected Morphe positioning paths select native caption windows through `StableCaptionBlocks.Window`. In 2.6.0 the call is `DualCaptionOverlay.afterViewportLayout → CaptionPosition.apply`. In 2.7.0-dev.6 it is `CaptionPresentation.afterViewportLayout → positionGroup`.

Shorts now claims the full caption-hit stream at the activity window before player dispatch. The AI drag updates only its anchor. The Robolectric regression checks native dispatch and both caption rows' geometry during DOWN, MOVE, UP and AI shutdown, including shutting down with a gesture in flight. The exact native layout change in the original device report remains untraced on a device.

Watch portrait and fullscreen share a saved center fraction, and Shorts has its own. Existing separate Watch values are read with portrait precedence when both are present. Both slots reset on an actual official vertical-position change or the always-visible reset preference. The setting gives immediate feedback and preserves the selected appearance.

The free source injects the installed Morphe Google / Edge translator into the existing source and event pipeline. It sends source-owned sentences in batches of at most five, with up to 512 UTF-16 units per item, and uses a separate cache identity. The third-language completion path yields to the free primary while raw original and authored tracks remain eligible as second rows. Existing credentials or customized provider values default to the custom API, and unconfigured users with the official Captions patch default to the free source. The source picker and reset feedback are translated in all 14 locales.

The single offline `wave5-free-and-position` invocation completed 95 translation-core tests and reported one failure among 218 extension tests. The failing Shorts regression calculated the second finger-down point from the previous position. After updating the test to sample the actual caption geometry, the targeted host suite and the remaining packaging checks passed. The combined evidence covers 95 translation-core and 218 extension tests with zero unresolved failures, errors or skips. Pagination and bilingual primary-line replay each matched all 135 rows. Module boundaries, host ABI, packaging, published metadata and credential scanning passed. The original failure receipt, follow-up receipt and JUnit XML are under `validation/runs/wave5-free-and-position/`.

| Official MPP | Original YouTube APK | Desktop 2.7.0 validation and rebuild | Settings XML | DEX audit |
| --- | --- | --- | --- | --- |
| 2.6.0 | 21.35.448 | Pass | 3 of 3 | Pass |
| 2.6.0 | 21.49.128 | Pass | 3 of 3 | Pass |
| 2.7.0-dev.6 | 21.35.448 | Pass | 3 of 3 | Pass |
| 2.7.0-dev.6 | 21.50.523 | Pass | 3 of 3 | Pass |

All four cases used the same frozen bytes and ran without `--force`. The custom and existing-loopback fixtures passed. The absent fixture initially carried the resource table from the previous wave. Its isolated copy was recompiled with the default strings from the frozen bundle and passed with both stock settings pages. The four Desktop runs and their audits were retained. The composition receipt is `work/wave5-free-and-position/final/matrix-summary.json`.

The frozen candidate is `build/verification/wave5-free-and-position/patches-2.0.3.mpp` (540,640 bytes), SHA-256 `e2dcde199b9d4e18fe5f940b72569990d9af5c9612f0cdb1a5a478a9aa5e9849`. Device playback and live Google / Edge requests remain unverified.

### Wave 5.1 settings translation and third-language completion

Morphe 2.6.0 and 2.7.0-dev.6 both inflate the preference tree, translate each XML element against the Android group child at the same index, and then sort the tree. The mirrored appearance row now precedes the reset row in the DOM with orders 0 and 1. Free mode disables the custom API rows while preserving their positions and keys. The settings regression traverses the inflated tree against XML in both modes and after reopening the page.

The read-only observer matches the stable translated session through its source identity, video and document key. The dev observer matches the accepted native request and selection owner before sampling the session. Both sample the published secondary text and its time bounds, preserving the distinction between Simplified and Traditional Chinese across case variants. The add-on resolves the identity from the original English carrier for the selected rendition and uses Morphe's own language normalization for outbound batches.

For a reserved session, both translation modes give Morphe 4.75 seconds before allowing fallback. The observer stays active after the deadline and an official sample supersedes local output. The free primary and auxiliary host batches share a fair lock with waiting primary work taking precedence, and auxiliary calls respect the host's cooldown and batch limits. Unsupported or failed host batches can use the existing strict Timed Text path. A missing initial track request leaves the completion attempt available for the next playback tick.

The single offline `wave5-1-hotfix` verification ran 95 translation-core and 222 extension JVM tests with zero failures, errors or skips. Pagination and bilingual primary-line replay each matched 135 of 135 rows. All 49 Python contract tests, 14 locale catalogs, source and compiled module boundaries, bundle packaging and credential scanning passed. The summary and archived JUnit XML are under `validation/runs/wave5-1-hotfix/`.

The frozen candidate is `build/verification/wave5-1-hotfix/patches-2.0.3.mpp` (541,639 bytes), SHA-256 `fb5faeac501fa3d9c0223fd79cf2581ca04a33e9100c4b49bc2af54268414df6`.

Desktop 2.7.0 validated and rebuilt four unsigned APKs with those same frozen bytes. All cases passed without `--force`.

| Official MPP | YouTube | Settings XML | DEX audit |
| --- | --- | --- | --- |
| 2.6.0 | 21.35.448 | 3 of 3 | Pass |
| 2.6.0 | 21.49.128 | 3 of 3 | Pass |
| 2.7.0-dev.6 | 21.35.448 | 3 of 3 | Pass |
| 2.7.0-dev.6 | 21.50.523 | 3 of 3 | Pass |

The XML audit checked strict DOM order across 132 preference containers in the 12 settings variants and confirmed the mirrored appearance and reset rows at orders 0 and 1. The stable DEX audits completed separately on the original composition outputs after PowerShell interrupted the combined audit log capture. The absent, custom and existing-loopback fixtures passed. The absent fixture reused the isolated Wave 5 resource table after a byte comparison of the frozen localization inputs. The matrix and XML receipts are under `work/wave5-1-hotfix/final/`. Native device playback and live provider calls remain pending.

### Wave 6 native translation handoff, free recovery and shared bilingual source

The Cronet Timed Text hook observes the original URL before writing the request URL back to the same argument register. AI playback removes an unsigned `tlang` from requests for the foreground video. The native renderer normally treats the same track as a cache hit. A stripped request arms one owner- and selection-scoped replay when AI turns off or the player becomes compact. The replay bypasses that equality check once, with the official selection refresh available as a fallback. Morphe 2.6.0 exposes `PreferredCaptionLanguagePatch.refreshCaptionSelection()`. The 2.7.0-dev.6 route resolves `CaptionTracks.selectionForVideo(video)` before refreshing that owner.

Both official versions dispatch external translation from `CaptionSession.pump()` through `translateSlot()`. The optional hooks release the official worker while AI owns captions and also cover ownership changes between slots. The next eligible native demand can resume official translation after handoff. Direct calls through the add-on's Morphe translator adapter remain available.

Free ASR uses source pauses and shorter sentences for unpunctuated text. Batches keep usable translations as a partial plan and apply provider backoff to the missing ranges. A primary reservation spans the block's batches. The original-language second row uses the committed unit's source word boundaries to follow each page. Third-language translations use the available primary units in the playback window and cache by unit within the video, selection and target. Verified manual tracks still use their uploaded timings. The second row allows two lines and drops to one when the caption stack needs the height.

The single offline `wave6-zero-native-and-bilingual` run passed 97 translation-core tests and ran 224 extension tests. One assertion still expected the entire free batch to be discarded on cooldown. Five targeted tests passed after the assertion was corrected and the native cache replay was added. Pagination and bilingual primary-line replay each matched all 135 rows. The 49 Python contract tests, 14 locale catalogs, source and compiled boundaries, 33 host ABI methods and Manager DEX packaging passed across the original and follow-up checks. The known-value scanner read six matching environment values in its subprocess and printed none. A separate artifact and log pattern scan read no environment values and found no matches. An R8 keep-rule correction was required before freezing. Receipts and JUnit reports are under `validation/runs/wave6-zero-native-and-bilingual/`.

The frozen candidate is `build/verification/wave6-zero-native-and-bilingual/patches-2.0.3.mpp` (553,596 bytes), SHA-256 `762bbc788ddffc79174466c97861c20c3caf919a6de3ba4248fe1b0c3806bccf`.

Desktop 2.7.0 validated and rebuilt all four compositions with the same frozen MPP and without --force. Settings XML passed in all 12 variants, and the DEX audit located the Timed Text writeback, cache replay and two official session gates in all four APKs.

| Official MPP | YouTube | Desktop validation and rebuild | Settings XML | DEX audit |
| --- | --- | --- | --- | --- |
| 2.6.0 | 21.35.448 | Pass | 3 of 3 | Pass |
| 2.6.0 | 21.49.128 | Pass | 3 of 3 | Pass |
| 2.7.0-dev.6 | 21.35.448 | Pass | 3 of 3 | Pass |
| 2.7.0-dev.6 | 21.50.523 | Pass | 3 of 3 | Pass |

The absent, custom and existing-loopback fixtures passed. The matrix receipt is under `work/wave6-zero-native-and-bilingual/final/`. Native device playback and live provider calls remain unverified.

### Wave 7 miniplayer captions and official settings

The AI overlay enters `MINIPLAYER` only for stable `WATCH_WHILE_MINIMIZED` with a verified visible video surface and current player ownership. Morphe 2.6.0 permits this by default. Hosts with `morphe_captions_in_miniplayer` apply it live and default to enabled. The current process miniplayer type takes precedence over the saved type. Standalone mode and the four restrictive official types leave captions with the host.

The miniplayer uses the ordinary cue size law against the visible video and places captions automatically inside its safe area. It leaves touch handling to the player. The bilingual stack keeps its primary cue and reduces the secondary row from two lines to one before hiding it. AI ownership reuses the active translation and source timelines. Sliding, dismissal, CC changes, and PiP retract obsolete overlay work. PiP restores native drawing before allowing an owner- and selection-scoped translation replay.

Both official builds use the bilingual primary profile and its own size, width mode, width and position. The independent option controls secondary styling, size, order and spacing. Appearance edits apply to the cue on screen during pause. Width migration preserves a stored current width, otherwise converts a non-default safe width before considering the older width key. The default secondary language uses the official application locale when available.

The single offline `wave7-miniplayer-and-settings` verification passed 97 translation-core JVM tests and recorded two glyph replay failures among 231 extension tests. The cancellation moved to the display retraction path and the subsequent 93 targeted tests passed, including both failures. Pagination and bilingual primary-line replay each matched all 135 rows. All 49 Python contracts, 14 locale catalogs, module boundaries, 33 host ABI methods, and Manager DEX packaging passed across the original invocation and the follow-up checks.

The credential scanner uses static patterns for source, reports and archived artifacts. The negative fixture removes its synthetic token after asserting detection. The final scan checked 1,092 files and archive entries with zero matches. The original and follow-up receipts are under `validation/runs/wave7-miniplayer-and-settings/`.

The frozen candidate is `build/verification/wave7-miniplayer-and-settings/patches-2.0.3.mpp` (555,072 bytes), SHA-256 `c1985ab2a93e54cde147cee60134d6bb52ef387fe85ae75f68b47ce0f1a2a602`. Wave 7 verification covers the offline build and Robolectric playback.

### Wave 7.1 startup hotfix

On YouTube 21.35.448 with Morphe 2.6.0 and Android 17, the caption hook runs before the host creates the window decor. Caption setup binds the second line and runtime ports before window observation. The player and caption view lookups use the host's existing decor. Player and Shorts observers attach after window readiness, and a missing second-line preference mirror is rebound from the available application context. The official miniplayer patch is first read when a minimized player needs an eligibility decision. Later preference changes refresh that decision.

The single offline `wave7-1-oncreate-fix` run passed 97 translation-core JVM tests and 231 of 232 extension JVM tests. The lifecycle fixture failed because it assumed the official miniplayer test double was fresh for every test. The corrected fixture checks for reads and initialization during the current startup. All 66 tests in the host test class then passed in the targeted offline recheck, leaving no unresolved failures, errors or skips across the two reports. The 49 Python contract tests, 14 locales, published metadata, package boundaries, 33 host ABI methods, Manager DEX packaging and credential scan passed. The original run and follow-up receipts are under `validation/runs/wave7-1-oncreate-fix/`.

The frozen candidate is `build/verification/wave7-1-oncreate-fix/patches-2.0.3.mpp` (555,378 bytes), SHA-256 `2902eb4d19a88b7e1decfacfdd52e85e2be2bc49f9ebeb6ccbb95bdbbaab654d`. The startup hotfix was exercised in Robolectric. Device playback remains unverified.

### Wave 7.2 pre-onCreate PiP hotfix

The device trace showed the first `INTENT_APPLY` at epoch 1 and three completed translation blocks with zero `REBUILD_DISPLAY_RESULT` events. The owner hook now starts outside PiP and advances the owner epoch before playback. Later PiP queries require an active Activity with existing window decor and tolerate runtime and linkage failures. The overlay binds its Activity and caption surface during the hook, and rendering waits for decor. `HOOK_FAILURE` diagnostics contain only the callback, exception class and first frame's method name.

The `wave7-2-pip-oncreate-fix` offline full verification passed 97 translation-core and 233 extension JVM tests with zero failures, errors or skips. The startup regression verifies the owner epoch, both Activity bindings, the first video's display event and visible caption, and PiP and miniplayer transitions after window readiness. All 49 Python contracts, 14 locale catalogs, published metadata, source and compiled boundaries, Manager DEX packaging and credential scanning passed. Reports are under `validation/runs/wave7-2-pip-oncreate-fix/`.

The frozen candidate is `build/verification/wave7-2-pip-oncreate-fix/patches-2.0.3.mpp` (555,685 bytes), SHA-256 `c89dd6a383aaa07472d34c8a38bf58a0b85d70e560a999b836af36a201a8a2fd`. The lifecycle regression ran in Robolectric. Native device playback with this candidate is pending.

### Wave 8 bilingual pipeline

Source Unit windows publish independently of primary-page submission. A revision of the official carrier reuses the active engine, source snapshot and same-target translation cache when the logical primary and source rendition agree. The secondary preference immediately evaluates the current player position, including paused playback. A suppressed official worker leaves acquisition to the local Unit pipeline.

The original-language route projects the shared source Unit with its word timing. The third-language route translates the same Unit and measures the result in the secondary language. The uploaded route preserves authored cue windows. All three use the existing page planner and supply timed secondary line plans to the overlay. The primary page executor uses the bilingual measurement contract for the normal and prepared-page paths. Secondary page changes reuse the committed primary Layout and its placement.

Auxiliary loading and translation use a bounded, cancellable executor. Free-translation admission gives primary work immediate access and the auxiliary translator keeps separate provider cooldown state. The active diagnostic summary retains AUX_ROUTE, AUX_PAGE, AUX_WORK and CAPTION_SWITCH alongside the 128-entry history.

The single offline full run used the workspace verification command with run ID `wave8-bilingual-pipeline`. It passed 100 translation-core tests and 237 of 239 extension tests. The dual-row avoidance fixture now waits for the painted secondary page, and owner retirement clears auxiliary pages left outside the active load. A targeted offline follow-up passed all 108 selected tests, including both initial failures, and built the frozen candidate. The combined reports cover 100 translation-core and 239 extension tests with zero outstanding failures, errors or skips. Both 135-row replays matched their baselines. The 49 Python contracts, 14 locale catalogs, metadata, source and compiled boundaries, 33 host ABI methods and Manager DEX packaging passed. The final credential scan checked 790 files and archive entries with zero matches.

The frozen candidate is `build/verification/wave8-bilingual-pipeline/patches-2.0.3.mpp` (562,259 bytes), SHA-256 `f624b134b0465eca31616dce3133812d55fe64c8c74a023275173a7da1eebd5a`. The full and targeted receipts are under `validation/runs/wave8-bilingual-pipeline/` and its `follow-up/` subdirectory. Playback validation ran in Robolectric.

### Wave 9 stability and compliance convergence

Visit and Session activation is atomic. Watch and Shorts can re-enter the same video without a new `videoId` callback. Cache wake-ups run asynchronously. Lifecycle diagnostics use a separate buffer.

Bilingual routing uses the same language and script matching rules for `A_SOURCE`, `A_TRACK`, `C_TRACK`, `B_TRANSLATE`, `WAIT` and `UNAVAILABLE`. A two-stage commit keeps the active secondary page visible while its replacement is prepared.

Disabling translation suspends the `MorpheCaptionStyleMirror` listeners and window observation. Host hooks and reflection calls contain exceptions and rate-limit redacted diagnostics. Abandoned `FAILED` blocks cannot consume the `pageRepair` budget.

A single offline run of `verify-full.cmd` with `-RerunTests` passed 100 translation-core and 266 extension tests with zero failures, errors or skips. All 49 Python contracts, 14 locale catalogs, metadata checks, source and compiled boundaries and 33 host ABI methods passed. Manager packaging included root `classes.dex`, `extension.mpe` and four classes indexed in `META-INF/morphe/patch-classes`. The credential scan found zero matches in 784 files and archive entries. The receipt and JUnit XML are under `validation/runs/wave9-stability-convergence/`.

The frozen candidate is `build/verification/wave9-stability-convergence/patches-2.0.3.mpp` (568,517 bytes), SHA-256 `d69d990218252ccd91f81d0c6ccc9badf9af788fddd6587e16548d4b179a128b`. All four Desktop runs and three independent fixtures used these same bytes with version checks enabled.

| Official bundle | YouTube | Desktop 2.7.0 `--validate` and unsigned rebuild | Settings XML | DEX audit |
| --- | --- | --- | --- | --- |
| 2.6.0 | 21.35.448 | Pass | 3 of 3 | Pass (65,850 classes) |
| 2.6.0 | 21.49.128 | Pass | 3 of 3 | Pass (67,926 classes) |
| 2.7.0-dev.6 | 21.35.448 | Pass | 3 of 3 | Pass (66,274 classes) |
| 2.7.0-dev.6 | 21.50.523 | Pass | 3 of 3 | Pass (68,988 classes) |

All 31 `captionlocales/` entries matched the precompiled fixture inputs byte for byte. The `absent` fixture added two settings pages and left the network security attribute unset. Both `custom` and `existing-loopback` preserved `@xml/host_security` and added no fallback pages. All three passed. The reports and output APK hashes are under `work/wave9-stability-convergence/final/` in the case directories and `matrix-summary.json`. On-device playback remains pending.

### Wave 10 caption sizing and native translation handoff

DEX inspection covered both official bundles on 21.35.448, stable on 21.49.128 and dev.6 on 21.50.523. In all four compositions the caption viewport computes an SP value in a method with signature `(FII)F` after calling `normalizeHeight`. The native window passes SP through `scaleFontSize` before the row uses `TypedValue.applyDimension` to set its paint size. The host retains raw and applied SP in a weak window map. Stable 2.6.0 scales the incoming value subject to publisher protection. Dev.6 can compute ordinary cue pixels from content bounds, the 13sp floor and 14sp reference, then converts pixels back to SP.

The optional viewport and window hooks retain a weak viewport and accept pre-attach samples. A matching attached window takes priority. Stable uses raw SP and dev.6 normalizes the applied pixel value by the active profile. Before a window sample, the bridge can use the viewport SP or measured viewport dimensions. Without a usable viewport it estimates from 14sp on stable or video geometry on dev.6. Recheck first-frame sizes, protected cues, system scaling and transitions on a device. The appearance mirror handles secondary font, scale, edges, colors, row order, gap and independent styling. The overlay uses the routed language even during empty cue intervals. Android style is read when the host preference is enabled. Neither frozen host exercises the newer switch by default.

The native selector compares a cached track before publishing the renderer event. The track builder associates a translated VSS ID with its own URL. The synchronous loader builds and starts Cronet, then returns the callback object on success or throws an IOException. The offline SQLite table `subtitles_v5` stores video, VSS ID and subtitle path. Static inspection did not prove which cache services online same-video re-entry. The admission hook observes the original URL and rejects translated requests through the loader's IOException contract before the builder, including signed targets. It supplies no substitute response. Handoff uses the current manager and visit, bypasses one same-track comparison, and permits a changed selection revision. It does not purge earlier cached responses.

The official worker checks ownership at the loop and before each slot. A suppressed batch clears `running` under the session monitor and exits before result publication. AI-off, PiP, community ownership and explicit CC suppression release the gate. Device validation must check retries, actual request counts, window attachment, absence of partial-translation notices, and translated output after toggling AI, changing bilingual mode and re-entering the same video.

The offline `wave10-parity-and-handoff` run with `-RerunTests` passed 100 translation-core and 269 extension tests with zero failures, errors or skips, 49 Python contracts, 14 locale catalogs and 38 host ABI checks. The credential scan found no matches in 784 files and archive entries. See `validation/runs/wave10-parity-and-handoff/summary.json` and the adjacent test evidence.

Desktop 2.7.0 used `build/verification/wave10-parity-and-handoff/patches-2.0.3.mpp` (575,708 bytes, SHA-256 `4ee291ac58a66eda3e28fe66096dd6d1bc902bf07b8b606d91a6acb9124555e2`) with `--exclusive --validate --unsigned --save-original=OFF` and version checks enabled.

| Official | YouTube | Validation and rebuild | Settings XML | Final DEX |
| --- | --- | --- | --- | --- |
| 2.6.0 | 21.35.448 | Pass | 3/3 | Pass (65,855 classes) |
| 2.6.0 | 21.49.128 | Pass | 3/3 | Pass (67,931 classes) |
| 2.7.0-dev.6 | 21.35.448 | Pass | 3/3 | Pass (66,279 classes) |
| 2.7.0-dev.6 | 21.50.523 | Pass | 3/3 | Pass (68,993 classes) |

The absent, custom and existing-loopback settings fixtures passed. The per-case input hashes, Desktop reports, XML and DEX logs and APK checksums are under `work/wave10-parity-and-handoff/final/`. See `matrix-summary.json` for the consolidated result.

### Wave 10.1 Android 17 viewport verifier fix

On YouTube 21.35.448 with Morphe 2.6.0, `aqmv.f(FII)F` reuses the register that held its receiver to calculate the float it returns. The bridge now observes the View at entry and consumes that thread-local weak reference when it receives the float at each normal return. The native method keeps its signature and virtual dispatch. The official `scaleFontSize` wrapper owns its registers and calls its private static delegate once, including when the delegate takes the system-style early return. [Morphe #6678](https://github.com/MorpheApp/morphe-patches/pull/6678)

The session guard uses Patcher 2.9 temporary registers at the loop and each translation call. Timed Text admission also uses a temporary for the rejection path, so an exception handler can still see the original URL. The APK audit checks argument types and scratch register liveness on the serialized DEX, including the viewport pair, font wrapper, pump, original track dispatch, renderer replay, and Cronet admission.

Android-style measurement reads `CaptioningManager.getFontScale()` and uses a 14sp baseline with the system scale for both rows. A scale event invalidates measurement. When the host disables Captions, AI rendering falls back to its own appearance. The bridge retains early deferred requests by video ID and transfers the matching request to the new visit. Translation is gated during the initial eligible `UNKNOWN` surface. PiP, inline minimal playback, compact or closed players, user CC-off and AI-off allow the native path through.

The frozen candidate is `build/verification/wave10-1-verifyerror-fix/patches-2.0.3.mpp` (579,541 bytes), SHA-256 `3f9231b7ecd5472c888c8b3994602f82050fac03093b56a53c1ec0d6c9c92531`. The complete offline run with `-RerunTests` passed 100 translation-core and 275 extension tests with zero failures, errors or skips. The evidence is in `validation/runs/wave10-1-verifyerror-fix/`.

Desktop 2.7.0 validated and rebuilt every composition from the same frozen candidate with `--validate --unsigned --save-original=OFF --exclusive` and version checks enabled. The tagged dev.8 bundle predates #6678. The separately tested dev HEAD build contains it, and its final DEX shows the preserved `CaptionsActive.morpheStyle()` early return inside the private scale delegate. [Upstream dev HEAD build](https://github.com/MorpheApp/morphe-patches/actions/runs/50562623648)

| Official bundle | YouTube | Desktop | Settings XML | Final DEX |
| --- | --- | --- | --- | --- |
| 2.6.0 | 21.35.448 | Pass | 3/3 | Pass (28 calls checked) |
| 2.6.0 | 21.49.128 | Pass | 3/3 | Pass (28 calls checked) |
| 2.7.0-dev.6 | 21.35.448 | Pass | 3/3 | Pass (34 calls checked) |
| 2.7.0-dev.6 | 21.50.523 | Pass | 3/3 | Pass (34 calls checked) |
| 2.7.0-dev.8 | 21.35.448 | Pass | 3/3 | Pass (34 calls checked) |
| 2.7.0-dev.8 | 21.50.523 | Pass | 3/3 | Pass (34 calls checked) |
| dev HEAD `ddaeed4c` | 21.35.448 | Pass | 3/3 | Pass (34 calls checked) |
| dev HEAD `ddaeed4c` | 21.50.523 | Pass | 3/3 | Pass (34 calls checked) |

The absent, custom and existing-loopback settings fixtures all passed. Per-case input hashes, Desktop reports, settings output, DEX logs and APK hashes are under `work/wave10-1-verifyerror-fix/final/` and summarized in `matrix-summary.json`. Android 17 device startup and playback remain pending because no device was connected.

## Earlier Morphe settings migration and composition

The v2.0.2 release targets Morphe Patches 2.5.0 and 2.6.0-dev.2. It builds with Gradle 9.9.3, the Morphe patches plugin 2.2.0, Patcher 2.8.2 and Android SDK 36 for the extension. SDK 36 retains the Android APIs used by the existing Robolectric tests.

Plugin 2.2.0 writes an index at `META-INF/morphe/patch-classes` and ships the patch classes as JVM bytecode and Android DEX. The supported minimums are Desktop 2.6.3 and Manager 2.10.2, the first stable versions of those tools with Patcher 2.8.2. In that Patcher release, the Desktop loader enumerates the class entries and the Manager loader enumerates the same entries and loads their DEX counterparts. The archive check verifies both forms for all four indexed classes. Manager compatibility was checked against its stable loader and the built archive.

## Publication

### v2.1.1

- [GitHub Release v2.1.1](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/tag/v2.1.1) was published by [release.yml](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/51810622635) from `f6e1332` (squashed from `fix/v2.1.1-stability` `5120445` into `dev` as `55ea3a9`, with `expected_version=2.1.1`). The release commit and tag point to `f3a196cd0d3070829a87253fadf3396b7444ebfe`, and the workflow backmerged that commit to `dev`.
- [`patches-2.1.1.mpp`](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/download/v2.1.1/patches-2.1.1.mpp) is 722,215 bytes with SHA-256 `afe405e93d49f8074f9741ed25ec5a86787003c7801ae717b559367772dd3264`. Archive comparison against the frozen RC3 (`build/verification/st211rc3/patches-2.1.1.mpp`, 722,214 bytes, SHA-256 `18b5e0d8d384bb5286644e3aa4693e49b2a2c7c22295a51d1a389823da1110cb`) confirmed 76 of 77 entries match byte-for-byte (including `classes.dex` and `extensions/extension.mpe`), differing only in `META-INF/MANIFEST.MF` build timestamp.
- [Dev validation](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/51810090259) passed (3m46s). The remote `release.yml` run completed publishing and final bundle verification, then timed out on `Verify anonymous Manager source chain` due to a 50-second `raw.githubusercontent.com` CDN propagation delay, which skipped the `Attest` step (no SLSA provenance attestation was emitted for `v2.1.1`). A subsequent local run of `verify_remote_source.py main 2.1.1` passed once the CDN refreshed.
- Pre-release offline verification (`st211rc3`) passed 109 translation-core and 279 extension JVM tests (388/388, zero skipped), 14 locales × 132 keys, 50/50 contract checks, credential scan (784 entries, zero matches), and the Morphe 2.7.0 / 2.8.0 Desktop composition matrix (21.35.448 / 21.49.128 / 21.50.524 on both 2.7.0 and 2.8.0; 21.47.485 on 2.7.0 only, cleanly rejected on 2.8.0). Device acceptance passed on YouTube 21.35.448 with Morphe Patches 2.8.0.

### v2.1.0

- [GitHub Release v2.1.0](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/tag/v2.1.0) was published by [release.yml](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/51067210656) from `fa5037cfb4c64180af3006aaf2009479b9642318` (with `expected_version=2.1.0`). The release commit and tag point to `874f54c3eb26a1f0c928ce2519b6e44616fd37eb`, and the workflow backmerged that commit to `dev`.
- [`patches-2.1.0.mpp`](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/download/v2.1.0/patches-2.1.0.mpp) is 718,525 bytes with SHA-256 `3128eebeec7ede16117ea5edb79ead216d1da1bb227ca3043c98b455481993ba`. Archive comparison against the frozen M3.1 RC (`build/verification/m31-rc/patches-2.1.0.mpp`) confirmed 76 of 77 entries match byte-for-byte (including `classes.dex` and `extension.mpe`), differing only in `META-INF/MANIFEST.MF` build timestamp. `gh attestation verify` passed, and the anonymous Morphe Manager source check passed.
- [Dev validation](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/51066078898) passed after stabilizing a Linux runner timing race in `TranslationReplyContractTest` (`292d4e2`).

### v2.0.3

- [GitHub Release v2.0.3](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/tag/v2.0.3) was published by [release.yml](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/48096689946) from `69e7b4c1e525c0411736451df4522a8d8e3c546b`. The release commit and tag point to `37138a9781428151d8173548fcfedd028ce5817f`, and the workflow backmerged that commit to `dev`.
- [`patches-2.0.3.mpp`](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/download/v2.0.3/patches-2.0.3.mpp) is 485,519 bytes with SHA-256 `ad03d04fc6985ecf1e1a2cbcb987a814e77cf3dcdc23c52de28a537ce847675e`. The downloaded asset matches the release archive. `gh attestation verify` verified its provenance against `release.yml` at the source commit, and the anonymous Morphe Manager source check passed.
- [Dev validation](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/48095806119) passed. The [release verification archive](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/48096689946/artifacts/16183707591) records 93 translation-core and 167 extension JVM tests with no failures, errors, or skips. The separate [main push validation](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/48096680157) failed in `TranslationSchedulingContractTest.permanentlyBadPaidRepliesReachAnAbandonmentBudget` with an assertion caused by a `JSONException`. That test passed during release verification.

### v2.0.2

- [GitHub Release v2.0.2](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/tag/v2.0.2) uses the existing tag `v2.0.2` at `b8b91eefd2210a323f3fd853d4804d721ed46e49`.
- [`patches-2.0.2.mpp`](https://github.com/YYDarlinker/morphe-ai-caption-translator/releases/download/v2.0.2/patches-2.0.2.mpp) is 484,303 bytes with SHA-256 `61da6b5b830957a28e5dc9e6daa585d6ad684c4866aa440ab0deb0979be135ae`.
- The [recovery workflow](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47817381668) rebuilt from the tagged commit, verified the bundle, and published the attested bytes. Its comparison to the [original CI archive](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47813735540/artifacts/16057462365) found differences only in the build timestamps. [GitHub Build Provenance](https://github.com/YYDarlinker/morphe-ai-caption-translator/attestations/77480196) was verified for the downloaded release asset with `gh attestation verify`.
- The [original release workflow](https://github.com/YYDarlinker/morphe-ai-caption-translator/actions/runs/47813735540) pushed the release commit and tag before the remote rejected its Git notes ref.

## Settings and playback

- The settings patch writes `morphe_addon_prefs.xml` during execution. Morphe inserts `ai_caption_settings_screen` at **Playback → Captions → AI caption translation**, immediately after `morphe_captions_presentation`, in all three icon variants. The child uses `cap_ai_title` and `cap_ai_summary` and has no icon.
- The merge replaces declarations for the AI screen key and preserves other add-ons. The stock settings fixture receives the page in both settings fragments. Existing Morphe templates, including empty templates, suppress the stock fallback.
- Morphe's search index traverses the AI screen, indexes its titled settings and records its key in the navigation path.
- A committed native source track and an auto-translated selection with an authored target track both render in the AI overlay with zero model requests. Other auto-translated selections use the preferred source and model translation. Switching between valid tracks replaces the render session atomically and revokes the previous session's output.
- The active display session masks the whole native window, including native child views and Morphe's dual-caption overlay. The mask stays in place during source loading and retries, cue gaps, page changes, the 180 ms glyph transition, and temporary watch or Shorts layout transitions.
- Turning AI or native CC off, losing the committed track, leaving the supported player surface (including PiP), yielding to NekoCap, or reaching a terminal failure restores the original window alpha and requests a redraw. A first source render fault clears the overlay and retries with the mask held. A second fault before a successful draw ends display ownership.
- For Morphe Dual, the bridge resolves the logical primary when the committed track is a source carrier. A same-track selection replay preserves the session across signature and format changes. Timed Text observation is scoped to the current visit and committed revision and must match video, track ID, language, kind, name and target. A matching native primary request with fresh signature or PO Token parameters can update or wake an unfinished source load. Format-only and secondary requests cannot replace its URL.
- The track bridge verifies that the model initializer and manual selection share the committed-track dispatcher. This supports the new initializer shape in 21.49.124. The Timed Text hook observes the same Cronet engine and URL through the official cookie wrapper. The flyout hook retains the official panel and updated insertion index.
- The independent settings dialog uses the selected locale for action direction and start/end spacing. The migration paths for 1.6.2 and 2.0.1 retain profile data and the AES-GCM Keystore alias.

## Verification on 2026-12-07

The candidate passed 93 translation-core and 159 extension JVM tests with zero failures, errors or skips. These cover the 135-row display timeline, all 16 original capture fixtures, the 1.6.2 and 2.0.1 profile and AES-GCM migration, bottom avoidance, the glyph transition, and native and official dual-caption ownership during re-enabling, page gaps and handoffs. The 49 Python contract tests, the published metadata check, the 14 locale catalogs, three settings resource fixtures and `:patches:buildAndroid` passed.

| Original YouTube APK | Official bundle | Desktop 2.6.3 `--validate` and APK rebuild | Settings XML | DEX audit |
| --- | --- | --- | --- | --- |
| 21.35.448 | 2.5.0 | Pass | 3 of 3 | Pass |
| 21.47.483 | 2.5.0 | Pass | 3 of 3 | Pass |
| 21.35.448 | 2.6.0-dev.2 | Pass | 3 of 3 | Pass |
| 21.49.124 | 2.6.0-dev.2 | Pass | 3 of 3 | Pass |

Each Desktop run selected Captions, Shorts autoplay, Mark as watched, Autoplay control and AI caption translator. The DEX audit checked the current window's draw and attach hooks, the reversible alpha mask and the official dual-caption primary-track and overlay methods. On-device playback with the new candidate remains open.

The frozen candidate is `build/verification/native-caption-ownership-a/patches-2.0.1.mpp` (484,303 bytes), SHA-256 `1fb2bf3719be7f9ebe705290b3d52a424dacde806f346de77f4514e68f101d3e`. The JVM and Python summary and the Desktop matrix receipt are under `validation/runs/native-caption-ownership-a/`. The four Desktop reports, decoded XML variants and DEX audits are under `work/upstream-2.5/native-caption-ownership-a-desktop/`.
