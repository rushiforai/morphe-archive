# Patches

> Generated from `patches-list.json` — **v1.6.2** (`main`) · **13 patches** across **1 app** · back to [README](README.md)

---

## Crunchyroll (com.crunchyroll.crunchyroid)

**Supported versions:** `3.132.1`

| Patch | Details |
|---|---|
| **18dp Rounded Posters &amp; Glass Edge Glow** | Adds frosted two-pass glass edge glow (PosterGlowDrawer + clipPoster) and standardizes 18dp rounded corners across Home, Continue Watching, Browse, Watchlist, Downloads, History, Manga, and Search cards while keeping hero banners untouched. |
| **Account MOD Settings &amp; Profile Glass** | Injects MOD Settings category in both Compose ProfileContent and Fragment Settings (Liquid Glass Style live switch, optional creator credits row, Download Location chooser: Internal / SD Card / OTG) and Liquid Glass Account/Settings redesign. |
| **Bottom Bar Downloads Tab** | Adds the Downloads tab between Simulcasts and Account with full route wiring and the isOffline fragment argument crash fix. |
| **Browse Default Sort: Newly Added** | Changes default Browse &amp; Category sort fallback from Popularity to NewlyAdded while keeping Popularity selectable in the sort picker. |
| **Continue Watching Glass Menus &amp; Filter** | Restyles Continue Watching overflow menus with dark glass (#F0191A1D) and minimal vector icons, persists Remove/Mark-as-Watched dismissals, hides empty headers, and clears on replay. |
| **Floating Liquid Glass NavBar &amp; Search** | Floating translucent bottom navigation bar (View + Compose MobileBottomNavigation), top search/icon pills (MainTopAppBar), and Search toolbar with GPU RenderEffect/AGSL refraction (API 29+) and StackBlur fallback. |
| **Liquid Glass Core** | Core Liquid Glass UI runtime for Player, Navigation Bar, Account, Show Page, Watch Screen, and Continue Watching. |
| **Liquid Glass Player Controls &amp; PiP** | 50% translucent obsidian bottom toolbar (portrait 8-col &amp; landscape 3-section), Netflix-style Settings &amp; More Options slide-in panels, custom PiP button + receiver, screen lock pill, and fixed Previous Episode switching. |
| **Show Page, Episodes, Season Picker &amp; Music Glass** | Liquid Glass Anime Details redesign: ambient bokeh poster backdrop with scroll blur, centered top-right overflow glass circle, episode Dub/Sub availability indicators (bottom-left thumbnail badge), season picker dialog, ShowCta pill, and Featured Music carousel. |
| **Skip Intro / Credits Translucent Glass** | Restyles Compose SkipSegmentButton and overlay skip buttons (Intro, Credits, Recap, Preview) to 50% translucent frosted dark glass (#8023252B / #80121620). |
| **Speed (0.25x-4x), Aspect Ratio &amp; Gestures HUD** | Direct playback speed slider (0.25x-4.00x) with hold-and-swipe boost, 5 aspect ratio/crop modes with zoom &amp; pan, center double-tap play/pause, subtitle drag zone, and vertical brightness/volume swipe HUD. |
| **Subtitle Drag, Pinch Resize &amp; Auto-Lift** | Long-press subtitles to drag vertical offset and pinch-resize scale with separate portrait/landscape persistence and dynamic lifting above player controls. |
| **Watch Screen Portrait Glass Details** | Liquid Glass styling for portrait WatchScreenActivity: glowing episode header/actions card, Content Advisory warm-orange rim glow card, clean Next Episode section header with dynamic Dub/Sub availability label, and centered All Episodes pill. |

---
