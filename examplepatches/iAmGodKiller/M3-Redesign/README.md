# M3-Redesign
#### _This is built completely by AI, NO Human has ever wrote or read any line of code_

A standalone **Morphe** patch bundle for **YouTube Music**, **YouTube**, **Instagram**, and **Brave**, built for the [Morphe App](https://github.com/MorpheApp) ecosystem.

[![Add to Morphe Manager](https://img.shields.io/badge/Add%20to-Morphe%20Manager-1E88E5?style=for-the-badge)](https://morphe.software/add-source?github=iAmGodKiller/M3-Redesign)

---

![M3-Redesign-Navigation](M3-Redesign-Navigation.jpg)

## YouTube Music Highlights (`M3 Redesign addon`)

- **In-Place Native Miniplayer Redesign** — Restyles YouTube Music's native `@id/mini_player` directly instead of replacing it, preserving 120Hz `WatchWhileLayout` expand/collapse transitions, native horizontal track swiping, and native Now Playing / Up Next / Lyrics / Comments panels.
- **Material 3 Expressive Floating Navigation Bar** — Connected frosted-glass capsules (`Home` · `Miniplayer` · `Library`) with live hardware-accelerated backdrop blur (Android 12+), auto-hide on scroll, and optional tablet/landscape split layout.
- **Rotating 12-Lobed Wavy Search Button** — Customizable lobe depth, scale, opacity, inverted palette, and smooth continuous rotation.
- **Animated Wave Seekbar** — Custom animated sine-wave seekbar embedded inside the miniplayer, with native miniplayer progress bar residue cleanly suppressed (while leaving the fullscreen Now Playing seekbar untouched).
- **Dynamic Album Colour Palette & Now Playing Ambient Mode** — Extracts Material 3 tonal colours and a living, blurred multi-quadrant ambient glow directly from the song artwork behind Now Playing, alongside rounded miniplayer album art that scales automatically with navigation bar height.
- **Full-Width Expanded Lyrics & Up Next Header** — Automatically widens the top miniplayer bar when viewing Lyrics or Up Next inside Now Playing, then smoothly narrows back into the M3 capsule when minimized.
- **Last-Played Track Persistence** — Remembers your last played song & colour when YouTube Music starts idle, falling back to *"Ek Pal Ka Jeena"* by *Lucky Ali* when no prior track is stored (tap to resume playback).
- **Automatic Official Morphe Settings Harmony** — Enabling `M3 Redesign addon` backs up your existing official Morphe toggles, syncs and greys out conflicting official settings automatically, and restores them cleanly if you turn M3 Redesign back off.

---

## Compatibility & Recommended Targets

| Component | Recommended / Tested Version |
| --- | --- |
| **Morphe Manager** | `v2.10.2` (or newer) |
| **Official Morphe Patches** | `v2.5.0` (or newer) |
| **YouTube Music** (`com.google.android.apps.youtube.music`) | `v9.49.53` (patches target all compatible versions) |
| **YouTube** (`com.google.android.apps.youtube`) | `v21.49.127-secondary` (patches target all compatible versions) |
| **Instagram** (`com.instagram.android`) | Any modern version (`minSdk = 28`, standalone or alongside HushGram) |
| **Brave** (`com.brave.browser`) | Any modern version (`minSdk = 28`, standalone APK or split bundle) |

---

## Included Patches

### YouTube Music (`com.google.android.apps.youtube.music`)
- **`M3 Redesign addon`** *(stable — off by default after patching; enable in **Settings → Morphe → M3 Redesign addon**)*  
  Redesigns the miniplayer, navigation bar, and Now Playing screen into a customizable Material 3 Expressive layout with frosted-glass connected capsules, live backdrop blur, an animated wave seekbar, a rotating 12-lobed wavy search button, dynamic album colour palette, and Now Playing ambient glow.
- **`Transparent status bar`** *(stable — configurable in **Settings → Morphe → General → Transparent status bar**)*  
  Makes the status bar completely transparent with true edge-to-edge scrolling across YouTube Music (Home, Samples, Explore, Library, Playlists, Albums, Artists, Search, and Now Playing) with live toggles for Now Playing, landscape cutout handling, Search/chip bar protection, and top padding offset.
- **`Audio stream info`** *(stable — configurable in **Settings → Morphe → Player → Audio stream info**)*  
  Displays the currently playing audio stream's actual codec, bitrate, and sample rate (e.g. `Opus · 135 kbps · 48 kHz` or `AAC-LC · 129 kbps · 44.1 kHz`) below the song title/artist in Now Playing, with customizable fields, separator style, text size, opacity, and tap-to-copy stream details.
- **`Playlist like button`** *(stable — configurable in **Settings → Morphe → Player → Playlist like button**)*  
  Adds a quick Like / Unlike button directly on each track row inside playlists, albums, and queue lists with customizable placement, icon size, filled/outlined style, and haptic feedback.

### YouTube (`com.google.android.apps.youtube`)
- **`Remove top black bar`** *(tablets only — configurable in **Settings → Morphe → Fullscreen → Remove top black bar**)*  
  **Only for tablets.** Removes the black status-bar gap above YouTube videos in portrait full screen on tablets when hiding the status bar, with toggles for portrait-only mode, scrim collapse, and display cutout behaviour.
- **`Scroll away home toolbar`** *(stable — configurable in **Settings → Morphe → Navigation → Scroll away home toolbar**)*  
  Makes YouTube's top toolbar scroll away smoothly with the feed without getting stuck, with customizable scroll behaviour (`Scroll & enter always`, `Scroll only`, `Snap`), sub-page coverage, auto-expand on tab switch, and search/chip bar protection.
- **`Swap profile photo with Library icon`** *(stable — configurable in **Settings → Morphe → Navigation → Swap profile photo with Library icon**)*  
  Replaces the channel profile photo on the You tab in YouTube's navigation bar with a clean vector icon (`Person`, `Library`, or `Folder` — outlined unselected, solid filled selected) with sibling-size matching and avatar ring hiding.
- **`Glass navigation bar blur`** *(stable — merged directly inside **Settings → Morphe → Navigation → Glass navigation bar**)*  
  Adds an inline master toggle, adjustable blur strength slider, clean-edge shadow toggle, and reset action directly inside official Morphe's Glass navigation bar submenu.
- **`Transparent status bar (YouTube)`** *(stable — configurable in **Settings → Morphe → General → Transparent status bar**)*  
  Pre-layout Window/WindowInsets edge-to-edge transparent status bar across Home, Shorts, Subscriptions, You/Library, playlists, and sub-pages with live controls for Shorts, portrait player protection, status bar icons theme, scrim suppression, and extra top clearance.
- **`Tablet landscape watch layout`** *(not working properly — configurable in **Settings → Morphe → Player → Tablet landscape watch layout**)*  
  **Not working properly.** Intended to merge the channel row, subscribe/bell button, action buttons, and a Comment button into one horizontally scrollable row under the video title in tablet landscape mode, with customizable comments auto-open, unified column scroll, comment chip toggle, and row spacing.
- **`Sleep timer player button`** *(stable — configurable in **Settings → Morphe → Player → Sleep timer player button**)*  
  Adds a quick-access Sleep timer button directly onto YouTube's video player overlay (supporting Morphe Exploder UI, legacy player controls, and standalone stock YouTube) with separate fullscreen/inline visibility toggles and haptic feedback.
- **`Subscriptions tab search`** *(not working properly — configurable in **Settings → Morphe → Feed → Subscriptions tab search**)*  
  **Not working properly.** Intended to add a scoped Subscriptions search button beside YouTube's global Search icon on the Subscriptions tab to search strictly within subscribed channels and videos, with default filter (`Videos` / `Channels`), Shorts toggle, and max pagination depth.
- **`Unified menus`** *(stable — configurable in **Settings → Morphe → Player → Unified menus**)*  
  Unifies YouTube's watch action-bar three-dot menu (Save, Report, etc.), player overlay settings (Quality, Playback speed, Captions, Lock screen, etc.), and the nested 'More' submenu (Loop video, Ambient mode, Stable volume, Sleep timer) into one clean menu under the three-dot button, with customizable section placement, flattened More controls, and optional player gear unification or hiding in portrait.

### Instagram (`com.instagram.android`)
- **`Saved tab on tab bar`** *(not working — `minSdk = 28`, standalone or alongside [HushGram](https://github.com/SysAdminDoc/HushGram))*  
  **Currently not working.** Intended to add a customizable Saved bookmark tab and companion UI enhancements to Instagram:
  - **Native in-tab Saved & persistent real tab bar:** Opens Instagram's native Tabbed Saved screen (`All` / `Reels` / `Collections`) directly on the active tab via Instagram's own fragment navigator and tab-host root hook so Instagram's real bottom tab bar and HushGram's real Glass / Liquid Glass bar stay persistent inside Saved with zero fake bar and zero bottom black bar. Tapping Saved while already on Saved smoothly scrolls back to the top.
  - **Native HushGram `GlassTabBar` alignment & colour sync:** Non-destructively lays out tabs without mutating `tab_bar`'s child list, calibrates native tab widths and shifts directly to HushGram's `holder` / `circle` geometry so Liquid Glass split-Search stays centered in its floating circle and active highlight capsules match exact slot width, and syncs icon colours with `GlassTabBar.iconColorNow()` / `glassDrawn` and AccentTheme.
  - **Replace profile photo with vector icon:** Hides both your profile picture and its circular border ring on the Profile tab (preserving tiny notification dots) and draws a crisp vector person silhouette (outlined when unselected, filled when selected) matching the YouTube profile icon.
  - **Move Reels `@handle` + `Follow` button to the top:** Moves the creator's `@handle` row together with its same-row `Follow` / `Subscribe` button from the bottom of Reels all the way to the top of the screen while keeping avatar taps, handle taps, and Follow actions working natively.
  - **Configurable at patch time & live in-app:** Supports Morphe patch options for default enablement, tab position (`Before Profile`, `After Home`, `After Search`, `Middle`, `End`, `Start`), profile icon swap, and Reels handle on top — and all four controls can be changed live inside **HushGram Settings → Tab bar** or by **long-pressing the Saved tab button**.

### Brave (`com.brave.browser`)
- **`Hide status bar`** *(standalone — `minSdk = 28`, configurable via Morphe Manager patch options)*  
  Hides the Android status bar across Brave Browser on phones and tablets while keeping the navigation bar visible, drawing cleanly around display cutouts and reclaiming the top status-bar area so Brave's tab strip, toolbar, and web pages use the full screen height, and hides the minimal-ui top bar on Brave Home Screen shortcuts (web apps). Automatically re-hides after dialogs, focus changes, or exiting fullscreen video, while still allowing a swipe down from the top edge to temporarily reveal the status bar.

---

## Installation (Morphe Manager)

### Method 1 — One-Tap Add in Morphe Manager (Recommended)
1. On your Android device with **Morphe Manager** installed, tap this link to open it directly in Morphe Manager:  
   **[Add M3-Redesign to Morphe Manager](https://morphe.software/add-source?github=iAmGodKiller/M3-Redesign)**
2. Confirm adding the patch source when prompted (or add it manually in **Morphe Manager → Patch Sources → Add Source** by pasting `https://github.com/iAmGodKiller/M3-Redesign`).
3. Keep the official **Morphe** patches source enabled alongside **M3-Redesign** (and **HushGram** if patching Instagram with HushGram).
4. **For YouTube Music:** Select any combination of **M3 Redesign addon**, **Transparent status bar**, **Audio stream info**, and **Playlist like button** with your usual YouTube Music patches, patch YouTube Music, and configure each patch inside its Morphe Settings submenu (**M3 Redesign addon**, **General**, and **Player**).
5. **For YouTube:** Select any combination of **Remove top black bar** *(tablets only)*, **Scroll away home toolbar**, **Swap profile photo with Library icon**, **Glass navigation bar blur**, **Transparent status bar (YouTube)**, **Tablet landscape watch layout** *(not working properly)*, **Sleep timer player button**, **Subscriptions tab search** *(not working properly)*, and **Unified menus** alongside your usual YouTube patches and configure each patch inside its Morphe Settings submenu (**General**, **Navigation**, **Fullscreen**, **Player**, and **Feed**).
6. **For Instagram:** Select **Saved tab on tab bar** *(currently not working)* (optionally configuring its default options) alongside your HushGram patches and patch Instagram. You can adjust all toggles and tab placement live inside **HushGram Settings → Tab bar** or by long-pressing the Saved button.
7. **For Brave:** Select **Hide status bar** (and optionally customize its display cutout, top-space reclaim, Custom Tabs, and Settings options in Morphe Manager) and patch Brave Browser (`com.brave.browser`).

### Method 2 — Manual `.mpp` File
1. Download the latest `M3-Redesign-v*.mpp` from the **[Releases](https://github.com/iAmGodKiller/M3-Redesign/releases)** page.
2. In **Morphe Manager**, add the downloaded `.mpp` file alongside your other patch sources and patch YouTube Music, YouTube, Instagram, or Brave.

---

## Official Morphe Patch Harmony (YouTube Music)

| Official Morphe Setting | Behaviour while M3 Redesign is ON |
| --- | --- |
| Miniplayer Previous / Next buttons | Automatically disabled & greyed out (restored if M3 is turned off) |
| Change Miniplayer Color | Synced automatically with M3's *Automatic album colour palette* toggle & greyed out |
| Glass Navigation Bar & Nav Bar Colour / Hide toggles | Automatically disabled & greyed out to prevent visual conflicts |
| Miniplayer Lyrics | **Fully compatible** — real track identity is preserved so lyric updates never reset the wave seekbar |
| Forced Miniplayer & Swipe-to-Dismiss | **Fully compatible** |

---

## Customization

### YouTube Music (`Settings → Morphe`)
- **`M3 Redesign addon`**: Master toggle (off by default), album art & animated wave seekbar, dynamic album colour palette & Now Playing ambient mode, Library FAB swaps, rotating wavy search button (size, lobes, speed, opacity, blur), navbar height/width/opacity/blur/auto-hide, tablet split, and reset.
- **`General → Transparent status bar`**: Master toggle, apply on Now Playing, respect landscape cutout, preserve Search/chip bar, and extra top clearance.
- **`Player → Audio stream info`**: Master toggle, show codec / bitrate / sample rate / channel count, separator style, font size, opacity, and tap-to-copy.
- **`Player → Playlist like button`**: Master toggle, placement (`Before menu` / `After menu`), icon size, filled style, and haptic feedback.

### YouTube (`Settings → Morphe`)
- **`General → Transparent status bar`**: Master toggle, apply on Shorts, protect portrait player, status bar icons theme, force-hide scrims, and extra top clearance.
- **`Navigation → Glass navigation bar`** *(merged inline with official Morphe controls)*: Master blur override toggle, blur strength slider, remove edge shadow toggle, and reset.
- **`Navigation → Scroll away home toolbar`**: Master toggle, scroll mode, apply on sub-pages, expand on tab switch, and protect search/chip bar.
- **`Navigation → Swap profile photo with Library icon`**: Master toggle, vector icon style (`Person` / `Library` / `Folder`), match sibling icon size, and hide avatar ring.
- **`Fullscreen → Remove top black bar`** *(tablets only)*: Master toggle, portrait-only guard, collapse status bar scrim, and display cutout mode.
- **`Player → Tablet landscape watch layout`** *(not working properly)*: Master toggle, keep comments open, unified column scroll, show comment chip, and action row spacing.
- **`Player → Sleep timer player button`**: Master toggle, show in fullscreen player, show in inline portrait player, and haptic feedback.
- **`Player → Unified menus`**: Master toggle, include player settings, flatten 'More' submenu, section placement in three-dot menu, unify player settings gear, hide player gear in portrait, and reset.
- **`Feed → Subscriptions tab search`** *(not working properly)*: Master toggle, default results tab (`Videos` / `Channels`), include Shorts, and max pages to index.

### Instagram (`HushGram Settings → Tab bar` or long-press Saved tab — *currently not working*)
- **Show Saved tab on tab bar**: Enable or hide the Saved bookmark tab live
- **Saved tab position**: `Before Profile` (default), `After Home`, `After Search`, `Middle`, `End (after Profile)`, or `Start (before Home)`
- **Replace profile photo with icon**: Swap your profile photo + circular ring with the vector profile silhouette
- **Move Reels handle to top**: Move the Reels creator `@handle` and `Follow` button together to the top of the screen

### Brave (Morphe Manager patch options)
- **Hide status bar**: Enable or disable status bar hiding at patch time
- **Display cutout mode**: `Always extend into cutout (Recommended)` (default, covers tablet landscape long edges), `Short edges only`, or `Keep system cutout behavior`
- **Reclaim top status bar space**: Strip top status-bar, cutout, and tablet caption insets from Chromium's Edge-to-Edge layout and root containers
- **Hide top bar on shortcuts**: Hide the title/URL/Shields top bar on Brave Home Screen shortcuts by forcing true standalone mode
- **Hide in Custom Tabs**: Also hide the status bar inside Brave Custom Tabs
- **Hide in Brave Settings**: Also hide the status bar inside Brave Settings screens

---

## Building From Source

### Option A — GitHub Actions (Recommended)
1. **Stable release** (all stable YouTube Music, YouTube, and Instagram patches): push a stable tag (e.g. `v3.1.0`) or go to **Actions** → **Build & Release M3-Redesign** → **Run workflow** with `prerelease` unchecked. Updates `patches-bundle.json` on `main`.
2. **Pre-release** (adds any optional experimental patches placed under `prerelease/`): push a pre-release tag (e.g. `v3.1.0-dev.1`) or run the workflow with `prerelease` checked. Publishes a GitHub Pre-release and updates `patches-bundle.json` on the `dev` branch for Morphe Manager's pre-release toggle.

### Option B — Local Build (Linux / macOS)
Requirements: **JDK 21**, **Android SDK** (`ANDROID_HOME` set), **Git**, and **Python 3**.

```bash
chmod +x scripts/build-local.sh
# Stable bundle (YouTube Music, YouTube, and Instagram stable patches):
./scripts/build-local.sh
# Pre-release bundle (includes prerelease/ patches):
INCLUDE_PRERELEASE=true ./scripts/build-local.sh
```

The standalone bundle and patch list will be generated in `dist/`:
- `dist/M3-Redesign-v*.mpp`
- `dist/patches-list.json`

---

## Repository Structure

```text
M3-Redesign/
├── .github/workflows/build-and-release.yml   # Automated CI build & GitHub Release / Pre-release workflow
├── build-config/                             # Standalone Gradle & ProGuard overlays (package-level .mpe packaging)
├── patch/                                    # YouTube Music Kotlin Morphe patches (MusicCompatibility, Fingerprints, M3NavigationPatch, TransparentStatusBarPatch, AudioStreamInfoPatch)
├── extension/                                # YouTube Music Java extension modules
│   ├── M3NavigationFilter.java               # Core M3 miniplayer, navbar & lifecycle coordinator
│   ├── M3NavigationPreference.java           # Settings screen & official Morphe harmony controller
│   ├── M3NavigationViews.java                # Custom M3 views (wavy search button, wave seekbar, frosted pills)
│   ├── M3NowPlayingAmbientController.java    # Now Playing album-art ambient glow controller
│   ├── M3AlbumArtCropHelper.java             # Album artwork extraction & rounded crop helper
│   ├── TransparentStatusBarFilter.java       # True edge-to-edge transparent status bar engine
│   └── AudioStreamInfoFilter.java            # Live active-stream codec/bitrate/sample-rate inspector
├── youtube/
│   ├── patch/                                # Modular YouTube Kotlin patches (YouTubeShared, YouTubeFullscreenPatch, YouTubeNavigationPatches, YouTubeTabletWatchPatch, YouTubeSleepTimerPatch, YouTubeSubscriptionsSearchPatch, YouTubeUnifiedMenusPatch)
│   └── extension/                            # Modular YouTube Java extensions (YouTubeFullscreenFilter, YouTubeTransparentStatusBarHelper, YouTubeScrollToolbarHelper, YouTubeLibraryIconHelper, YouTubeGlassBlurHelper, YouTubeGlassBlurPreference, YouTubeTabletWatchLayout, YouTubeTabletWatchViews, YouTubeSleepTimerHelper, YouTubeSubscriptionsSearch*, YouTubeUnifiedMenusHelper)
├── instagram/
│   ├── patch/                                # Instagram Kotlin patch (InstagramSavedTabPatch)
│   └── extension/                            # Modular Instagram Java extensions (InstagramSavedTabFilter, InstagramTabIcons, InstagramGlassGeometry, InstagramReelsTopHandle, InstagramSavedTabSettings)
├── brave/
│   ├── patch/                                # Brave Kotlin patch (BraveHideStatusBarPatch)
│   └── extension/                            # Brave Java extension (BraveHideStatusBarHelper)
├── prerelease/                               # Optional experimental patches & extensions for dev pre-release builds
├── scripts/
│   ├── build-local.sh                        # One-command local build script (stable & pre-release)
│   └── audit-mpp.py                          # Bundle manifest & metadata privacy checker
├── patches-bundle.json                       # Remote patch source manifest for Morphe Manager
├── patches-list.json                         # Generated patch catalog
├── LICENSE
└── README.md
```

---

## License & Credits

- Licensed under **GPL-3.0-only** — see [`LICENSE`](LICENSE).
- Built for the [Morphe](https://github.com/MorpheApp/morphe-patches) ecosystem.
