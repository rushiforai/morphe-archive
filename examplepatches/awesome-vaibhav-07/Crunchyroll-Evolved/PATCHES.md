# Patches

> Generated from `patches-list.json` — **v3.0.2** (`main`) · **41 patches** across **1 app** · back to [README](README.md)

---

## Crunchyroll (com.crunchyroll.crunchyroid)

**Supported versions:** `3.132.2`

| Patch | Details |
|---|---|
| **18dp Rounded Posters &amp; Glass Edge Glow** | Adds frosted two-pass glass edge glow (PosterGlowDrawer + clipPoster) and standardizes 18dp rounded corners across Home, Continue Watching, Browse, Watchlist, Downloads, History, Manga, and Search cards while keeping hero banners untouched. |
| **3-Button Navigation Bar Fix** | Applies proper bottom navigation insets to android.R.id.content on Compose MobileMainActivity and View screens when 3-button or 2-button navigation is active. |
| **Account &amp; Settings Glass Redesign** | Styles Account and Settings screens with atmospheric glass backgrounds, translucent pill rows, and Crunchyroll-orange switches. |
| **Account Avatar Nav Tab Styling** | Preserves full-color profile photo tinting with a glowing circular selection ring on the Account bottom navigation tab. |
| **Aspect Ratio &amp; Custom Zoom/Pan** | 5 aspect ratio/crop modes (Fit, Full, 100%, Stretch, Custom Zoom &amp; Pan) with quick cycle button, selector dialog, and pinch/drag pan persistence. |
| **Bottom Bar Downloads Tab** | Adds the Downloads tab between Simulcasts and Account with full route wiring and the isOffline fragment argument crash fix. |
| **Brightness &amp; Volume Swipe HUD** | Vertical edge swipe gestures for brightness (left) and volume (right) with an animated percentage pill HUD using original sensitivity. |
| **Browse Default Sort: Newly Added** | Changes default Browse &amp; Category sort fallback from Popularity to NewlyAdded while keeping Popularity selectable in the sort picker. |
| **Center Double-Tap Play/Pause** | Double-tap the center region of the video player to toggle play/pause with an animated center badge. |
| **Continue Watching Dark Glass Menus** | Restyles Continue Watching overflow menus with dark translucent glass (#F0191A1D) and minimal vector icons. |
| **Continue Watching Remove/Watched Filter** | Persists Remove and Mark-as-Watched dismissals, hides empty Continue Watching headers, and clears automatically on replay. |
| **Double-Tap Glowing Skip Overlay** | Replaces the gray half-screen skip semicircle with a compact floating glowing chevron &amp; perspective ripple overlay supporting unlimited multi-taps, direction-switch commit, boundary clamping, buffering suppression, and HUD dismissal. |
| **Episode Dub/Sub Thumbnail Badges** | Adds compact dark translucent liquid-glass headphones/CC availability badges at the bottom-left corner of each episode thumbnail based on per-episode metadata. |
| **Floating Liquid Glass Bottom NavBar** | Floating translucent bottom navigation bar (View + Compose MobileBottomNavigation) with GPU RenderEffect/AGSL refraction (API 29+) and StackBlur fallback. |
| **Hold &amp; Swipe Speed Boost** | Long-press and swipe horizontally on the video player to smoothly adjust playback speed on the fly. |
| **Liquid Glass Player Controls** | 50% translucent obsidian bottom toolbar (portrait 8-col &amp; landscape 3-section), balanced medium icons (42dp/46dp), and restyled orange timeline. |
| **MOD Settings: Download Location Chooser** | Enables the Download Location chooser dialog (Internal Storage / SD Card / OTG) inside Account → MOD Settings. |
| **MOD Settings: Liquid Glass Live Toggle** | Injects the live Liquid Glass Style switch inside Account → MOD Settings to toggle Liquid Glass on/off without re-patching. |
| **MOD Settings: Poster Border Glow Customizer** | Adds the Poster Border Glow customization menu inside Account → MOD Settings (70% default glow, live sample poster preview, intensity slider, custom hex border color picker, and preset swatches). |
| **MOD Settings: Search Border Glow Customizer** | Adds a separate Search Border Glow customization menu inside Account → MOD Settings to customize the glow intensity and hex border color on the Search bar, Clear button, and Recent Search cards. |
| **MOD Settings: Show Page Border Glow Customizer** | Adds a separate Show Page Border Glow customization menu inside Account → MOD Settings to customize the glow intensity and hex border color on Show Page buttons, Season Picker, Download All, and bookmark circle. |
| **Netflix-Style Settings Panel** | Replaces stock player settings popups with a sleek translucent right slide-in Settings panel. |
| **Next Episode Card Dub/Sub Label** | Displays dynamic upcoming episode availability (◆ Dub \| Sub, ◆ Dub, ◆ Sub, or hidden) directly beneath the episode title on the Next Episode card via ViewOverlay. |
| **Picture-in-Picture (PiP) Button &amp; Controls** | Adds a custom PiP button next to fullscreen with broadcast receiver and Previous, Play/Pause, and Next PiP remote actions. |
| **Playback Speed Slider (0.25x-4x)** | Direct playback speed slider overlay (0.25x-4.00x) accessible from the bottom toolbar and Settings menu with saved speed persistence. |
| **Player More Options Slide Panel** | Adds the right slide-in More Options panel (•••) in the video player bottom toolbar. |
| **Player Screen Lock Pill** | Adds the Screen Lock button to the player bottom toolbar and a floating translucent Unlock pill to prevent accidental touches. |
| **Previous Episode Switch Fix** | Fixes Previous Episode switching from the player controls toolbar using the WatchScreen adjacent episode resolver. |
| **Search Toolbar &amp; Recent Searches Glass** | Applies translucent Liquid Glass pill styling to the Search toolbar and Recent Search items. |
| **SeekBar Thumb Edge Fix** | Adds 10dp horizontal inset and disables clipping on timeline parents so the orange SeekBar thumb stays fully circular at 0:00 and end-of-video. |
| **Show Page Ambient Bokeh Backdrop** | Renders a blurred ambient poster backdrop with scroll-reactive blur behind Anime Details. |
| **Show Page Featured Music Glass** | Applies rounded Liquid Glass styling to the Featured Music carousel on Anime Details. |
| **Show Page Header &amp; Overflow Circle** | Liquid Glass styling for the Show Page summary, top navigation pills, centered top-right overflow (⋮) circle, content tabs, and sticky ShowCta pill. |
| **Show Page Season Picker &amp; Episode Rows** | Applies Liquid Glass capsule styling to the season picker, Download All / sort toolbar pills, season navigation pills, and episode rows. |
| **Skip Intro / Credits Translucent Glass** | Restyles Compose SkipSegmentButton and overlay skip buttons (Intro, Credits, Recap, Preview) to 50% translucent frosted dark glass (#8023252B / #80121620). |
| **Subtitle Auto-Lift Above Controls** | Automatically lifts subtitles smoothly above the player controls bar whenever HUD controls become visible. |
| **Subtitle Drag &amp; Pinch Resize** | Long-press subtitles to drag vertical offset and pinch-resize scale with separate portrait and landscape persistence. |
| **Tap-to-Toggle Remaining Time** | Tap the player elapsed time, separator, or duration label to toggle between total duration and remaining time (e.g. 17:15 / -6:25). |
| **Watch Screen All Episodes Pill &amp; Next Card** | Styles the Next Episode card, clean section header, rounded thumbnail/progress tint, and centered orange-rimmed All Episodes pill button. |
| **Watch Screen Content Advisory Card** | Styles the Content Advisory section on portrait WatchScreenActivity with a warm-orange rim glow Liquid Glass card. |
| **Watch Screen Episode Header Card** | Applies Liquid Glass glowing card styling to the episode title, rating, like/dislike, and download actions section on portrait WatchScreenActivity. |

---
