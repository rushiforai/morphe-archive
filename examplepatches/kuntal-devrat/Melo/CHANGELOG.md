# Changelog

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
