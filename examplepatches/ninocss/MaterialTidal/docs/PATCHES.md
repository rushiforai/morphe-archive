# MaterialTidal Patches & Options

[← Back to README](../README.md)

All patch options configured in **Morphe Manager** serve as your initial reset defaults and can also be tweaked live inside **Settings → MaterialTidal** when **In-app patch settings** is enabled.

## Quick Overview

| # | Patch | Default | Depends On |
| :-: | :--- | :---: | :--- |
| 1 | [Material You dynamic theme](#1-material-you-dynamic-theme) | On | — |
| 2 | [System Light & Dark theme](#2-system-light--dark-theme) | On | Material You dynamic theme |
| 3 | [In-app patch settings](#3-in-app-patch-settings) | On | — |
| 4 | [M3 navbar & mini-player](#4-m3-navbar--mini-player) | On | — |
| 5 | [M3 full player](#5-m3-full-player) | On | — |
| 6 | [Song waveform seekbar](#6-song-waveform-seekbar) | Off | M3 full player |
| 7 | [Syllable-synced karaoke lyrics](#7-syllable-synced-karaoke-lyrics) | On | M3 full player |
| 8 | [Seamless track transitions (Crossfade)](#8-seamless-track-transitions-crossfade) | On | — |
| 9 | [Track swipe gestures](#9-track-swipe-gestures) | On | — |
| 10 | [M3 homepage](#10-m3-homepage) | On | Material You dynamic theme |
| 11 | [M3 playlist screen](#11-m3-playlist-screen) | On | Material You dynamic theme |
| 12 | [M3 albums, artists & library](#12-m3-albums-artists--library) | On | Material You, M3 playlist screen |
| 13 | [M3 search](#13-m3-search) | On | Material You dynamic theme |
| 14 | [M3 bottom sheets & menus](#14-m3-bottom-sheets--menus) | On | Material You dynamic theme |
| 15 | [M3 homescreen widgets](#15-m3-homescreen-widgets) | On | Material You dynamic theme |
| 16 | [Linn Majik DSM Wi-Fi playback](#16-linn-majik-dsm-wi-fi-playback) | Off | — |
| 17 | [Dynamic smart caching](#17-dynamic-smart-caching) | On | — |

---

### 1. Material You dynamic theme
Applies your Android wallpaper's Material You Monet colors, rounder M3 shapes, and smooth frosted-glass blur across TIDAL's surfaces, accents, and cards.

- `amoledPureBlack` (*AMOLED pure black background*, default: `false`) — Uses `#000000` in Dark Mode while keeping dynamic Monet accents and cards.
- `monetPaletteStyle` (*Monet palette intensity*, default: `"expressive"`) — `Expressive (Rich Tonal, recommended)` (`expressive`), `Vibrant (High Chroma)` (`vibrant`), or `Subtle (Classic Material You)` (`subtle`).
- `expressiveShapes` (*M3 rounded shapes*, default: `true`) — Upgrades buttons, cards, and containers to rounder M3 squircle and pill geometry.
- `expressiveGlassBlur` (*Expressive frosted-glass blur*, default: `true`) — Smooth hardware-accelerated blur across hero fades, toolbars, floating bars, menus, and sheets.
- `blurIntensity` (*Blur intensity*, default: `"balanced"`) — `Balanced (Recommended)` (`balanced`), `Subtle` (`subtle`), or `Strong frosted glass` (`rich`).

### 2. System Light & Dark theme
*(Depends on: **Material You dynamic theme**)*

Adds a Material You Light Mode and automatically switches TIDAL between Light and Dark themes following your Android system setting (or locks to Light or Dark), adapting surfaces, icons, text contrast, dialogs, and system bars.

- `themeMode` (*App theme mode*, default: `"system"`) — `Follow System (Recommended)` (`system`), `Light Mode` (`light`), or `Dark Mode` (`dark`).

### 3. In-app patch settings
Adds a **`MaterialTidal`** menu inside TIDAL's main Settings screen so you can toggle and customize installed MaterialTidal patches live without re-patching, with quick controls, organized sub-pages, and per-page or full reset.

### 4. M3 navbar & mini-player
Replaces TIDAL's bottom bar and mini-player with a floating M3 split-pill navigation dock, detached circular Search button, and separate floating mini-player card with swipe gestures and progressive backdrop blur.

- `navbarColorStyle` (*Navbar & mini-player style*, default: `0`) — `Dark Tonal (Recommended)` (`0`), `Pastel Monet` (`1`), or `Vibrant Contrast` (`2`).
- `hideUploadTab` (*Keep 3 core tabs in dock*, default: `true`) — Shows Home, Explore, and Library in the dock while hiding Uploads.
- `miniPlayerSwipeToSkip` (*Mini-player swipe gestures*, default: `true`) — Horizontal swipe-to-skip and vertical pull-up to expand Now Playing.
- `navbarProgressiveBlur` (*Progressive dock blur*, default: `true`) — Multi-tier GPU progressive blur behind the floating dock and mini-player.

### 5. M3 full player
Redesigns the Now Playing screen with a blurred cover-art backdrop, adaptive Monet colors, animated squiggly seekbar, expressive transport controls, responsive tablet two-pane layout (`>= 600dp`), full-screen lyrics, and a refreshed Play Queue.

- `playerColorStyle` (*Player backdrop style*, default: `0`) — `Cover Pastel & Blur (Recommended)` (`0`), `Dark Tonal Blur` (`1`), or `Heavy Cover Blur` (`2`).
- `playerCoverSwipeToSkip` (*Swipe cover art to skip tracks*, default: `true`).
- `playerSquigglySeekbar` (*Squiggly sine-wave seekbar*, default: `true`).
- `expressivePlayQueue` (*Expressive Play Queue*, default: `true`).
- `tabletDesktopLayout` (*Desktop-style tablet layout*, default: `true`).

### 6. Song waveform seekbar
*(Optional — disabled by default · Depends on: **M3 full player**)*

Replaces the player seekbar (overriding the squiggly line) with an animated audio waveform generated from the playing track, featuring smooth track transitions, scrub zoom, and optional real-time beat pulse.

- `waveformStyle` (*Waveform shape*, default: `0`) — `Mirrored Bars (Recommended)` (`0`), `Bottom Spectrum Bars` (`1`), or `Smooth Filled Wave` (`2`).
- `waveformBarDensity` (*Waveform detail*, default: `1`) — `Chunky (36 bars)` (`0`), `Balanced (56 bars, recommended)` (`1`), or `Fine (76 bars)` (`2`).
- `waveformLiveReactivity` (*Live beat pulse at playhead*, default: `true`).

### 7. Syllable-synced karaoke lyrics
*(Depends on: **M3 full player**)*

Upgrades full-screen lyrics with word-by-word karaoke sweep highlighting, gentle lift physics, depth-of-field blur on inactive lines, duet layout, and open community providers ([`lrc.red`](https://lrc.red), BetterLyrics, LyricsPlus, [LRCLIB](https://lrclib.net), KuGou KRC) with automatic fallback to TIDAL lyrics.

- `lyricsProgressiveBlur` (*Progressive blur on inactive lines*, default: `true`).
- `lyricsBlurStrength` (*Lyrics blur intensity*, default: `"balanced"`) — `Balanced (Recommended)` (`balanced`), `Subtle` (`subtle`), or `Strong` (`strong`).

### 8. Seamless track transitions (Crossfade)
Unlocks dual-player Crossfade playback with configurable overlap (`0–12 s`), 4 audio fade curves, blend intensity (`0–100%`), optional gapless-album preservation, and an interactive full-screen **Crossfade** menu in Settings and the Now Playing menu.

- `crossfadeDefaultSeconds` (*Default crossfade duration*, default: `5`) — `0` (`Off`), `2`, `3`, `4`, `5`, `6`, `8`, `10`, or `12` seconds.
- `crossfadeDefaultCurve` (*Default transition curve*, default: `0`) — `Equal Power (Recommended)` (`0`), `Smooth S-Curve` (`1`), `Soft Dip` (`2`), or `DJ Blend` (`3`).
- `crossfadeDefaultStrength` (*Default blend intensity*, default: `50`) — `Gentle (25%)` (`25`), `Balanced (50%, recommended)` (`50`), `Strong (75%)` (`75`), or `Maximum (100%)` (`100`).
- `crossfadePreserveGaplessAlbums` (*Keep albums gapless by default*, default: `false`).

### 9. Track swipe gestures
Adds spring-back left and right swipe actions to track rows across playlists, albums, search, and your library.

- `swipeRightAction` (*Swipe right action*, default: `"Add to Queue"`) — `Add to Queue`, `Play Next`, `Toggle Favorite`, `Add to Playlist`, or `Disabled`.
- `swipeLeftAction` (*Swipe left action*, default: `"Toggle Favorite"`) — `Add to Queue`, `Play Next`, `Toggle Favorite`, `Add to Playlist`, or `Disabled`.
- `hapticFeedback` (*Haptic feedback*, default: `true`).
- `swipeThresholdDp` (*Swipe threshold (dp)*, default: `72`).

### 10. M3 homepage
*(Depends on: **Material You dynamic theme**)*

Redesigns the Homepage with rounded M3 shortcut and carousel cards, Monet-styled Vibe chips and top bar, pull-to-refresh support, and optional removal of promotional banners.

- `homeCoverRadiusStyle` (*Cover & shortcut corner shape*, default: `"expressive"`) — `Squircle (20dp, recommended)` (`expressive`), `Rounded (14dp)` (`rounded`), or `Subtle (8dp)` (`subtle`).
- `enableHomePullToRefresh` (*Homepage pull-to-refresh*, default: `true`).
- `hideHomeHeadlinersBanner` (*Hide Headliners upload banner*, default: `true`).
- `hideHomePromoModules` (*Hide promo modules*, default: `true`).
- `hideHomeMerchModules` (*Hide merch store modules*, default: `true`).

### 11. M3 playlist screen
*(Depends on: **Material You dynamic theme**)*

Redesigns Playlist pages with a full-bleed fading hero cover, cover-adaptive or Monet colors, pill Play/Shuffle controls, compact expressive action buttons (or full hide), scroll-morphing toolbar, and polished track rows.

- `playlistAccentMode` (*Playlist accent palette*, default: `"adaptive"`) — `Cover + Monet (Recommended)` (`adaptive`) or `System Monet` (`monet`).
- `playlistHeroCoverFade` (*Full-bleed fading hero cover*, default: `true`).
- `playlistTrackRowPolish` (*Expressive track rows*, default: `true`).
- `hidePlaylistActionButtons` (*Hide playlist action buttons*, default: `false`).

### 12. M3 albums, artists & library
*(Depends on: **Material You dynamic theme**, **M3 playlist screen**)*

Extends M3 design (fading hero artwork, adaptive Monet colors, pill controls, and a Bento-style Collection tile grid) to Albums, Artists, My Tracks, and your Library.

- `expressiveAlbums` (*Expressive Album pages*, default: `true`).
- `expressiveArtists` (*Expressive Artist pages*, default: `true`).
- `expressiveMyTracks` (*Expressive My Tracks screen*, default: `true`).
- `expressiveCollection` (*Expressive Collection tile grid*, default: `true`).

### 13. M3 search
*(Depends on: **Material You dynamic theme**)*

Redesigns Search & Explore with rounded Monet search bars, frosted sticky headers, expressive filter pills, and Monet-harmonized genre and browse cards.

- `searchBarPillStyle` (*Search bar shape*, default: `"pill"`) — `Pill (28dp, recommended)` (`pill`) or `Squircle (18dp)` (`squircle`).
- `expressiveSearchCards` (*Expressive Genre & Explore cards*, default: `true`).
- `expressiveSearchHeaderBlur` (*Frosted glass Search header*, default: `true`).

### 14. M3 bottom sheets & menus
*(Depends on: **Material You dynamic theme**)*

Redesigns Song & Playlist action menus as clean tap-anchored M3 popups with crisp vector icons, alongside rounded bottom sheets, grouped menu cards, overflow menus, and M3 dialogs.

- `sheetCornerStyle` (*Sheet & menu corner style*, default: `"expressive"`) — `Expressive (28dp Sheets / 22dp Menus, recommended)` (`expressive`), `Extra Rounded (32dp Sheets / 24dp Menus)` (`extra`), or `Subtle (20dp Sheets / 16dp Menus)` (`rounded`).
- `groupedContextMenuCards` (*Grouped context menu cards*, default: `true`).
- `expressivePopupMenus` (*Expressive overflow & dropdown menus*, default: `true`).
- `expressiveDialogs` (*M3 dialogs*, default: `true`).

### 15. M3 homescreen widgets
*(Depends on: **Material You dynamic theme**)*

Upgrades TIDAL's two built-in widgets into Material 3 Expressive scalable widgets (**`TIDAL · M3 Pill`** and **`TIDAL · M3 Expressive Card`**) and adds two new scalable Material You widgets to your launcher's widget picker (**`TIDAL · M3 Cover Art`** and **`TIDAL · M3 Split Pill`**) with rounded cover art, Monet / cover-adaptive colors, and Play/Pause/Next/Prev/Favorite controls.

- `widgetColorStyle` (*Widget color style*, default: `0`) — `Cover + Monet (Recommended)` (`0`), `System Monet` (`1`), or `Vibrant Monet` (`2`).
- `widgetCornerStyle` (*Widget corner geometry*, default: `0`) — `Expressive Pill (Recommended)` (`0`) or `Rounded (20dp)` (`1`).
- `widgetShowFavorite` (*Show Favorite heart button*, default: `true`).

### 16. Linn Majik DSM Wi-Fi playback
*(Optional — disabled by default)*

Discovers Linn DS/DSM OpenHome speakers on your local Wi-Fi in TIDAL's Devices sheet and streams Lossless or 24-bit/192 kHz Hi-Res FLAC audio with full transport, queue, hardware volume, and lockscreen controls.

- `linnAudioQuality` (*Preferred audio quality*, default: `0`) — `Hi-Res FLAC (up to 24-bit/192 kHz, recommended)` (`0`), `Lossless FLAC (16-bit/44.1 kHz)` (`1`), or `High (320 kbps AAC)` (`2`).
- `linnStreamMode` (*Stream delivery mode*, default: `0`) — `Local HTTP Proxy (Recommended)` (`0`) or `Direct Lossless + Hi-Res Proxy` (`1`).
- `linnAutoWakeAndSwitch` (*Auto-wake standby & switch input*, default: `true`).
- `linnManualDeviceIp` (*Manual Linn DSM IP (optional fallback)*, default: `""`).

### 17. Dynamic smart caching
Introduces memory-aware Stale-While-Revalidate (SWR) caching and RAM LRUs for Dynamic Pages, Playlists, Collection, and Search, instant root tab preservation, unified cover-palette caching, Coil image cache tuning, and persistent lyrics disk caching with automatic mutation invalidation and `ComponentCallbacks2` memory trimming.

- `cacheProfile` (*Cache profile*, default: `"balanced"`) — `Conservative (Low RAM footprint)` (`conservative`), `Balanced (Recommended)` (`balanced`), or `Aggressive (Maximum speed)` (`aggressive`).
- `cachePagesAndPlaylists` (*Pages, Playlists & Search cache (SWR)*, default: `true`).
- `cacheTabPreservation` (*Keep root tabs alive*, default: `true`).
- `cacheCoverPalettes` (*Instant cover palette cache*, default: `true`).
- `cacheImageTuning` (*Coil image cache tuning*, default: `true`).
- `cacheLyricsDisk` (*Persistent lyrics disk cache*, default: `true`).
