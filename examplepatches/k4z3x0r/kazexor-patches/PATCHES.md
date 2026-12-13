# Patches

> Generated from `patches-list.json` — **v1.136.0** (`main`) · **515 patches** across **8 apps** · back to [README](README.md)

---

## Google Maps (com.google.android.apps.maps)

<img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="48" height="48" alt="">

**Supported versions:** `26.49.00.1032234246`

| Patch | Details |
|---|---|
| **1-Tap Emergency SOS GPS Location Card** | Displays an instant shareable Emergency SOS card with live GPS coordinates, accuracy, and 1-tap emergency message export. |
| **120Hz Refresh Rate Lock &amp; Keep Screen Awake** | Unlocks maximum 120Hz/144Hz map panning smoothness and keeps the display awake while mounted on bikes or car dashboards. |
| **AMOLED Black, Light Map &amp; Mono Power-Saving Filter** | True-black #000000 AMOLED with live Material 3 dynamic surface remapping (geo_sys/gm3/m3 tokens + OLED system bars), forced light map day mode, or monochrome 2D power-saving OLED dim filter. |
| **Ad, Ask Maps &amp; Sign-In Prompt Declutter + Debug Export** | Cleanly hides sponsored ad cards, Ask Maps promo chips, sign-in nags, and redundant account items, plus 1-tap runtime diagnostic snapshot export. |
| **Any Android Auto / Open Car Host &amp; EV Telemetry** | Unlocks Android Auto &amp; open-source Car Host manifest metadata for Clone &amp; non-GMS builds and reads BYD/AAOS EV battery telemetry. |
| **Battery Thermal Shield, Nav Governor &amp; GPS Saver Pill** | Monitors battery temperature during navigation, warns and gently dims above threshold, paces thermal frames, and notifies on Battery-Saver GPS throttling. |
| **Biometric App Lock &amp; Recents Privacy Shield** | Protects Google Maps with fail-closed Biometric/PIN lock (AuroraBackGuard API 33–38) and blanks previews in Android Recents. |
| **Blue Pin Precision Center Reticle** | Displays an optional crisp Blue Pin precision reticle at the center of the map viewport. |
| **Cockpit Night-Vision, Auto Dimmer &amp; OLED Comfort Veil** | Adds scheduled auto night dimming, cockpit night-vision red/amber tint, tunnel auto-dimmer, brightness boost, and a touch-passthrough OLED glare veil. |
| **Crisp Rectangular Card Corners** | Converts overly rounded material cards and overlays into crisp 3dp rectangular surfaces. |
| **Custom Map UI Font Scale &amp; DPI Density Tuner** | Fine-tunes Google Maps typography scaling and display DPI density independently of system settings for larger dashboard readability. |
| **Deep Outbound Telemetry &amp; Analytics Blocker** | Drops outbound Clearcut, Firebase logging, Crashlytics, and App Measurement requests cleanly at the HTTP connection layer. |
| **Double-Back to Exit Navigation Guard** | Requires pressing Back twice on MapsActivity so accidental back gestures never abort active navigation. |
| **Fuel/EV Range Guardian, Trip Computer &amp; Split-Fare Studio** | 100% offline Haversine Trip Computer (VND/USD/EUR fuel &amp; EV costs), Fuel/EV Range Reserve Guardian (-15% buffer), Toll &amp; Split-Fare Receipt Calculator (1–20 riders), and 6-item pre-drive checklist. |
| **G-Force Friction Circle, Lean-Angle, Sprint &amp; Impact Guard** | Live accelerometer G-Force Friction Circle, motorbike/car lean-angle meter with mount calibration, Eco smoothness score, 0–60/0–100 km/h sprint stopwatch, and &gt;= 2.8g impact auto-SOS countdown. |
| **GNSS Satellite Skyplot Radar, Anti-Spoof &amp; Tunnel Dead-Reckoning** | Multi-constellation GNSS polar skyplot radar (GPS/GLONASS/Galileo/BeiDou + Dual-Freq L5), anti-spoofing/jamming detector, and tunnel dead-reckoning distance estimator. |
| **Hardware GPS-Only / Network Location Switcher** | Lets you switch LocationManager between Auto, pure Hardware GPS-only (no Wi-Fi/Cell tracking), and Network-only modes. |
| **High-Contrast Turn Cards &amp; Orientation/Immersive Lock** | Boosts turn-by-turn navigation card contrast to WCAG AAA under direct sunlight and adds screen orientation lock &amp; fullscreen immersive mode. |
| **Live Digital Compass &amp; Parked-Car Radar** | Sensor-driven digital magnetic compass and straight-line distance/bearing radar pointing directly back to your saved parking spot. |
| **Live GPS Cockpit HUD &amp; Altitude/Slope Meter** | Floating real-time GPS speedometer &amp; heading HUD (km/h or mph) with EMA-smoothed altitude, road grade %, and steep mountain pass warnings (&gt;= 8%). |
| **Local Saved Places Vault, Home/Work &amp; Diacritic Search** | 100% on-device Saved Places Vault (Home/Work/Favorites), Vietnamese diacritic-insensitive instant search, KML/GPX/GeoJSON/Takeout importer, and opt-in local visit timeline. |
| **Map Region Override &amp; Per-App HTTP/SOCKS5 Proxy Router** | Overrides ISO-2 map region/locale live and routes Maps network connections through a per-app Java HTTP/SOCKS5 proxy with automatic loopback bypass. |
| **Maps Aurora Control Hub &amp; Android 18 Guard** | [9 Features] • 100% Clean-Room Application Lifecycle Bootstrap (Zero Obfuscated Anchors) • Clean-Room Maps API Identity Bridge (X-Android-Package/X-Android-Cert &amp; Self-Cert Digest) &amp; Play Services Check Guard • Android 15–18 Beta Edge-to-Edge, PendingIntent &amp; Receiver Guard • Aurora X0R v5.1 Spatial Glass Hub (248 Locales / 17 RTL) • Draggable Floating X0R Hub Pill &amp; zaxor-maps://settings Deep Link • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode &amp; Crash Flight Recorder • Portable .kxprof &amp; SAF JSON Backup • Opt-In X0R Update Radar &amp; PII-Redacted Diagnostics<br><sub>Options: Default Hub language</sub> |
| **Maps Custom App Name &amp; Vector Adaptive Icon Studio** | [2 Features] • Split-Safe Custom Launcher Name (Default: Maps Aurora) • 6 Original KazeXor Geometric VectorDrawable Adaptive Icons (Obsidian Compass, Emerald Route, Neon Pin, Cyber Radar, Midnight OLED, Classic Light — Opt-in)<br><sub>Options: Custom launcher name, Original KazeXor vector launcher icon</sub> |
| **Maps GmsCore / MicroG-RE Compatibility Bridge** | [6 Features] • Complete Clean-Room MicroG-RE / Morphe GmsCore Router (Account Type com.google, 60+ Verified Auth/Location/Places/Phenotype/Clearcut Services &amp; Content URIs) • Injects SPOOFED_PACKAGE_NAME, Official Maps SHA-1 SPOOFED_PACKAGE_SIGNATURE &amp; Scoped &lt;queries&gt; • Relaxes GoogleSignatureVerifier, GooglePlayServicesUtilLight &amp; Phenotype FLAG_SYSTEM for Non-Root Sign-In • Supports Original MicroG Signature-Spoofing ROMs (Opt-in)<br><sub>Options: MicroG runtime variant</sub> |
| **Maps HTTPS Proxy &amp; User CA Certificate Trust** | [1 Feature] • Configures Android network_security_config to Trust User-Installed CA Certificates for Local Debugging or Enterprise Proxies Without Root (Opt-in) |
| **Maps Phenotype &amp; Hidden Features Lab** | Adds a live privacy-guarded Phenotype / GServices in-memory hook bridge, flag scanner, override studio, curated 3D/Immersive/Lane/EV hidden feature presets, and structural internal Activity launcher inside Maps X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Maps Play Store Auto-Update Version Lock** | [1 Feature] • Sets Manifest android:versionCode to Max Int (or Custom) to Block Unwanted Play Store / Aurora Store Overwrites (Opt-in)<br><sub>Options: Manifest versionCode</sub> |
| **Maps Side-by-Side Clone Package** | [3 Features] • 100% Clean-Room Coexistence Alongside Preinstalled System Google Maps (Essential on Pixel / Android 15–18) • Relocates Package, Authorities, Custom Permissions, Process Names, Activity-Aliases &amp; Android 13–18 DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION • Rewrites Matching Authority String Literals in DEX<br><sub>Options: Clone package name</sub> |
| **Multi-Touch Navigation Zoom Controls (+/-)** | Adds a clean-room floating +/- zoom cluster synthesizing smooth two-finger pinch gestures across all Google Maps versions. |
| **Mute Map Touch &amp; Navigation UI Haptics** | Optionally mutes map pinch, pin-drop, and navigation touch haptic feedback vibrations across Google Maps. |
| **Navigation Audio Channel Router &amp; System TTS Pro** | Routes turn-by-turn guidance audio cleanly to car head-units (including BYD/Bluetooth HFP), warms up TTS, and supports System TTS engines (Sherpa-ONNX / Samsung). |
| **Offline GPX Trip Recorder &amp; Waypoint Importer** | Records GPS tracks to standard GPX 1.1 files offline with a coordinate converter toolkit and imports external GPX waypoints for direct route launch. |
| **Offline Map Cache Expiry Guard** | Better Offline Maps: lifts max selectable offline download area (12x larger region box, up to ~1.5M km²), recursively refreshes local offline tile/database caches, and extends OfflineManifest SQLite expiration timestamps (+10 years). |
| **Offline Multi-Stop Route Optimizer (TSP 2-Opt) &amp; Arrival Alarm** | Offline TSP 2-Opt route optimizer (up to 25 stops in &lt; 2ms, open/loop, GPX 1.1 export) plus offline proximity geo-fence commuter arrival wake alarm (PCM siren + vibration + TTS). |
| **Offline Parked-Car Saver &amp; Meter Countdown** | Saves your exact parked vehicle GPS pin 100% offline with optional parking-meter expiration countdown alerts. |
| **Offline Speed Camera Radar, ALPR &amp; Multi-Alert Chime** | Offline OSM Speed Camera &amp; ALPR radar (JSON/CSV/GPX up to 10,000 nodes), spherical ±45° heading-cone filter, Waze-style approach chimes, and external road-alert bridge. |
| **On-Device Waypoint Notes &amp; Offline Trip Notes Vault** | Stores private categorized waypoint notes (Pin/Fuel/Parking/Hazard/Favorite) and route stop checklists completely offline. |
| **Personal Speed Limit Alert &amp; Driving Fatigue Guard** | Adds configurable personal speed-limit visual/audio warnings and long-drive fatigue break reminder prompts. |
| **Picture-in-Picture (PiP) Guard &amp; Live-Update Suppressor** | Lets you toggle automatic Picture-in-Picture window entry live and optionally suppresses persistent Live Update navigation notifications. |
| **Third-Party Speed &amp; Camera Alert Receiver** | Registers a clean-room broadcast receiver so external speed-camera and navigation apps can display live alerts inside Maps. |
| **Tracking-Free Clean Share, Link Expander &amp; External Maps** | Strips g_st, g_ep, utm_*, and fbclid tracking tags from shared Maps links, expands short maps.app.goo.gl URLs, and adds an external map link toolkit. |
| **True-Black OLED Driving Power-Saver Cockpit** | Adds a 1-tap minimal true-black #000000 OLED driving cockpit screen to slash display battery drain plus optional Android Auto template-only head-unit mode.<br><sub>Options: Android Auto template-only head-unit mode</sub> |
| **Update Prompt Guard, Play Installer Spoof &amp; Telemetry Hygiene** | Spoofs Play Store installer source (API 29–38), suppresses forced update &amp; survey nags, and strips AD_ID &amp; advertising telemetry permissions (with optional strict offline profile).<br><sub>Options: Manifest permission hygiene profile</sub> |
| **VietMap Live &amp; WYN Non-Root Alert Widget Companion** | 100% non-root AppWidgetHost companion bridge reading VIETMAP LIVE / WYN speed-camera &amp; speed-limit alerts onto the Live GPS HUD with scoped &lt;queries&gt; visibility. |
| **Virtual GPS Mask &amp; Location Privacy Jitter Shield** | Live configurable virtual GPS coordinates and privacy jitter radius (50m–5km) via clean-room LocationManager.getLastKnownLocation bridge. |
| **Waze-Format Live Alerts &amp; Flock Camera Detour** | Fetches &amp; parses Waze-compatible live community alerts (police, hazards, jams) and computes corridor detour routes avoiding Flock/ALPR cameras. |
| **Windshield HUD Mirror Projection &amp; Quick Cockpit Sheet** | Pure-#000000 OLED horizontally mirrored windshield HUD (EMA speed, speed-limit color shift, compass, road grade %, 4 night palettes) + long-press Quick Cockpit Sheet. |
| **Zero-Permission Now-Playing Floating Media Strip** | Shows a compact touch-friendly now-playing music strip inside Maps for Spotify, YT Music, Poweramp, Zing MP3, and TIDAL with zero extra permissions. |

---

## Google Photos (com.google.android.apps.photos)

<img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="48" height="48" alt="">

**Supported versions:** `8.4.0.1038368332` `8.3.0.1035852144`

| Patch | Details |
|---|---|
| **120Hz gallery refresh &amp; keep viewer awake** | Negotiates max 90/120/144Hz gallery refresh rate (with 30s thermal/battery guard) and keeps the screen awake in full-screen photo/video viewer. |
| **4K video upload cap &amp; smart backup filter** | Live Smart Video Backup Cap (Unlimited, &lt;50 MB, &lt;200 MB, &lt;500 MB, or Photos-Only) scoped strictly to backup upload queues.<br><sub>Options: Default video backup size cap</sub> |
| **AMOLED pure black dark theme** | Dynamic semantic-luminance pure #000000 dark surfaces, bars, and gallery backdrops while leaving Light Mode untouched. |
| **Anti-glare Ultra HDR SDR viewer lock** | Locks viewer windows to SDR (COLOR_MODE_DEFAULT + 1.0x HDR headroom on Android 14+) to stop blinding Ultra HDR flashes at night. |
| **Biometric &amp; PBKDF2 PIN app lock** | Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout and Predictive Back trap. |
| **Charging-only, battery &amp; anti-roaming backup guard** | Defers heavy cloud backup uploads unless charging (or above chosen battery %) and blocks metered/roaming cellular backups. |
| **Clean share &amp; EXIF privacy guard** | Losslessly auto-scrubs GPS/EXIF/XMP/IPTC &amp; Motion trailers on JPEG Share (via owned PhotosCleanShareProvider), enables manual SAF EXIF Lab, and bridges real-time Auto-Geo upload stamping. |
| **Custom Photos timeline folder filter** | [3 Features] • Live Device MediaStore Folder Auto-Discovery • Both Blocklist (NOT IN) &amp; Allowlist (IN) Timeline Modes • Clean-Room Finite-State SQLite Lexical Tokenizer Rewriter |
| **Custom app name &amp; launcher icons** | [Opt-In • 6 Icons] • Custom Launcher Display Label (default: Photos Aurora) • 6 Clean-Room Vector Adaptive Icons (Stock, Prism, AMOLED Black, Emerald, Cyber Indigo, Stealth) with Material You monochrome &amp; live switching<br><sub>Options: Custom application label, Initial launcher icon preset</sub> |
| **Customize bottom navigation tabs** | [5 Tabs] • Selectively Hide Ask, Create, Updates, Collections, or Search Tabs on HomeActivity with live toggling while keeping primary Photos tab intact<br><sub>Options: Hide 'Ask' (AI) tab, Hide 'Create' tab, Hide 'Updates / Sharing' tab</sub> |
| **Disable grid video autoplay previews** | Stops muted video previews from auto-playing while scrolling the main Photos grid to save battery and protect privacy in public. |
| **Double-back exit viewer guard** | Requires pressing Back twice within 2 seconds on Home and full-screen viewer so accidental swipe gestures never close Photos. |
| **GmsCore / MicroG-RE support** | [2 Features] • Routes Google Play Services accounts, auth, Phenotype/MDD, push actions &amp; signature checks through MicroG-RE / Morphe GmsCore for non-root sign-in • Preserves active MicroG account across cold restarts &amp; guards Android 16–17 Dynamite certificate crashes<br><sub>Options: MicroG runtime variant</sub> |
| **Hide AI &amp; Gemini tools** | [6 Features] • Live Toggleable Hiding of Ask Photos • Gemini Integration • Help Me Edit • Magic Editor • Remix &amp; Photo-to-Video • Generative Create Tools |
| **Hide Google One &amp; storage upsell banners** | Hides Google One upgrade banners, backup nags, winback offers, and the account storage upsell card while preserving real storage-full and legal notices. |
| **Hide Memories nags &amp; top stories carousel** | Suppresses 'Try this' launch cards, Creations promo tips, and optionally hides the top Memories stories carousel on the main photo grid. |
| **Hide or 2-tap confirm TV Cast button** | Hides the Chromecast/TV Cast icon in the viewer or requires a 2-tap confirmation to prevent accidental living-room casting. |
| **Hide print &amp; photo-book store offers** | Blocks photo book, canvas print, mug, and retail print store promotional cards across Google Photos. |
| **Independent local media scanner** | [1 Feature] • Relaxes ContentResolverWrapper local read permission bottlenecks so Google Photos reliably indexes local folders without root (live toggleable) |
| **Install beside stock Photos (Clone)** | [Opt-In] • Renames package, all provider authorities (Samsung media-sync, Locked Folder, CleanShare), permissions, task affinities &amp; DEX literals for side-by-side install (requires GmsCore / MicroG-RE support)<br><sub>Options: Clone package name</sub> |
| **Lift 200 MiB media cap to 10 GiB (4K)** | Raises legacy 200 MiB client-side media size thresholds to 10 GiB so large 4K/60fps local videos back up smoothly. |
| **Live EXIF &amp; camera info viewer HUD** | Adds a compact viewer EXIF chip showing resolution, megapixels, camera lens, aperture, ISO, shutter speed, GPS risk, and 1-tap Clean Share. |
| **MX-style edge brightness &amp; volume viewer gestures** | Vertical drag along the outer-left edge adjusts brightness and outer-right edge adjusts volume in full-screen viewer without conflicting with zoom or swipe. |
| **Only DCIM/Camera counts as Camera roll** | Keeps Screenshots and third-party DCIM subfolders out of mandatory Camera backup so you choose which folders upload. |
| **Per-folder DCIM backup switches &amp; classification** | Unlocks individual cloud backup toggles for every subfolder inside DCIM and fixes LocalMedia inCameraFolder classification. |
| **Photos Aurora Settings Hub** | [28 Quick Studios] • Aurora v5.1 Spatial Glass Hub (222+ langs/17 RTL, Dual When ON/OFF cards, 1-Tap Smart Scenarios &amp; Undo, Safe Mode, Crash Flight Recorder, Update Radar, .kxprof Backup) • Universal Capture Location Engine (JPEG/MP4/PNG/WebP/GIF) &amp; Real-Time Auto-Geo Upload Interceptor • Hardware Target-MB Video Compressor (MediaCodec + Keep GPS) • Storage Hygiene (3-Zone SHA-256 Duplicates, dHash Blur/Similar, Corrupt Sweeper, Heavy Videos, System Trash) • Privacy Mosaic &amp; CCCD Watermark • RAW .dng Orphan Guard • Photos Wrapped • 4-Corner PDF Doc Scanner • 8x A/B Loupe • Target-KB Compressor &amp; Stitcher • Takeout JSON-&gt;EXIF &amp; GPS Home-Leak Auditor • .nomedia Shield &amp; Batch Renamer • Motion &amp; Ultra HDR Lab • Batch EXIF Date Fixer &amp; Film Frames • Local AES-256 .kxv Vault + Decoy PIN • HEIC-&gt;JPEG / Mute / .m4a / 4K Frame Grabber • Backup Dry-Run &amp; MicroG Health Monitor<br><sub>Options: Default settings language</sub> |
| **Photos Phenotype &amp; Dynamic Flag Lab** | Adds a live privacy-guarded Phenotype / GServices / Mendel in-memory hook bridge, flag scanner, override studio, curated Pixel experiment presets, and structural internal Activity launcher inside Photos X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Photos Play Store update shield** | [Opt-In] • Sets versionCode to Int.MAX_VALUE so Google Play never overwrites non-Clone patched Photos Aurora builds |
| **Photos zero-telemetry privacy shield** | [5 Features] • Deregister Clearcut/Primes/Surveys Phenotype • Disable Cronet &amp; Firebase Analytics • Remove AD_ID Permission • Null-Route HaTS Survey Hosts • Neutralize GrowthKit Startup |
| **Recents thumbnail &amp; capture privacy shield** | Independently blanks Google Photos previews in Android Recents and guards windows with owned FLAG_SECURE protection. |
| **Safe Delete &amp; Cloud-Sync 2-tap warning guard** | Requires tapping Trash/Delete twice within 4s while warning clearly that main Delete removes both Cloud and local device copies. |
| **Sanitize tracking params from shared links** | Automatically strips utm_*, fbclid, gclid, si, and igsh tracking parameters from outgoing Google Photos share URLs. |
| **Spoof Pixel device profile** | [3 Features] • Generation-Isolated Pixel XL (4K Unlimited Original Quality) default across Build &amp; all 3 PackageManager APIs • Single-App Hybrid 4K + Pixel 10 AI split-identity routing • Strict Media3/ExoPlayer/CameraX/WorkManager exclusion for native 4K speed<br><sub>Options: Initial Pixel device profile</sub> |
| **Storage cache cleaner &amp; .nomedia shield** | Inspects and safely clears temporary Photos caches with automatic external .nomedia protection and low-RAM thumbnail trim without touching local photos. |
| **Storage hygiene, duplicate &amp; heavy-video cleaner** | Full-gallery 3-zone SHA-256 duplicate finder, dHash blur/similar &amp; corrupt sweeper, heavy video finder (&gt;= 100 MB), aging screenshot auto-expire, swipe cleaner, and Android 11+ reversible System Trash. |
| **Video playback speed, loop &amp; autoplay guard** | Persistent video speed presets (0.5x–2.0x), outer-edge hold-to-2x boost, auto-loop, start muted, headphone-disconnect auto-pause, and session video loudness normalizer.<br><sub>Options: Default video playback speed, Auto-loop videos by default, Start videos muted</sub> |
| **Viewer brightness boost &amp; OLED night dimmer** | Auto-boosts brightness in full-screen viewer, applies an adjustable 0–65% warm amber OLED night dimmer, plus orientation lock &amp; monochrome viewing. |

---

## Instagram (com.instagram.android)

<img src="https://publicmetadata.co.uk/com.instagram.android" width="48" height="48" alt="">

**Supported versions:** `458.0.0.58.163`

| Patch | Details |
|---|---|
| **Instagram 120Hz Smooth Scroll Refresh Lock** | Locks Instagram activities to the highest supported display refresh mode (90Hz/120Hz/144Hz). |
| **Instagram Accidental Like, Follow &amp; Call Guard** | Adds configurable confirmation prompts before accidental Likes, Follows/Unfollows, and DM Audio/Video calls while scrolling. [Off by default, toggle live in Aurora X0R] |
| **Instagram Audio Clarity 5-Band EQ Studio** | Provides a live 5-band Equalizer and Voice Clarity Loudness Enhancer for Reels and Stories. |
| **Instagram Bio, Comment Copy &amp; Inline Translator** | Unlocks clean 1-tap copying for profile Bios, captions, and comments plus quick inline translation support. [Off by default, toggle live in Aurora X0R] |
| **Instagram Biometric &amp; PBKDF2 PIN Lock** | Locks Instagram behind a local PBKDF2-HMAC-SHA256 PIN prompt when resuming from background. |
| **Instagram Clean Share Tracking URLs** | Strips igsh, igshid, utm_*, and fbclid tracking query parameters from shared Instagram links. |
| **Instagram Custom Font Scale &amp; Typography Studio** | Allows independent in-app typography scaling (75%–140%) inside Instagram X0R. |
| **Instagram Doomscroll Timer &amp; Bedtime Curfew** | Tracks active on-device Instagram minutes and alerts when your session limit or bedtime curfew is reached. |
| **Instagram Double-Back Exit Guard** | Requires pressing Back twice within 1.8 seconds to avoid accidentally closing Instagram. |
| **Instagram Ear Health Safe Volume Ceiling** | Caps media volume to a configurable safe percentage whenever Instagram resumes. |
| **Instagram Ephemeral Screenshot Alert Shield** | Suppresses ephemeral media screenshot notification pings when active. [Toggle live in Aurora X0R] |
| **Instagram Ghost DM Read-Receipt Blocker** | Prevents Direct Message threads from sending seen/read watermarks when active. [Toggle live in Aurora X0R] |
| **Instagram Ghost Story Viewer Shield** | Suppresses outbound Story seen-receipt pings while keeping Instagram Live broadcasts 100% untouched. [Toggle live in Aurora X0R] |
| **Instagram HD Media, Reels, Story &amp; Avatar Saver** | Adds a clean-room scoped-storage HD downloader for Instagram photos, Reels, Stories, and profile avatars directly into Pictures/InstagramX0R and Movies/InstagramX0R. [Off by default, toggle live in Aurora X0R] |
| **Instagram Keep Screen Awake on Reels &amp; Stories** | Prevents screen timeout while watching Reels, Stories, or Live broadcasts. |
| **Instagram Meta AI Surface &amp; Prompt Purge** | Hides Meta AI search prompts, floating AI buttons, and AI assistant clutter inside Instagram. [Toggle live in Aurora X0R] |
| **Instagram MobileConfig &amp; Internal Developer Lab** | Adds a live privacy-guarded MobileConfig / Quick Experiments (QE) in-memory hook bridge, flag scanner, override studio, curated hidden feature presets, and structural Internal Developer Activity launcher inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Instagram Mute Heart &amp; UI Haptics** | Silences tactile vibration feedback on likes, double-taps, and UI interactions. |
| **Instagram Noisy Disconnect Auto-Pause Shield** | Automatically pauses Reels/Stories playback when headphones or Bluetooth audio disconnect. |
| **Instagram OLED Bedtime Comfort Veil** | Overlays a subtle warm extra-dim filter for comfortable late-night Instagram browsing. |
| **Instagram Offline Caption &amp; Hashtag Vault** | Adds an offline KazeXor vault inside the X0R Hub to store and copy reusable captions and hashtag sets. |
| **Instagram Per-App HTTP &amp; SOCKS5 Proxy Router** | Routes Instagram JVM network traffic through a user-configured HTTP or SOCKS5 proxy. |
| **Instagram Play Store update shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Instagram. |
| **Instagram Recalled DM Vault &amp; View-Once Archive** | Preserves recalled/unsent Direct Messages and View-Once media metadata locally on-device (capped at 500 entries) with 1-tap inspection inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Instagram Recents Thumbnail Privacy Shield** | Applies FLAG_SECURE to mask Instagram thumbnails in the Android Recents overview. |
| **Instagram Reels Seekbar, Speed (0.5x–2.5x) &amp; Story Freeze** | Adds custom Reels playback speed presets (0.5x–2.5x), scrub seekbar control, and Disable Story Auto-Advance so Stories never skip automatically while reading. [Off by default, toggle live in Aurora X0R] |
| **Instagram Reels Tab &amp; Distraction Declutter** | Optionally hides the Reels navigation entry for a focused, distraction-free Instagram layout. [Toggle live in Aurora X0R] |
| **Instagram Reels Touch Lock &amp; Volume-Key Controls** | Adds accidental touch guard and hardware volume-key control support during Reels playback. |
| **Instagram Side-by-Side Clone Package** | Renames package &amp; authorities to com.instagram.android.x0r ('Instagram X0R') so you can install alongside stock Instagram. |
| **Instagram Sponsored Feed &amp; Reels Stripper** | Filters sponsored ad injection requests and promo surfaces across Home Feed and Reels. [Toggle live in Aurora X0R] |
| **Instagram Stealth DM Typing Blocker** | Suppresses outbound Direct Message typing activity indicators when active. [Toggle live in Aurora X0R] |
| **Instagram Suggested Posts &amp; Follow-Button Hider** | Hides 'Suggested for you' feed cards and distracting inline Follow/Subscribe buttons. [Toggle live in Aurora X0R] |
| **Instagram Threads Cross-Promo Suppressor** | Hides Threads (Barcelona) cross-promotion badges, cards, and upsells across the feed. [Toggle live in Aurora X0R] |
| **Instagram True Black OLED Surface** | Forces pure #000000 OLED window, status bar, and navigation bar chrome across Instagram. |
| **Instagram X0R Aurora Settings Hub** | Installs the exclusive Aurora X0R v5.1 Settings Hub entry inside Instagram Settings, dynamic launcher shortcut, and opt-in floating X0R pill (default OFF) with Safe Mode, .kxprof backup, and strictly isApplied-gated controls. |
| **Instagram Zero Advertising ID &amp; Telemetry Guard** | Neutralizes Google Advertising ID lookups inside Instagram for enhanced privacy hygiene. |
| **Instagram custom app name** | Changes Instagram's launcher display name to a custom label. |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `2.2.3`

| Patch | Details |
|---|---|
| **120Hz Refresh Lock, Start Tab &amp; Mute Haptics** | Locks smooth 120Hz display refresh rate, sets your preferred initial startup tab, and optionally silences haptic vibrations.<br><sub>Options: Display refresh rate mode, Default start tab</sub> |
| **24/7 Camera Overlays &amp; Unlimited Captions** | Unlocks all camera overlays 24/7 with granular category filters, unlimited multi-line caption lengths, and quick caption templates.<br><sub>Options: Max caption lines, Max multiline caption length, Max single-line caption length</sub> |
| **35mm Half-Frame Diptych &amp; 4-Shot Photobooth** | Composes Olympus Pen F 35mm half-frame side-by-side diptychs and live 4-shot burst photobooth film strips. |
| **3D QR Friend Code, Groups Chat &amp; @Handles** | Unlocks 3D QR friend scanner, Groups chat &amp; Rollcall, displays @handles in friend lists, and adds cached @username lookup fallback. |
| **9:16 Story Card &amp; Aesthetic Text Status Studio** | Generates share-ready 9:16 Instagram/TikTok Story Cards and minimalist gradient/clock Text-Only status moments. |
| **Ad-Free History &amp; Zero-Telemetry Blocker** | Removes Nimbus history/feed ads and blocks AppsFlyer, Amplitude, Sentry, and Firebase analytics telemetry. |
| **Adaptive Wi-Fi Video Autoplay Control** | Configures Wi-Fi-only or tap-to-play video autoplay and start-muted playback to save mobile data and battery. |
| **App icon studio (35 icons)** | [35 Icons] • Visual 35-Icon Launcher Picker (Gold, 3D Pastel, Neon, Waves, Flowers, Gems &amp; Year of the Horse) live inside Settings + prevents auto icon reset |
| **Auto-Save Sent, VIP Friends &amp; Batch Exporter** | Auto-saves your sent moments and incoming VIP friends' moments, plus batch gallery exporter, HD avatar viewer/saver, offline chat transcripts, and account link export. |
| **BeReal-Style Dual-Camera PiP Studio** | Captures simultaneous front-and-rear picture-in-picture moments with customizable corner placement, border style, scale, and lens swap. |
| **Biometric App Lock &amp; Panic Privacy Blur** | Protects Locket &amp; chats with fail-closed biometric/PIN lock plus instant shake-to-lock panic screen blur. |
| **Bypass Play Integrity &amp; SSL Pinning** | Provides App Check placeholder fallback on modified builds and optional OkHttp CertificatePinner bypass. |
| **Catch Up Recap Deck &amp; 24/7 Monthly Rewind** | Unlocks the Catch Up friend recap deck and keeps Monthly Rewind accessible 24/7 all month long. |
| **CineStill 800T Halation &amp; Light Leak FX** | Applies analog CineStill 800T red halation bloom, vintage light leaks, grain, and chromatic RGB film effects. |
| **Composition Grid, Horizon &amp; Outdoor HUD** | Overlays Rule-of-Thirds / Golden Ratio grids, haptic virtual horizon level, sensor telemetry, and high-contrast outdoor HUD. |
| **Custom .cube 3D LUT Cinema Grading** | Imports and renders standard .cube 3D LUT cinema color grading files with adjustable intensity in real time. |
| **EXIF &amp; GPS Photo Privacy Scrubber** | Automatically strips GPS coordinates and camera model EXIF metadata from outgoing moments before upload. |
| **Exact Timestamps, Caption Copy &amp; Keep Awake** | Replaces vague relative times with exact clock/date timestamps, enables long-press caption copy, and keeps the screen awake while browsing. |
| **Forced-Update Skip &amp; Email Sign-In** | Skips forced version-wall prompts on patched builds and always shows the direct Email sign-in button on login. |
| **Freehand Doodle &amp; Privacy Mosaic Editor** | Draws freehand ink annotations and pixelates sensitive faces, plates, or text with adjustable privacy mosaic blocks before sending. |
| **Friend Mute, Retract Sent &amp; Secret Moment Vault** | Locally hides selected friends from feed, mutes per-friend alerts, unlocks retract/unsend on sent items, and adds offline moment search &amp; biometric vault. |
| **GPU Video Filters &amp; Retro Stamp Sync** | Syncs your active GPU film filter, retro quartz date stamp, and no-crop aspect fit seamlessly onto recorded videos. |
| **Gallery Still-Photo Upload &amp; Flash Swap** | Uploads existing still photos straight from your gallery with optional Flash-to-Gallery button swap and auto-shutter handoff. |
| **Ghost Friends Radar &amp; Locket Wrapped Studio** | Tracks inactive friend activity offline, builds Locket Wrapped stats &amp; charts, and exports Polaroid 3x3 / 9:16 / 35mm Bestie Collage posters. |
| **Global Custom .ttf/.otf Font Studio** | Applies 8 curated fonts or imported .ttf/.otf files, bold weight, and 85%–125% UI text scaling live across Locket Compose 2.2.3+ UI, widgets, and captions.<br><sub>Options: Default global app font, Crisp bold weight, UI text size scale (%)</sub> |
| **Gold Accent Palette, AMOLED &amp; Backdrop Blur** | Live Native 2.2.3+ Jetpack Compose &amp; RN theming: 12 WCAG Gold/accent swatches + custom #HEX, true-black AMOLED + 10 curated dark backdrops, 5 card/chat surface styles, Android 12+ backdrop blur, and local self star badge.<br><sub>Options: Dark backdrop theme (or #RRGGBB), Card &amp; chat surface style, Gold &amp; brand accent color (or #RRGGBB)</sub> |
| **Hardware H.264 Boomerang &amp; Photo Reels** | Encodes smooth hardware H.264 boomerang loops and multi-photo kinetic slideshow reels ready to send directly to Locket. |
| **Hide Upsells, Rollcall &amp; Streak Nudge Banners** | Declutters your feed by hiding Gold referral banners, Rollcall prompts, friend recommendation cards, and daily streak nudges. |
| **High-Clarity Media &amp; 92% JPEG Upload** | Upgrades photo resolution, 92% JPEG clarity, 1080p video capture bitrate/duration, and forces clean JPEG encoding.<br><sub>Options: Photo upload size (px), Photo JPEG quality (%), Video recording resolution, +1 more</sub> |
| **History Emoji Reactions &amp; Custom Quick-React** | Restores history emoji reactions, preserves smooth reaction particle animations on Native 2.2.3+ &amp; RN, and lets you customize your pinned quick-react emoji bar.<br><sub>Options: Custom quick-react emojis</sub> |
| **Hold-to-Torch LED &amp; Viewfinder Mic Mute** | Enables continuous hold-to-torch LED lighting on the camera icon plus a 1-tap microphone mute toggle during video capture. |
| **Home Widget Scheduler, Minimal &amp; VIP Slideshow** | Configures 1–720m widget sync interval with battery throttle, clean frameless minimal widget mode, and VIP home slideshow frames.<br><sub>Options: Widget sync interval (min), VIP Widget frame style</sub> |
| **Instant Shutter &amp; Snapshot Fallback** | Cuts camera shutter latency, adds fast preview snapshot fallback on slow HAL devices, and prevents accidental double-shutter captures. |
| **Interactive 0.5x–5x Zoom Bar &amp; Tap Stops** | Keeps the optical zoom pill always visible with hardware-clamped 0.5x–5x tap stops and a smooth interactive zoom picker.<br><sub>Options: Zoom tap stops</sub> |
| **Interactive Sticker &amp; PNG Cutout Editor** | Places, drags, pinches, and rotates custom stickers and transparent PNG cutouts right on top of your Locket canvas. |
| **Keep Deleted Lockets, Unsent Chat &amp; Screenshot** | Preserves cached deleted Moments and unsent chat messages locally, and clears FLAG_SECURE for screenshots. |
| **Landscape Viewfinder &amp; Home Gallery Preview** | Unlocks smooth landscape camera orientation rotation and shows your latest camera-roll thumbnail directly on the home viewfinder. |
| **Live Remote Config Flag Explorer** | Inspects and experiments with live Firebase Remote Config feature flags directly inside Locket Aurora Settings. |
| **Live Viewfinder Pro Color Tone Lab** | Adjusts color temperature, contrast, saturation, film fade, and live LUT preview directly on the Locket camera pipeline. |
| **Local Offline Camera Drafts Vault** | Saves unfinished photo/caption drafts locally with optional auto-archiving so you can polish and send them later. |
| **Locket Core &amp; Aurora Hub** | Firebase Release Signature Compatibility + Aurora v5.1 Spatial Glass Hub (222+ languages, Dual When ON/OFF cards, 1-Tap Scenarios &amp; Undo, Safe Mode, Live Hook Health, Crash Flight Recorder &amp; Portable .kxprof Backup). |
| **Locket Play Store update shield** | [Opt-In] • Sets manifest versionCode to Int.MAX_VALUE so Google Play never overwrites patched Locket while returning real versionCode in-app |
| **Locket custom app name** | [Opt-In] • Changes Locket's home-screen launcher label (e.g. Locket Aurora / Locket Gold) without changing package ID<br><sub>Options: Launcher app name</sub> |
| **Memories Calendar, Streak Guard &amp; Send Queue** | Browse saved moments on a visual Memories calendar with favorites, daily streak guard reminders, and a scheduled Locket send queue. |
| **Native UI Polish &amp; Upload Size HUD** | Adds live JPEG/MP4 upload payload size HUD diagnostics and native UX polish toggles (QR tooltips, username suggestions, festive icon). |
| **No-Crop Gallery Blur Fit &amp; Polaroid Frame** | Fits vertical and wide gallery photos cleanly inside square Locket frames with blurred backdrop padding or classic Polaroid borders. |
| **Optical 0.5x Fisheye, Bokeh &amp; Auto-HDR FX** | Simulates 0.5x fisheye wide-angle distortion, creamy optical lens bokeh, and balanced local Auto-HDR tone mapping. |
| **Poll, Streak, Live Badges &amp; Music/Weather Spoofer** | Adds interactive Poll/Streak/Zodiac caption cards, live battery/love-days/music photo badges, custom Now-Playing Music &amp; 12-Zodiac spoofers, reliable Weather/Location spoofing, and offline caption/music history. |
| **Pro Exposure EV, Focus Ring &amp; Night Boost** | Adds live viewfinder EV exposure slider, tap focus ring HUD, low-light night boost, smooth autofocus, and optical distortion correction. |
| **Real-Time GPU Film Filters &amp; Recipe Book** | 15 real-time GPU iOS/film viewfinder filters, Fujifilm-style Film Recipe Book (8 curated looks + .kxfilm share codes), Pro-Mist glow, Leica frames, and Laplacian Best-Shot sharpness ranker.<br><sub>Options: Default live camera filter, Filter blend intensity (%)</sub> |
| **Rear Camera Default &amp; Unmirrored Selfie** | Optionally launches directly onto the rear lens and unmirrors front-camera selfies so text reads naturally. |
| **Recents Thumbnail &amp; Lockscreen Push Shield** | Blanks Locket previews in Android Recents and redacts sender/caption content on lockscreen push notifications. |
| **Retro Film Date Stamp &amp; EXIF Signature** | Stamps authentic quartz film dates and real EXIF lens/focal-length/ISO camera signatures onto captured moments.<br><sub>Options: Date stamp style, Date stamp corner, Date stamp LED color</sub> |
| **Selfie Screen Flash &amp; Viewfinder Brightness** | Adds a warm/cool soft-box front screen flash for low-light selfies and automatic viewfinder brightness boost. |
| **Silent Shutter &amp; Mechanical Shutter Sounds** | Silences forced OEM shutter sounds or plays crisp mechanical film-camera shutter audio profiles (Leica / Nikon / Polaroid). |
| **Smooth Camera UI &amp; Photo Resolution Cap** | Boosts viewfinder UI frame smoothness and lets you cap high-megapixel camera captures for fast, crisp uploads. |
| **Stealth Moment &amp; Chat Ghost Mode** | Views friends' Locket moments and direct chats discreetly with manual mark-as-seen control. |
| **Unlock Locket Gold &amp; Anytime Unsend** | Unlocks Locket Gold entitlement locally and enables Undo Send for chat messages past the 24-hour window. |
| **Video Slow-Mo, 2x Speed, BGM &amp; Voice FX** | Controls video export speed (slow-motion / 2x), mute audio export, fun Voice FX presets, and custom MP3/M4A background music mixing. |
| **Vietnamese Viral &amp; Seasonal Caption Packs** | Adds curated caption presets, keeps holiday/seasonal overlays unlocked year-round, and includes the Vietnamese viral caption pack. |
| **Volume-Key Zoom, Self-Timer &amp; Remote Shutter** | Binds hardware volume buttons to optical zoom or capture, adds a 1–60s self-timer, Bluetooth headset remote shutter, and shake gestures.<br><sub>Options: Volume rocker action, Default self-timer (s)</sub> |
| **Watermark-Free Moment &amp; Clean Share Downloads** | Downloads any photo or MP4 video moment directly in full quality without Locket share watermarks. |
| **Widget Privacy Blur, Quick Tiles &amp; Encrypted Backup** | Adds tap-to-shuffle &amp; privacy blur on home widgets, Quick Settings tiles, launcher shortcuts, and encrypted .zaxor backup. |
| **Zero-Recrop Square Video Passthrough** | Preserves crisp square video quality without destructive double-recropping or aggressive re-compression. |
| **iOS-Smooth History &amp; 120Hz FlashList Gallery** | Unlocks fluid iOS-style history scrolling, 120Hz FlashList grid rendering, and expanded 60-month history cache &amp; friend limits. |

---

## Messenger (com.facebook.orca)

<img src="https://publicmetadata.co.uk/com.facebook.orca" width="48" height="48" alt="">

**Supported versions:** `590.0.0.61.199`

| Patch | Details |
|---|---|
| **Accidental call confirmation prompt** | Shows a localized confirmation dialog before starting an audio or video call so accidental taps never ring anyone. [Toggle in Settings: Live] |
| **Anti-expiry version code guard** | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to stop Play Store auto-updates while preserving Messenger's real versionCode for its own internal self-reads (AppComponentManager/JobScheduler/ACRA).<br><sub>Options: Spoofed versionCode</sub> |
| **Auto-archive played voice notes** | Automatically saves each voice message you play to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated). [Toggle in Settings: Live] |
| **Auto-collapse bottom bar on scroll** | Enables Messenger's native scroll-away behavior so the bottom navigation bar smoothly hides as you scroll down your chat list (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Biometric &amp; PIN app lock** | Adds an opt-in non-root BiometricPrompt &amp; device-PIN lock with a fail-closed FLAG_SECURE shield that automatically re-locks after backgrounding (immune to Master Pause). [Toggle in Settings: Live] |
| **Block Meta AI thread initiation** | Stops direct conversations with Meta AI and AI bots from opening via search, links, or the chat list. [Toggle in Settings: Live] |
| **Block Meta Audience Network SDK** | Disables Meta Audience Network ad SDK activities in Messenger's manifest so third-party ad activities cannot launch. |
| **Block Meta client analytics telemetry** | Stops Analytics2 upload services/receivers (releasing starter wakelocks cleanly), in-process upload starters, and native XAnalytics flush timers. [Toggle in Settings: Live] |
| **Blur behind menus (Android 12+)** | Adds native GPU backdrop blur behind long-press message/chat menus, popup sheets, and dialogs on Android 12+. [Toggle in Settings: Live] |
| **Bypass forced passkey login nag** | Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval. [Toggle in Settings: Live] |
| **Clean tracking URLs** | Unwraps l.facebook.com / l.messenger.com link shims and strips fbclid, utm_*, igsh, si, and referral tracking parameters before opening clicked links. [Toggle in Settings: Live] |
| **Clear unread tab badge counters** | Hides red unread dots and badge counters on bottom navigation tabs and the top Facebook button. [Toggle in Settings: Restart] |
| **Clone package authority &amp; IPC shim** | Fixes encrypted backup prefs, TAM attachment authority checks, and push dedup provider URIs so renamed/cloned Messenger copies run cleanly. [Always active when applied] |
| **Coexist beside official Meta suite** | Namespaces shared Meta signature permissions in AndroidManifest and DEX so patched Messenger installs cleanly beside Facebook and other Meta apps without breaking component security. |
| **Confirm before quick reaction (Like 👍)** | Shows a confirmation dialog before sending accidental Hot Like / thumbs-up quick reactions in chats. [Toggle in Settings: Live] |
| **Custom home header** | Replaces the Messenger wordmark at the top of the chat list with your own custom title and optional centering. [Toggle in Settings: Live] |
| **Declutter Friend Request prompts** | Hides inline Friend Request cards inside the main chat list. [Toggle in Settings: Restart] |
| **Declutter People You May Know cards** | Hides People You May Know suggestion sections at the top and bottom of your inbox. [Toggle in Settings: Restart] |
| **Declutter Search suggestion rows** | Removes null-state Suggested sections and People You May Know rows inside Messenger Search. [Toggle in Settings: Live] |
| **Direct Story media saver** | Adds Messenger's native Save option to the More options menu AND a floating ↓ HD multi-quality Story downloader with live file-size estimation (Original / High / Compact SD / Cover) on photo and video stories. [Toggle in Settings: Live] |
| **Direct external Gallery picker bridge** | Routes external Gallery/Photos picker intents directly through Fragment.startActivityForResult so tapping Photos/Gallery always launches cleanly on re-signed builds. |
| **Disable disappearing messages swipe-up** | Prevents accidental upward overscroll gestures inside a chat from toggling disappearing messages mode. [Toggle in Settings: Live] |
| **Enable chat heads &amp; split screen** | Unlocks Chat Heads and Android 11+ Native Bubbles (with Bubble keyboard inset fix) and enables full Android multi-window split-screen support in AndroidManifest. [Toggle in Settings: Restart] |
| **Exact message timestamps (HH:mm:ss &amp; timezone)** | Displays exact sent hour:minute:second (HH:mm:ss) and configurable contact timezone under chat messages, plus exact recall time (HH:mm:ss) on recalled messages and Vault entries. [Toggle in Settings: Live] |
| **Expanded full-height peek preview** | Expands the long-press chat preview sheet to 65% of screen height with drag-to-scroll support. [Toggle in Settings: Live] |
| **Extended character limit for Notes** | Raises the 60-character limit in Messenger Notes up to 500 characters (configurable live in Messenger Aurora: 60 / 120 / 250 / 500). [Toggle in Settings: Live]<br><sub>Options: Default Note character limit</sub> |
| **Fix videos that won't send (xHE-AAC)** | Transparently re-encodes xHE-AAC audio tracks to AAC-LC using Android MediaCodec so shared and picked videos always send cleanly. [Toggle in Settings: Live] |
| **Fluid horizontal chat slide transitions** | Applies smooth iOS-style horizontal slide animations when opening and closing conversations without breaking chat heads or bubbles. [Toggle in Settings: Live] |
| **Ghost read-receipt shield** | Prevents Messenger from sending 'Seen' read receipts in both standard and E2EE MSYS chats while preserving manual Mark as read and local unread clearing. [Toggle in Settings: Live] |
| **Hide AI unread summaries** | Hides Meta AI 'Summarize N unread messages' floating pills, unread divider summary links, and inbox summary pills. [Toggle in Settings: Live] |
| **Hide Create story tile** | Removes the Create story tile at the start of the stories and notes row (588/589 dynamic parameter discovery). [Toggle in Settings: Live] |
| **Hide Facebook buttons &amp; shortcuts** | Hides cross-app Facebook toolbar buttons, Marketplace/FB drawer shortcuts, profile links, and share-to-Facebook buttons. [Toggle in Settings: Restart] |
| **Hide Instants + button** | Hides the floating Instants/Quicksnap + button on the right edge of your chat list and under chat heads. [Toggle in Settings: Live] |
| **Hide chosen chats from list** | Lets you hide selected conversations from the main inbox list and unhide them anytime inside the Messenger Aurora Vault. [Toggle in Settings: Live] |
| **Hide growth &amp; notes upsell prompts** | Hides growth promotion cards and repetitive Notes NUX upsell bottom sheets. [Toggle in Settings: Restart] |
| **Hide stories and notes tray** | Hides the horizontal Stories and Notes tray at the top of the Chats inbox. [Toggle in Settings: Restart] |
| **Hide strangers in Search** | Removes non-contact strangers and More People suggestions from Messenger Search results. [Toggle in Settings: Live] |
| **Icon-only bottom navigation bar** | Removes text labels beneath bottom navigation icons while keeping accessibility descriptions intact. [Toggle in Settings: Restart] |
| **Incognito Story viewer mode** | Prevents Messenger from reporting Story views back to Meta servers. [Toggle in Settings: Live] |
| **Inline message translator** | Surfaces a quick Translate (X0R) action when long-pressing text messages with VI/EN/JA/KO/ZH target selection, local caching, and optional pinned [Translated] badges below bubbles. [Toggle in Settings: Live] |
| **Invisible online presence mode** | Hides your online presence across MSYS, DGW PresenceWriteRequest, and MQTT /set_client_settings while keeping other people's green active dots visible. [Toggle in Settings: Live] |
| **Keep taps in chat preview** | Prevents accidental taps on the long-press chat preview from opening the chat and sending Seen so you can safely scroll and interact inside the preview. [Toggle in Settings: Live] |
| **Launch chat URLs in external browser** | Opens clicked web links in your default external browser instead of Messenger's built-in in-app browser. [Toggle in Settings: Live] |
| **Local consent-based call audio recorder** | Records both sides of voice and video calls via WebRTC Java audio threads into WAV files saved under Recordings/Messenger Calls with a floating Record/Stop pill. [Toggle in Settings: Restart] |
| **Long-press peek thread preview** | Enables Messenger's long-press chat preview so you can peek at messages without marking them read (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Lossless original-quality photo uploader** | Sends photos at maximum Ultra-HD quality (lossless JPEG passthrough + 98% anti-drop encoding for PNG/WebP/HEIC/4K, disabling UIT v1/v2 &amp; Jarvis quality throttling and raising PhotoQuality floor to 4096px). [Toggle in Settings: Live] |
| **Lossless zero-reencode video passthrough** | Keeps original video quality via zero-reencode passthrough (safe 24.5 MB anti-drop ceiling) and forces IS_HD high-bitrate encoding for larger videos so uploads stay crisp without dropping. [Toggle in Settings: Live] |
| **Mark as read button in chat** | Adds a floating blue checkmark button in chat: tap to mark the conversation read locally without sending Seen, or long-press to confirm sending a remote Seen receipt while Hide read receipts is active. [Toggle in Settings: Live] |
| **Mark chats read locally when opened** | Marks conversations read locally on your phone (clearing bold text and badge counts) whenever Hide read receipts holds back Seen on chat open. [Toggle in Settings: Live] |
| **Markdown bold &amp; italic chat composer** | Adds Bold and Italic Unicode formatting actions to the text selection menu inside Messenger's composer. [Toggle in Settings: Live] |
| **Material You dynamic theme** | Re-tints Messenger's dark surfaces and Mig DarkColorScheme with your Android 12+ Material You Monet wallpaper palette (graceful tinted palette on API 26-30) with zero hot-path overhead. [Toggle in Settings: Live] |
| **MediaView one-tap HD saver** | Adds a floating HD download button inside Messenger's fullscreen media viewer to save original photos and videos directly to Download/Zaxor/Messenger/ without root. [Toggle in Settings: Live] |
| **Messenger 120Hz display refresh lock** | Requests your chosen display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows with zero extra DEX hooks. [Toggle in Settings: Live] |
| **Messenger Aurora Settings Hub** | Adds the bilingual (Vietnamese/English) 'Messenger X0R' control hub inside Messenger Settings, optional ⚙ X0R quick pill on Chats, launcher dynamic shortcut, and zaxor-messenger://settings deep link with live search, Master Pause, CrashGuard safe mode, Message Log viewer, and JSON backup/restore.<br><sub>Options: Default settings language</sub> |
| **Messenger MobileConfig &amp; Internal Developer Lab** | Adds a live privacy-guarded MobileConfig / Quick Experiments (QE) in-memory hook bridge, flag scanner, override studio, curated hidden Messenger presets, and structural Internal Developer Activity launcher inside Messenger X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Messenger True Black OLED Surface** | Applies pure #000000 AMOLED backgrounds, status bar, and navigation bar in Dark Mode at the Activity window layer with zero hot-path Context.getColor CPU overhead. [Toggle in Settings: Live] |
| **Messenger side-by-side clone package** | Renames Messenger's package name, providers, permissions, shortcuts, and self-targeted intents so a second independent Messenger copy installs cleanly beside stock Messenger. [Opt-in]<br><sub>Options: Cloned package name, Cloned app label</sub> |
| **Mini Chat rotation &amp; detach guard** | Clamps floating Chat Head / Mini Chat coordinates inside current screen bounds after portrait-landscape rotation or foldable resize, and automatically clears saved overlay state on window detach. [Toggle in Settings: Live] |
| **Multi-select batch message unsend** | Populates the neutral 'Pick more' action in Messenger's Unsend dialog so you can select and unsend multiple own messages in one batch. [Toggle in Settings: Live] |
| **Native Android system emoji renderer** | Renders emoji using your phone's native system emoji font instead of Meta's bundled emoji while keeping Messenger's Like thumb intact. [Toggle in Settings: Restart] |
| **Native floating tab bar** | Enables Messenger's built-in floating pill navigation bar and overlay container using structural M4TabNavigationFragment discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **On-device local read-state sync** | Clears bold unread indicators and unread badge counts locally on your phone when tapping Mark as read without notifying the sender, persisting across restarts and resetting on new messages or Mark as unread. [Toggle in Settings: Live] |
| **Open settings from logo &amp; menu** | Lets you long-press the top Chats wordmark or Menu header title to open the Messenger Aurora Control Hub directly. [Toggle in Settings: Live] |
| **Phishing &amp; punycode link guard** | Inspects clicked URLs offline after unwrapping link shims and warns before opening Punycode (xn--), Cyrillic homographs, raw IP links, shorteners, or bank/Meta lookalike domains. [Toggle in Settings: Live] |
| **Pin inbox search bar permanently** | Keeps the full search bar at the top of your chat list instead of collapsing it into a toolbar icon (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Pin more chats locally** | Raises Messenger's pinned-conversation cap up to 20 chats locally and keeps overflow pinned chats ordered right below server pins (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Preserve classic floating chat heads** | Prevents Messenger from demoting the chat notification channel importance to silent and automatically restores pop-ups unless lowered manually. [Toggle in Settings: Live] |
| **Purge Meta AI surfaces &amp; KillSwitches** | Suppresses Meta AI floating FAB, AI/MUSE tabs, toolbar entry, drawer shortcuts, @mention/slash AI suppliers, search hint promos, and dynamic Meta AI MobileConfig flags. [Toggle in Settings: Live / Restart for tabs] |
| **Re-signed Meta trust &amp; family link bridge** | Restores self-certificate identity and push verification on re-signed Messenger builds and enables standard Android fallback launching for Threads and Instagram links. |
| **Recalled message vault (keep all unsent messages)** | Keeps recalled text, photos, videos, voice notes, stickers, files, and links visible in-chat with a crimson [Recalled] badge, restores inbox previews, and archives recalled items into a searchable on-device Vault Studio. [Toggle in Settings: Live] |
| **Repair chat-head inline video playback** | Uses TextureView over SurfaceView for videos in chat heads and Groot players to prevent black or stuck video frames (null-safe). [Toggle in Settings: Live] |
| **Secure chat &amp; hide in Recents** | Applies FLAG_SECURE to Messenger activities to blank chat previews in Android Recents and block unauthorized screen capture. Conflict-aware with Allow screenshots. [Toggle in Settings: Live] |
| **See-through floating tab bar** | Applies configurable frosted translucency (30%-85%) to Messenger's floating tab bar fill, hairline border, and shadows while keeping active icons crisp. [Toggle in Settings: Live] |
| **Show 40-character recovery code** | Restores the 40-character recovery code row inside end-to-end encrypted Message Storage settings (resolved dynamically from FRSC strings). [Toggle in Settings: Live] |
| **Silent delivery receipt blocker** | Prevents Messenger from publishing /t_dr_batch delivery receipts after draining the batch safely (no queue pile-up). [Toggle in Settings: Live] |
| **Smart auto-reply &amp; quiet mode** | Automatically replies to incoming messages matching your keyword rules or active Quiet Mode schedule via standard Android RemoteInput direct-reply with per-thread cooldown and anti-loop protection. [Toggle in Settings: Live] |
| **Stealth typing status blocker** | Prevents others from seeing 'Typing...' in both regular and E2EE MSYS conversations. [Toggle in Settings: Live] |
| **Stop MQTT telemetry** | Drops MQTT telemetry topics (/mqtt_health_stats, /fbns_exp_logging, /t_rtc_log) and switches health keepalives to plain pings. [Toggle in Settings: Live] |
| **Stop Meta PhoneID sync** | Stops cross-app Meta PhoneID package enumeration and ordered broadcasts between Meta apps. [Toggle in Settings: Live] |
| **Strip AI sticker creation tools** | Hides AI-generated sticker tabs and GenAI sticker suggestion rows in the sticker tray. [Toggle in Settings: Restart] |
| **Strip Messenger inbox sponsor units** | Filters sponsored ad threads (AdContextData) directly out of the Messenger inbox list on Messenger 588/589+. [Toggle in Settings: Live] |
| **Strip Stories bottom navigation tab** | Removes the Stories tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Strip in-thread sponsor promos** | Hides QuickPromotion banners inside open conversations. [Toggle in Settings: Restart] |
| **Strip inbox promo banners** | Hides QuickPromotion banners in your Messenger thread list. [Toggle in Settings: Restart] |
| **Strip photo GPS &amp; EXIF before send** | Losslessly strips GPS coordinates, camera make/model, serial number, timestamps, IPTC, and XMP metadata from JPEG photos before sending while preserving image pixels and orientation. [Toggle in Settings: Live] |
| **Swipe between bottom tabs** | Wraps Messenger's main tab host so you can swipe left and right cleanly across bottom navigation tabs while respecting horizontal Stories carousels. [Toggle in Settings: Live] |
| **Translucent blurred chat bars** | Upgrades the in-chat header and floating composer into live GPU-refractive iOS 27.3 RC Liquid Glass on Android 12+ with multi-layer specular frosted glass fallback on Android 8-11. [Toggle in Settings: Live] |
| **Typing indicator in chat list** | Shows 'typing...' directly over a conversation's last message in your inbox list without opening the chat (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Use system or custom font** | Replaces Meta's bundled Optimistic and Roboto typefaces across Messenger's layout, repository, Roboto loader, and composer EditText with your system or custom .ttf/.otf font. [Toggle in Settings: Restart] |
| **Voice message quick-save button** | Hooks Messenger's message More/context menu params so voice messages expose a direct non-root Save audio action into Music/Messenger. [Toggle in Settings: Live] |
| **X0R 1-tap smart cache cleaner** | Measures Messenger's bloated image/video cache directories and reclaims storage in one tap via a Liquid Glass sheet while 100% preserving login and X0R Recalled Vault. [Toggle in Settings: Live] |
| **X0R Auto-mute inline chat videos** | Automatically mutes MediaPlayer volume on inline chat videos so accidental taps never blast audio in public or offices. [Toggle in Settings: Live] |
| **X0R Avatar HD zoom &amp; saver** | Lets you view and download full-resolution profile avatars through the Liquid Glass quality downloader with real file-size probing. [Toggle in Settings: Live] |
| **X0R Batch chat select &amp; restricted alerts** | Enables bulk chat selection workflows and restores local alerts for conversations in your Restricted list. [Toggle in Settings: Live] |
| **X0R Block in-app update nags** | Suppresses Messenger's in-app Play Core update prompts so your patched installation runs without update nags. [Toggle in Settings: Live] |
| **X0R Clean copy (Strip invisible trackers &amp; formatting)** | Automatically strips invisible zero-width tracking characters (ZWSP/BOM) and tracking URL parameters when copying text from Messenger. [Toggle in Settings: Live] |
| **X0R Clean inbox subtabs &amp; anti-spinner** | Hides cluttered All/Unread/Groups/Channels inbox subtabs and automatically removes Messenger's stuck 'Loading more chats' pagination spinner. [Toggle in Settings: Live] |
| **X0R Clipboard image paste bridge** | Adds a one-tap bridge to paste copied images directly from the Android clipboard into your Messenger chat. [Toggle in Settings: Live] |
| **X0R Compact inbox row density** | Reduces excess vertical row padding in the chat list so more conversations fit comfortably on screen at once. [Toggle in Settings: Live] |
| **X0R Custom app name (Standard or Clone)** | Renames Messenger's home-screen launcher label independently (e.g., Notes, Work Chat, Messenger X0R) even without cloning the package. [Packaging option: static]<br><sub>Options: Custom launcher name</sub> |
| **X0R Custom chat audio studio** | Plays your custom notification chime or open-chat sound whenever a new message arrives in the active conversation. [Toggle in Settings: Live] |
| **X0R Custom double-tap gesture** | Prevents accidental double-tap heart reactions while scrolling chat history or switches double-tap priority to copy/translate. [Toggle in Settings: Live] |
| **X0R Custom launcher app icon** | Replaces Messenger's launcher icon with a custom PNG icon path on your device for personalization or home-screen disguise. [Packaging option: static]<br><sub>Options: Custom PNG icon path (optional)</sub> |
| **X0R Deep telemetry &amp; Wi-Fi scan firewall** | Blocks Messenger from reading nearby Wi-Fi scan results and returns a zeroed, limit-ad-tracking advertising ID. [Toggle in Settings: Live] |
| **X0R Disable auto-playing GIFs &amp; animated stickers** | Stops GIFs and animated sticker loops from playing automatically in chats to save battery and reduce distraction. [Toggle in Settings: Live] |
| **X0R Disable rich URL link previews** | Prevents generating or fetching rich link preview cards in chats to save mobile data and prevent preview-fetcher IP/metadata leaks. [Toggle in Settings: Live] |
| **X0R E2EE pinned message banner** | Displays a compact floating pinned-message bar at the top of end-to-end encrypted conversations with one-tap view, copy, and unpin. [Toggle in Settings: Live] |
| **X0R Encrypted Vault backup (AES-256)** | Exports your Recalled Message Vault into a password-protected PBKDF2 + AES-256-GCM .x0r backup file under Download/Zaxor/Messenger/Backups/. [Toggle in Settings: Live] |
| **X0R Ephemeral capture &amp; stealth screenshot** | Unlocks screen capture, unlimited View-Once replay, and automatic X0R Vault archiving on View Once / ephemeral media while suppressing Android 14+ and legacy screenshot detection alerts. [Toggle in Settings: Live] |
| **X0R Free landscape rotation** | Unlocks full-sensor landscape rotation on Messenger activities via manifest orientation unlock and safe ActivityLifecycleCallbacks. [Toggle in Settings: Live] |
| **X0R Free voice playback speed (0.75x-3.0x)** | Unlocks custom voice note playback speeds from 0.75x up to 3.0x via Android MediaPlayer PlaybackParams with a Liquid Glass speed picker. [Toggle in Settings: Live] |
| **X0R Hide Active Now green-dot carousel** | Hides the horizontal Active Now online friends bar while optionally keeping Stories intact. [Toggle in Settings: Live] |
| **X0R Hide Broadcast Channel &amp; Community suggestions** | Removes unsolicited Broadcast Channel and Community recommendation cards from inbox and search. [Toggle in Settings: Live] |
| **X0R Hide Marketplace inbox banners** | Hides Marketplace commerce folder banners and promotional cards cluttering the main inbox. [Toggle in Settings: Live] |
| **X0R Hide Reels &amp; Watch tab badges** | Suppresses Reels and Watch promotional badges and notification dots across navigation tabs and inbox surfaces. [Toggle in Settings: Live] |
| **X0R Incognito keyboard (No keyboard learning)** | Sets Android's IME_FLAG_NO_PERSONALIZED_LEARNING on Messenger's chat composer so Gboard and Samsung Keyboard never learn or cache your private chat words. [Toggle in Settings: Live] |
| **X0R Independent Messenger font scale** | Customizes text size (85%-130%) exclusively inside Messenger without changing your phone's global font scale. [Toggle in Settings: Live] |
| **X0R Inline floating video player** | Plays shared YouTube, TikTok, Instagram Reel, and Facebook Watch links in a floating window over your chat after phishing safety checks pass. [Toggle in Settings: Live] |
| **X0R Keep screen awake while reading chats** | Applies FLAG_KEEP_SCREEN_ON while reading long conversations or documents inside Messenger and releases it automatically on exit. [Toggle in Settings: Live] |
| **X0R Keyword message shield** | Masks live chat messages matching your custom diacritic-insensitive keyword list to block spoilers or unwanted spam. [Toggle in Settings: Live] |
| **X0R Liquid Glass chat quick-dock** | Adds an optional (default OFF) compact floating ✦ X0R Liquid Glass pill for 1-tap access to Notes, Reminders, Quick Macros, Any File Picker, Cache Cleaner, and AES-256 Vault Backup. [Toggle in Settings: Live] |
| **X0R Liquid Glass custom accent color studio** | Customizes X0R Liquid Glass borders, glow badges, and controls live using 8 luxury palettes or any custom #RRGGBB hex code. [Toggle in Settings: Live] |
| **X0R Live call subtitles &amp; car bridge** | Provides an on-device live subtitle overlay for calls plus Android Auto and MicroG/GmsCore compatibility flags. [Toggle in Settings: Live] |
| **X0R Live system diagnostics cockpit (Zero PII)** | Adds a Liquid Glass diagnostics dashboard displaying live applied patch count, heap memory, Vault stats, and 1-tap redacted report copy. [Toggle in Settings: Live] |
| **X0R Message action menu editor** | Filters unused long-press message actions by label right out of Messenger's action builder list to keep your menu clean and thumb-friendly. [Toggle in Settings: Live] |
| **X0R Message follow-up reminder** | Schedules local follow-up reminder notifications (15m / 1h / 3h / Tomorrow 08:00) via a Liquid Glass sheet so you never forget important messages. [Toggle in Settings: Live] |
| **X0R Native camera &amp; longer Story bridge** | Adds a quick native system camera launcher for sharper photos/videos and raises client-side Story video duration ceilings. [Toggle in Settings: Live] |
| **X0R Per-chat biometric vault lock** | Locks individual private conversations behind an opaque privacy curtain requiring biometric or device PIN verification before displaying messages. [Toggle in Settings: Live] |
| **X0R Per-chat custom wallpaper** | Applies a custom local gallery image as a per-conversation chat wallpaper with an automatic dark readability scrim. [Toggle in Settings: Live] |
| **X0R Per-contact private notes** | Saves encrypted-private on-device notes per conversation (phone numbers, addresses, birthdays, orders) via a Liquid Glass notepad sheet. [Toggle in Settings: Live] |
| **X0R Pre-send photo anti-fraud watermark** | Stamps a customizable diagonal anti-theft / ID-verification watermark directly onto outgoing photos before send via a Liquid Glass Studio. [Toggle in Settings: Live] |
| **X0R Prevent accidental pocket voice recordings** | Guards the composer microphone trigger against brief accidental brushes so you never send 1-second pocket audio clips. [Toggle in Settings: Live] |
| **X0R Privacy anti-peep blur mode** | Applies a 1-tap Liquid Glass privacy blur shield over Messenger in public places or screen recordings with a 5-second tap-to-peek toggle. [Toggle in Settings: Live] |
| **X0R Quick macros &amp; slash commands** | Expands custom slash triggers (/stk, /dc, /calc 250000*4) inline in the chat composer and adds a Liquid Glass quick-reply snippet sheet. [Toggle in Settings: Live] |
| **X0R Quicksnap photo saver &amp; Daily Replay Vault** | Automatically archives every received/viewed Quicksnap photo into a per-day vault (YYYY-MM-DD) so you can replay all photos from today or any past day and export them to Gallery. [Toggle in Settings: Live] |
| **X0R Scheduled message dispatch queue** | Queues timed local message dispatches with automatic clipboard staging and high-priority send reminders at your chosen time. [Toggle in Settings: Live] |
| **X0R Send any file attachment** | Unlocks Android's system document picker to attach and send arbitrary file formats (.zip, .pdf, .apk, .mp3, .docx) into Messenger chats. [Toggle in Settings: Live] |
| **X0R Sensitive data leak guard (CCCD / Card / OTP)** | Detects payment card numbers (Luhn verified), 12-digit Vietnam CCCD IDs, and bank OTP codes offline in the chat composer before sending, with 1-tap redaction. [Toggle in Settings: Live] |
| **X0R Silent incoming call shield** | Silences incoming call ringing, vibration, and full-screen interruptions while preserving a quiet call notification. [Toggle in Settings: Live] |
| **X0R Stealth hide contact avatars** | Hides contact profile pictures in the inbox and chat headers for public-space privacy or clean screen recordings. [Toggle in Settings: Live] |
| **X0R Story freeze at end** | Holds the current Story on screen when its timer completes instead of auto-advancing to the next person, while preserving manual taps and swipes. [Toggle in Settings: Live] |
| **X0R Stranger first-send guard** | Guards the first outgoing message to non-friend contacts behind an explicit confirmation step to prevent accidental sends. [Toggle in Settings: Live] |
| **X0R Strip Meta ad-attribution parameters** | Removes extended Meta ad-attribution query parameters (mibextid, sfnsn, fb_source, fb_action_ids, __cft__, __tn__, ref) from outbound links. [Toggle in Settings: Live] |
| **X0R Thread time-machine jump** | Adds a one-tap jump to the oldest loaded message in the active conversation without endless manual scrolling. [Toggle in Settings: Live] |
| **X0R True OLED black system bars** | Applies pure #000000 status and navigation bars on Messenger windows for seamless AMOLED and Liquid Glass immersion. [Toggle in Settings: Live] |
| **X0R Universal view-once composer** | Enables the View-Once ephemeral photo capability across all chats where Messenger normally hides the option. [Toggle in Settings: Live] |
| **X0R Unlock Meta One app icons** | Unlocks all 7 built-in Meta One custom launcher icons (Classic Blue, Vaporwave, Fab, Chill, Lovely, Fierce, Dreamy) plus Default, blocks background auto-revert, and adds a live switcher in X0R Settings. [Toggle in Settings: Live] |
| **X0R Unlock all hidden &amp; Meta One features** | Unlocks hidden Messenger features and Meta One paywall surfaces (Branded Chat Themes, native Accent Color, per-chat Fonts, Early Access, Quicksnap, Third-Party Chats, Custom Reactions, Status Pog) with quick-launchers in X0R Hub. [Toggle in Settings: Live] |
| **X0R VIP contact presence radar** | Tracks locally chosen VIP contacts and logs their latest observed activity with cooldown-protected alerts. [Toggle in Settings: Live] |
| **X0R Vault HTML evidence exporter (Print PDF)** | Exports your Recalled Message Vault into a styled, XSS-safe, print-ready A4 .html evidence dossier under Download/Zaxor/Messenger/Exports/. [Toggle in Settings: Live] |
| **X0R Vault retention &amp; auto-prune policy** | Configures automatic retention hygiene (Forever / 30 days / 90 days) for your local Recalled Message Vault via a Liquid Glass sheet. [Toggle in Settings: Live] |

---

## Netflix (com.netflix.mediaclient)

<img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="48" height="48" alt="">

**Supported versions:** `9.95.0 build 3 74836`

| Patch | Details |
|---|---|
| **1-Tap Child Player Touch Lock** | Adds a 1-tap touch lock overlay to prevent accidental screen taps during playback. |
| **120Hz Refresh Rate Lock** | Locks 60Hz, 90Hz, or 120Hz display refresh rate for smoother browse scrolling.<br><sub>Options: Default refresh rate mode</sub> |
| **382 Hidden Genre Codes &amp; IMDb/TMDB** | Explores 382 secret Netflix micro-genre category codes offline with Surprise Me randomizer and 1-tap IMDb/TMDB/SubDL lookup. |
| **AV1, HDR10 &amp; Dolby Vision Unlocker** | Unlocks hardware AV1, HDR10, Dolby Vision, and AV1 HDR10+ profiles, plus 1-tap Force SDR and Cinema Stats HUD.<br><sub>Options: Enable AV1 codec, Enable HDR10, Enable Dolby Vision, +2 more</sub> |
| **Ad-Free Video &amp; Ad Break Skipper** | Skips pre-roll, mid-roll, and post-roll video ad breaks cleanly. |
| **Always-On Picture-in-Picture (PiP)** | Forces Picture-in-Picture mode to remain available across all titles and plans. |
| **Artwork Cache Cleaner &amp; Error 12001 Fix** | Symlink-safe artwork cache cleaner preserving DRM &amp; offline downloads, plus 1-tap Soft Reload for Error 12001. |
| **Auto-Select Default Profile** | Automatically selects your saved Netflix profile on app launch.<br><sub>Options: Cold launch only</sub> |
| **Background Audio Playback** | Keeps audio playing in the background with optional Auto-Pause on Screen Off. |
| **Block Promotional Push Alerts** | Blocks promotional push notifications and notification permission nag dialogs. |
| **Block UMA Promo &amp; Upsell Popups** | Suppresses server-pushed UMA promotional dialogs and subscription upsell popups.<br><sub>Options: Also block critical/blocking UMAs</sub> |
| **Bypass Forced Version Updates** | Bypasses forced version-upgrade walls and app expiration lockouts on patched builds. |
| **Cinema Loudness Boost &amp; 5-Band EQ** | Hardware LoudnessEnhancer dialogue boost (+3 to +15 dB), 5-Band Cinema EQ (API 28+), and Night DRC.<br><sub>Options: Default volume boost gain (dB), Default Cinema Audio DSP preset</sub> |
| **Cinema Night Filter &amp; Dark-Scene Lift** | Warm blue-light night filter, Dark-Scene Brightness Lift (+15/+30/+45%), and Extra-Dim OLED blackout.<br><sub>Options: Default Extra-Dim strength, Default blue-light tint</sub> |
| **Custom Browse Typography Scale** | Adjusts browse UI typography scale cleanly (85%–125%) without breaking Widevine L1. |
| **Custom Double-Tap Seek Duration** | Sets exact double-tap forward and backward seek intervals (5s–30s).<br><sub>Options: Default double-tap seek step</sub> |
| **Custom Player Controls Timeout** | Customizes how long player HUD controls remain visible before auto-hiding.<br><sub>Options: Default controls auto-hide timeout</sub> |
| **Custom Player Orientation Lock** | Lets you lock player orientation (landscape, reverse-landscape, or sensor).<br><sub>Options: Default player orientation lock</sub> |
| **Custom Press-and-Hold Speed** | Customizes the temporary press-and-hold playback speedup rate (1.5x–3.0x).<br><sub>Options: Default press-and-hold speed</sub> |
| **Custom Subtitle Studio &amp; Dual Subs** | External .srt/.vtt and Dual Subtitles studio, [CC/SDH] noise cleaner, HyperOS anti-dim guard, and custom font/size/opacity.<br><sub>Options: Default subtitle color, Default subtitle font size (%), Default subtitle vertical bottom margin (%), +1 more</sub> |
| **Declutter Home Feed &amp; Anti-Spoiler Blur** | Filters noisy Home feed rows (Podcasts, Vertical Clips, Top 10/Coming Soon), deduplicates rows, applies local keyword blacklists, and adds Anti-Spoiler episode blur.<br><sub>Options: Hide top Billboard hero banner, Hide Coming Soon / Reminders / Trailers, Hide Top 10 rows, +2 more</sub> |
| **Default Fill-Screen Video Zoom** | Sets granular default video zoom (100%–135% and Fill-Screen crop-to-fill). |
| **Disable Haptic &amp; Vibration Feedback** | Silences View, Compose, and Vibrator haptic feedback across the Netflix UI. |
| **Disable Player Pause Timeout** | Prevents the player from exiting back to browse after being paused for a long time. |
| **Disable Smart Downloads** | Prevents unrequested Smart Downloads and Downloads For You background downloads. |
| **Disable Trailer &amp; Episode Autoplay** | Prevents automatic trailer and next-episode autoplay across browse and playback.<br><sub>Options: Stop preview autoplay, Stop next-episode autoplay</sub> |
| **Double-Back to Exit App** | Requires pressing Back twice on the root screen to avoid accidental app exits. |
| **Enable Split-Screen Multi-Window** | Allows Netflix to run in Android split-screen and freeform multi-window modes. |
| **Fail-Closed Biometric &amp; PIN Lock** | Secures Netflix profiles and watch history behind fail-closed BiometricPrompt and device PIN.<br><sub>Options: App Lock re-lock timeout</sub> |
| **Headphone Disconnect Auto-Pause** | Automatically pauses playback cleanly when wired or Bluetooth headphones disconnect. |
| **Hide Cluttered Player Buttons** | Selectively hides player overlay buttons (Moments, Cast, Lock, Report, Next Episode, Key Plays).<br><sub>Options: Hide Moments button, Hide Cast / Altcast button, Hide Lock button, +1 more</sub> |
| **Hide Content Advisory Overlays** | Hides age rating and content advisory banners at the start of playback. |
| **Hide Netflix Games Rows** | Removes Netflix Games promotional shelves and cards from the Home feed. |
| **Hide Pause-Screen Ads** | Suppresses advertisements displayed when video playback is paused. |
| **Hide Play Store Rating Prompts** | Suppresses in-app Play Store review and rating prompt dialogs. |
| **Horizontal Swipe-to-Seek Scrubbing** | Adds MX-Player-style horizontal drag-to-seek scrubbing with accidental-tap guard. |
| **Keep End Credits Full-Screen** | Stops end-credits from shrinking into tiny post-play boxes. |
| **Keep Screen Awake &amp; Sleep Timer** | Keeps the screen awake during playback and adds an end-of-episode sleep timer. |
| **Late-Night Grayscale Browse Filter** | Applies a Widevine-L1-safe grayscale filter to the browse UI for late-night viewing. |
| **MX Vertical Brightness &amp; Volume Swipes** | Adds MX-Player-style vertical edge swipes for brightness and volume with tunable sensitivity (50%–180%).<br><sub>Options: Left-side brightness swipe, Right-side volume swipe</sub> |
| **Mask Device IDs, VPN &amp; Bluetooth** | Masks Android ID, WiFi MAC/SSID, carrier identifiers, VPN flags, and Bluetooth scan results.<br><sub>Options: Spoof Android ID, Zero Google Advertising ID (GAID), Minimize local network fingerprint, +6 more</sub> |
| **Mute Browse &amp; Home Trailers** | Keeps autoplaying browse and Home preview trailers muted by default. |
| **Netflix A/B Experiments &amp; Flag Lab** | Adds a Widevine-L1-safe, privacy-guarded FastProperty / A/B test in-memory hook bridge, flag scanner, override studio, curated playback/UI experiment presets, and internal Activity launcher inside Netflix X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Netflix Aurora Settings Hub** | Injects the Aurora v5.1 Spatial Glass Settings Hub (222+ languages, 1-Tap Scenarios, Safe Mode, Hook Health &amp; .kxprof Backup).<br><sub>Options: Default settings language</sub> |
| **Netflix Play Store update shield** | [Opt-In] • Bumps AndroidManifest versionCode by +10,000,000 so Google Play never silently overwrites your patched Netflix APK<br><sub>Options: versionCode offset</sub> |
| **Netflix custom app name** | [Opt-In] • Changes Netflix's launcher display label (default: Netflix Aurora) at patch time<br><sub>Options: App name</sub> |
| **Offline Download &amp; Surround Tweaks** | Unlocks multi-channel surround audio for offline downloads and keeps download features enabled.<br><sub>Options: Enable multi-channel offline audio, Ignore server offline-disabled flag</sub> |
| **Offline Watchlist &amp; Episode Notes** | Saves personal watchlists, ratings, and episode notes completely offline with TXT/JSON export. |
| **On-Device Scene Timestamp Bookmarks** | Saves up to 32 timestamped scene bookmarks per title locally on device. |
| **Per-Device Audio DSP Profiles** | Remembers separate audio boost and EQ profiles for Headphones, Speaker, and Bluetooth. |
| **Per-app SOCKS5 / HTTP proxy** | [1 Feature] • Routes Netflix OkHttp &amp; HttpURLConnection traffic through a live-configurable SOCKS5 or HTTP proxy (with optional auth) without system-wide VPN<br><sub>Options: Proxy protocol, Proxy host (optional), Proxy port (optional)</sub> |
| **Persistent 3.0x Playback Speed** | Expands playback speed range up to 3.0x and remembers your speed across episodes.<br><sub>Options: Default persistent playback speed</sub> |
| **Player Studio Toolbox, A-B Loop &amp; Anki** | Draggable Spatial Glass in-player toolbox with precision A-B dialogue loop, -3s @ 0.75x quote study lab, Anki .csv export, and Watch Wrapped.<br><sub>Options: Show draggable Studio pill inside player</sub> |
| **Preferred Audio &amp; Clean Non-SDH Subs** | Persists your preferred audio and subtitle languages with automatic Clean Non-SDH track selection.<br><sub>Options: Preferred audio language, Preferred subtitle language</sub> |
| **Preserve System Screen Brightness** | Prevents Netflix from overriding your system brightness level. |
| **Remove Unwanted Bottom Nav Tabs** | Hides unwanted bottom navigation bar tabs for a cleaner browse layout.<br><sub>Options: Hide Clips / Fast Laughs tab, Hide New &amp; Hot / Up Next tab, Hide Search tab, +2 more</sub> |
| **Respect System Rotation Lock** | Forces the player to respect Android's system auto-rotation lock setting. |
| **Safe-Listening Ear Health Guard** | Protects hearing with configurable maximum volume limits and safe-listening alerts.<br><sub>Options: High-volume exposure threshold (minutes), Auto gentle volume step-down (-15%)</sub> |
| **Sanitize Shared Tracking Links** | Strips trkid, shareUuid, and vlang tracking parameters from shared Netflix URLs.<br><sub>Options: Strip 2-letter locale path prefix</sub> |
| **Skip 'Are You Still Watching?'** | Automatically dismisses 'Are you still watching?' idle prompts during binge sessions. |
| **Skip Startup Splash &amp; Tudum** | Skips the loud Netflix startup splash animation and Tudum intro sound. |
| **Smart Auto-Skip Intros &amp; Recaps** | Automatically taps Skip Intro, Skip Recap, and Skip Credits buttons during playback.<br><sub>Options: Skip intros, Skip recaps, Auto-play Next Episode immediately</sub> |
| **Stereo Left/Right Channel Balance** | Adjusts live left/right stereo channel balance (-100% to +100%) on ExoPlayer AudioTrack.<br><sub>Options: Default stereo balance (%)</sub> |
| **Thermal Playback Refresh Governor** | Dynamically paces UI refresh rates during playback to reduce heat and battery drain. |
| **True-Black OLED Cinema Theme** | Remaps Netflix surfaces to true-black #000000 OLED backgrounds to save battery and eliminate gray glow.<br><sub>Options: Keep subtle elevated card contrast</sub> |
| **Uncapped Cellular Streaming Bitrate** | Removes the restrictive 600 kbps cellular bitrate ceiling with an optional manual cap (0.5–15 Mbps). |
| **Unlock Regional Catalog Languages** | Unlocks hidden regional audio and subtitle catalog tracks without requiring a VPN.<br><sub>Options: Default catalog locale</sub> |
| **Volume-Key Long-Press Seeking** | Use hardware volume-up/down long-presses to seek forward and backward (even under Touch Lock).<br><sub>Options: Long-press hold duration (ms)</sub> |
| **WCAG AA Subtitle Backdrop Box** | Adds a high-contrast WCAG AA semi-transparent backdrop box behind subtitles. |
| **Watch-Time Binge Guard &amp; Sparkline** | Tracks local 7-day watch-time sparklines and provides gentle binge-session and bedtime pacer alerts.<br><sub>Options: Watch-time reminder interval</sub> |
| **Zero-Telemetry &amp; Analytics Blocker** | Blocks Netflix telemetry beacons, AD_ID tracking, and background analytics.<br><sub>Options: Strip AD_ID &amp; Install Referrer permissions</sub> |
| **libkxguard.so Native Launch Guard** | Widevine-L1-safe clean-room native tamper bypass and 16 KB BTI/PAC launch guard. |

---

## Spotify (com.spotify.music)

<img src="https://publicmetadata.co.uk/com.spotify.music" width="48" height="48" alt="">

**Supported versions:** `9.2.8.2987`

| Patch | Details |
|---|---|
| **120Hz smooth scroll refresh lock** | Requests the highest available display refresh mode (90Hz/120Hz+) on Spotify windows for fluid library scrolling. |
| **Audio Clarity EQ &amp; Loudness Studio** | Provides non-root 5-band Android AudioEffect presets (Bass Boost, Vocal Clarity, Late Night, Acoustic Hi-Fi) and loudness enhancement. |
| **Auto-pause on disconnect &amp; car auto-play shield** | Instantly pauses playback on headphone/Bluetooth disconnect and suppresses unwanted auto-resume immediately after reconnecting. |
| **Block video ad pre-caching** | Disables Spotify's background video ad caching flag to save mobile data and local cache storage (live-toggleable in Aurora Hub). |
| **Clean Spotify tracking share URLs** | Removes tracking parameters (si, utm_*, context) from Spotify links you share or copy. |
| **Custom Spotify app name** | Changes Spotify's launcher display label (e.g. Spotify Aurora) so patched or cloned installs stand out cleanly.<br><sub>Options: Custom app display name</sub> |
| **Disable Canvas video loops** | Disables Spotify's Canvas background video loops to keep static album art, save battery and cut mobile data usage (live-toggleable in Aurora Hub). |
| **Disable Smart Shuffle defaults &amp; upsells** | Prevents Smart Shuffle from being forced as default on Liked Songs and playlists and suppresses shuffle upsells (live-toggleable in Aurora Hub). |
| **Double-Back exit guard** | Requires pressing Back twice within 2 seconds on the root Spotify screen to prevent accidental exits. |
| **Driving &amp; Desk high-contrast HUD with landscape lock** | Provides a floating big-button high-contrast media HUD with optional landscape orientation lock for car and desk mounts. |
| **Ear Health safe volume ceiling &amp; session guard** | Enforces a configurable maximum headphone volume ceiling and notifies you after extended continuous headphone listening. |
| **Enable third-party &amp; MIUI launcher widgets** | Forces media-provider widget access and MIUI dynamic widget flags on to fix blank or unresponsive widgets on custom launchers. |
| **Force internal audio capture policy (DSP / EQ)** | Clamps Spotify's AudioAttributes capture policy to ALLOW_CAPTURE_BY_ALL so RootlessJamesDSP and external EQ apps can process playback non-root. |
| **Hide Create (+) navigation entry** | Turns off Spotify's Create (+) navigation entry flags for a cleaner bottom navigation bar (live-toggleable in Aurora Hub). |
| **Hide Home &amp; Browse brand ads and promo shelves** | Filters ImageBrandAd, VideoBrandAd, BrandAds, PromotionV1/V3, Banner and CTA sections out of Home and Browse using a zero-reflection ProtobufList filter. |
| **Hide Watch Feed, Stories &amp; video carousels** | Removes TikTok-style WatchFeed, VideoCarousel and TopStory shelves from Home and Browse feeds (live-toggleable in Aurora Hub). |
| **Hide audiobooks upsell &amp; podcast hero shelves** | Hides locked audiobook prompt strings and oversized Podcast Hero carousels from the Home feed (live-toggleable in Aurora Hub). |
| **Hide concerts, merch &amp; live-event clutter** | Hides concert campaigns, live-event shelves and merch prompts on Home and artist context menus (live-toggleable in Aurora Hub). |
| **Keep screen awake on Lyrics &amp; enhanced lyrics flags** | Keeps the screen awake while toggled on in Aurora Hub and enables multi-language and car-player lyrics entry flags. |
| **Local Quick-Pins launcher dock** | Adds an on-device Quick-Pins dock inside Aurora Hub to save favorite Spotify playlists, albums or podcasts and launch them in 1 tap. |
| **Mute heart &amp; UI touch haptics** | Turns off Spotify's heart-button haptic vibration flag for quieter tactile operation (live-toggleable in Aurora Hub). |
| **Native Home feed pull-to-refresh** | Turns on Spotify's built-in pull-to-refresh on the Home feed (live-toggleable in Aurora Hub). |
| **Now Playing touch lock &amp; volume-key track skip** | Adds a 1-tap screen touch lock overlay to prevent pocket taps plus long-press Volume Up/Down to skip Next/Previous tracks. |
| **OLED bedtime comfort veil &amp; extra-dim filter** | Applies a hardware-accelerated warm blue-light tint and extra-dim night overlay on Spotify windows for comfortable bedtime listening. |
| **On-device listening time stats &amp; bedtime curfew** | Tracks daily and total listening time purely on-device (zero telemetry) and reminds you when listening past your bedtime curfew hour. |
| **Per-app HTTP &amp; SOCKS5 proxy router** | Routes Spotify's JVM network traffic through a user-configured HTTP or SOCKS5 proxy without a system-wide VPN. |
| **Per-device Bluetooth &amp; wired audio volume profiles** | Automatically saves and restores your preferred volume level for each connected Bluetooth device, wired headset or speaker. |
| **Personal track notes &amp; podcast timestamp vault** | Adds a 100% offline on-device vault inside Aurora Hub for track notes, guitar chords and podcast timestamps with JSON clipboard export. |
| **Recents thumbnail privacy shield** | Applies FLAG_SECURE dynamically so the Android Recents switcher hides your active Spotify screen. |
| **Smart Sleep Timer Pro with fade-out &amp; shake extend** | Adds a countdown sleep timer with smooth 20s volume fade-out, automatic volume restoration and accelerometer shake-to-extend (+5 min). |
| **Spotify Aurora Settings Hub** | Installs the in-app Aurora v5.1 Spatial Glass Control Hub, draggable floating Aurora pill, CrashGuard Safe Mode, redacted diagnostics, .kxprof backup, and live isApplied feature registry for Spotify.<br><sub>Options: Default settings language</sub> |
| **Spotify Biometric &amp; PBKDF2 PIN lock** | Protects Spotify and your listening taste profile behind a PBKDF2-HMAC-SHA256 hashed PIN lock with configurable grace timeout. |
| **Spotify Custom Music &amp; Podcast Speed Studio** | Adds live playback speed presets (0.5x–3.0x) with vocal pitch-lock option directly inside Spotify X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Spotify Lyrics Copy &amp; Timed .LRC Exporter** | Adds 1-tap full lyrics copy and timed .lrc file export into Documents/SpotifyX0R directly inside Spotify X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Spotify Remote Config &amp; Flag Explorer** | Adds a live privacy-guarded Remote Config / Properties in-memory hook bridge, flag scanner, override studio, curated client experiment presets, and internal Activity launcher inside Spotify X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Spotify clone package** | Installs the patched Spotify beside the stock app under a different package name. |
| **Strip Premium tab &amp; upgrade banners** | Turns off Spotify's Premium bottom-navigation tab and Premium marketing entry flags (live-toggleable in Aurora Hub). |
| **Suppress Spotify in-app promo modals** | Stops Spotify's in-app message platform (upsell/promo popups, banners, bottom sheets) from showing. |
| **Suppress player &amp; context upsell indicators** | Turns off Now Playing promo badges, membership cards, paid-podcast banners and contextual upsell flags (live-toggleable in Aurora Hub). |
| **True Black OLED Audio Surface** | Replaces Spotify's #121212 dark backgrounds with true black. |
| **Unlock Library 20-pin capacity** | Lets Your Library show and accept more pinned items than Spotify's default limit. |
| **Zero Advertising ID &amp; telemetry hygiene** | Returns a zeroed UUID and limit-ad-tracking=true from AdvertisingIdClient$Info when toggled on in Aurora Hub. |
| **Zero-wait Esperanto ad slot interceptor** | Answers Spotify's Esperanto GetAds request with an empty response when toggled on in Aurora Hub (experimental opt-in). |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.01`

| Patch | Details |
|---|---|
| **1-Tap Master Ghost Mode &amp; Private Presence** | Activates 1-Tap Master Ghost Mode (6 stealth shields), views stories anonymously, and browses contacts' online status privately. |
| **1-Tap Media, Story, ZVideo Saver &amp; Expired Access** | Adds 1-tap avatar, cover, Story, ZVideo, and HLS media downloads and keeps locally cached expired media accessible. |
| **4-Surface Wall &amp; Comment Google Photos Picker** | Enables picking images directly from Google Photos across QuickCommentView, FeedDetailsView, ImageCommentView, and UpdateStatusView. |
| **44.1kHz Studio Voice Notes, Speed &amp; .m4a Saver** | Upgrades voice messages to crisp 44.1kHz studio audio with persistent playback speed control and 1-tap .m4a audio export. |
| **5x2 Contacts Grid, Focus Reader &amp; Profile MP3 Music** | Expands search recent contacts to a dense 5x2 grid, adds distraction-free Chat Focus Reader mode, and restores Profile MP3 Music. |
| **Ad-Free Inbox, Timeline, Stories &amp; ZVideo Blocker** | Removes inbox ZInstant ads, timeline sponsored cards, Story/Community/Adtima offline ads, ZVideo ads, rolled-media/reaction promos, mutual-feed surveys, and fixed notification-restriction nag banners. |
| **Adaptive Launcher Icon Studio** | [15+ Presets] • 11 Adaptive Icons (incl. Black Classic &amp; Black Inverted) + Live Disguise Aliases (Notes, Calculator, Calendar &amp; optional Alternate App Name) + Custom Icon Import • Live switching in Aurora v5.0 Hub without re-patching<br><sub>Options: Custom icon: foreground, Custom icon: monochrome, Custom icon: notification, +3 more</sub> |
| **Anti-Recall Keeper &amp; Recalled Message Vault** | Keeps incoming recalled messages visible in-place with clean inline badges and archives them in a local searchable Recalled Message Vault with TXT/JSON export. |
| **Biometric App Lock &amp; Relock Grace Timer** | Secures Zalo &amp; private chats with fail-closed biometric/PIN authentication and configurable background relock grace intervals. |
| **Bottom Navigation Customizer &amp; Minimal Top Bar** | Hides and reorders Zalo bottom navigation tabs and streamlines the top bar for a cleaner workspace. |
| **Chat Ergonomics (Auto-Hide KB, Awake, 200-Select, Pin Jump)** | Auto-hides keyboard on scroll, keeps screen awake in chat, expands multi-select to 200 messages / 100 photos, and adds 1-tap pinned-message jump. |
| **Clean Search, Private DNS &amp; Block Update/Rating Nags** | Removes OA promos from global search, bypasses built-in DoH so Android Private DNS / AdGuard work, and blocks rating &amp; update popups. |
| **Configurable Backup Intervals &amp; Unlimited Media Age** | Unlocks 1h/3h/6h/12h native Drive backup intervals and removes cloud media backup age cutoffs. |
| **Confirm Before Call &amp; Hide Chat-List Call Button** | Adds a confirmation prompt before starting voice/video/group calls and hides accidental call-back buttons in the chat list. |
| **Confirm Send, Sticker Send &amp; Unfriend/Leave Guards** | Adds per-chat Confirm Send guard (with 60s grace unlock), double-tap Sticker send protection, and two-tap Unfriend / Leave-Group safety. |
| **Custom &amp; Per-Contact Notification Ringtones** | Sets custom global alert sounds and distinct per-contact notification tones so you recognize VIP messages instantly. |
| **Custom Chat Wallpaper &amp; High-Contrast Timestamps** | Applies custom per-chat wallpapers with legible WCAG AAA high-contrast message timestamps. |
| **Custom Disappearing Message TTL &amp; E2EE Everywhere** | Unlocks flexible disappearing message timers (10s–7d) and enables End-to-End Encryption controls across supported chats. |
| **Custom Reactions, Thanos Delete &amp; Disable Chat FX** | Unlocks custom &amp; native expanded chat reaction emojis, hides quick media heart/forward icons (opt-in), adds Thanos snap instant-delete animations, and disables distracting chat effects. |
| **Custom Typeface &amp; App Font Scale (89%–160%)** | Loads custom .ttf/.otf typefaces across Zalo and fine-tunes global interface typography scaling from 89% to 160%. |
| **Dynamic Accent Colors, Bubble Text &amp; Avatar Comet** | Personalizes header gradients, dynamic accent themes, 5-target chat text &amp; bubble colors, and animated avatar comet rings. |
| **EXIF Scrubber, CCCD Mosaic &amp; Local .kxv Vault** | Losslessly strips GPS/camera EXIF from shared photos, adds Privacy Mosaic &amp; CCCD Anti-Fraud Watermark Studio, and unlocks the Local Offline AES-256-GCM (.kxv) Vault with Decoy PIN. |
| **External Browser Links, Substring Copy &amp; Exact Time** | Opens chat links in your default external browser, unlocks partial substring &amp; zero-width-free text copy, and displays exact HH:mm:ss timestamps. |
| **Floating Mini Chat Heads &amp; Foldable Bounds Guard** | Enables touch-safe floating Mini Chat Heads, smart screen-edge clamping across rotations, and opt-in adaptive Dual-Pane split Messages layout on foldables &amp; tablets. |
| **Glass Inbox Filter Chips, Tags &amp; Work Labels** | Adds Liquid Glass inbox filter chips, custom color chat tags, and unlocks Comm4Work chat classification labels. |
| **Google Photos Picker Redirect** | [Opt-In] • Redirects Zalo's built-in Google Photos media picker &amp; queries manifest to a patched/cloned Google Photos package<br><sub>Options: Photos package name</sub> |
| **Hidden Zalo Client Features Lab (Undo, HTTP/3, CameraX, PDF)** | Adds 7 opt-in live toggles unlocking 40 verified hidden Zalo client flags: 10s Undo Delete, Floating Date, Realtime Inbox Preview, In-Chat Audio Player, MiniApp PDF, Native View Origin, HTTP/3 (QUIC), Modern CameraX, MediaPipe Face FX, Story Beauty, Friend Cleanup, E2EE Incognito, Clone Group, Account Data Export, Native TTS/STT (incl. E2EE), AI Vision OCR, CallStyle, and JPEG XL/HEIC. |
| **Hide zCloud, Birthday, Friend Cards, Tooltips &amp; Dots** | Strips friend recommendation cards, chat onboarding tooltips, zCloud upsell prompts, Birthday Hub banners, and Discovery red dots. |
| **Inbox Declutter (Hide Media, Business &amp; OA Boxes)** | Adds per-chat inbox privacy declutter, local chat highlight flags, compact inbox row layout, per-OA VN Bank/EVN allowlist, and hides Media, Business, OA &amp; zStyle boxes. |
| **Inline 8-Language Chat Translator &amp; Smart Auto-Reply** | Translates chat messages inline across 8 languages and runs schedule-linked auto-reply profiles (Driving/After-Work/Meeting/Weekend + VIP skip). |
| **Live Call Network Quality HUD &amp; Call Volume Boost** | Displays real-time Wi-Fi/4G/5G call signal/latency HUD during calls and boosts voice call earpiece/speaker volume cleanly. |
| **Live Media Info Inspector (EXIF, GPS &amp; HD Verdict)** | Inspects resolution, file size, compression quality, EXIF camera metadata, and GPS risk directly on chat photos and videos. |
| **Local Message Reminders &amp; Auto-Save Chat Drafts** | Schedules per-chat local follow-up reminders with zero cloud sync and automatically preserves unsent composer drafts. |
| **Lossless Full-Res Photos &amp; 1080p/60fps Video Upload** | Sends photos in uncompressed original resolution and forces maximum 1080p/60fps video upload bitrate. |
| **MicroG Dynamite Google Maps Location Bridge** | Routes Zalo's in-app location sharing map cleanly through 16KB-page-size crash-safe MicroG Dynamite Google Maps or an optional custom Google Maps API key (no MicroG required).<br><sub>Options: Custom Google Maps API key</sub> |
| **MicroG-RE Google Drive Backup &amp; OAuth Recovery** | Restores the hidden Google Drive backup UI, bridges Drive tokens &amp; OAuth consent cleanly through MicroG-RE, and bypasses Drive Contacts permission nags. |
| **My Cloud PIN Hide, 10-Chat Pinning &amp; Group Nicknames** | Unlocks My Cloud PIN protection, raises pinned-chat limit to 10, pins favorite chats at top of Share/Forward sheet, enables group nicknames, and adds quick chat header rename. |
| **Non-Root Fast Push Accelerator &amp; Keep-Alive** | Eliminates delayed Zalo messages on aggressive OEM ROMs with rate-budgeted FCM WakeLock, 15s reconnect cap, and clean Keep-Alive. |
| **Notification Quick Mark-Read, Promo &amp; Stranger Filter** | Adds 1-tap Mark as Read directly on notifications, silences OA promo blasts, and controls stranger message alerts. |
| **OLED Night Comfort Dimmer &amp; 120Hz Refresh Lock** | Adds a zero-overlay OLED night comfort &amp; warm amber dimmer plus 90/120/144Hz high refresh rate lock for silky scrolling. |
| **Offline HTML/TXT Chat History Exporter** | Exports complete Zalo conversation transcripts cleanly to offline HTML and plain-text archives via Android SAF. |
| **Offline VietQR Invoice, Bill Splitter &amp; Entity Studio** | Generates scannable VietQR Invoice PNG cards (45+ VN NAPAS banks, CRC-16), Group Bill Splitter, Multi-Photo A4 PDF Binder, Zero-Perm Calendar Meeting Extractor, and Chat Entity Extractor (VN STK/Phones/Couriers). |
| **On-Device Image OCR &amp; Offline QR Scanner** | Extracts Vietnamese/English text and scans QR / VietQR codes directly from chat images with zero cloud upload. |
| **Per-Chat Read-Only Composer Lock** | Locks the message input box on chosen announcement or work chats so you can read safely without accidental replies. |
| **Per-Contact Notes Vault &amp; Message Bookmarks** | Stores searchable offline CRM notes per contact, Group Focus Digest &amp; VN Money Tally, and unlimited local message bookmarks. |
| **PrismGlass AGSL Nav Dock, Chat &amp; Context Menu** | Renders clean-room Cauchy-dispersion PrismGlass refractive glass across the navigation dock, chat chrome, and conversation context menus, plus an opt-in Full-Bleed iOS 26 Floating Glass mode with live scrolling behind Search, Filter &amp; Dock. |
| **Punycode Anti-Phishing &amp; Link Redirect Sandbox** | Detects Punycode/IDN/VNeID/VN-Bank lookalike scam links with SSRF-safe HEAD preview, interactive redirect chain sandbox, and URL tracker stripping. |
| **Pure-Java 1:1 &amp; Group Voice/Video Call Recorder** | Records 1:1 and group voice/video calls cleanly in AAC/Opus/H.264/HEVC using 100% pure-Java MediaMuxer, plus per-contact Call Recordings history in the Messages long-press menu &amp; Chat Info filtered by incoming/outgoing direction and time-of-day slots. |
| **Recents Shield, Message Blur &amp; Lockscreen Redactor** | Blanks Zalo previews in Android Recents, adds 1-tap shoulder-surfing Message Privacy Blur, redacts lockscreen previews, and adds opt-in Protected Chat capture &amp; copy freedom. |
| **Rich Text Toolbar, Inline VN Calculator &amp; Quick Replies** | Adds Markdown/Rich Text toolbar (Aa), inline Vietnamese money/math calculator (=150k*3+30k + 1-tap VietQR), uncapped quick replies, and expandable input lines. |
| **Side-by-side app clone** | [Opt-In] • Isolated ARM64 Zalo clone package (com.zing.zalo.clone) with custom label so you can run a second account beside stock Zalo<br><sub>Options: Clone package name, Clone app name</sub> |
| **Stealth Read, Delivery &amp; Typing Receipt Shields** | Suppresses outbound Read/Delivery/Typing receipts with quick Hide-Seen &amp; Mark-Read buttons plus Read-Only Peek &amp; Pop chat preview. |
| **Sticker/GIF Saver, Hidden Packs &amp; Compact Tray** | Saves stickers &amp; GIFs, shares hidden sticker packs, disables sticker autoplay &amp; suggestion clutter, and compacts the sticker tray. |
| **Timeline Declutter (Stories, ZVideo, Autoplay &amp; Precache)** | Hides Stories bar, Feed Video section &amp; ZVideo tab, disables video autoplay and background precache reload, holds stories at end, and stops auto-sharing profile updates. |
| **True-Black OLED Static Theme** | [Opt-In] • Static resource-level True-Black #000000 dark mode backgrounds with subtly lifted sheets/bubbles and optional pure-black call screen |
| **VN Notification Rules, Quiet Schedule, History &amp; Cooldown** | Adds Work-Hours Quiet Schedule with VIP/call bypass, Vietnamese diacritic-insensitive alert rules, Group @All mute, 500-entry notification log, and burst cooldown. |
| **Video Call Rotation, Beauty &amp; Hide Ended Toast** | Unlocks smooth landscape video-call rotation, adds a clean-room GPU Bilateral Video Call Beauty Studio (6 presets, 5 live sliders, replaces Zalo's blotchy native blur for preview &amp; outgoing video), and silences intrusive Call-Ended toast banners. |
| **Video Call Speaker Volume Fix** | [Opt-In] • Hardware workaround re-applying speaker audio routing after video call connect for devices with low speaker volume |
| **Zalo Core &amp; Aurora Hub** | [11 Features] • ARM64 ELF64 Native Signature Fix • Aurora v5.1 Spatial Glass Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode • Live Hook Health &amp; Crash Flight Recorder • Opt-In Aurora Update Radar • Portable .kxprof Backup • Safe Category-Scoped Cache Sweeper • Chat Media Cache Breakdown • Optional Dev Tools Menu<br><sub>Options: Feedback gateway URL</sub> |
| **Zalo custom app name** | [Opt-In] • Customizes Zalo's home-screen launcher display name (e.g. Zalo Aurora) without cloning the package<br><sub>Options: Launcher app name</sub> |
| **Zero-Telemetry, Background Trackers &amp; QoS Blocker** | Strips Advertising ID &amp; Firebase Crashlytics, silences background GPS/WebView/MainTab/Timeline/QoS trackers and ZaloSDK preload wakeups, and blocks Zalo QoS tracking endpoints. |

---
