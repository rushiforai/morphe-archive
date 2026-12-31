# Changelog

## v0.4.0
26 features ported from [HushGram](https://github.com/SysAdminDoc/HushGram). Each has its own switch in **Vetra settings** and is off by default:
- **Direct Messages**: ask before a call, jump to a chat's first message or a date (works in Instagram 459's Compose chat with a Liquid Glass header button beside Back and stops promptly on the first message)
- **Reels**: double tap to skip, pinch to zoom, keep the 2x speed, exact post time, hide reels that are AI-labeled, paid partnerships, already seen, outside your view limits or contain words you pick
- **Posts**: seek bar on feed videos, tap a video to pause it, exact post time, hidden like counts, comment search, automatic comment translation
- **Story**: seek bar, speed button, full quality uploads
- **Profile**: ask before a follow, list of sent follow requests
- **System** (new page): keep playing in the background, data saver, media cache, spoof location
- **Vetra settings**: search now finds settings inside grouped category sections as well

## v0.3.4
- Fixed **Swipe through a chat's reels** failing on Instagram 459, which stopped patching unless you left that patch out

## v0.3.3
- Added **Open Instagram links in this app** in **Vetra settings > Links** (Android 12+). Links from WhatsApp, Telegram and other apps open in the browser until you allow them once: tap it, then **Add link**, and select the instagram.com addresses
- **Open links externally** no longer sends Instagram's own links to the browser

## v0.3.2
- Fixed **Reels edge gestures** (brightness and volume) and the **long-press clean view**, which never reacted to touches. The brightness goes back to normal when you leave Reels
- Fixed the developer flags' "disable" choice being ignored on phones set to Turkish
- Copying a link no longer changes links to other sites, only Instagram's own
- Fixed every opened profile staying in memory because of the mutual-follow badge
- Liquid Glass: the Home title lines up with the buttons beside it, and the light bar keeps an even tone up to its edge, as on iOS
- Flags that Instagram 459 dropped are hidden from the recommended flags
- Account and message ids are only written to the log while debugging is on

## v0.3.1
- Fixed **Instagram Plus** switches being ignored: a feature that was turned off (such as message preview) stayed available while any other switch was on

## v0.3.0
- Added support for **Instagram 459.1.0.56.68** (replaces 458.0.0.58.163)
- Replaced the single **Local Plus** switch with **Instagram Plus**: separate toggles for story, message and profile features. An enabled Local Plus carries over with every toggle on. The server can still refuse a feature
- Liquid Glass now follows Instagram on iOS more closely: clear glass, Reels running behind the bar and the status bar, iOS-like header blur and glass header buttons
- Follow buttons are a filled grey chip in the feed and a hairline chip on Reels
- Fixed Reels captions and buttons disappearing after switching tabs
- Fixed the mutual-follow badge overlapping profile rows

## v0.2.2
- Fixed fatal `VerifyError` and `NullPointerException` crash on startup/main feed in `X.06nV.A00` (`HookFlagsPatch.forceEntrypointGate` was writing `localPlusEnabled()` into parameter register `v3`/`UserSession` instead of local register `v0`)

## v0.2.1
- Fixed resting selection capsule overflowing past the outer Liquid Glass pill edge on leftmost/rightmost tabs in southstar21 style (`LiquidGlassLens.drawDrop` & `clampX`) so the capsule keeps uniform inset inside the pill at rest

## v0.2.0
- Rebranded fork to **Vetra** (built on [Melo](https://github.com/kuntal-devrat/Melo)) with a custom iOS 26 Liquid Glass logo across README, Morphe bundle icon, and settings
- Added **Glass DM header** (`DirectThreadGlass`): real `HeaderGlass` AGSL refracting circular glass buttons (`<`, Blend, Call, Video) and 4-level progressive `EdgeBlurView` blur with chat messages scrolling smoothly behind the header while keeping the composer bar stock
- Added **Reels comfort** patch (`ReelsComfort`): left/right edge brightness & volume swipe gestures, long-press clean view, and Reels auto-scroll with live toggles in **Vetra Settings > Reels**
- Overhauled **iOS 26 Liquid Glass** pill optics (`54dp` height, `22dp` side margin, `34dp` bottom gap, dual-layer bezel/body refraction, dark graphite material, translucent settings search pill, single-fire haptic fix, and live Reels top-edge sampling while keeping native Litho Reels overlays clear of the pill)
- Added **iOS-style animations** (`PageFx` Reels vertical swipe depth and horizontal slide transitions in Vetra Settings)
- Added **Embed viewer link presets** (`kkinstagram.com` default, `vx`, `dd`, `ee`, `zz`, `instagramez`, custom, none) with Main-Looper foreground clipboard rewriting for `/reel/` and `/<user>/reel/` URLs
- Fixed **Instants (Şipşaklar)** vault by skipping/purging anonymous `@Biri` NUX demo cards, adding `upsert` + thumbnail prefetching, and preventing silent deletion on load errors
- Completed **100% Turkish (`tr-TR`) translations** and added a custom vector icon for **Local Plus**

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
