# Changelog

## v0.2.1

### ✨ New Features

* **Thicker story progress bar:** Add a Story settings toggle to make the Story viewer progress bar thicker (off by default in Story) ([#46](https://github.com/kuntal-devrat/Melo/pull/46)) — thanks [@vippium](https://github.com/vippium)
* **Download media:** Add optional compatible H.264/MP4 selection and hardware VP9/AV1 → H.264 conversion for WhatsApp & CapCut (toggles off by default in Downloads), plus HDR track preservation, Opus guard, stale cache sweep, and conflict-policy handling ([#53](https://github.com/kuntal-devrat/Melo/pull/53), fixes [#24](https://github.com/kuntal-devrat/Melo/issues/24))
* **Settings:** Add **Hide Meloneko settings from profile** toggle (off by default in Appearance) with navigation lockout protection ([#57](https://github.com/kuntal-devrat/Melo/pull/57), [#27](https://github.com/kuntal-devrat/Melo/issues/27))
* **New Year greeting:** Add a one-time **Happy New Year 2027!** dialog shown once on January 1, 2027 ([#57](https://github.com/kuntal-devrat/Melo/pull/57))

### 🐛 Bug Fixes

* **Liquid Glass (Search/Explore freeze):** Deduplicate `ViewTreeObserver` listener registration in `LiquidGlassController`, make `HeaderBlurController.TopShift` and `blurLp` backoff sticky, and avoid counting legitimate Reach resizes — permanently fixing the OneUI Search/Explore freeze ([#51](https://github.com/kuntal-devrat/Melo/pull/51), fixes [#26](https://github.com/kuntal-devrat/Melo/issues/26))
* **Liquid Glass (restart ANR):** Fix ~22s `libbreakpad.so` / `wait4()` hang when restarting from Glass Studio by delegating `Restart.restartApp` to `InstaUtils.restartApp` ([#58](https://github.com/kuntal-devrat/Melo/pull/58))
* **Comments sheet insets & IME:** Fix gesture-pill overlap when the keyboard is closed and stuck-IME lift when replying from Activity (`BottomSheetImeAdjuster`, with active-motion tracking) ([#57](https://github.com/kuntal-devrat/Melo/pull/57))
* **Build:** Update `piko-patches-library` Maven URL to `piko-org` ([#53](https://github.com/kuntal-devrat/Melo/pull/53))
* **Translations:** Fix PT-BR format string crash (`%@` → `%s`) and update Brazilian Portuguese translations ([#55](https://github.com/kuntal-devrat/Melo/pull/55)) — thanks [@ViictorNunes](https://github.com/ViictorNunes)

### ⚡ Performance Improvements & Sync

* **Upstream sync:** Sync Piko (`InstantsDownloadHook` skips `instantssample-`, `InstagramVideoCache` / `MediaUrls.isCdn` `#2628`) and `southstar21` (`HeaderBlurController.TopShift` `#163`, `LiquidGlassController.enforceBacking` `#168`, `BottomSheet` closing touch guard, `Siblings` / `SurfaceFinder`) while preserving the Search/Explore freeze fix ([#57](https://github.com/kuntal-devrat/Melo/pull/57))
* **CI & Release:** Add Google `release-please` pipeline with Morphe changelog sections ([#49](https://github.com/kuntal-devrat/Melo/pull/49)) and roll dev versioning to `v0.2.1-dev.*` ([#52](https://github.com/kuntal-devrat/Melo/pull/52))

## v0.2.0

### ✨ New Features

* **Instagram:** Update target support to `459.1.0.56.68` (`386514750`), complete rebrand to **Meloneko**, and refine dialog card styling (`1665a52`, `0180a19`)
* **Liquid Glass navigation bar:** Integrate the `southstar21` Liquid Glass engine with **Glass Garage**, **Glass Studio**, **Droplet style**, live **Bottom edge blur** toggle, **Reels seekbar placement**, and a grouped **Meloneko Glass extras** panel (Share menu, Comments with ambient light & deep blur, 3-line/generic & modal sheets, DM thread, Story bar, secondary headers, and feed pills) ([#43](https://github.com/kuntal-devrat/Melo/pull/43))
* **Upload at full quality:** Add full-quality upload support for media and Instants ([#30](https://github.com/kuntal-devrat/Melo/pull/30))
* **Rounded media corners in feed, story and reels:** Add rounded reel corners and per-surface presets (**Less Rounded** `16 dp`, **Medium** `24 dp`, **High** `30 dp`) ([#30](https://github.com/kuntal-devrat/Melo/pull/30), [#40](https://github.com/kuntal-devrat/Melo/pull/40))
* **Stories & highlights:** Add missing icons to Story and Highlight menu options ([#37](https://github.com/kuntal-devrat/Melo/pull/37))

### 🐛 Bug Fixes

* **Liquid Glass (Search freeze):** Stop `HeaderBlurController.TopShift` revert loop from freezing the Search / Explore tab (~5s draw stall on Samsung), report rollback layout changes, hold `pendingKeep`/`anchor` weakly, and add `MAX_RELAID_STREAK = 6` circuit breaker in `LiquidGlassController` ([#47](https://github.com/kuntal-devrat/Melo/pull/47), fixes [#26](https://github.com/kuntal-devrat/Melo/issues/26))
* **Save deleted messages:** Avoid ART `VerifyError` on Android 17 (SDK 37) in the `DirectItemDbHide` hook by clearing `tempReg` to `null` on the null `DirectSQLiteDiskIO` path ([#45](https://github.com/kuntal-devrat/Melo/pull/45), fixes [#44](https://github.com/kuntal-devrat/Melo/issues/44))
* **Liquid Glass (Instants):** Restore `FloatingAboveBar` base-margin tracking and resting pill-top clamp so Instants stay anchored above the floating bar ([#43](https://github.com/kuntal-devrat/Melo/pull/43))
* **Rounded corners & navigation insets:** Fix Story corners delay, drop duplicate radius writes, reorder settings, and trim duplicate navigation-bar bottom insets inside bottom sheets ([#40](https://github.com/kuntal-devrat/Melo/pull/40), fixes [#38](https://github.com/kuntal-devrat/Melo/issues/38), [#39](https://github.com/kuntal-devrat/Melo/issues/39))
* **Mappings download:** Download experiment mappings from the Melo repository, create parent directories, and validate/stage before replacing ([#35](https://github.com/kuntal-devrat/Melo/pull/35), fixes [#34](https://github.com/kuntal-devrat/Melo/issues/34))
* **Keep chats read locally:** Persist locally read DMs across refresh and restart, advance the in-thread read cursor locally in ghost mode, and roll back the watermark on failed uploads ([#25](https://github.com/kuntal-devrat/Melo/pull/25), fixes [#22](https://github.com/kuntal-devrat/Melo/issues/22))
* **Instants & Profile:** Deduplicate Instants entries and fix profile friendship chip placement ([#23](https://github.com/kuntal-devrat/Melo/pull/23), fixes [#21](https://github.com/kuntal-devrat/Melo/issues/21))
* **Profile:** Assign generated view IDs before adding views to `ConstraintLayout` ([#20](https://github.com/kuntal-devrat/Melo/pull/20), fixes [#18](https://github.com/kuntal-devrat/Melo/issues/18))
* **Theme:** Make buttons follow active Material You colors ([#19](https://github.com/kuntal-devrat/Melo/pull/19))
* **Glass blur:** Add defensive visibility, pager, and re-entrancy guards ([#32](https://github.com/kuntal-devrat/Melo/pull/32))

### ⚡ Performance Improvements & Sync

* **Save Instants:** Fix Saved Instants lag, search freeze, and scroll reset; serialize vault DB operations, keep confirmed deletes, and preserve scroll anchor ([#33](https://github.com/kuntal-devrat/Melo/pull/33), fixes [#31](https://github.com/kuntal-devrat/Melo/issues/31))
* **Upstream sync:** Sync recent fixes and improvements from Piko and `southstar21` ([#32](https://github.com/kuntal-devrat/Melo/pull/32))

## v0.1.7

#### New Features
- **Upload instants from gallery** (`Melo Settings > Instants`): pick photos or videos from the system gallery in the Instants camera with pinch-to-zoom & pan framing, H.264 auto-transcoding, dimmed viewfinder preparing spinner, circular Cancel button, **Confirm before sending Instants** option, and **Allow long Instants** toggle (enabled by default when patching; fixes `#2`)
- **Material You dynamic seed color picker** (`Melo Settings > Appearance > Material You`): full Material Color Utilities tonal palette with custom hue/saturation/brightness controls, independent light/dark mode seeds, and white light-mode background option
- **Saved Posts shortcut & Reels Long-Press Menu Hider**: quick Saved tab/shortcut customization and cleaner Reels long-press menu control

#### Bug Fixes & Improvements
- **Experimental Liquid Glass Suite & Sheet Polish**: frosted header buttons, Explore glass search bar, Story viewer glass toolbar & ambient edge light, DM thread blur & top clearance, dialog glass styling, and multi-list/Card sheet handling
- **Reopened Comments sheet**: restored comment mounting across both Liquid Glass and AMOLED/Material You/Stock themes (`#5`) and preserved zero-jump DM Instants spacing above the floating bar
- **120 FPS feed, Story & carousel scrolling**: fixed scroll jitter in `RoundedViewWatcher`, `CarouselPeek`, and `RoundedCorners` (`#3`), smoother `EdgeBlurView` top/bottom blur ramp, and no 1ms camera flash when returning to Instants from Archive

## v0.1.7-dev.2

#### Bug Fixes
- **Reopened Comments sheet (AMOLED / Material You / Stock)**: always run `ShareSheetGlass` comment mount detection and layout/scroll nudges even when Liquid Glass or **Glass comments** is disabled, fixing disappearing comments without applying glass styling (fixes `#5`)
- **DM Instants clamping (`FloatingAboveBar`)**: clamp DM Instants flush to the floating pill's top edge without an extra `10dp` upward jump, restoring default spacing above the navbar

#### Improvements
- **120 FPS feed & carousel scrolling**: stop `RoundedViewWatcher.onPreDraw()` from dropping frames when outlines/scales update, skip idle/non-dirty `CarouselPeek.refreshKnown()` reflection work on non-layout draw passes, and cache child counts in `RoundedCorners` to skip redundant ancestor walks during pure scroll passes (addresses `#3`)

## v0.1.7-dev.1

#### New Features
- **Experimental Liquid Glass Suite** (`Melo Settings > Appearance > Liquid Glass navigation bar > Customize Liquid Glass > Experimental`):
  - **Glass header buttons** & **White header wordmark** for translucent circular action buttons and crisp white Instagram branding
  - **Glass Explore search bar**, **Glass extra headers** (Profile, Activity, Notifications, and floating Melo Settings header + search/back pill), and **Glass feed pills & chips**
  - **Glass DM composer & thread header fade** with live `RenderNode` composer blur
  - **Glass Story toolbar** with frosted icon circles and translucent reply pill on Story Viewer
  - **Glass in modal screens** for secondary/modal activities and **Dialog glass** (`DialogGlassStyler`) for Melo/Piko dialogs
  - **Ambient edge light** (`AmbientGlowDrawable`) projecting live screen-edge color glow around Reels and Story frames

#### Improvements
- **120 FPS scrolling & tab-switch optimization**: throttled and gated `RoundedViewWatcher`, `CarouselPeek`, and `StoryCorners` when idle or disabled, and eliminated per-frame `Paint` allocations in `EdgeBlurView` and `GlassCardDrawable`
- **Smoother top/bottom edge blur (`EdgeBlurView`)**: fixed vertical sampling scale mismatch in `drawLevels()` that caused a lifted ring smear, softened fade ramps, and extended feather reach
- **Settings organization**: grouped the new experimental Liquid Glass options under a collapsible **Experimental** section while keeping all toggles searchable

#### Bug Fixes
- **Reopened Comments sheet**: fixed blank/unmounted rows requiring manual scroll on reopen (`ensureCommentsMounted`)
- **Explore header blur**: fixed missing glass backdrop when scroll position is at top (`scroll = 0`)
- **Bottom sheets**: added multi-list tracking (`genericLists`), neutral `Button` glassing, `RecyclerView.ItemDecoration` fill tinting (fixes *About this story* inner cards), and custom `Paint`-backed drawable detection while keeping full-width headers/footers borderless

#### Known Issues
- **Account Switcher (`IgCdsBottomSheetFragment`)**: CDS `Dialog` window hook is included in this pre-release, though the Account Switcher sheet background is still not fixed on-device

## v0.1.6
- Added **App lock** patch (`Melo Settings > Security`) with fingerprint, face, or screen lock authentication on launch/resume, configurable re-lock timeout (`Right away`, `1`, `5`, `15` min), and hidden recent-apps previews
- Fixed **Custom color for Notes text & bubble** music Note playback button (`music_note_playback_button_compose_view`) and equalizer/accessory tinting when custom colors are active without first selecting a built-in Instagram preset (fixes `#1`)
- Added **Bottom edge blur** toggle and Liquid Glass style selector in **Customize Liquid Glass**, keeping Reels viewport & overlays native (`ReelsOverlayLifter` removed)
- Added account-risk confirmation prompt and README notice for **Custom color for Notes text & bubble**
- Added **`dev` pre-release channel** support alongside `main` stable releases

## v0.1.6-dev.2
- Fixed `ReelsOverlayLifter` detecting `bottom_sheet_container` as permanently open (switched to `layout_container_bottom_sheet`'s active sheet child) so Reels captions, UFI icons, and seekbar stay cleanly above the floating pill
- Added stock vertical centering compensation (`placePageMedia`) for `SimpleVideoLayout` and its cover when **Blur under Reels** is active, preventing shorter Reels from shifting downwards

## v0.1.6-dev.1
- Added **`dev` pre-release channel** with GitHub pre-release workflow (`v*-dev.*`) and automated `dev -> main` draft PR tracking
- Added **Bottom edge blur** toggle under **Melo Settings > Appearance > Liquid Glass navigation bar > Customize Liquid Glass** (ON by default) to turn the progressive blur band around the floating pill bar on or off
- Restored **Blur under Reels** (`GLASS_REELS_BLUR`): extends scrolling Reels cleanly beneath the floating pill bar instead of a black bottom bar, using translation-only `ReelsOverlayLifter` for captions, UFI, and seekbar (resets cleanly while comments or bottom sheets are open)

## v0.1.5
- Added **Swipe through a chat's photos and posts** and **Swipe through a chat's reels** (with full Instagram `458.0.0.58.163` compatibility)
- Kept Reels viewport & overlays completely native (`contentBehindBar = false` on Reels) for zero zoom, zero downward shift, untouched pause/mute buttons, and 120 FPS swiping
- Added **120 FPS GPU ambient video backdrop** in Glass Comments (`ShareGlassDrawable` RenderNode `LIGHTEN` compositor blur, with `SurfaceView` fallback)
- Added **Reels seekbar placement** options under **Appearance > Liquid Glass navigation bar > Customize Liquid Glass** (`0 dp`, `+4 dp`, `+8 dp` vertical offset and `Default`–`88 dp` touch height) + vertical swipe release in `ReelSeekTouch`
- Removed `"com.instagram.android"` package hardcodes across Liquid Glass resource lookups

## v0.1.4
- Fixed Notes custom text & bubble color Apply button and custom theme saving without requiring a prior Instagram preset selection

## v0.1.3
- Added Liquid Glass navigation bar, frosted headers, glass share & comments sheets, and **Find the reel you came from**
- Removed legacy `GlassBlur` implementation and updated credits/attribution

## v0.1.2
- Added **Hide Meta AI** patch across feed, search, DMs, stories, and reels
- Added Bubble Editor custom text/bubble color swatches and 120 FPS Glass navbar optimizations

## v0.1.1
- Fixed Instagram `458.0.0.58.163` media obfuscation compatibility, DM media saving, and Reels seekbar visibility
- Updated Melo app icon and branding assets

## v0.1.0
- Initial Instagram-only Melo patch suite combining Piko, HushGram, and community PR fixes
