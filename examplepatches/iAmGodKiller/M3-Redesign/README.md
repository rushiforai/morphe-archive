# M3-Redesign
_this is built completely by AI, no human has ever typed or read any line of code_

A standalone **Morphe** patch bundle for **YouTube Music**, **YouTube**, and **Instagram**, built for the [Morphe](https://github.com/MorpheApp/morphe-patches) patcher ecosystem (and designed to work cleanly alongside [HushGram](https://github.com/SysAdminDoc/HushGram) on Instagram).

[![Add to Morphe Manager](https://img.shields.io/badge/Add%20to-Morphe%20Manager-1E88E5?style=for-the-badge)](https://morphe.software/add-source?github=iAmGodKiller/M3-Redesign)

**Direct Morphe Manager link:** [https://morphe.software/add-source?github=iAmGodKiller/M3-Redesign](https://morphe.software/add-source?github=iAmGodKiller/M3-Redesign)

**Author:** `iAmGodKiller`

---

## Compatibility & Recommended Targets

| Component | Recommended / Tested Version |
| --- | --- |
| **Morphe Manager** | `v2.10.2` (or newer) |
| **Official Morphe Patches** | `v2.5.0` (or newer) |
| **YouTube Music** (`com.google.android.apps.youtube.music`) | `v9.35.54` (patches target all compatible versions) |
| **YouTube** (`com.google.android.apps.youtube`) | `v21.35.448` (patches target all compatible versions) |
| **Instagram** (`com.instagram.android`) | Any modern version (`minSdk = 28`, standalone or alongside HushGram) |

---

## Included Patches

### YouTube Music (`com.google.android.apps.youtube.music`)
- **`M3 Redesign addon`** *(stable — off by default after patching; enable in **Settings → Morphe → M3 Redesign addon**)*  
  Redesigns the miniplayer, navigation bar, and Now Playing screen into a customizable Material 3 Expressive layout with frosted-glass connected capsules, live backdrop blur, an animated wave seekbar, a rotating 12-lobed wavy search button, dynamic album colour palette, and Now Playing ambient glow.
- **`Transparent status bar`** *(stable)*  
  Makes the status bar completely transparent with true edge-to-edge scrolling across YouTube Music (Home, Samples, Explore, Library, Playlists, Albums, Artists, Search, and Now Playing) while preserving native Now Playing top controls, landscape display cutouts, Search/chip surfaces, and Settings toolbars.
- **`Audio stream info`** *(stable)*  
  Displays the currently playing audio stream's actual codec, bitrate, and sample rate (e.g. `Opus · 135 kbps · 48 kHz` or `AAC-LC · 129 kbps · 44.1 kHz`) as a subtle line below the song title/artist in the Now Playing screen, read directly from the active playback stream rather than the chosen quality preference.

### YouTube (`com.google.android.apps.youtube`)
- **`Remove top black bar`** *(stable)*  
  Removes the black status-bar gap above YouTube videos in portrait full screen (especially on tablets) when hiding the status bar, allowing true edge-to-edge playback.
- **`Scroll away home toolbar`** *(stable)*  
  Makes YouTube's top toolbar act like the top of the page everywhere across the app (Home, Subscriptions, You/Library, Channels, and sub-pages) so it scrolls away cleanly with the feed instead of staying persistent or popping back mid-page.
- **`Swap profile photo with Library icon`** *(stable)*  
  Replaces the channel profile photo on the You tab in YouTube's navigation bar with a clean vector person icon (outlined when unselected, solid filled when selected) matched in size and stroke weight to the other tab icons and adapting automatically to dark and light themes.
- **`Glass navigation bar blur`** *(stable)*  
  Adds an adjustable blur strength slider and clean-edge toggle inside Morphe Navigation settings to customize or disable the blur of YouTube's glass navigation bar.
- **`Transparent status bar (YouTube)`** *(stable)*  
  Makes the status bar completely transparent with true edge-to-edge scrolling across all YouTube tabs (Home, Shorts, Subscriptions, You/Library, playlists, and sub-pages) while keeping the status bar clock and icons visible.
- **`Tablet landscape watch layout`** *(stable)*  
  In tablet landscape mode only, merges the channel row, subscribe/bell button, action buttons, and a new Comment button into one horizontally scrollable row under the video title, keeps comments open by default below it, and scrolls the entire column from title to comments together.

### Instagram (`com.instagram.android`)
- **`Saved tab on tab bar`** *(stable — `minSdk = 28`, works standalone or alongside [HushGram](https://github.com/SysAdminDoc/HushGram))*  
  Adds a customizable Saved bookmark tab and companion UI enhancements to Instagram:
  - **Native in-tab Saved & persistent real tab bar:** Opens Instagram's native Tabbed Saved screen (`All` / `Reels` / `Collections`) directly on the active tab via Instagram's own fragment navigator and tab-host root hook so Instagram's real bottom tab bar and HushGram's real Glass / Liquid Glass bar stay persistent inside Saved with zero fake bar and zero bottom black bar. Tapping Saved while already on Saved smoothly scrolls back to the top.
  - **Native HushGram `GlassTabBar` alignment & colour sync:** Non-destructively lays out tabs without mutating `tab_bar`'s child list, calibrates native tab widths and shifts directly to HushGram's `holder` / `circle` geometry so Liquid Glass split-Search stays centered in its floating circle and active highlight capsules match exact slot width, and syncs icon colours with `GlassTabBar.iconColorNow()` / `glassDrawn` and AccentTheme.
  - **Replace profile photo with vector icon:** Hides both your profile picture and its circular border ring on the Profile tab (preserving tiny notification dots) and draws a crisp vector person silhouette (outlined when unselected, filled when selected) matching the YouTube profile icon.
  - **Move Reels `@handle` + `Follow` button to the top:** Moves the creator's `@handle` row together with its same-row `Follow` / `Subscribe` button from the bottom of Reels all the way to the top of the screen while keeping avatar taps, handle taps, and Follow actions working natively.
  - **Configurable at patch time & live in-app:** Supports Morphe patch options for default enablement, tab position (`Before Profile`, `After Home`, `After Search`, `Middle`, `End`, `Start`), profile icon swap, and Reels handle on top — and all four controls can be changed live inside **HushGram Settings → Tab bar** or by **long-pressing the Saved tab button**.

---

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

## Installation (Morphe Manager)

### Method 1 — One-Tap Add in Morphe Manager (Recommended)
1. On your Android device with **Morphe Manager** installed, tap this link to open it directly in Morphe Manager:  
   **[Add M3-Redesign to Morphe Manager](https://morphe.software/add-source?github=iAmGodKiller/M3-Redesign)**
2. Confirm adding the patch source when prompted (or add it manually in **Morphe Manager → Patch Sources → Add Source** by pasting `https://github.com/iAmGodKiller/M3-Redesign`).
3. Keep the official **Morphe** patches source enabled alongside **M3-Redesign** (and **HushGram** if patching Instagram with HushGram).
4. **For YouTube Music:** Select any combination of **M3 Redesign addon**, **Transparent status bar**, and **Audio stream info** with your usual YouTube Music patches, patch YouTube Music, then open **Settings → Morphe → M3 Redesign addon** to enable and customize M3 Redesign.
5. **For YouTube:** Select any combination of **Remove top black bar**, **Scroll away home toolbar**, **Swap profile photo with Library icon**, **Glass navigation bar blur**, **Transparent status bar (YouTube)**, and **Tablet landscape watch layout** alongside your usual YouTube patches and patch YouTube.
6. **For Instagram:** Select **Saved tab on tab bar** (optionally configuring its default options) alongside your HushGram patches and patch Instagram. You can adjust all toggles and tab placement live inside **HushGram Settings → Tab bar** or by long-pressing the Saved button.

### Method 2 — Manual `.mpp` File
1. Download the latest `M3-Redesign-v*.mpp` from the **[Releases](https://github.com/iAmGodKiller/M3-Redesign/releases)** page.
2. In **Morphe Manager**, add the downloaded `.mpp` file alongside your other patch sources and patch YouTube Music, YouTube, or Instagram.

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

### YouTube Music (`Settings → Morphe → M3 Redesign addon`)
- **Master toggle** (off by default) & one-tap **Reset M3 Redesign settings**
- **Miniplayer & Now Playing**: Show album art (rounded & auto-scaled to bar height), show animated wave seekbar, automatic album colour palette, Now Playing ambient mode & intensity slider
- **Library & FABs**: Swap Library icon with `+` / Shuffle while in Library, hide redundant playlist Play FAB
- **Wavy Search button**: Rotate toggle, invert colours, size scale, lobe depth, rotation speed, independent opacity & backdrop blur (`0` = off)
- **Layout & Glass**: Navigation bar height, max width, independent navigation bar opacity & backdrop blur (`0` = off), auto-hide on scroll (`Both`, `Search only`, `Nav only`, `Off`), tablet/landscape left-right split

### Instagram (`HushGram Settings → Tab bar` or long-press Saved tab)
- **Show Saved tab on tab bar**: Enable or hide the Saved bookmark tab live
- **Saved tab position**: `Before Profile` (default), `After Home`, `After Search`, `Middle`, `End (after Profile)`, or `Start (before Home)`
- **Replace profile photo with icon**: Swap your profile photo + circular ring with the vector profile silhouette
- **Move Reels handle to top**: Move the Reels creator `@handle` and `Follow` button together to the top of the screen

---

## Building From Source

### Option A — GitHub Actions (Recommended)
1. **Stable release** (all stable YouTube Music, YouTube, and Instagram patches): push a stable tag (e.g. `v3.1.0`) or go to **Actions** → **Build & Release M3-Redesign** → **Run workflow** with `prerelease` unchecked. Updates `patches-bundle.json` on `main`.
2. **Pre-release** (adds any optional experimental patches placed under `prerelease/`): push a pre-release tag (e.g. `v3.1.0-dev.1`) or run the workflow with `prerelease` checked. Publishes a GitHub Pre-release and updates `patches-bundle.json` on the `dev` branch for Morphe Manager's pre-release toggle.

### Option B — Local Build (Linux / macOS)
Requirements: **JDK 17**, **Android SDK** (`ANDROID_HOME` set), **Git**, and **Python 3**.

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
│   ├── patch/                                # Modular YouTube Kotlin patches (YouTubeShared, YouTubeFullscreenPatch, YouTubeNavigationPatches, YouTubeTabletWatchPatch)
│   └── extension/                            # Modular YouTube Java extensions (YouTubeFullscreenFilter, YouTubeTransparentStatusBarHelper, YouTubeScrollToolbarHelper, YouTubeLibraryIconHelper, YouTubeGlassBlurHelper, YouTubeGlassBlurPreference, YouTubeTabletWatchLayout, YouTubeTabletWatchViews)
├── instagram/
│   ├── patch/                                # Instagram Kotlin patch (InstagramSavedTabPatch)
│   └── extension/                            # Modular Instagram Java extensions (InstagramSavedTabFilter, InstagramTabIcons, InstagramGlassGeometry, InstagramReelsTopHandle, InstagramSavedTabSettings)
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
