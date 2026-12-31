# MaterialTidal Patches & Options

[← Back to README](../README.md)

All patch options configured in **Morphe Manager** serve as your initial reset defaults and can also be tweaked live inside **Settings → MaterialTidal** when **In-app patch settings** is enabled. The in-app menu exposes all **99 live options**.

## Quick Overview

| # | Patch | Category | Default | Depends On |
| :-: | :--- | :--- | :---: | :--- |
| 1 | [Material You dynamic theme](#1-material-you-dynamic-theme) | Theme | On | — |
| 2 | [System Light & Dark theme](#2-system-light--dark-theme) | Theme | On | Material You dynamic theme |
| 3 | [Custom & system fonts](#3-custom--system-fonts) | Theme | On | — |
| 4 | [M3 full player](#4-m3-full-player) | Layout | On | — |
| 5 | [Song waveform seekbar](#5-song-waveform-seekbar) | Audio | On | M3 full player |
| 6 | [Syllable-synced karaoke lyrics](#6-syllable-synced-karaoke-lyrics) | Audio | On | M3 full player |
| 7 | [Seamless track transitions (Crossfade · Legacy)](#7-seamless-track-transitions-crossfade--legacy) | Audio | On | — |
| 8 | [Smart DJ transitions (AutoMix)](#8-smart-dj-transitions-automix) | Audio | Off | — |
| 9 | [M3 homepage](#9-m3-homepage) | Layout | On | Material You dynamic theme |
| 10 | [M3 playlist screen](#10-m3-playlist-screen) | Layout | On | Material You dynamic theme |
| 11 | [M3 albums, artists & library](#11-m3-albums-artists--library) | Layout | On | Material You dynamic theme, M3 playlist screen |
| 12 | [M3 search & explore](#12-m3-search--explore) | Layout | On | Material You dynamic theme |
| 13 | [M3 bottom sheets & menus](#13-m3-bottom-sheets--menus) | Layout | On | Material You dynamic theme |
| 14 | [M3 homescreen widgets](#14-m3-homescreen-widgets) | Layout | On | Material You dynamic theme |
| 15 | [M3 navbar & mini-player](#15-m3-navbar--mini-player) | Navigation | On | — |
| + | [Compact scrolling dock (Apple Music style)](#compact-scrolling-dock-apple-music-style) | Navigation | On | M3 navbar & mini-player |
| 16 | [Track swipe gestures](#16-track-swipe-gestures) | Gestures | On | — |
| 17 | [Jam session (Shared Queue)](#17-jam-session-shared-queue) | Integrations | On | — |
| 18 | [Last.fm & ListenBrainz scrobbling](#18-lastfm--listenbrainz-scrobbling) | Integrations | On | — |
| 19 | [Linn Majik DSM Wi-Fi playback](#19-linn-majik-dsm-wi-fi-playback) | Integrations | Off | — |
| 20 | [Dynamic smart caching](#20-dynamic-smart-caching) | Performance | On | — |
| 21 | [In-app patch settings](#21-in-app-patch-settings) | Settings | On | — |
| 22 | [Developer flags & telemetry blocker](#22-developer-flags--telemetry-blocker) | Settings | On | — |

---

### 1. Material You dynamic theme
Applies your Android wallpaper's Material You Monet colors, rounder M3 shapes, and smooth frosted-glass blur across TIDAL's surfaces, accents, and cards, plus a theme-aware Monet splash screen on cold starts.

- `amoledPureBlack` (*AMOLED pure black background*, default: `false`) — Uses `#000000` in Dark Mode while keeping dynamic Monet accents and cards.
- `monetPaletteStyle` (*Monet palette intensity*, default: `"expressive"`) — `Expressive (Rich Tonal, recommended)` (`expressive`), `Vibrant (High Chroma)` (`vibrant`), or `Subtle (Classic Material You)` (`subtle`).
- `expressiveShapes` (*M3 rounded shapes*, default: `true`) — Upgrades buttons, cards, and containers to rounder M3 squircle and pill geometry.
- `expressiveGlassBlur` (*Expressive frosted-glass blur*, default: `true`) — Smooth hardware-accelerated blur across hero fades, toolbars, floating bars, menus, and sheets.
- `expressiveLoadingIndicators` (*M3 shape-morphing loading indicators*, default: `true`) — Replaces TIDAL's spinning loading circles (including Compose `CircularProgressIndicator`) with the Material 3 Expressive shape-morphing indicator.
- `blurIntensity` (*Blur intensity*, default: `"balanced"`) — `Balanced (Recommended)` (`balanced`), `Subtle` (`subtle`), or `Strong frosted glass` (`rich`).

### 2. System Light & Dark theme
*(Depends on: **Material You dynamic theme**)*

Adds a Material You Light Mode and automatically switches TIDAL between Light and Dark themes following your Android system setting (or locks to Light or Dark), adapting surfaces, icons, text contrast, dialogs, and system bars.

- `themeMode` (*App theme mode*, default: `"system"`) — `Follow System (Recommended)` (`system`), `Light Mode` (`light`), or `Dark Mode` (`dark`).

### 3. Custom & system fonts
Replaces TIDAL's bundled font across Compose and Android Views while optionally keeping monospace styling for timers, technical specs, and code-style labels. Bundles **Google Sans Rounded** (variable `.ttf`, SIL OFL 1.1) as the default font.

- `fontFamily` (*Font family*, default: `"google_sans_rounded"`) — `Google Sans Rounded` (`google_sans_rounded`), `System default` (`system`), `Sans-Serif (Roboto)` (`sans_serif`), `Serif` (`serif`), `Monospace` (`monospace`), `Custom font file (.ttf/.otf)` (`custom`), or `TIDAL original (Nationale)` (`tidal`).
- `customFontPath` (*Custom font file path*, default: `""`) — Optional readable path to a `.ttf` or `.otf` file when `fontFamily` is `custom` (for example `/sdcard/Download/Inter.ttf`).
- `preserveMonospace` (*Preserve monospace font*, default: `true`) — Keeps monospace styling intact for technical specs, timers, and code-style labels when switching to another font.

### 4. M3 full player
Redesigns the Now Playing screen with a blurred cover-art backdrop, adaptive Monet colors, animated squiggly seekbar, expressive transport controls, responsive tablet two-pane layout (`>= 600dp`), full-screen lyrics, and a refreshed Play Queue.

- `playerColorStyle` (*Player backdrop style*, default: `0`) — `Cover Pastel & Blur (Recommended)` (`0`), `Dark Tonal Blur` (`1`), or `Heavy Cover Blur` (`2`).
- `playerCoverSwipeToSkip` (*Swipe cover art to skip tracks*, default: `true`) — Swipe the album cover with spring tilt physics to change tracks.
- `playerSquigglySeekbar` (*Squiggly sine-wave seekbar*, default: `true`) — Automatically replaced when **Song waveform seekbar** is active.
- `expressivePlayQueue` (*Expressive Play Queue*, default: `true`) — Cover-adaptive backdrops, pill tabs, spotlight active-track card, smoother drag-and-drop, and rounded rows.
- `tabletDesktopLayout` (*Desktop-style tablet layout*, default: `true`) — Two-pane layout with side-by-side Play Queue & Lyrics, a three-zone bottom dock, and volume slider on tablets and wide screens.

### 5. Song waveform seekbar
*(Enabled by default · Depends on: **M3 full player**)*

Replaces the player seekbar (overriding the squiggly line) with an animated audio waveform generated from the playing track, featuring smooth track transitions, scrub zoom, and optional real-time beat pulse.

- `waveformStyle` (*Waveform shape*, default: `0`) — `Mirrored Bars (Recommended)` (`0`), `Bottom Spectrum Bars` (`1`), or `Smooth Filled Wave` (`2`).
- `waveformBarDensity` (*Waveform detail*, default: `1`) — `Chunky (36 bars)` (`0`), `Balanced (56 bars, recommended)` (`1`), or `Fine (76 bars)` (`2`).
- `waveformLiveReactivity` (*Live beat pulse at playhead*, default: `true`).

### 6. Syllable-synced karaoke lyrics
*(Depends on: **M3 full player**)*

Upgrades full-screen lyrics with word-by-word karaoke sweep highlighting, gentle lift physics, depth-of-field blur on inactive lines, duet layout, and open community providers ([`lrc.red`](https://lrc.red), BetterLyrics, LyricsPlus, [LRCLIB](https://lrclib.net), KuGou KRC) with automatic fallback to TIDAL lyrics. Fetched lyrics are cached persistently on disk.

- `lyricsProgressiveBlur` (*Progressive blur on inactive lines*, default: `true`).
- `lyricsBlurStrength` (*Lyrics blur intensity*, default: `"balanced"`) — `Balanced (Recommended)` (`balanced`), `Subtle` (`subtle`), or `Strong` (`strong`).

### 7. Seamless track transitions (Crossfade · Legacy)
*(Also labeled **Crossfade (classic)**)*

Classic dual-player volume-curve Crossfade playback with configurable overlap (`0–12 s`), 4 audio fade curves, blend intensity (`0–100%`), optional gapless-album preservation, and an interactive full-screen **Crossfade** menu in Settings and the Now Playing menu. Automatically defers to **Smart DJ transitions (AutoMix)** when that patch is enabled.

- `crossfadeDefaultSeconds` (*Default crossfade duration*, default: `5`) — `Off` (`0`), `2`, `3`, `4`, `5`, `6`, `8`, `10`, or `12` seconds.
- `crossfadeDefaultCurve` (*Default transition curve*, default: `0`) — `Equal Power (Recommended)` (`0`), `Smooth S-Curve` (`1`), `Soft Dip` (`2`), or `DJ Blend` (`3`).
- `crossfadeDefaultStrength` (*Default blend intensity*, default: `50`) — `Gentle (25%)` (`25`), `Balanced (50%, recommended)` (`50`), `Strong (75%)` (`75`), or `Maximum (100%)` (`100`).
- `crossfadePreserveGaplessAlbums` (*Keep albums gapless by default*, default: `false`).

### 8. Smart DJ transitions (AutoMix)
*(Optional — disabled by default)*

Standalone dual-player DJ transition engine that upgrades transitions with real-time per-deck ExoPlayer PCM DSP (**Linkwitz-Riley EQ Bass-Swap**, sweeping resonant **HPF/LPF filters**, **Echo-Out delay tail**, and **soft-clip limiter**), silence/outro/intro trimming, dynamic blend durations, plus optional **Stage 2** (on-device BPM, beat-phase & Camelot Key analysis with ±6% pitch-preserving tempo-sync) and **Stage 3** (Mid/Side DSP vocal isolation or optional local AI HTDemucs stem-server HTTP endpoint with automatic DSP fallback).

- `smartDjMixStyle` (*Mix style*, default: `0`) — `Auto (Recommended)` (`0`), `Club Bass-Swap` (`1`), `Filter Sweep` (`2`), or `Echo-Out & Cut` (`3`).
- `smartDjBaseDuration` (*Base transition duration*, default: `8`) — `4`, `6`, `8`, `10`, or `12` seconds.
- `smartDjBassSwap` (*Stage 1 · EQ Bass-Swap & filter DSP*, default: `true`).
- `smartDjSilenceTrim` (*Stage 1 · Silence & outro/intro trimming*, default: `true`).
- `smartDjPreserveGaplessAlbums` (*Stage 1 · Keep albums gapless*, default: `true`).
- `smartDjBeatKeyEngine` (*Stage 2 (Optional) · BPM & Camelot Key analysis*, default: `false`).
- `smartDjTempoSync` (*Stage 2 (Optional) · Smooth Tempo-Sync (±6%)*, default: `false`).
- `smartDjStemIsolationMode` (*Stage 3 (Optional) · Vocal & stem blending*, default: `0`) — `Off (Default)` (`0`), `DSP Vocal Isolation (Zero Download)` (`1`), or `Local AI Stem Server (HTTP, DSP fallback)` (`2`).
- `smartDjLocalStemServerUrl` (*Stage 3 (Optional) · Local AI stem server URL*, default: `""`) — Optional `http://` or `https://` endpoint for windowed HTDemucs vocal/stem analysis.

### 9. M3 homepage
*(Depends on: **Material You dynamic theme**)*

Redesigns the Homepage with selectable **Expressive** (PixelPlayer-inspired) and **Clean M3** (Rhythm/Metrolist-inspired) presets, ambient top glow, greeting & tonal app bar pills, morphing Vibe chips, Hero Mix & Monet list cards, expressive Artist shapes, pull-to-refresh, and banner decluttering.

- `homeStylePreset` (*Homepage style preset*, default: `"expressive"`) — `Expressive (PixelPlayer-inspired, recommended)` (`expressive`) or `Clean M3 (Rhythm / Metrolist-inspired)` (`clean`).
- `homeHeaderStyle` (*Header & action bar style*, default: `"auto"`) — `Auto (follows preset, recommended)` (`auto`), `Time-of-day greeting + tonal icons` (`greeting`), `Original title + tonal icons` (`original`), or `Minimal (original title & icons)` (`minimal`).
- `homeAmbientGlow` (*Ambient top glow*, default: `"auto"`) — `Auto (follows preset, recommended)` (`auto`), `Monet top glow` (`monet`), `Subtle wash` (`subtle`), or `Off` (`off`).
- `homeArtistShape` (*Artist artwork shape*, default: `"auto"`) — `Auto (follows preset, recommended)` (`auto`), `Organic M3E pebble + ring` (`organic`), `Squircle + ring` (`squircle`), `Circle + Monet ring` (`circle_ring`), or `Plain circle` (`circle_plain`).
- `homeCoverRadiusStyle` (*Cover & shortcut corner shape*, default: `"expressive"`) — `Squircle (20dp, recommended)` (`expressive`), `Rounded (14dp)` (`rounded`), or `Subtle (8dp)` (`subtle`).
- `enableHomePullToRefresh` (*Homepage pull-to-refresh*, default: `true`).
- `hideHomeHeadlinersBanner` (*Hide Headliners upload banner*, default: `true`).
- `hideHomePromoModules` (*Hide promo modules*, default: `true`).
- `hideHomeMerchModules` (*Hide merch store modules*, default: `true`).

### 10. M3 playlist screen
*(Depends on: **Material You dynamic theme**)*

Redesigns Playlist pages with a full-bleed fading hero cover, cover-adaptive or Monet colors, pill Play/Shuffle controls, compact expressive action buttons (or full hide), scroll-morphing toolbar, and polished track rows.

- `playlistAccentMode` (*Playlist accent palette*, default: `"adaptive"`) — `Cover + Monet (Recommended)` (`adaptive`) or `System Monet` (`monet`).
- `playlistHeroCoverFade` (*Full-bleed fading hero cover*, default: `true`).
- `playlistTrackRowPolish` (*Expressive track rows*, default: `true`).
- `hidePlaylistActionButtons` (*Hide action buttons*, default: `false`) — Hides the secondary action bar (Favorite, Edit, Download, Credits, Privacy, Share).

### 11. M3 albums, artists & library
*(Depends on: **Material You dynamic theme**, **M3 playlist screen**)*

Extends M3 design (fading hero artwork, adaptive Monet colors, pill controls, and a Bento-style Collection tile grid) to Albums, Artists, My Tracks, and your Library. Liked Songs, Favorite Tracks, and Downloaded Tracks covers receive rounded corners like playlists.

- `expressiveAlbums` (*Expressive Album pages*, default: `true`).
- `expressiveArtists` (*Expressive Artist pages*, default: `true`).
- `expressiveMyTracks` (*Expressive My Tracks screen*, default: `true`).
- `expressiveCollection` (*Expressive Collection tile grid*, default: `true`).

### 12. M3 search & explore
*(Depends on: **Material You dynamic theme**)*

Redesigns Search & Explore with rounded Monet search bars, frosted sticky headers, expressive filter pills, and Monet-harmonized genre and browse cards.

- `searchBarPillStyle` (*Search bar shape*, default: `"pill"`) — `Pill (28dp, recommended)` (`pill`) or `Squircle (18dp)` (`squircle`).
- `expressiveSearchCards` (*Expressive Genre & Explore cards*, default: `true`).
- `expressiveSearchHeaderBlur` (*Frosted glass Search header*, default: `true`).

### 13. M3 bottom sheets & menus
*(Depends on: **Material You dynamic theme**)*

Redesigns all TIDAL bottom sheets (including Song & Playlist actions), grouped context menu cards with crisp vector icons, overflow menus, and dialogs with Material 3 Expressive styling. Sort & Show dialogs appear as anchored M3 Expressive dropdowns instead of centered popups.

- `sheetCornerStyle` (*Sheet & menu corner style*, default: `"expressive"`) — `Expressive (28dp Sheets / 22dp Menus, recommended)` (`expressive`), `Extra Rounded (32dp Sheets / 24dp Menus)` (`extra`), or `Subtle (20dp Sheets / 16dp Menus)` (`rounded`).
- `groupedContextMenuCards` (*Grouped context menu cards*, default: `true`).
- `expressivePopupMenus` (*Expressive overflow & dropdown menus*, default: `true`).
- `expressiveDialogs` (*M3 dialogs*, default: `true`).

### 14. M3 homescreen widgets
*(Depends on: **Material You dynamic theme**)*

Upgrades TIDAL's two built-in widgets into Material 3 Expressive scalable widgets (**`TIDAL · M3 Pill`** and **`TIDAL · M3 Expressive Card`**) and adds two new scalable Material You widgets to your launcher's widget picker (**`TIDAL · M3 Cover Art`** and **`TIDAL · M3 Split Pill`**) with rounded cover art, Monet / cover-adaptive colors, and Play/Pause/Next/Prev/Favorite controls.

- `widgetColorStyle` (*Widget color style*, default: `0`) — `Cover + Monet (Recommended)` (`0`), `System Monet` (`1`), or `Vibrant Monet` (`2`).
- `widgetCornerStyle` (*Widget corner geometry*, default: `0`) — `Expressive Pill (Recommended)` (`0`) or `Rounded (20dp)` (`1`).
- `widgetShowFavorite` (*Show Favorite heart button*, default: `true`) — Shown on wide and expanded widgets.

### 15. M3 navbar & mini-player
Replaces TIDAL's bottom bar and mini-player with a floating M3 split-pill navigation dock, detached circular Search button, and separate floating mini-player card with swipe gestures and progressive backdrop blur.

- `navbarColorStyle` (*Navbar & mini-player style*, default: `0`) — `Dark Tonal (Recommended)` (`0`), `Pastel Monet` (`1`), or `Vibrant Contrast` (`2`).
- `hideUploadTab` (*Keep 3 core tabs in dock*, default: `true`) — Shows Home, Explore, and Library in the dock while hiding Uploads.
- `miniPlayerSwipeToSkip` (*Mini-player swipe gestures*, default: `true`) — Horizontal swipe-to-skip and vertical pull-up to expand Now Playing.
- `navbarProgressiveBlur` (*Progressive dock blur*, default: `true`) — Multi-tier GPU progressive blur behind the floating dock and mini-player.

### Compact scrolling dock (Apple Music style)
*(Depends on: **M3 navbar & mini-player**)*

Moves the mini-player between the Menu and Search buttons when scrolling down, returning with a damped spring animation and subtle haptic feedback on scroll-up or Menu press.

- `compactDockHaptics` (*Haptic feedback on dock morph*, default: `true`) — Subtle haptic feedback when the mini-player docks or expands.
- `compactDockSensitivity` (*Scroll sensitivity*, default: `1`) — `Responsive` (`0`), `Balanced (Recommended)` (`1`), or `Calm` (`2`).

### 16. Track swipe gestures
Adds spring-back left and right swipe actions to track rows across playlists, albums, search, and your library. Swiped rows morph into rounded cards over full-row action slots.

- `swipeRightAction` (*Swipe right action*, default: `"Add to Queue"`) — `Add to Queue`, `Play Next`, `Toggle Favorite`, `Add to Playlist`, or `Disabled`.
- `swipeLeftAction` (*Swipe left action*, default: `"Toggle Favorite"`) — `Add to Queue`, `Play Next`, `Toggle Favorite`, `Add to Playlist`, or `Disabled`.
- `hapticFeedback` (*Haptic feedback*, default: `true`).
- `swipeThresholdDp` (*Swipe threshold (dp)*, default: `72`) — Horizontal drag distance required to trigger an action (`36–160`).

### 17. Jam session (Shared Queue)
*(Enabled by default · [Full setup & relay guide](JAM_SESSION.md))*

Adds Spotify-style **Jam Sessions** supporting both **zero-install Wi-Fi browser guests (Variant A)** and **App-to-App shared queues (Variant B)** over Wi-Fi auto-discovery or an optional `wss://` WebSocket relay. Active sessions stay alive in the background via a foreground service.

- `jamHostDisplayName` (*Default Jam display name*, default: `""`) — Shown to guests when hosting or joining; empty falls back to your phone model.
- `jamAllowGuestPlaybackControl` (*Allow guests to control playback*, default: `true`) — Lets guests play, pause, skip, and jump to tracks.
- `jamAllowGuestQueueEdit` (*Allow guests to edit any queue item*, default: `true`) — Lets guests remove and reorder tracks in the collective queue.
- `jamRouteSwipesToJam` (*Route track swipes to Jam (when guest)*, default: `true`) — While joined to another MaterialTidal Jam, queue swipe actions add tracks straight to the host's Jam queue.
- `jamRelayServerUrl` (*Internet relay URL (optional)*, default: `""`) — Optional `wss://` WebSocket relay URL for App-to-App Jams over the Internet or mobile data; empty uses local Wi-Fi only.

### 18. Last.fm & ListenBrainz scrobbling
*(Enabled by default)*

Built-in direct Last.fm and ListenBrainz scrobbling with Now Playing updates and a persistent offline queue (up to 500 tracks) — no external scrobbler app required. Connect accounts in **Settings → MaterialTidal → Scrobbling**; Last.fm credentials are exchanged once for a session key and the password is never stored. Supports custom/self-hosted ListenBrainz servers and manual queue sync.

- `scrobbleEnabled` (*Enable scrobbling*, default: `true`) — Tracks active playback and submits scrobbles to enabled accounts.
- `scrobbleNowPlaying` (*Send Now Playing updates*, default: `true`) — Updates your live Now Playing status when a track starts.
- `scrobbleThresholdPercent` (*Scrobble threshold*, default: `50`) — `50% (Standard, recommended)` (`50`), `75%` (`75`), or `90%` (`90`); capped at 4 minutes with a 30-second minimum track length.
- `listenBrainzServerUrl` (*ListenBrainz server URL*, default: `"https://api.listenbrainz.org"`) — Default ListenBrainz API endpoint; can be changed to a self-hosted instance in Settings.

### 19. Linn Majik DSM Wi-Fi playback
*(Optional — disabled by default)*

Discovers Linn DS/DSM OpenHome speakers on your local Wi-Fi in TIDAL's Devices sheet and streams Lossless or 24-bit/192 kHz Hi-Res FLAC audio with full transport, queue, hardware volume, and lockscreen controls.

- `linnAudioQuality` (*Preferred audio quality*, default: `0`) — `Hi-Res FLAC (up to 24-bit/192 kHz, recommended)` (`0`), `Lossless FLAC (16-bit/44.1 kHz)` (`1`), or `High (320 kbps AAC)` (`2`).
- `linnStreamMode` (*Stream delivery mode*, default: `0`) — `Local HTTP Proxy (Recommended)` (`0`) or `Direct Lossless + Hi-Res Proxy` (`1`).
- `linnAutoWakeAndSwitch` (*Auto-wake standby & switch input*, default: `true`).
- `linnManualDeviceIp` (*Manual Linn DSM IP (optional fallback)*, default: `""`).

### 20. Dynamic smart caching
Introduces memory-aware Stale-While-Revalidate (SWR) caching and RAM LRUs for Dynamic Pages, Playlists, Collection, and Search, instant root tab preservation, unified cover-palette caching, Coil image cache tuning, and persistent lyrics disk caching with automatic mutation invalidation and `ComponentCallbacks2` memory trimming.

- `cacheProfile` (*Cache profile*, default: `"balanced"`) — `Conservative (Low RAM footprint)` (`conservative`), `Balanced (Recommended)` (`balanced`), or `Aggressive (Maximum speed)` (`aggressive`); automatically scaled to your device memory class.
- `cachePagesAndPlaylists` (*Pages, Playlists & Search cache (SWR)*, default: `true`).
- `cacheTabPreservation` (*Keep root tabs alive*, default: `true`).
- `cacheCoverPalettes` (*Instant cover palette cache*, default: `true`).
- `cacheImageTuning` (*Coil image cache tuning*, default: `true`).
- `cacheLyricsDisk` (*Persistent lyrics disk cache*, default: `true`).

### 21. In-app patch settings
Adds a **`MaterialTidal`** menu inside TIDAL's main Settings screen so you can toggle and customize installed MaterialTidal patches live without re-patching. Includes **99 live options**, quick controls, organized sub-pages (**Theme & Monet**, **Navigation & Gestures**, **Audio & Playback**, **Jam Session**, **Scrobbling**, **Smart DJ**, **Typography**, **Performance & Caching**, **Developer & Privacy**), and per-page or full reset. Morphe Manager options act as the initial reset defaults.

### 22. Developer flags & telemetry blocker
Unlocks power-user TIDAL feature flags and blocks Datadog telemetry out of the box. Options can also be toggled live in **Settings → MaterialTidal → Developer & Privacy**, where the Debug Menu and log export can also be launched directly.

- `enableFloatAudioOutput` (*32-bit float audio output*, default: `true`) — Enables `android-player-float-output` for 32-bit floating-point audio output in TIDAL's player.
- `enableDebugMenu` (*Unlock Debug Menu*, default: `true`) — Enables `debug-menu` (`DebugMenuActivity`).
- `enableExportLogs` (*Export logs setting*, default: `true`) — Enables `export-logs` in TIDAL's settings.
- `blockDatadogTelemetry` (*Block Datadog telemetry*, default: `true`) — Disables `mobile-use-datadog` and short-circuits `DatadogInterceptor` / `TracingInterceptor` to reduce battery, data, and network overhead.
