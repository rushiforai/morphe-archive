<p align="center">
  <img src="patches-bundle.png" alt="Crunchyroll Evolved" width="128" height="128" />
</p>

# Crunchyroll Evolved — Morphe Patches

<p align="center">
  <strong>A complete, modular <a href="https://github.com/MorpheApp/morphe-patcher">Morphe</a> patch bundle bringing the Liquid Glass UI redesign, redesigned video player, custom playback speed &amp; gestures, Downloads tab, and UX polish to Crunchyroll Android.</strong>
</p>

<p align="center">
  <img alt="Release" src="https://img.shields.io/badge/Release-v3.0.2-F47521?style=flat-square" />
  <img alt="Target App" src="https://img.shields.io/badge/Crunchyroll-3.132.2-F47521?style=flat-square&logo=crunchyroll&logoColor=white" />
  <img alt="Morphe Patcher" src="https://img.shields.io/badge/Morphe%20Patcher-2.9.0-6E56CF?style=flat-square" />
  <img alt="Patches" src="https://img.shields.io/badge/Patches-41-00B894?style=flat-square" />
  <img alt="License" src="https://img.shields.io/badge/License-GPLv3-blue?style=flat-square" />
</p>

> **Patch By Awesome Vaibhav** · Feature requests &amp; feedback: [@blackdex](https://t.me/BlackDex)

---

## Screenshots

### Video Player

<p align="center">
  <img src=".github/assets/screenshots/12-player-landscape.jpg" alt="Landscape Video Player" width="760" />
  <br />
  <sub><b>Landscape Player</b> — Translucent bottom controls, quick speed, aspect ratio, settings, PiP &amp; tap-to-toggle remaining time</sub>
</p>

### Home &amp; Rounded Posters

<table align="center">
  <tr>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/01-home-hero.jpg" alt="Home Hero and Floating Nav Bar" width="240" />
      <br />
      <sub><b>Home Hero</b><br />Floating Liquid Glass nav bar &amp; top icon pills</sub>
    </td>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/02-home-continue-watching.jpg" alt="Continue Watching and Trending" width="240" />
      <br />
      <sub><b>Continue Watching</b><br />Dark glass card &amp; rounded trending posters</sub>
    </td>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/03-home-rounded-posters.jpg" alt="18dp Rounded Posters with Glow" width="240" />
      <br />
      <sub><b>18dp Posters &amp; Glow</b><br />Subtle frosted edge glow across home rows</sub>
    </td>
  </tr>
</table>

### Browse, Downloads &amp; Watch Screen

<table align="center">
  <tr>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/04-browse-new.jpg" alt="Browse Default New Sort" width="240" />
      <br />
      <sub><b>Browse (New Default)</b><br />Defaults to Newly Added instead of Popular</sub>
    </td>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/05-downloads-tab.jpg" alt="Downloads Tab" width="240" />
      <br />
      <sub><b>Downloads Tab</b><br />Dedicated bottom bar tab next to Account</sub>
    </td>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/09-watch-screen-portrait.jpg" alt="Portrait Watch Screen Glass Cards" width="240" />
      <br />
      <sub><b>Watch Screen (Portrait)</b><br />Warm glass cards, Next Episode &amp; All Episodes pill</sub>
    </td>
  </tr>
</table>

### Show Page &amp; Episodes

<table align="center">
  <tr>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/06-show-page-hero.jpg" alt="Show Page Hero" width="240" />
      <br />
      <sub><b>Show Page Hero</b><br />Circular glass actions &amp; orange brand accents</sub>
    </td>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/07-show-page-episodes.jpg" alt="Episodes List Copper Glow" width="240" />
      <br />
      <sub><b>AMOLED Episodes List</b><br />Copper-glow capsules, sort &amp; Download All pills</sub>
    </td>
    <td align="center" width="33%">
      <img src=".github/assets/screenshots/08-show-page-seasons.jpg" alt="Next Season Navigation" width="240" />
      <br />
      <sub><b>Season Switcher</b><br />Compact Next Season button &amp; rounded thumbnails</sub>
    </td>
  </tr>
</table>

### Account &amp; MOD Settings

<table align="center">
  <tr>
    <td align="center" width="50%">
      <img src=".github/assets/screenshots/10-account-mod-settings.jpg" alt="Account MOD Settings" width="260" />
      <br />
      <sub><b>MOD Settings</b><br />Live Liquid Glass Style toggle &amp; profile card</sub>
    </td>
    <td align="center" width="50%">
      <img src=".github/assets/screenshots/11-account-settings-list.jpg" alt="My Account Glass Settings" width="260" />
      <br />
      <sub><b>My Account</b><br />Consistent glass pill rows &amp; orange switches</sub>
    </td>
  </tr>
</table>

---

## Add to Morphe Manager

<a href="https://morphe.software/add-source?github=awesome-vaibhav-07/Crunchyroll-Evolved">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or manually add this URL in Morphe Manager under **Patch Sources**:

```text
https://github.com/awesome-vaibhav-07/Crunchyroll-Evolved
```

1. Open **Morphe Manager** and enable **Expert Mode** in Settings.
2. Add the repository URL above under **Patch Sources** (or import `patches-3.0.2.mpp` locally).
3. Select a standalone **Crunchyroll `3.132.2`** APK (`com.crunchyroll.crunchyroid`).
4. Tap **Patch**, then install.

> [!NOTE]
> These patches modify **UI, layout, navigation, playback ergonomics, gestures, and local display preferences only**. They do **not** bypass subscriptions, DRM, authentication, or access controls.

---

## Supported App

| App | Package Name | Target Version | File Type | Form Factor |
| --- | --- | --- | --- | --- |
| **Crunchyroll** | `com.crunchyroll.crunchyroid` | **`3.132.2`** (verified) | `APK` | Mobile |

---

## Included Patches (41 — All Enabled by Default)

Every individual feature is now exposed as its own separate toggleable Morphe patch (backed by patch-time feature flags in `LiquidGlassFeatures` plus hidden internal hook dependencies). Full auto-generated manifest details are in [PATCHES.md](PATCHES.md).

### Video Player (17)
| Patch | Highlights |
| --- | --- |
| **Liquid Glass Player Controls** | 50% translucent obsidian bottom toolbar (portrait 8-col / landscape 3-section), balanced medium icons (`42dp`/`46dp`), and restyled orange timeline. |
| **Double-Tap Glowing Skip Overlay** | Compact floating glowing chevron & perspective ripple overlay with unlimited multi-taps, direction-switch commit, boundary clamping, buffering suppression, and HUD dismissal. |
| **SeekBar Thumb Edge Fix** | `10dp` horizontal padding and unclipped timeline parents so the orange thumb stays circular at `0:00` and end-of-video. |
| **Tap-to-Toggle Remaining Time** | Tap elapsed time, `/`, or duration to switch between total duration and remaining time. |
| **Picture-in-Picture (PiP) Button & Controls** | Custom PiP button next to fullscreen with broadcast receiver and Prev/Play-Pause/Next PiP remote actions. |
| **Netflix-Style Settings Panel** | Translucent right slide-in Settings panel replacing stock modal menus. |
| **Player More Options Slide Panel** | Right slide-in More Options (`•••`) panel in the bottom toolbar. |
| **Player Screen Lock Pill** | Screen Lock button and floating translucent Unlock pill. |
| **Previous Episode Switch Fix** | Fixes Previous Episode switching using the WatchScreen adjacent episode resolver. |
| **Playback Speed Slider (0.25x-4x)** | Direct `0.25x`–`4.00x` speed slider overlay with saved speed persistence. |
| **Hold & Swipe Speed Boost** | Long-press and swipe horizontally on the player to adjust playback speed dynamically. |
| **Aspect Ratio & Custom Zoom/Pan** | 5 modes (`Fit` / `Full` / `100%` / `Stretch` / `Custom Zoom & Pan`) with dialog and pinch/drag persistence. |
| **Center Double-Tap Play/Pause** | Double-tap the center zone to toggle play/pause with an animated badge. |
| **Brightness & Volume Swipe HUD** | Vertical edge swipe HUD for brightness (left) and volume (right) with original sensitivity. |
| **Subtitle Drag & Pinch Resize** | Long-press subtitles to drag vertical offset and pinch-resize scale with portrait/landscape persistence. |
| **Subtitle Auto-Lift Above Controls** | Smoothly lifts subtitles above the player controls bar when HUD controls are visible. |
| **Skip Intro / Credits Translucent Glass** | 50% translucent frosted dark glass (`#8023252B` / `#80121620`) styling for Skip Intro / Credits / Recap / Preview buttons. |

### Watch Screen (4)
| Patch | Highlights |
| --- | --- |
| **Watch Screen Episode Header Card** | Glowing Liquid Glass episode title, rating, like/dislike, and download actions card. |
| **Watch Screen Content Advisory Card** | Warm-orange rim glow Liquid Glass card for Content Advisory. |
| **Next Episode Card Dub/Sub Label** | Dynamic upcoming episode availability (`◆ Dub \| Sub`, `◆ Dub`, `◆ Sub`, or hidden) below the episode title via `ViewOverlay`. |
| **Watch Screen All Episodes Pill & Next Card** | Next Episode card styling, clean section header, rounded thumbnail/progress tint, and centered orange-rimmed `All Episodes` pill. |

### Show Page & Episodes (5)
| Patch | Highlights |
| --- | --- |
| **Show Page Ambient Bokeh Backdrop** | Blurred ambient poster backdrop with scroll-reactive blur behind Anime Details. |
| **Show Page Header & Overflow Circle** | Liquid Glass summary, top pills, centered top-right overflow (`⋮`) glass circle, tabs, and sticky `ShowCta` pill. |
| **Episode Dub/Sub Thumbnail Badges** | Compact dark translucent `ViewOverlay` headphones/CC badges at the bottom-left corner of each episode thumbnail. |
| **Show Page Season Picker & Episode Rows** | Capsule styling for season picker, Download All / sort toolbar pills, season navigation pills, and episode rows. |
| **Show Page Featured Music Glass** | Rounded Liquid Glass styling for the Featured Music carousel. |

### Navigation (5)
| Patch | Highlights |
| --- | --- |
| **Floating Liquid Glass Bottom NavBar** | Floating bottom navigation bar (View + Compose `MobileBottomNavigation`) with **12 customizable glass styles**, optical zero-blur lensing (`AGSL`), tilt-reactive virtual specular lights, adaptive shadow & light↔dark flip, under-finger touch illumination, formation reveal, **Clear ↔ Tinted** slider, and dual-edge spring horizontal stadium capsule animation. |
| **3-Button Navigation Bar Fix** | Applies proper bottom insets to `android.R.id.content` on Compose `MobileMainActivity` and View screens when 3-button or 2-button navigation is active. |
| **Search Toolbar & Recent Searches Glass** | Translucent Liquid Glass pill styling for the Search toolbar and Recent Search items. |
| **Account Avatar Nav Tab Styling** | Preserves full-color profile photo tinting with a glowing circular selection ring on the Account tab. |
| **Bottom Bar Downloads Tab** | Adds the **Downloads** tab between `Simulcasts` and `Account` with full route wiring and the `isOffline` fragment argument crash fix. |

### Account & Settings (6)
| Patch | Highlights |
| --- | --- |
| **MOD Settings: Liquid Glass Live Toggle** | Injects the live `Liquid Glass Style` switch and **12-style Bottom Navigation Bar** customizer (`Clear ↔ Tinted`, live 6-tab preview, opacity, blur, tint hex, border, reflection, highlight, radius, shadow, noise, depth, animation) inside Account → MOD Settings. |
| **MOD Settings: Poster Border Glow Customizer** | Adds the `Poster Border Glow` customization menu in Compose Account and Fragment Settings (`70%` default glow, live sample poster preview, intensity slider, custom hex color picker, and preset swatches). |
| **MOD Settings: Show Page Border Glow Customizer** | Separate customization menu inside Account → MOD Settings to edit glow intensity (`0%`–`100%`) and hex border color on Show Page buttons (`X`, `Cast`, `⋮`), Season Picker, sort circle, `Download All`, and bookmark circle FAB. |
| **MOD Settings: Search Border Glow Customizer** | Separate customization menu inside Account → MOD Settings to edit glow intensity (`0%`–`100%`) and hex border color on the Search bar pill, `Clear` button, Recent Search cards, clock icon, and `X` remove circle. |
| **MOD Settings: Download Location Chooser** | Enables the Download Location chooser dialog (`Internal` / `SD Card` / `OTG`) inside Account → MOD Settings. |
| **Account & Settings Glass Redesign** | Atmospheric glass backgrounds, translucent pill rows, and Crunchyroll-orange switches across Account and Settings. |

### Home & Browse (4)
| Patch | Highlights |
| --- | --- |
| **Continue Watching Dark Glass Menus** | Dark translucent glass (`#F0191A1D`) overflow menus with minimal vector icons. |
| **Continue Watching Remove/Watched Filter** | Persists Remove/Mark-as-Watched dismissals, hides empty headers, and clears automatically on replay. |
| **18dp Rounded Posters & Glass Edge Glow** | Two-pass frosted glass edge glow (`PosterGlowDrawer` + `clipPoster`) and `18dp` rounded corners across cards (hero banners untouched). |
| **Browse Default Sort: Newly Added** | Switches the default Browse/Category sort fallback from `Popularity` to `NewlyAdded` while keeping `Popularity` selectable. |

---

## Recent Fixes & Improvements (v3.0.2)

- **Fixed Video Player Controls on Crunchyroll `3.132.2`** (`LiquidGlassHelper.java`):
  - **Playback engine & gateway:** Updated `getExoPlayer()`, `getPlayerControllerGateway()`, and `isCurrentlyPlaying()` from stale `tz.r` / `ez.q` / `qt.n` singletons to `uz.r.h` (`uz.w` → `l:s00.l.v`, `J:d00.d`, `y:i71.c2`), restoring reliable play/pause (`M2`), live position readout (`ExoPlayer.b()J` fallback), double-tap skip seeking, and controls sync.
  - **Playback speed persistence:** Replaced `j6.f0` (`PlaybackException` in `3.132.2`) with `j6.g0` (`PlaybackParameters`) in `getPlayerSpeed()` / `setPlayerSpeed()` and updated the settings VM setter from `e1(float)` to `d1(float)` (`a30.q0`).
  - **Prev / Next episode, tracks & fullscreen:** Updated `findAdjacentEpisodeAsset()` (`assetsVm.R3()`, `vm.t2()`), `playWatchScreenAsset()` (`presenter.S0`), `skipToNextEpisodeNative()` (`presenter.Z2()`, `player.S1()`/`U2()`), `skipToPrevEpisodeNative()` (`player.b3()`/`L2()`), track selection (`a2()` / `K2()`), and fullscreen toggling (`m20.p0.FULL_SCREEN_TOGGLED` + `m20.g1.S3()`).
- **Fixed Continue Watching Remove & Mark as Watched on Crunchyroll `3.132.2`** (`LiquidGlassContinueWatchingMenuHelper.java`):
  - **Card model panel getter:** Checked `Lzr/f;->g()` before `f()` (in `3.132.2`, `f()` returns `boolean`, which previously prevented `extractKeysFromCard()` from reading the episode panel ID).
  - **Remove & Mark as Watched sync:** Updated content-item matching and cloning from `lm.f`/`bm.f`/`vm.c`/`lm.b` to `mm.f` (`mm.f$a` `c`/`d`, `mm.f$b` `b`) and `vm.b.a(mm.c)`, and updated the Mark as Watched fallback to `dn0.p0`, `uq0.a`, `dj0.a`, `jw.a`, and `jw.h.u(jw.a)`.

### Previous (v3.0.1)

- **Fixed Floating Bottom NavBar Sitting Too High (3-Button, 2-Button & Gesture Navigation)**:
  - **3-Button / 2-Button Navigation double-inset fix:** `applyThreeButtonInsetToContent()` in `LiquidGlassNavBarHelper` previously applied `content.setPaddingBottom(rawInset)` and returned `insets` unconsumed, so Compose `MobileBottomNavigation` (`lt0/d0.smali`) added a *second* `navigationBars.bottom` `Spacer` underneath the pill (~56dp floating gap). It now consumes `WindowInsets.Type.navigationBars()` bottom (and `ignoringVisibility`) to `0` on button nav while preserving `statusBars`, `displayCutout`, `ime`, and landscape side-nav behavior.
  - **Gesture Navigation spacing fix:** Capped `navigationBars.bottom` passed to Compose at `8dp` when Liquid Glass is active (preventing oversized OriginOS/Android gesture-bar gaps), reduced `lt0/d0.smali` bottom padding from `8dp` → `4dp`, and tightened View-based `BottomNavigationBarLayout` bottom margin from `10dp` → `6dp` (initial `12dp` → `6dp`).
  - Result: the floating pill now sits cleanly `~4dp` above the 3-button bar and hugs right above the gesture handle bar with no wasted gap.

### Previous (v3.0.0)

- **True Optical Liquid Glass Redesign & 12-Style Bottom NavBar Engine**:
  - Replaced legacy blurry/dark bar rendering with true zero-smear **optical lensing** (`blur = 0`, `opacity = 8`, `depth = 84`, `reflection = 86`, `highlight = 84` via `KEY_SCHEMA_V3`), interior convex magnification + curved superellipse bezel refraction + pixel-derived RGB chromatic dispersion (`LIQUID_GLASS_AGSL`), and a **Clear ↔ Tinted** appearance slider.
  - Added lifecycle-safe **gravity/accelerometer tilt-reactive virtual specular lights**, **adaptive luminance & busyness probing** (deepens shadow over busy text, softens over white pages, flips light↔dark tint & tab contrast with hysteresis), **under-finger internal illumination**, and a **420 ms optical formation reveal** on attach/style switch.
  - Added **12 customizable glass styles** (`Liquid Glass`, `Blur`, `Frosted`, `Glassmorphism`, `Dark Smoked`, `Waterdrop`, `Iridescent`, `Jelly 3D`, `Acrylic`, `Mica`, `Tinted`, `Ribbed/Fluted`) with real-time 6-tab Light/Dark backdrop preview and live preference row updates.
- **Sleek Horizontal Stadium Capsule Spring Animation**:
  - Redesigned the swipe/tap transition capsule from a spherical bubble to a sleek **horizontal stadium pill** hugging the dock edges (`~1.67:1 → 3.0:1`), driven by **asymmetric dual-edge liquid-mercury spring physics** (`springLeft`/`springRight` sub-stepped twice per frame for 60/90/120 Hz).
  - Removed the fake neon rainbow stroke in favor of a crisp **`1.05dp` hairline white/silver rim**, subtle dark thick-glass inner bevel, quiet recessed dark resting pill, and **zero-delay cycle-free `PixelCopy` pre-capture** (`ACTION_DOWN`) with real curved-rim refraction.
- **Separate Show Page & Search Border Glow Customizer Patches (41 Total Patches)**:
  - Added `MOD Settings: Show Page Border Glow Customizer` and `MOD Settings: Search Border Glow Customizer` as separate toggleable patches in **Account & Settings**, each with live preview, intensity slider (`0%`–`100%`), hex color picker, preset swatches, and Reset/Cancel/Apply.
- **Stability & Full Crunchyroll `3.132.2` Fixes**:
  - Eliminated native HWUI `RenderThread` `SIGSEGV` stack overflow (`computeTransformImpl`) by enforcing strict non-ancestor `RenderNode` invariants and using a cycle-free `PixelCopy` + `BitmapShader` + `RuntimeShader.setInputShader` lens pipeline.
  - Fixed opaque-black `FragmentContainerView` backdrop bleed with a throttled `16×4` black-backing probe and cycle-free above-bar `PixelCopy` luminance sampling.
  - Fixed `y51.n` crash in `MainTopAppBar.kt:138`, edge-to-edge bottom padding across all 6 tabs, `lt0/d0` Compose node/register handling, and `lt0/s.$values()` `VerifyError`.

### Previous (v2.0.0)

- **Elastic Liquid Glass Navbar & Swipe-to-Change Gesture**:
  - Added interactive horizontal swipe-to-change scrubbing across both Compose `MobileBottomNavigation` and View `BottomNavigationBarLayout` via a guarded Activity `Window.Callback` (`NavBarSwipeWindowCallback`), with `CLOCK_TICK` haptics, velocity stretch, `tanh` rubber-band edge overflow, fling bias, and clean press-cancel handling.
  - Added unclipped GPU-friendly `FloatingLensOverlayView` pill lift animation (sleek horizontal capsule proportions, top/bottom screen-edge clamping, zero double-pill ghosting, and crisper `1.35dp` outer glass rim).
- **Poster Border Glow Customization Menu (Account → MOD Settings → `Poster Border Glow`)**:
  - Boosted default poster border glow intensity to **`70%`** with persistent intensity (`0%`–`100%`) and custom hex color (`#RGB`, `RRGGBB`, `#RRGGBB`, `#AARRGGBB`) settings.
  - Added a dark Liquid Glass customization dialog with a live `18dp`-rounded **Sample Poster** preview, `SeekBar` intensity slider, hex color input with swatch & validation, 6 preset color chips, and live reflection updates to `Lbp0/PosterGlowDrawer;` (`COLORS_BLOOM` & `COLORS_RIM`).
  - Wired into **both** Compose `ProfileContent` (`createAccountModCreditsView`) and Fragment `SettingsListFragment` (`injectModSettingsPreferences`).

### Previous (v1.8.0)
- **38 Modular Single-Feature Patches**: Split the bundle from `13` patches into `38` individual toggleable patches backed by patch-time feature flags in `LiquidGlassFeatures`.

### Previous (v1.7.0)

- **Floating Glowing Double-Tap Skip Overlay (Unlimited Multi-Tap)**:
  - Replaced the opaque gray half-screen semicircle with a compact 60fps `FloatingSkipOverlayView` (`~0.76x` scale: `22sp` tabular numeral label, sleek `3.2dp` chevrons with `#FFE2B0 → #FF9A3C → #FF6B00` gradient & `55ms` staggered wave, `38dp` elliptical perspective ripple rings pooled at max 5, and `10` pre-allocated fine drifting amber specks toggled by `ENABLE_SKIP_PARTICLES`).
  - Unlimited consecutive multi-taps (`+10s` → `+20s` → `+120s`+, no 30s cap), instant direction-switch commit, accurate boundary clamping near `0:00` / end-of-video, same-frame scrubber & timestamp sync, buffering spinner suppression (`450ms` post-commit), safe rapid multi-tap streak handling on controls auto-show, and `10dp` SeekBar thumb inset to prevent edge clipping.
  - Uses exact un-obfuscated Media3 `getCurrentPosition`/`getDuration` getters cross-checked against visible timeline `elapsedTv`/`SeekBar`/`durationTv` plus multi-method `seekTo` fallbacks.

### Previous (v1.6.2)
- **Fix Next Episode Dub/Sub Label Visibility**: Relaxed the thumbnail-to-title clearance check and right-boundary icon scan in `LiquidGlassWatchScreenHelper`.

### Previous (v1.6.1)
- **Relocated Next Episode Dub/Sub Label**: Switched to `NextEpLangDrawable` rendered directly onto the Next Episode card's `ViewOverlay` at exact measured coordinates right beneath the episode title.

### Previous (v1.6.0)
- **Next Episode Card Dub/Sub Availability Label**: Added a dynamic availability label (`◆ Dub | Sub`, `◆ Dub`, `◆ Sub`, or hidden) reusing the per-episode metadata resolver from `LiquidGlassShowPageHelper`.

### Previous (v1.5.0)
- **Episode Dub/Sub Availability Indicators**: Added compact dark translucent liquid-glass badges (`~80–82%` opacity, subtle white rim, crisp white vector icons) overlaid via `ViewOverlay` at the bottom-left corner of each episode thumbnail (`6dp` left/bottom margin) inside the Show Page Episodes list.

### Previous (v1.4.4)
- **3-Button Navigation Bar Fix (Compose `MobileMainActivity` + View)**: `LiquidGlassNavBarHelper` applies bottom padding directly to `android.R.id.content` when 3-button/2-button navigation is active.
- **Balanced Video Player Bottom Icons**: Adjusted bottom toolbar buttons to `42dp`/`46dp` (`7dp` padding).
- **Reverted Gesture Sensitivity**: Restored `ov_speed_gestures.mpe` to its original volume/brightness swipe sensitivity.

---

## Live Toggle Inside Crunchyroll

After patching and installing, open **Account → MOD Settings → Liquid Glass Style** to switch the Liquid Glass redesign on or off live without re-patching.

---

## Project Architecture

```text
crunchyroll-morphe-patches/
├── extensions/
│   ├── extension/                     # Java sources for all 6 LiquidGlass* helpers + compile-only stubs
│   └── proguard-rules.pro             # Keep rules & -dontwarn configuration
├── patches/
│   ├── src/main/kotlin/com/blackdex/crunchyroll/patches/
│   │   ├── shared/                    # Constants, removeBeforeExtend helper, LiquidGlassExtensionPatch
│   │   ├── player/                    # Player controls, speed/aspect/gestures, subtitles, skip button
│   │   ├── watchscreen/               # Portrait WatchScreenActivity glass details
│   │   ├── navigation/                # Floating nav bar + Compose bar + Downloads tab
│   │   ├── account/                   # Profile/Account MOD Settings & glass redesign
│   │   ├── showpage/                  # Show Page, episodes, season picker, ShowCta, Featured Music
│   │   ├── home/                      # Continue Watching dark glass menus & filtering
│   │   ├── browse/                    # Default Browse sort: Newly Added
│   │   └── ui/                        # 18dp rounded posters & frosted edge glow
│   └── src/main/resources/extensions/ # d8-compiled lg_helpers_dec20.mpe, compose_extras.mpe, and 11 disjoint ov_*.mpe packs
├── patches-list.json                  # Auto-generated patch manifest for Morphe Manager
├── patches-bundle.json                # Release bundle metadata
├── README.md                          # Repository overview
└── PATCHES.md                         # Detailed per-patch reference
```

### Why `remove-before-extend`?
Each patch removes its exact target classes in a pre-dependency step before Morphe merges its disjoint `.mpe` pack (`275` unique classes across `13` `.mpe` files, `0` duplicates). This guarantees clean replacement on both stock APKs and previously modded APKs, avoids `ClassMerger` stale-class mixing, and ships exact `d8` output without R8 outline bloat.

---

## Building from Source

### Requirements
- JDK 17+ (Temurin recommended)
- Android SDK Platform 35+ & Build Tools 34+
- Gradle wrapper (included)

### Build Command

```powershell
.\gradlew.bat :patches:buildAndroid :patches:generatePatchesList --no-daemon
```

Generated outputs:
- Patch bundle: `patches/build/libs/patches-3.0.2.mpp`
- Patch manifest: `patches-list.json`

---

## Publishing on GitHub

1. Create a new GitHub repository and push this project.
2. Create a release (e.g. `v3.0.2`) and attach:
   - `patches/build/libs/patches-3.0.2.mpp`
   - `patches-list.json`
3. Update `patches-bundle.json` with the release `download_url`, `version`, and `created_at` timestamp.

---

## Credits & License

- **Patch By Awesome Vaibhav** — [@blackdex on Telegram](https://t.me/BlackDex)
- Built with [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher) (`2.9.0`) and `software.morphe.patches` (`2.3.1`)
- Licensed under [GPLv3](LICENSE)
