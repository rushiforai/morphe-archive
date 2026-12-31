# Patches

> Generated from `patches-list.json` — base version **v1.167.1-dev.1** (`dev`) · **833 patches** across **12 apps** · back to [README](README.md)

---

## Booking (com.booking)

<img src="https://publicmetadata.co.uk/com.booking" width="48" height="48" alt="">

**Supported versions:** `71.8.1`

| Patch | Details |
|---|---|
| **Booking Attraction Schedule Privacy** | Optionally remove the visit date and time slot from shared attraction links. |
| **Booking Flight Link Only** | Optionally share the flight URL without the introductory sentence. Keeps the chooser and title. |
| **Booking Isolated Travel Profile** | Install a separate com.booking.x0r instance with independent provider authorities and local permissions. |
| **Booking Readable Loading Status** | Optionally supplies a readable fallback when Booking's loading message is empty. |
| **Booking Recent Search Limit** | Choose a limit of 1–9 recent searches on Home without deleting saved history. |
| **Booking Reduced Press Motion** | Optionally skip the scale animation on Booking buttons, chips, checkboxes and radio controls. |
| **Booking Stay Details Privacy** | Optionally omit dates, guest counts, child ages and room details from shared property links. |
| **Booking Summary Spacing** | Set vertical gaps between sections on the first stay summary and the car rental summary. |
| **Booking Travel Controls** | Adds local controls to Booking Settings with a launcher shortcut and an optional floating button. |

---

## Facebook Lite (com.facebook.lite)

<img src="https://publicmetadata.co.uk/com.facebook.lite" width="48" height="48" alt="">

**Supported versions:** `543.0.0.6.108`

| Patch | Details |
|---|---|
| **Facebook Lite Anti-Phishing Punycode Guard** | Detects xn-- Punycode homograph and lookalike phishing domains before opening external links. |
| **Facebook Lite Anti-Unsend And Recalled Message Vault** | Neutralizes msg.action.msyslite.GlobalMessageDelete inside unpacked Superpack secondary DEX files and captures visible chat messages into an offline 200-entry ring buffer viewable in Aurora Hub. |
| **Facebook Lite Aurora Control Hub** | Installs the exclusive Aurora v6.0 Settings Hub entry, dynamic launcher shortcut, and opt-in floating quick-access pill (default OFF) with Safe Mode and strictly isApplied-gated controls. |
| **Facebook Lite Auto Cache Eco Cleaner** | Automatically trims temporary cache files on background when exceeding your MB threshold and adds 1-tap cache cleanup in the Hub. |
| **Facebook Lite Badge And Promo Notif Killer** | Disables launcher badge presence, empty-app reminders, balance simulation notifications, and campaign promo receivers. |
| **Facebook Lite Biometric App Lock** | Adds a live-toggleable local PIN lock screen when returning to Facebook Lite from the background. |
| **Facebook Lite C2PA GenAI Provenance Stripper** | Reversibly neutralizes com.meta.genai.c2pa.ProvenanceSignerFactory and C2paJni inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Call Confirmation Shield** | Prompts for explicit confirmation before connecting outgoing RTC voice or video calls to prevent accidental taps. |
| **Facebook Lite Cold-Start Developer Lab** | Exposes a live inspector for Facebook Lite primary_dex_features cold-start flags and Hook Health telemetry inside the Aurora Hub. |
| **Facebook Lite Custom Launcher Label** | Changes Facebook Lite's launcher display name to a custom label. |
| **Facebook Lite Custom Typography Scale** | Scales Facebook Lite font size independently (75%-140%) without changing Android system font settings. |
| **Facebook Lite Direct Creator Profile Router** | Bypasses standalone or empty creator Reels shells and routes directly to the creator's main profile. |
| **Facebook Lite Doomscroll Focus Guard** | Tracks continuous foreground browsing duration and triggers a gentle break reminder when your focus limit is reached. |
| **Facebook Lite Double-Back Exit Guard** | Requires pressing Back twice within 2 seconds to prevent accidental exits from Facebook Lite. |
| **Facebook Lite Ear Safety Volume Ceiling** | Caps media volume to a user-configured maximum percentage (35%-100%) on resume. |
| **Facebook Lite Exclusive Text Copy Studio** | Unlocks native text selection and clipboard copying across news feed posts and comment threads. |
| **Facebook Lite External Browser Redirect** | Intercepts BrowserLiteProxyActivity and FBLiteBrowserLiteActivity to open external links directly in your default browser. |
| **Facebook Lite Flip-to-Hide Panic Shield** | Detects placing your phone face-down and immediately hides Facebook Lite to Home while engaging App Lock. |
| **Facebook Lite Force SDR Anti-HDR Brightness** | Locks window color mode to SDR and prevents HDR Reels videos from spiking screen brightness at night. |
| **Facebook Lite High Refresh Rate Lock** | Requests the highest supported display refresh rate mode (90Hz/120Hz/144Hz) for fluid scrolling. |
| **Facebook Lite Keep Screen Awake** | Prevents the screen from dimming or sleeping while browsing media, Reels, or active calls. |
| **Facebook Lite Keyword Content Filter** | Filters out feed cards matching custom comma-separated keywords configured inside the Aurora Hub. |
| **Facebook Lite Link Tracking Stripper** | Unwraps l.facebook.com/l.php redirects and removes fbclid, utm_*, __cft__, and __tn__ parameters from launched URLs and clipboard links. |
| **Facebook Lite Media Downloader And Auto-Advance** | Adds an HD/SD quality video download picker (Downloads/FacebookLiteX0R/) and optional auto-advance to the next Reel. |
| **Facebook Lite Meta AI Surface Purge** | Hides Meta AI, Ask Meta AI, and Imagine prompt surfaces across Feed and Search. |
| **Facebook Lite Meta Ecosystem Coexistence** | Namespaces shared Meta signature permissions so re-signed Facebook Lite installs cleanly alongside stock Facebook, Messenger, Instagram, and WhatsApp without duplicate-permission errors. |
| **Facebook Lite Native System Font Override** | Blocks downloaded Meta fonts (Optimistic, Instagram Sans) and renders news feed posts and comments using Android's native system typeface. |
| **Facebook Lite Navigation Bar Declutter** | Hides unwanted Reels, Marketplace, or Video tabs from the navigation bar based on your live Aurora Hub configuration. |
| **Facebook Lite Night Bedtime Dimmer** | Overlays a touch-transparent dimming veil (5%-70%) for comfortable low-light reading. |
| **Facebook Lite PYMK And Suggestions Hider** | Hides People You May Know and Suggested for you shelves from the active view tree. |
| **Facebook Lite Play Store Update Shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Facebook Lite. |
| **Facebook Lite Protocol Ghost Read And Typing Shield** | Reversibly neutralizes msg.action.msyslite.MarkThreadAsRead and SendTypingIndication inside unpacked Superpack secondary DEX files before ART loads them (100% non-root, Android 14+ DCL read-only safe). |
| **Facebook Lite Protocol Impression Telemetry Shield** | Reversibly neutralizes FBLiteSafetyNoticeImpressionReportMutation and UpdateSharedLinkMetaDataMutation inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Protocol Meta AI Consent Blocker** | Reversibly neutralizes FBLiteGenAINuxConsentStatusQuery and FBLiteGenAIWriteConsentMutation inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Protocol PYMK And Upsell Blocker** | Reversibly neutralizes FBLitePYMKQuery and FBLiteEncryptedBackupsAutoEBUpsellQuery inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Protocol Reels And Feed Ad Shield** | Reversibly neutralizes FB_FEED_ADS_DELIVERY and Reels VPV ad actions inside unpacked Superpack secondary DEX files. |
| **Facebook Lite Pure Black OLED Surface** | Applies true #000000 OLED black decor, status bar, and navigation bar colors. |
| **Facebook Lite Recents Privacy Veil** | Applies FLAG_SECURE to mask Facebook Lite previews in Android Recent Apps and prevent background screen capture. |
| **Facebook Lite Reels And Video Auto-Mute** | Mutes media volume once at session entry so Reels and autoplay videos never blare unexpectedly. |
| **Facebook Lite Reels Double-Tap Time Skip** | Double-tap the left or right half of any video or Reel to seek backward or forward by 5s/10s/15s with an on-screen HUD. |
| **Facebook Lite Screencast Reporter Guard** | Disables Facebook Lite's built-in ScreencastActivity and ScreencastService screen-recording bug-reporter components. |
| **Facebook Lite Short Video Scrubber Bar** | Overlays a compact seek bar and quick skip buttons on Reels and short videos whenever native playback controls are hidden. |
| **Facebook Lite Side-by-Side Clone Package** | Renames package &amp; authorities to com.facebook.lite.x0r ('Facebook Lite X0R') so you can install alongside stock Facebook Lite. |
| **Facebook Lite Sponsored Surface Filter** | Live-toggleable view-tree filter that hides Sponsored, Paid partnership, and Promoted cards. |
| **Facebook Lite Stories And Reels Shelf Hider** | Hides top Stories and Reels shelves from the news feed for a distraction-free reading layout. |
| **Facebook Lite Strict Permission Stripper** | Strips Contacts, Calendar, Fine/Coarse Location, Phone State, and Call-Answer permissions from AndroidManifest.xml for minimal-footprint browsing. |
| **Facebook Lite Telemetry And Oxygen Shield** | Disables Analytics2, MemoryDump, GraphQLExposeWorker, FirstPartyMessagingAppsDetectionService, Oxygen updater services, LastUsedTimestampProvider, and strips AD_ID/GET_TASKS/READ_CALL_LOG permissions. |
| **Facebook Lite Update And Consent Silencer** | Disables PlayCore update prompts, age-consent wrappers, and background app-update download receivers. |
| **Facebook Lite Upsell And Backup Nudge Blocker** | Hides Encrypted Backups upsell prompts and cross-app Messenger/Facebook install banners. |
| **Facebook Lite Zero-Rated And Silent Guard** | Blocks background OpenZeroRatedCheckoutActivity and SilentAppActivity popups from interrupting your session. |

---

## Gmail (com.google.android.gm)

<img src="https://publicmetadata.co.uk/com.google.android.gm" width="48" height="48" alt="">

**Supported versions:** `2026.11.09.1019722178.Release`

| Patch | Details |
|---|---|
| **Account switcher visibility** | Hide or show individual accounts in Gmail's account switcher via Gmail X0R Settings without removing accounts or stopping mail sync (GPL-3.0 credit: https://github.com/Mlkem/Morphe). |
| **Add microG-RE support** | Builds Gmail X0R side-by-side next to stock Gmail with MicroG-RE sign-in, push routing, and background sync (strictly preserves Play Protect checks; non-root; GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).<br><sub>Options: Keep Gmail's icon and name, Package name, Background sync (minutes)</sub> |
| **Biometric &amp; PIN mail lock** | Original X0R non-root local BiometricPrompt and Android Device-Credential lock for Gmail with configurable grace period (excluded from JSON backups). |
| **Black theme** | Pure #000000 AMOLED dark mode for Gmail Material 3 surfaces and message WebView stylesheets (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |
| **Block remote images** | Live-toggleably sets account external images to Ask before displaying so tracking pixels do not load automatically (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |
| **Change app name** | Renames Gmail cleanly on the home screen and app switcher without disturbing localized in-app text (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).<br><sub>Options: App name</sub> |
| **Confirm before Send &amp; Delete** | Original X0R live-toggleable confirmation guard preventing accidental email sends or conversation deletions. |
| **Display comfort &amp; Floating X0R pill** | Original X0R OLED warm eye-comfort dimmer, Keep Screen Awake, 120Hz+ preferred refresh rate, non-blocking draggable X0R launcher pill, and CrashGuard Safe Mode diagnostics. |
| **External link safety guard** | Original X0R opt-in link preview dialog displaying the cleaned destination host before opening external http(s) links from email messages. |
| **Extra compact list** | Tightens the conversation list across all densities so more mail fits on screen, with optional live-toggleable square avatars (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches).<br><sub>Options: Square sender pictures</sub> |
| **Hide AI** | Hides Gemini, Help me write, Polish, summaries, AI inbox, search/toolbar/Meet Gemini buttons while keeping scheduling &amp; calendar detection (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |
| **Hide ads** | Live-toggleable removal of sponsored mail from Primary, Promotions, and Social tabs (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |
| **Hide bottom Meet &amp; Chat tabs** | Original X0R live-toggleable option hiding Gmail's bottom Chat, Spaces, and Meet navigation bar for a clean Mail-focused inbox. |
| **Hide upsells** | Hides dismissible storage nags, Google One storage cards, Gemini AI Pro promos, and Workspace offers while preserving critical storage-full alerts (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |
| **Mark as read in notifications** | Live-toggleably adds a native Mark as read button to new-mail notifications for Exchange, IMAP, and POP3 accounts (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |
| **Privacy recents shield** | Original X0R live-toggleable FLAG_SECURE privacy shield hiding sensitive Gmail messages in Android Recents and screenshots. |
| **Remove telemetry** | Stops Clearcut/Primes/Cronet telemetry, surveys, promo fetches, GrowthKit, and live-toggleable link-click tracking (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |
| **Settings menu** | Integrates the Aurora X0R Control Hub (Global Offline Localization + RTL, 5-Mode Theme Studio, Support Center, Quick Profiles &amp; CrashGuard) into Gmail via Settings overflow menu, account avatar long-press, zaxor-gmail://settings, launcher shortcut, and floating X0R pill. |
| **Strip link trackers** | Live-toggleably opens links without Google's redirect and without utm/click-tracking parameters while preserving phishing warnings (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |
| **Turn off Smart Compose** | Live-toggleably turns off Smart Compose and Smart Reply so typed drafts are not sent to Google for suggestions (GPL-3.0 credit: https://github.com/bearinmindcat/morphe-patches). |

---

## Google Maps (com.google.android.apps.maps)

<img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="48" height="48" alt="">

**Supported versions:** `26.50.01.1037654286`

| Patch | Details |
|---|---|
| **120Hz Refresh Rate, Keep Awake &amp; Cockpit Night-Vision** | Unlocks 120Hz/144Hz panning smoothness, keeps display awake while driving, and adds scheduled night dimmer, cockpit red/amber tint, tunnel auto-dimmer, and OLED glare veil. |
| **AMOLED Black, Light Map &amp; Mono Power-Saving Filter** | True-black #000000 AMOLED with live Material 3 dynamic surface remapping (geo_sys/gm3/m3 tokens + OLED system bars), forced light map day mode, or monochrome 2D power-saving OLED dim filter. |
| **Ad, Ask Maps &amp; Sign-In Prompt Declutter + Debug Export** | Cleanly hides sponsored ad cards, Ask Maps promo chips, sign-in nags, and redundant account items, plus 1-tap runtime diagnostic snapshot export. |
| **Android Auto Two-Wheeler, C5 Display &amp; BYD DiLink EV Suite** | Declares Car App Library metadata, unlocks Two-Wheeler &amp; all travel modes on Android Auto, broadcasts live Turn-by-Turn to C5 displays, tracks Auto-Catcher stats, and embeds BYD EV range, GPS anti-flicker &amp; nav voice volume. |
| **Any Android Auto / Open Car Host &amp; EV Telemetry** | Adds open car-host manifest metadata and BYD/AAOS EV telemetry. Note: official Android Auto navigation projection requires Google's original Maps signing key on non-root devices; re-signed/cloned builds are limited to phone navigation &amp; C5/BYD telemetry. |
| **Average Speed Section Control, Weather &amp; Sun-Glare Compass** | Highway average-speed zone tracker with remaining safe-speed guidance, target-arrival countdown, zero-key Open-Meteo live weather pill, and offline solar azimuth sun-glare compass. |
| **Battery Thermal Shield, Nav Governor &amp; GPS Saver Pill** | Monitors battery temperature during navigation, warns and gently dims above threshold, paces thermal frames, and notifies on Battery-Saver GPS throttling. |
| **Biometric App Lock &amp; Recents Privacy Shield** | Protects Google Maps with fail-closed Biometric/PIN lock (AuroraBackGuard API 33–38) and blanks previews in Android Recents. |
| **Collapsed Search, Elevated Nav Controls &amp; Full POI Discovery** | Starts Maps with the bottom search sheet collapsed, elevates right-side navigation controls, hides Assistant triggers, keeps 3D buildings &amp; all POI icons visible, and adds Label chips &amp; review badges. |
| **Crisp Rectangular Card Corners &amp; Blue Pin Reticle** | Converts overly rounded material cards into crisp 3dp rectangular surfaces and adds an optional Blue Pin precision center reticle. |
| **Deep Outbound Telemetry &amp; Analytics Blocker** | Drops outbound Clearcut, Firebase logging, Crashlytics, and App Measurement requests cleanly at the HTTP connection layer. |
| **Double-Back to Exit Navigation Guard** | Requires pressing Back twice on MapsActivity so accidental back gestures never abort active navigation. |
| **Floating GPS Joystick, Ephemeral Privacy &amp; Rain Touch Lock** | Adds an on-screen N/S/E/W Virtual GPS Joystick, 1-tap Ephemeral Privacy auto-purge on exit, 2-second Rain &amp; Glove Touch Lock shield, Volume-Key zoom, and stationary OLED auto-dim. |
| **Fuel/EV Range Guardian, Trip Computer &amp; Split-Fare Studio** | 100% offline Haversine Trip Computer (VND/USD/EUR fuel &amp; EV costs), Fuel/EV Range Reserve Guardian (-15% buffer), Toll &amp; Split-Fare Receipt Calculator (1–20 riders), and 6-item pre-drive checklist. |
| **G-Force Telemetry, Impact Guard &amp; 1-Tap Emergency SOS** | Live accelerometer G-Force Friction Circle, lean-angle meter, 0–100 km/h sprint stopwatch, &gt;= 2.8g impact auto-SOS, and instant shareable Emergency SOS GPS card. |
| **GNSS Satellite Skyplot Radar, Anti-Spoof &amp; Tunnel Dead-Reckoning** | Multi-constellation GNSS polar skyplot radar (GPS/GLONASS/Galileo/BeiDou + Dual-Freq L5), anti-spoofing/jamming detector, and tunnel dead-reckoning distance estimator. |
| **Hardware GPS-Only / Network Location Switcher** | Lets you switch LocationManager between Auto, pure Hardware GPS-only (no Wi-Fi/Cell tracking), and Network-only modes. |
| **High-Contrast Turn Cards, Orientation &amp; Font/DPI Tuner** | Boosts turn-by-turn card contrast to WCAG AAA, locks orientation &amp; fullscreen immersive mode, and fine-tunes Maps font scale &amp; display DPI density. |
| **Live GPS Cockpit HUD, Speed Alert &amp; Fatigue Guard** | Floating real-time GPS speedometer &amp; heading HUD (km/h or mph) with EMA-smoothed altitude, road grade %, personal speed-limit warnings, and long-drive fatigue break reminders. |
| **Live Online Speed Cameras (OSM/Blitzer) &amp; ElevenLabs AI Voice** | Fetches nearby OpenStreetMap Overpass fixed speed/red-light cameras &amp; Blitzer feeds into the radar and bridges native TextToSpeech.speak to BYOK ElevenLabs neural navigation voices with MP3 caching. |
| **Local Saved Places Vault, Multi-Stop Optimizer &amp; Arrival Alarm** | 100% on-device Saved Places Vault (Home/Work/Favorites), Vietnamese diacritic search, 25-stop TSP 2-Opt route optimizer, and offline proximity arrival wake alarm. |
| **Manifest Permission Trimmer &amp; Android 9/10 Cert Backport** | Opt-in static Manifest trimmer removing non-essential Ad-ID/activity-recognition permissions, GPS Position Priority, standalone Play Protect Uncertified bypass, and Android 9/10 (minSdk 28) backport. |
| **Map Region Override &amp; Per-App HTTP/SOCKS5 Proxy Router** | Overrides ISO-2 map region/locale live and routes Maps network connections through a per-app Java HTTP/SOCKS5 proxy with automatic loopback bypass. |
| **Maps Aurora Control Hub &amp; Android 18 Guard** | [9 Features] Application Lifecycle Bootstrap (Zero Obfuscated Anchors) • Maps API Identity Bridge (X-Android-Package/X-Android-Cert &amp; Self-Cert Digest) &amp; Play Services Check Guard • Android 15–18 Beta Edge-to-Edge, PendingIntent &amp; Receiver Guard • Aurora X0R v5.1 Spatial Glass Hub (248 Locales / 17 RTL) • Draggable Floating X0R Hub Pill &amp; zaxor-maps://settings Deep Link • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode &amp; Crash Flight Recorder • Portable .kxprof &amp; SAF JSON Backup • Opt-In X0R Update Radar &amp; PII-Redacted Diagnostics<br><sub>Options: Default Hub language</sub> |
| **Maps Custom App Name &amp; Vector Adaptive Icon Studio** | [2 Features] • Split-Safe Custom Launcher Name (Default: Maps Aurora) • 6 Original KazeXor Geometric VectorDrawable Adaptive Icons (Obsidian Compass, Emerald Route, Neon Pin, Cyber Radar, Midnight OLED, Classic Light — Opt-in)<br><sub>Options: Custom launcher name, Original KazeXor vector launcher icon</sub> |
| **Maps GmsCore / MicroG-RE Compatibility Bridge** | [6 Features] • Complete MicroG-RE / Morphe GmsCore Router (Account Type com.google, 60+ Verified Auth/Location/Places/Phenotype/Clearcut Services &amp; Content URIs) • Injects SPOOFED_PACKAGE_NAME, Official Maps SHA-1 SPOOFED_PACKAGE_SIGNATURE &amp; Scoped &lt;queries&gt; • Relaxes GoogleSignatureVerifier, GooglePlayServicesUtilLight &amp; Phenotype FLAG_SYSTEM for Non-Root Sign-In • Supports Original MicroG Signature-Spoofing ROMs (Opt-in)<br><sub>Options: MicroG runtime variant</sub> |
| **Maps HTTPS Proxy &amp; User CA Certificate Trust** | [1 Feature] • Configures Android network_security_config to Trust User-Installed CA Certificates for Local Debugging or Enterprise Proxies Without Root (Opt-in) |
| **Maps Phenotype &amp; Hidden Features Lab** | Adds a live privacy-guarded Phenotype / GServices in-memory hook bridge, flag scanner, override studio, curated 3D/Immersive/Lane/EV hidden feature presets, and structural internal Activity launcher inside Maps X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Maps Play Store Auto-Update Version Lock** | [1 Feature] • Sets Manifest android:versionCode to Max Int (or Custom) to Block Unwanted Play Store / Aurora Store Overwrites (Opt-in)<br><sub>Options: Manifest versionCode</sub> |
| **Maps Side-by-Side Clone Package** | [3 Features] Coexistence Alongside Preinstalled System Google Maps (Essential on Pixel / Android 15–18) • Relocates Package, Authorities, Custom Permissions, Process Names, Activity-Aliases &amp; Android 13–18 DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION • Rewrites Matching Authority String Literals in DEX<br><sub>Options: Clone package name</sub> |
| **Multi-Touch Navigation Zoom Controls (+/-)** | Adds a floating +/- zoom cluster synthesizing smooth two-finger pinch gestures across all Google Maps versions. |
| **Mute Map Touch &amp; Navigation UI Haptics** | Optionally mutes map pinch, pin-drop, and navigation touch haptic feedback vibrations across Google Maps. |
| **Native Media Panel, Morphe YTM, Account Vault &amp; Send to Car** | Unlocks Morphe/ReVanced YouTube Music &amp; third-party media visibility with a closable Live Now-Playing card, deeply trims Google account sheet bloat, adds Account Switcher, Map Data Vault, and Send-to-Car. |
| **Navigation Audio Channel Router &amp; System TTS Pro** | Routes turn-by-turn guidance audio cleanly to car head-units (including BYD/Bluetooth HFP), warms up TTS, and supports System TTS engines (Sherpa-ONNX / Samsung). |
| **Offline GPX Recorder, Importer &amp; Waypoint Notes Vault** | Records GPS tracks to GPX 1.1 offline, imports external GPX waypoints, and stores private categorized waypoint &amp; route stop notes completely offline. |
| **Offline Map Cache Expiry Guard** | Better Offline Maps: lifts max selectable offline download area (12x larger region box, up to ~1.5M km²), recursively refreshes local offline tile/database caches, and extends OfflineManifest SQLite expiration timestamps (+10 years). |
| **Offline Parked-Car Saver, Meter &amp; Digital Compass Radar** | Saves your exact parked vehicle GPS pin 100% offline with parking-meter countdown alerts and a sensor-driven magnetic compass &amp; bearing/distance radar. |
| **Offline Speed Camera Radar, Waze Alerts &amp; Flock Detour** | Offline OSM speed-camera &amp; ALPR radar with ±45° heading-cone filter and speeding chime, Waze-format live community alerts, and Flock camera corridor detours. |
| **Picture-in-Picture (PiP) Guard &amp; Live-Update Suppressor** | Lets you toggle automatic Picture-in-Picture window entry live and optionally suppresses persistent Live Update navigation notifications. |
| **Third-Party Speed &amp; Camera Alert Receiver** | Registers a broadcast receiver so external speed-camera and navigation apps can display live alerts inside Maps. |
| **Timeline Region, Ultra-Clean Canvas &amp; Smart Auto-Recenter** | Non-root TelephonyManager SIM/network country spoof unlocking Timeline &amp; speed limits, full-bleed map canvas hiding bottom bar/chips/Live View AR, and timed Smart Auto-Recenter. |
| **Tracking-Free Clean Share, Link Expander &amp; External Maps** | Strips g_st, g_ep, utm_*, and fbclid tracking tags from shared Maps links, expands short maps.app.goo.gl URLs, and adds an external map link toolkit. |
| **True-Black OLED Driving Power-Saver Cockpit** | Adds a 1-tap minimal true-black #000000 OLED driving cockpit screen to slash display battery drain plus optional Android Auto template-only head-unit mode.<br><sub>Options: Android Auto template-only head-unit mode</sub> |
| **Universal Nav Vehicle Avatar, Hybrid Theme &amp; Freeform Status** | Unlocks Smooth Arrow, Coupe, Moto GP &amp; Ditto avatars across all travel modes with tunnel rhythm pulse, Hybrid Dark-Menu/Light-Map theme, Floating Freeform window, battery icon, and speed-limit sign. |
| **Universal OBD-II Telemetry, Odometer &amp; Pro Survey Toolkit** | Decodes ELM327 OBD-II PIDs (RPM/Coolant/Fuel), tracks GPS odometer maintenance &amp; Toll/Fuel expenses, converts WGS84 to VN-2000/UTM/DMS, measures polygon area, and encodes Convoy codes. |
| **Update Prompt Guard, Play Installer Spoof &amp; Telemetry Hygiene** | Spoofs Play Store installer source (API 29–38), suppresses forced update &amp; survey nags, and strips AD_ID &amp; advertising telemetry permissions (with optional strict offline profile).<br><sub>Options: Manifest permission hygiene profile</sub> |
| **VietMap Live &amp; WYN Non-Root Alert Widget Companion** | 100% non-root AppWidgetHost companion bridge reading VIETMAP LIVE / WYN speed-camera &amp; speed-limit alerts onto the Live GPS HUD with scoped &lt;queries&gt; visibility. |
| **Virtual GPS Mask &amp; Location Privacy Jitter Shield** | Live configurable virtual GPS coordinates and privacy jitter radius (50m–5km) via LocationManager.getLastKnownLocation bridge. |
| **Windshield HUD Mirror Projection &amp; Quick Cockpit Sheet** | Pure-#000000 OLED horizontally mirrored windshield HUD (EMA speed, speed-limit color shift, compass, road grade %, 4 night palettes) + long-press Quick Cockpit Sheet. |
| **Zero-Permission Now-Playing Floating Media Strip** | Shows a compact touch-friendly now-playing music strip inside Maps for Spotify, YT Music, Poweramp, Zing MP3, and TIDAL with zero extra permissions. |

---

## Google Photos (com.google.android.apps.photos)

<img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="48" height="48" alt="">

**Supported versions:** `8.4.0.1038368332`

| Patch | Details |
|---|---|
| **120Hz gallery refresh &amp; keep viewer awake** | Negotiates max 90/120/144Hz gallery refresh rate (with 30s thermal/battery guard) and keeps the screen awake in full-screen photo/video viewer. |
| **AMOLED pure black dark theme** | Dynamic semantic-luminance pure #000000 dark surfaces, bars, and gallery backdrops while leaving Light Mode untouched. |
| **Biometric &amp; PBKDF2 PIN app lock** | Protects Google Photos with fail-closed BiometricPrompt (BIOMETRIC_STRONG) and salted PBKDF2-100k PIN lock with exponential lockout and Predictive Back trap. |
| **Clean share, EXIF scrub, link sanitizer &amp; profiles** | Losslessly auto-scrubs GPS/EXIF/XMP/IPTC &amp; Motion trailers on JPEG Share, strips utm_*/fbclid/gclid/igsh tracking params from shared links, adds 1-tap Share Profiles (Original/Privacy/Compact/Copyright), and bridges Auto-Geo upload stamping. |
| **Custom app name &amp; launcher icons** | [Opt-In • 6 Icons] • Custom Launcher Display Label (default: Photos Aurora) • 6 Vector Adaptive Icons (Stock, Prism, AMOLED Black, Emerald, Cyber Indigo, Stealth) with Material You monochrome &amp; live switching<br><sub>Options: Custom application label, Initial launcher icon preset</sub> |
| **Customize bottom nav, floating dock &amp; Story fonts** | [5 Tabs + Dock + Fonts] • Selectively Hide Ask, Create, Updates, Collections, or Search Tabs • Native FloatingTabBarLayout pill styling &amp; StoryViewActivity custom typography live<br><sub>Options: Hide 'Ask' (AI) tab, Hide 'Create' tab, Hide 'Updates / Sharing' tab</sub> |
| **DCIM Camera roll &amp; per-folder backup control** | Keeps Screenshots and third-party DCIM subfolders out of mandatory Camera backup, unlocks individual cloud backup toggles for every subfolder inside DCIM, and fixes LocalMedia inCameraFolder classification. |
| **Fix wallpaper &amp; permission crashes** | [3 Features] • Opens Photos' own cropper when the system wallpaper cropper rejects a picture • Ignores a second permission prompt while one is still on screen instead of closing the app • Creates the missing backup notification channel before a new install starts its first backup |
| **GmsCore / MicroG-RE support** | [2 Features] • Routes Google Play Services accounts, auth, Phenotype/MDD, push actions &amp; signature checks through MicroG-RE / Morphe GmsCore for non-root sign-in • Preserves active MicroG account across cold restarts &amp; guards Android 16–17 Dynamite certificate crashes<br><sub>Options: MicroG runtime variant</sub> |
| **Hide AI &amp; Gemini tools** | [6 Features] • Live Toggleable Hiding of Ask Photos • Gemini Integration • Help Me Edit • Magic Editor • Remix &amp; Photo-to-Video • Generative Create Tools |
| **Hide Google One, storage &amp; print store promos** | Hides Google One upgrade banners, backup nags, winback offers, account storage upsells, and photo-book/print store promotional cards while preserving real storage-full and legal notices. |
| **Hide Memories nags &amp; top stories carousel** | Suppresses 'Try this' launch cards, Creations promo tips, and optionally hides the top Memories stories carousel on the main photo grid. |
| **Immich and WebDAV Configuration Preview** | Checks the saved endpoint format and selects Immich or WebDAV locally. This preview does not upload or back up photos. |
| **Install beside stock Photos (Clone)** | [Opt-In] • Renames package, all provider authorities (Samsung media-sync, Locked Folder, CleanShare), permissions, task affinities &amp; DEX literals for side-by-side install (requires GmsCore / MicroG-RE support)<br><sub>Options: Clone package name</sub> |
| **Lift 200 MiB media cap to 10 GiB (4K)** | Raises the 200 MiB client-side media size limit of older Photos versions to 10 GiB. Changes nothing in versions without that limit, such as 8.4. |
| **Live EXIF &amp; camera info viewer HUD** | Adds a compact viewer EXIF chip showing resolution, megapixels, camera lens, aperture, ISO, shutter speed, GPS risk, and 1-tap Clean Share. |
| **Local face clustering &amp; private album filters** | Enables on-device local face clustering, private &amp; shared album face filtering, union cluster filters, and auto-crop face detection directly on device. [Off by default, toggle live in Aurora X0R] |
| **Local, SD card &amp; USB OTG media scanner** | [2 Features] • Relaxes ContentResolverWrapper local read bottlenecks • Unlocks removable SD card &amp; USB OTG StorageVolume checks + read-only MediaStore scan of removable drives |
| **MX-style edge brightness &amp; volume viewer gestures** | Vertical drag along the outer-left edge adjusts brightness and outer-right edge adjusts volume in full-screen viewer without conflicting with zoom or swipe. |
| **Photos Aurora Settings Hub** | [28 Quick Studios] • Aurora v5.1 Spatial Glass Hub (222+ langs/17 RTL, Dual When ON/OFF cards, 1-Tap Smart Scenarios &amp; Undo, Safe Mode, Crash Flight Recorder, Update Radar, .kxprof Backup) • Universal Capture Location Engine (JPEG/MP4/PNG/WebP/GIF) &amp; Real-Time Auto-Geo Upload Interceptor • Hardware Target-MB Video Compressor (MediaCodec + Keep GPS) • Storage Hygiene (3-Zone SHA-256 Duplicates, dHash Blur/Similar, Corrupt Sweeper, Heavy Videos, System Trash) • Privacy Mosaic &amp; CCCD Watermark • RAW .dng Orphan Guard • Photos Wrapped • 4-Corner PDF Doc Scanner • 8x A/B Loupe • Target-KB Compressor &amp; Stitcher • Takeout JSON-&gt;EXIF &amp; GPS Home-Leak Auditor • .nomedia Shield &amp; Batch Renamer • Motion &amp; Ultra HDR Lab • Batch EXIF Date Fixer &amp; Film Frames • Local AES-256 .kxv Vault + Decoy PIN • HEIC-&gt;JPEG / Mute / .m4a / 4K Frame Grabber • Backup Dry-Run &amp; MicroG Health Monitor<br><sub>Options: Default settings language</sub> |
| **Photos Phenotype &amp; Dynamic Flag Lab** | Adds a live privacy-guarded Phenotype / GServices / Mendel in-memory hook bridge, flag scanner, override studio, presets for named Photos flags, flag snapshots with compare and restore, and structural internal Activity launcher inside Photos X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Photos Play Store update shield** | [Opt-In] • Sets versionCode to Int.MAX_VALUE so Google Play never overwrites non-Clone patched Photos Aurora builds |
| **Photos zero-telemetry privacy shield** | [5 Features] • Deregister Clearcut/Primes/Surveys Phenotype • Disable Cronet &amp; Firebase Analytics • Remove AD_ID Permission • Null-Route HaTS Survey Hosts • Neutralize GrowthKit Startup |
| **Pro AI video boost, stabilization &amp; relighting** | Unlocks hidden Pro editor pipelines including Video Boost, Spotlight HDRNet/Kalman smoothing, Portrait Relighting high-res EPI, Sky native decrypt, Best Take face-count bypass, and cancellable video stabilization. [Off by default, toggle live in Aurora X0R] |
| **Proactive on-device AI &amp; MDD prefetcher** | Enables eager background pre-fetching of on-device AI editor models (Magic Eraser v3, Unblur, HDRify, Audio Eraser, Segmentation) while suppressing MDD schedule delays and low-tier model pruning. [Off by default, toggle live in Aurora X0R] |
| **RAW retention &amp; Locked Folder readiness** | Preserves local RAW/DNG copies after upload (blocks post-upload RAW deletion &amp; skip-RAW), enforces Locked Folder readiness flags, enables Memory slideshow controls, and stops shortened Trash retention on non-default gallery devices. [Off by default, toggle live in Aurora X0R] |
| **Recents thumbnail &amp; capture privacy shield** | Independently blanks Google Photos previews in Android Recents and guards windows with owned FLAG_SECURE protection. |
| **Restore Creations &amp; Made-for-You archive** | Re-enables classic Made-for-You Creations cards, saved creations buttons, and raw creation downloads, paired with an offline Creations Archive exporter inside Aurora Hub. [Off by default, toggle live in Aurora X0R] |
| **Safe Delete &amp; Cloud-Sync 2-tap warning guard** | Requires tapping Trash/Delete twice within 4s while warning clearly that main Delete removes both Cloud and local device copies. |
| **Smart 4K upload cap, grace window &amp; power guard** | Live Smart Video Backup Cap (Unlimited, &lt;50/200/500 MB, Photos-Only), Backup Grace Window (15m/1h/6h/24h hold for culling new shots), plus Charging-Only, Battery &amp; Anti-Roaming backup guard. Optional priority background backup on Android 13+.<br><sub>Options: Default video backup size cap</sub> |
| **Spoof Pixel device profile** | [3 Features] • Generation-Isolated Pixel XL (4K Unlimited Original Quality) default across Build &amp; all 3 PackageManager APIs • Single-App Hybrid 4K + Pixel 10 AI split-identity routing • Strict Media3/ExoPlayer/CameraX/WorkManager exclusion for native 4K speed<br><sub>Options: Initial Pixel device profile</sub> |
| **Storage hygiene, cache &amp; screenshot auto-expiry** | Full-gallery 3-zone SHA-256 duplicate finder, dHash blur/similar &amp; corrupt sweeper, heavy video finder (&gt;= 100 MB), safe cache cleaner &amp; .nomedia shield, aging screenshot/receipt auto-expiry (7/14/30/90d), swipe cleaner, and Android 11+ reversible System Trash. |
| **TV Cast 2-tap guard &amp; double-back exit** | Hides or requires 2-tap confirmation on the TV Cast button and requires pressing Back twice within 2s on Home and viewer so accidental gestures never cast or exit Photos. |
| **Timeline folder filter &amp; filename EXIF date restorer** | [4 Features] • Live MediaStore Folder Auto-Discovery • Blocklist &amp; Allowlist SQLite Tokenizer Rewriter • Restores EXIF dates from Zalo/Messenger/FB/Pixel/Screenshot filenames |
| **Video speed, loop, autoplay &amp; grid preview guard** | Persistent video speed presets (0.5x–2.0x), outer-edge hold-to-2x boost, auto-loop, start muted, headphone-disconnect auto-pause, loudness normalizer, and stops muted grid video autoplay previews.<br><sub>Options: Default video playback speed, Auto-loop videos by default, Start videos muted</sub> |
| **Viewer brightness, OLED night dimmer &amp; Ultra HDR SDR** | Auto-boosts brightness in full-screen viewer, applies a 0–65% warm amber OLED night dimmer, locks viewer windows to anti-glare SDR (1.0x HDR headroom), plus orientation lock &amp; monochrome viewing. |

---

## Instagram (com.instagram.android)

<img src="https://publicmetadata.co.uk/com.instagram.android" width="48" height="48" alt="">

**Supported versions:** `459.1.0.56.68`

| Patch | Details |
|---|---|
| **Instagram 120Hz Smooth Scroll Refresh Lock** | Locks Instagram activities to the highest supported display refresh mode (90Hz/120Hz/144Hz). |
| **Instagram AR Effects &amp; Asset Slimmer** | Blocks heavy Spark AR effect pre-fetching and background wake-up sync pings to keep storage, RAM, and battery lean. [Off by default, toggle live in Aurora Hub] |
| **Instagram Accidental Like, Follow &amp; Call Guard** | Adds configurable confirmation prompts before accidental Likes, Follows/Unfollows, and DM Audio/Video calls while scrolling. [Off by default, toggle live in Aurora X0R] |
| **Instagram Anonymous Live &amp; Instants Shield** | Optionally suppresses outbound Live join presence pings and Instants seen receipts without disturbing live video streams. [Off by default, toggle live in Aurora Hub] |
| **Instagram Audio Clarity 5-Band EQ Studio** | Provides a live 5-band Equalizer and Voice Clarity Loudness Enhancer for Reels and Stories. |
| **Instagram Aurora Control Hub** | Installs the exclusive Aurora v6.0 Settings Hub entry inside Instagram Settings, dynamic launcher shortcut, and opt-in floating quick-access pill (default OFF) with Safe Mode, .kxprof backup, and strictly isApplied-gated controls. |
| **Instagram Auto Eco Mode, Cache Cleaner &amp; Pro Media HUD** | Throttles background media on cellular or low battery, clears bloated media caches, blocks Meta crash/tracker/popup endpoints, enables Shake-to-Open Hub, and shows a Codec/Bitrate/FPS HUD. [Off by default, toggle live in Aurora Hub] |
| **Instagram Batch Carousel Media Saver** | Downloads every photo and video in a multi-slide Carousel post in one batch. [Off by default, toggle live in Aurora Hub] |
| **Instagram Biometric &amp; PBKDF2 PIN Lock** | Locks Instagram behind a local PBKDF2-HMAC-SHA256 PIN prompt when resuming from background. |
| **Instagram Block Blend Visit Reporting** | Prevents reporting visits to shared Blend feeds. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Crash &amp; Diagnostics Uploads** | Stops background crash dumps and mobile diagnostic telemetry uploads. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Feed View History Pings** | Blocks outbound Home Feed seen-state telemetry endpoints. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Incoming VoIP Calls** | Blocks incoming Instagram audio and video call signaling requests. [Off by default, toggle live in Aurora Hub] |
| **Instagram Block Reels Watch History Pings** | Blocks outbound Reels watch-history logging endpoints at the Tigon layer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Chat-Only Minimalist Mode** | Transforms Instagram into a focused Direct Messages client by hiding Feed, Explore, and Reels surfaces on demand. [Off by default, toggle live in Aurora Hub] |
| **Instagram Circadian Eye Shield &amp; OLED Pixel-Shift** | Automatically ramps blue-light warmth from 20:00 to 00:00 while periodically micro-shifting fixed HUD chrome by +-1.5dp to prevent OLED burn-in. [Off by default, toggle live in Aurora Hub] |
| **Instagram Clean Share Tracking URLs** | Strips igsh, igshid, utm_*, and fbclid tracking query parameters from shared Instagram links. |
| **Instagram Clipboard Tracking Auto-Sanitizer** | Automatically strips igsh, igshid, utm_*, and fbclid tracking query parameters whenever an Instagram URL is copied to the clipboard. [Off by default, toggle live in Aurora X0R] |
| **Instagram Creator 9:16 Safe-Zone Guide** | Renders a touch-transparent 9:16 Reels and Story safe-zone canvas overlay so captions, text, and subjects never get covered by Instagram UI buttons. [Off by default, toggle live in Aurora Hub] |
| **Instagram Custom Branding, Like FX &amp; iOS Share Style** | Customizes Home header text, like-heart animations, iOS-style shared post cards, and Aurora visual styling preferences. [Off by default, toggle live in Aurora Hub] |
| **Instagram Custom Font Scale &amp; Typography Studio** | Enables application-wide custom font scale (75%–140%), font weight control, built-in typeface presets, and local .ttf/.otf font picker inside Aurora Hub. [Off by default, toggle live in Aurora Hub] |
| **Instagram Custom Launcher Icon** | Replaces Instagram's launcher logo with any custom PNG/WebP icon path or switches to one of 13 built-in designer icons (Throwback, Neon, Flame, Floral, Kpop, Metal, Slime, etc.). [Packaging option: static + live switcher]<br><sub>Options: Custom PNG/WebP icon path (optional), Built-in Instagram Designer Icon Preset</sub> |
| **Instagram Custom Typeface &amp; Apple Emoji Pack** | Enables local .ttf/.otf custom typeface loading with SFNT validation, Typeface caching, emoji/multilingual fallback, and 1-tap reset inside Aurora Hub. [Off by default, toggle live in Aurora Hub] |
| **Instagram Custom Version Code Override** | Overrides android:versionCode inside AndroidManifest.xml so patched builds stay protected from unintended Play Store updates.<br><sub>Options: Custom Android Version Code</sub> |
| **Instagram DM Anti-Phishing &amp; Call Blocker Shield** | Guards against suspicious/shortened DM links, blocks unwanted Instagram VoIP calls, and prevents accidental swipe-up Vanish Mode activation. [Off by default, toggle live in Aurora Hub] |
| **Instagram DM Quick-Reply Macros &amp; Message Bookmarks** | Provides offline /slash quick-reply macro expansion, unlimited local chat pinning, and 1-tap DM message bookmarking inside Aurora Hub. [Off by default, toggle live in Aurora Hub] |
| **Instagram Disable Double-Tap Like Gesture** | Blocks accidental double-tap likes on Feed posts via the Window touch proxy. [Off by default, toggle live in Aurora Hub] |
| **Instagram Disable Swipe-to-Camera Gesture** | Blocks accidental left-edge swipes from launching the Story camera. [Off by default, toggle live in Aurora Hub] |
| **Instagram Doomscroll Timer &amp; Bedtime Curfew** | Tracks active on-device Instagram minutes and alerts when your session limit or bedtime curfew is reached. |
| **Instagram Double-Back Exit Guard** | Requires pressing Back twice within 1.8 seconds to avoid accidentally closing Instagram. |
| **Instagram Ear Health Safe Volume Ceiling** | Caps media volume to a configurable safe percentage whenever Instagram resumes. |
| **Instagram Ephemeral Screenshot Alert Shield** | Suppresses ephemeral media screenshot notification pings when active. [Toggle live in Aurora X0R] |
| **Instagram Explore &amp; Search History Purge** | Blocks recent-search tracking pings at the Tigon network layer and declutters search recommendation clutter. [Off by default, toggle live in Aurora X0R] |
| **Instagram External Browser &amp; Custom Share Domain** | Routes external links to your system browser instead of the in-app webview and rewrites shared URLs to custom preview domains such as vxinstagram. [Off by default, toggle live in Aurora Hub] |
| **Instagram Flip-to-Hide Panic Shield** | Instantly mutes media, blacks out the screen, and arms PIN lock within 0.2s whenever you flip your phone face-down using the hardware accelerometer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Force SDR &amp; Anti-HDR Brightness Guard** | Enforces comfortable SDR color presentation and caps sudden HDR peak brightness boosts on Reels and feed photos. [Off by default, toggle live in Aurora Hub] |
| **Instagram Full Story Highlight Archiver** | Archives an entire profile Story Highlight collection into a dedicated folder. [Off by default, toggle live in Aurora Hub] |
| **Instagram Gesture Guards &amp; Double-Tap Like Blocker** | Disables accidental double-tap likes, swipe-to-camera, tab swiping, accidental comment-tap replies, and unconfirmed pull-to-refresh. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost DM Read-Receipt Blocker** | Prevents Direct Message threads from sending seen/read watermarks when active. [Toggle live in Aurora X0R] |
| **Instagram Ghost Mode Accidental Action Lock** | Blocks accidental likes, story replies, and publishing actions while Ghost Mode is armed so stealth browsing never leaks activity. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost Mode Like Blocker** | Blocks accidental likes while Ghost Mode is active. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost Mode Post Blocker** | Blocks accidental publishing actions while Ghost Mode is active. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost Mode Reply Blocker** | Blocks accidental story replies while Ghost Mode is active. [Off by default, toggle live in Aurora Hub] |
| **Instagram Ghost Story Viewer Shield** | Suppresses outbound Story seen-receipt pings while keeping Instagram Live broadcasts 100% untouched. [Toggle live in Aurora X0R] |
| **Instagram Granular Action Button &amp; Settings Row Hider** | Provides fine-grained switches to hide Like, Save, Reels Save, Share, Repost, sharesheet Group button, Audio icon, Reels 2x popup, comment GIFs/emoji row, Reels comment bar, Story reply box, DM search bar, and Settings rows. [Off by default, toggle live in Aurora Hub] |
| **Instagram Granular Feed, Story &amp; Profile Surface Hider** | Provides fine-grained switches to hide the Stories tray, Home feed posts, Explore grid, Highlights, Comments, Captions, Profile counts/tabs/banners, activity bubbles, and subtitle lines. [Off by default, toggle live in Aurora Hub] |
| **Instagram HD Media, Reels, Story &amp; Avatar Saver** | Adds a scoped-storage HD downloader for Instagram photos, Reels, Stories, and profile avatars directly into Pictures/InstagramX0R and Movies/InstagramX0R. [Off by default, toggle live in Aurora X0R] |
| **Instagram Hide App Store Rating Prompt** | Prevents in-app Play Store rating prompts from interrupting browsing. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide DM Inbox Search Bar** | Hides the top search bar inside the Direct Messages inbox. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide DM Media Seen Receipts** | Prevents opened/viewed receipts on Direct Message photos and videos. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Feed Like Buttons** | Hides the heart/like button beneath feed posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Feed Save Buttons** | Hides the bookmark/save button beneath feed posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Instagram Plus Upsells** | Removes Instagram Plus and Meta Verified subscription upsell cards. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Instants Read Receipts** | Prevents outbound seen receipts when viewing Instants media. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Instants Shelf** | Removes the Instants media shelf from your Instagram navigation and inbox. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Live Viewer Presence** | Suppresses outbound Live join and viewer heartbeat pings without disturbing live video playback. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Notes Tray in Inbox** | Hides the Notes bubble tray at the top of Direct Messages. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Notes on Profile Avatars** | Hides floating Note bubbles attached to profile pictures. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Post Repost Button** | Hides the Repost/Reshare action button on posts and Reels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Post Share Button** | Hides the paper-plane share button on feed posts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Profile Follower Counts** | Hides Followers and Following numeric counters on profile headers. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Profile Highlights Tray** | Hides the Story Highlights tray on user profile screens. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Reels Comment Input Bar** | Hides the bottom comment composer bar and author comment pills on Reels. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Reels Save Button** | Hides the save button inside the Reels action rail. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Stories Tray on Home** | Hides the Stories tray across the top of the Home feed. [Off by default, toggle live in Aurora Hub] |
| **Instagram Hide Story Reply Composer** | Hides the Send Message reply box at the bottom of the Story viewer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Keep Screen Awake on Reels &amp; Stories** | Prevents screen timeout while watching Reels, Stories, or Live broadcasts. |
| **Instagram Liquid Glass &amp; Material 3 Surface Theme** | Applies translucent Liquid Glass navigation and chat chrome, Material 3 accent palettes, rounded media corners, and anti-smear dark gray (#121212). [Off by default, toggle live in Aurora Hub] |
| **Instagram Manual &amp; Post-Reply Read Receipts** | Holds Direct Message read receipts until you explicitly tap Mark Read or send a reply in that thread. [Off by default, toggle live in Aurora Hub] |
| **Instagram Manual DM Read Button Mode** | Requires an explicit manual action before sending DM read receipts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Mark DM Read Only After Reply** | Holds DM read receipts until you send a reply in that conversation. [Off by default, toggle live in Aurora Hub] |
| **Instagram Media Forensic &amp; Quote Inspector** | Passively observes loaded Instagram CDN media URLs so you can inspect CDN origin, copy clean tracking-free URLs, and save quotes offline in 1 tap. [Off by default, toggle live in Aurora Hub] |
| **Instagram Meta AI Surface &amp; Prompt Purge** | Hides Meta AI search prompts, floating AI buttons, and AI assistant clutter inside Instagram. [Toggle live in Aurora X0R] |
| **Instagram MicroG &amp; Signature Trust Bridge** | Improves GmsCore/MicroG compatibility, suppresses re-signed build integrity nags, and handles x86/ARM compatibility telemetry cleanly. [Off by default, toggle live in Aurora Hub] |
| **Instagram MobileConfig &amp; Internal Developer Lab** | Adds a live privacy-guarded MobileConfig / Quick Experiments (QE) in-memory hook bridge, flag scanner, override studio, curated hidden feature presets, and structural Internal Developer Activity launcher inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Instagram Mute Heart &amp; UI Haptics** | Silences tactile vibration feedback on likes, double-taps, and UI interactions. |
| **Instagram Navigation Bar &amp; Notes Tray Customizer** | Hides the Notes tray, Instants shelf, hidden DM requests, and empty bottom gaps while customizing navigation tabs and Saved shortcuts. [Off by default, toggle live in Aurora Hub] |
| **Instagram Noisy Disconnect Auto-Pause Shield** | Automatically pauses Reels/Stories playback when headphones or Bluetooth audio disconnect. |
| **Instagram Notification Channel Customizer** | Customizes Instagram Android notification channel names, priority tiers, and smart notification grouping cleanly at runtime. [Off by default, toggle live in Aurora Hub] |
| **Instagram OLED Bedtime Comfort Veil** | Overlays a subtle warm extra-dim filter for comfortable late-night Instagram browsing. |
| **Instagram Per-App HTTP &amp; SOCKS5 Proxy Router** | Routes Instagram JVM network traffic through a user-configured HTTP or SOCKS5 proxy. |
| **Instagram Per-Session Reels Quota Limiter** | Enforces a configurable maximum Reels count per browsing session. [Off by default, toggle live in Aurora Hub] |
| **Instagram Pinch-to-Zoom &amp; Full-Res Photo Viewer** | Unlocks full-resolution image display, pinch/long-press zoom on feed, comments, and Reels, plus full-screen profile avatar inspection. [Off by default, toggle live in Aurora Hub] |
| **Instagram Play Store update shield** | Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Instagram. |
| **Instagram Recalled DM Vault &amp; View-Once Archive** | Preserves recalled/unsent Direct Messages and View-Once media metadata locally on-device (capped at 500 entries) with 1-tap inspection inside Instagram X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Instagram Recents Thumbnail Privacy Shield** | Applies FLAG_SECURE to mask Instagram thumbnails in the Android Recents overview. |
| **Instagram Reels Auto-Mute &amp; Volume Guard** | Automatically starts Instagram sessions with media volume muted when toggled on in Aurora X0R so Reels never blast audio unexpectedly. [Off by default, toggle live in Aurora X0R] |
| **Instagram Reels Scroll Lock &amp; Session Quota Guard** | Enforces Single-Reel scroll lock or a strict per-session Reels viewing quota backed by a 5-second Conscious Gate pause. [Off by default, toggle live in Aurora Hub] |
| **Instagram Reels Seekbar, Speed (0.5x–2.5x) &amp; Story Freeze** | Adds custom Reels playback speed presets (0.5x–2.5x), scrub seekbar control, and Disable Story Auto-Advance so Stories never skip automatically while reading. [Off by default, toggle live in Aurora X0R] |
| **Instagram Reels Tab &amp; Distraction Declutter** | Optionally hides the Reels navigation entry for a focused, distraction-free Instagram layout. [Toggle live in Aurora X0R] |
| **Instagram Reels Touch Lock &amp; Volume-Key Controls** | Adds accidental touch guard and hardware volume-key control support during Reels playback. |
| **Instagram Save Comment Photos &amp; GIFs** | Downloads photos and GIFs attached to post and Reel comments. [Off by default, toggle live in Aurora Hub] |
| **Instagram Save DM Photos &amp; Videos** | Saves standard photos and videos shared in Direct Message conversations. [Off by default, toggle live in Aurora Hub] |
| **Instagram Save DM Voice Notes** | Saves Direct Message voice messages locally into scoped audio storage. [Off by default, toggle live in Aurora Hub] |
| **Instagram Save Instants to Device Gallery** | Exports incoming Instants photos and clips directly to Pictures/InstagramX0R. [Off by default, toggle live in Aurora Hub] |
| **Instagram Screenshot &amp; Flag-Secure Unlocker** | Clears WindowManager FLAG_SECURE restrictions on foreground Instagram screens when enabled so screenshots remain unrestricted. [Off by default, toggle live in Aurora Hub] |
| **Instagram Side-by-Side Clone Package** | Renames package &amp; authorities to com.instagram.android.x0r ('Instagram X0R') so you can install alongside stock Instagram. |
| **Instagram Single-Reel Vertical Scroll Lock** | Locks vertical Reels scrolling after opening a shared Reel link to eliminate doomscrolling. [Off by default, toggle live in Aurora Hub] |
| **Instagram Smart Keyword &amp; Bot Comment Filter** | Filters Feed posts, Reels (including AI-labeled, paid partnership, and low-view clips), and spam/bot comments against user-defined offline keywords. [Off by default, toggle live in Aurora Hub] |
| **Instagram Smart Media Naming &amp; Batch Carousel Saver** | Saves photos, Reels, Carousels, Highlights, and comment images with clean @username_YYYYMMDD naming into per-author subfolders with external downloader handoff. [Off by default, toggle live in Aurora Hub] |
| **Instagram Sponsored Feed &amp; Reels Stripper** | Filters sponsored ad injection requests and promo surfaces across Home Feed and Reels. [Toggle live in Aurora X0R] |
| **Instagram Stealth Active Status &amp; Online Ledger** | Suppresses outbound active-now presence heartbeats while recording passive local last-seen observations on-device. [Off by default, toggle live in Aurora Hub] |
| **Instagram Stealth DM Typing Blocker** | Suppresses outbound Direct Message typing activity indicators when active. [Toggle live in Aurora X0R] |
| **Instagram Story Priority Queue &amp; Zoom-Safe Playback** | Pins VIP/close-friend accounts to the start of the Stories tray, filters muted stories, and keeps stories playing smoothly while pinch-zooming. [Off by default, toggle live in Aurora Hub] |
| **Instagram Strip Unused Manifest Permissions** | Removes unnecessary ad-ID, ad-services, and sensor permissions from AndroidManifest.xml at patch time for tighter privacy. |
| **Instagram Suggested Posts &amp; Follow-Button Hider** | Hides 'Suggested for you' feed cards and distracting inline Follow/Subscribe buttons. [Toggle live in Aurora X0R] |
| **Instagram Suppress Background Wake-Up Syncs** | Reduces idle battery drain by suppressing background sync wake-ups. [Off by default, toggle live in Aurora Hub] |
| **Instagram Suppress Build Expired Nag** | Suppresses build-expiration warning popups on older or patched builds. [Off by default, toggle live in Aurora Hub] |
| **Instagram Threads Cross-Promo Suppressor** | Hides Threads (Barcelona) cross-promotion badges, cards, and upsells across the feed. [Toggle live in Aurora X0R] |
| **Instagram True Black OLED Surface** | Forces pure #000000 OLED window, status bar, and navigation bar chrome across Instagram. |
| **Instagram Upload Instants From Gallery** | Allows selecting existing gallery photos and videos when posting Instants. [Off by default, toggle live in Aurora Hub] |
| **Instagram VP9 Codec &amp; Playback Quality Lock** | Requests VP9 over AV1 on compatible devices, locks default streaming resolution, and enforces configurable mobile Data Saver caps. [Off by default, toggle live in Aurora Hub] |
| **Instagram Virtual GPS Location Spoofer** | Provides an offline coordinate preset &amp; custom latitude/longitude spoofer studio for Instagram location tagging without root or mock-location flags. [Off by default, toggle live in Aurora Hub] |
| **Instagram Watch &amp; Feed History Blocker** | Blocks outbound Reels watch-history, Feed view-history, and Blend visit telemetry pings at the Tigon request layer. [Off by default, toggle live in Aurora Hub] |
| **Instagram Zero Advertising ID &amp; Telemetry Guard** | Neutralizes Google Advertising ID lookups inside Instagram for enhanced privacy hygiene. |
| **Instagram custom app name** | Changes Instagram's launcher display name to a custom label. |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `2.6.2` `2.6.0`

| Patch | Details |
|---|---|
| **Locket 3D LUT Photo Grading** | Apply a local 3D .cube file with a standard input range and a grid of up to 33 points per axis. |
| **Locket Account Export &amp; ZIP Media Saver** | Request an account export in Locket settings and save supported media from a ZIP you select. Archive contents depend on Locket. |
| **Locket Ad Reporting Blocker** | Disable ad impression reporting endpoints. |
| **Locket All History Share Destinations** | Unlock every share sheet destination from History. |
| **Locket AppsFlyer Analytics Blocker** | Prevent AppsFlyer attribution SDK from starting. |
| **Locket Aurora Control Hub** | Installs an exclusive native Settings entry, dynamic launcher shortcut, Aurora v7.0 Hub (222+ languages &amp; .kxprof backup), and opt-in floating pill (default OFF). |
| **Locket Auto-Save Moments** | Save new photos and videos from friends to the gallery, once each. |
| **Locket Auto-Save Sent Photos** | Save outgoing photos to Pictures/Locket automatically. |
| **Locket Battery Time Caption** | Add the battery level to the time caption. |
| **Locket Birthday Prompt Hider** | Suppress the birthday feature popup prompt. |
| **Locket Black System Bars** | Request black status and navigation bars where Android allows it. |
| **Locket Camera Grid Overlay** | Display a rule-of-thirds grid on the viewfinder. |
| **Locket Camera Grid and Level** | Show a rule-of-thirds grid and a tilt indicator. |
| **Locket Camera JPEG Size Limit** | Limit camera JPEGs to 1600 pixels on the longest side. |
| **Locket Camera Level Line** | Display a live horizon level indicator on the viewfinder. |
| **Locket Camera Model for JPEG Copies** | Add a camera model label to a new JPEG copy from Studio. |
| **Locket Camera Quality Setting** | Expose the native camera quality setting in Locket. |
| **Locket Camera Torch Hold** | Keep the torch on while the camera is visible. |
| **Locket Camera Zoom Stops** | Cycle through configured zoom ratios within the camera's available range. |
| **Locket Caption Overlays Unlock** | Unlock gated caption overlay items locally. |
| **Locket Caption Templates** | Choose a preset caption to copy to the clipboard. |
| **Locket Caption Tips Hider** | Hide caption interaction tooltips in the editor. |
| **Locket Chat Peek** | Read chats without sending read receipts, while moment views are still reported. |
| **Locket Copy Current Time** | Add the current time with seconds to the caption menu. |
| **Locket Custom Accent Colour** | Replace the yellow accent with your colour. |
| **Locket Custom Launcher Label** | Changes the launcher label while preserving Locket’s package for sign-in. A differently signed APK cannot update the Play Store installation.<br><sub>Options: Package mode, Launcher label</sub> |
| **Locket Custom Quick Emoji Reactions** | Edit the default emoji list in the reaction menu. Reopen Locket to reload. |
| **Locket Daily Reminders Blocker** | Skip daily reminder check-in prompts. |
| **Locket Default Back Camera** | Open the camera facing away from you. |
| **Locket Double Tap Like** | Double tap a History photo to send a heart. |
| **Locket Early History Ads Blocker** | Prevent early rendering of History feed ads. |
| **Locket Email Sign-In Unlocker** | Keeps direct Email sign-in visible alongside phone authentication on Locket login screens. |
| **Locket Extended Captions** | Raise the caption limit to 1000 characters and 100 lines. The server may still reject it. |
| **Locket Film Strip Poster** | Arrange 2 to 4 selected photos in a vertical film strip. |
| **Locket Film Tones** | Apply warm film or monochrome tones to a photo copy. |
| **Locket Fix History Reactions** | Include the from_memory flag on reactions sent from History so recipients receive them. |
| **Locket Fix History Swipe Stall** | Disable overscroll stretch on History pagers and scroll containers so rapid swipes stay smooth. |
| **Locket Forced-Update Bypass** | Skips mandatory version-wall prompts on patched Locket builds so updates never lock out the app. |
| **Locket Fresher Friend Cache** | Keep friend list cache fresh with a 1-hour threshold. |
| **Locket Friend Nicknames** | Give friends private nicknames and open their original avatar. |
| **Locket Full Photo Fit** | Place a gallery photo on a blurred square instead of cropping it. |
| **Locket Full Screen Brightness** | Boost display brightness while Locket is active. |
| **Locket Gallery Photo Studio** | Preview a gallery photo and save a JPEG copy up to 2048 px. No automatic posting. |
| **Locket Gallery Video Upload** | Send a library video or Motion Photo as a Locket video of up to 10 seconds. |
| **Locket Ghost Mode Chat Receipts** | Strip read receipt flags from outgoing chat requests. |
| **Locket Ghost Mode Moment Views** | Prevent automatic moment view receipts from being sent. |
| **Locket Gold Badge Display** | Force the local Locket Gold star badge state to active. |
| **Locket Gold Entitlements Unlock** | Return true for local Gold entitlement checks. |
| **Locket Gold Subscribe Button Hider** | Hide the Gold subscription upsell button on the home screen. |
| **Locket Groups Heartbeat Data Saver** | Slow group websocket heartbeat checks to 5 minutes to save data. |
| **Locket Haptic Feedback Flag** | Control the RemoteConfig haptic feedback flag independently. |
| **Locket Hardware Button Zoom** | Zoom the live camera with the phone's volume buttons. |
| **Locket High Refresh Rate 120Hz** | Prefer the highest display refresh rate mode. |
| **Locket High-Quality JPEG Thumbnails** | Force upload thumbnail quality to at least 95%. |
| **Locket History Ads Blocker** | Disable advertisement cards in the History feed. |
| **Locket History Cache Window** | Raise the History manager maximum cache window to 750 items. |
| **Locket History Catch Up** | Use the native Catch Up viewer when available. |
| **Locket History Friend Cards** | Hide promotional friend suggestion cards inside History. |
| **Locket History Search and Bookmarks** | Search loaded moments by friend or date and bookmark them. |
| **Locket History Video Sound** | Play videos in history with sound instead of muted. |
| **Locket Horizontal Photo Flip** | Mirror the selected photo horizontally in the studio. |
| **Locket JPEG Metadata Cleanup** | Remove EXIF data and comments when encoding JPEG images. |
| **Locket JPEG Quality** | Use the JPEG compression quality selected in advanced settings. |
| **Locket Keep Screen Awake** | Keep the screen awake while viewing Locket. |
| **Locket Landscape Orientation Lock** | Allow camera orientation rotation for landscape capture. |
| **Locket Larger History Pages** | Increase History v4 page fetch size to 36 items. |
| **Locket Launcher Settings Shortcut** | Expose a launcher shortcut for opening Aurora Hub. |
| **Locket Limit Analytics** | Block selected analytics services at startup. |
| **Locket Live Flag Lab** | Adjusts supported camera, history and widget display flags locally when Locket next reads them. |
| **Locket Local Date Stamp** | Add the current local date to the photo copy. |
| **Locket Local Gold &amp; Upsell Blocker** | Enables local Gold UI perks and celebrity star badge while hiding subscription upsell prompts. |
| **Locket Local PIN Prompt** | Ask for the configured PIN when returning to Locket. |
| **Locket Local Streak Number** | Change the streak shown on your send screen only. |
| **Locket Longer Video Recording** | Extend camera video recording duration limits. |
| **Locket Manual Cache Cleanup** | Adds a button to clear temporary cache files from Locket settings. |
| **Locket Moment Recall &amp; Deleted Vault** | Archives recalled moments and unsent chat messages locally so deleted memories stay viewable. |
| **Locket Monthly Media ZIP** | Archive local photos and videos by month. |
| **Locket Motion Photo Still** | Import only the still frame of a Motion Photo. |
| **Locket Multi-Window Support** | Requests resizable activities and removes the maximum aspect ratio constraint. |
| **Locket Music Captions** | Show the music option in the native caption editor. |
| **Locket Mute Camera Sounds** | Mute camera sounds played through Android media sound controls. |
| **Locket Mute Touch Haptics** | Silence UI haptic feedback across Locket. |
| **Locket Navigation Bar Pure Black** | Force pure black navigation bar on OLED screens. |
| **Locket Nimbus Startup Control** | Prevent the Nimbus advertising service from starting. |
| **Locket Notification Privacy Shield** | Redact lockscreen notification details to private visibility. |
| **Locket Notification Quiet Hours** | Suppress notifications during the hours set in advanced settings. |
| **Locket Offline Caption Phrases** | Translate common captions between English and Vietnamese. |
| **Locket Paywall V2 Blocker** | Disable the subscription paywall v2 prompt. |
| **Locket Photo Brightness** | Lighten or darken a copy of a photo in the studio. |
| **Locket Photo Drawing** | Draw with your finger on a photo copy in the studio. |
| **Locket Photo Upload Size** | Show the local photo size in bytes before a new upload. |
| **Locket Play Store Update Shield** | Raises the APK version code to discourage automatic replacement by the Play Store. |
| **Locket Pocket Shutter Protection** | Block camera taps when the proximity sensor detects a cover. |
| **Locket Pocket Touch Lock** | Block accidental viewfinder touches when pocket lock is active. |
| **Locket Privacy Choices Setting** | Show the Privacy Choices menu inside native settings. |
| **Locket Private Photo Draft** | Save one photo draft on this device. Saving again replaces it. |
| **Locket Private Upload** | While on, new photos and videos are sent only to you, even when friends are selected. |
| **Locket Private Widget Placeholder** | Replace the next widget update with a private placeholder until disabled and refreshed. |
| **Locket Profile Cache Stale Limit** | Keep profile cache valid up to 6 hours before refetching. |
| **Locket Profile Contact Mask** | Hide phone and email on the profile screen. |
| **Locket Profile Discovery Popups Blocker** | Suppress feature discovery popup prompts. |
| **Locket Promotional Popups Blocker** | Suppress promotional and referral popups on startup. |
| **Locket QR Code Scanner** | Enable profile QR code display and native QR scanning. |
| **Locket QR Discovery Tooltips** | Control QR code discovery tooltips in the profile view. |
| **Locket Quick Settings Tile** | Provide a Quick Settings tile to jump straight to Locket X0R. |
| **Locket Quick Tile &amp; Shortcut Launcher** | Registers a Quick Settings tile and dynamic launcher shortcut for 1-tap Locket Aurora Hub access. |
| **Locket Raise Friend Limit** | Disable invite-link friend cap checks. |
| **Locket Referral Popups Blocker** | Hide rewarded referral popup dialogs. |
| **Locket Refresh Rate and Keep Awake** | Request the selected refresh rate, keep the screen on and mute touch feedback. |
| **Locket Rollcall &amp; Groups Unlock** | Enable Rollcall and Groups features via RemoteConfig. |
| **Locket SSL Pinning Bypass** | Bypass OkHttp CertificatePinner verification checks. |
| **Locket Screen Fill Light** | Draw a warm light around the edges of the screen. |
| **Locket Screen and Notification Privacy** | Restrict screenshots and mark public notifications as private. |
| **Locket Screenshot Privacy** | Apply FLAG_SECURE to hide previews and block screenshots. |
| **Locket Seasonal Widget Frame** | Unlock seasonal widget frame events. |
| **Locket Selfie Camera Setting** | Expose the native selfie camera configuration toggle. |
| **Locket Sentry Crash Telemetry Blocker** | Prevent Sentry crash telemetry initialization. |
| **Locket Shorter Shutter Delay** | Skip the optional wait before capture. Focus can be less stable. |
| **Locket Silent Video Copy** | Save an MP4 copy of a selected video without its audio track. |
| **Locket Square Video Import** | Skip encoding compatible square videos. |
| **Locket Status Bar Pure Black** | Force pure black status bar on OLED screens. |
| **Locket Stealth Moment &amp; Chat Ghost** | Stops moment view reports and chat read receipts. |
| **Locket Store Review Prompts Blocker** | Disable Play Store rating prompts after sending moments. |
| **Locket Streak Silencer** | Silence daily streak reminder nudges and streak notification prompts. |
| **Locket Studio Share Sheet** | Save a JPEG copy and open the Android share sheet. |
| **Locket Text Size** | Apply the text scale selected in advanced settings. |
| **Locket Time Caption Offset** | Shift the time caption by the minutes you set. |
| **Locket Two-Photo Collage** | Place a second photo beside the first in the studio. |
| **Locket Ultra-Wide Lens** | Request the separate ultra-wide lens on supported devices. |
| **Locket Upload Failure Notice** | Show a notification when a send fails. |
| **Locket Upsell Features Blocker** | Clear the remote upsell feature map. |
| **Locket Username Suggestions** | Enable username suggestions when claiming or searching handles. |
| **Locket Username Tip Banner** | Control the username tip banner in profile setup. |
| **Locket Video Upload Size** | Show the local video size in bytes before a new upload. |
| **Locket Viewfinder Rotation** | Allow the viewfinder to follow screen rotation. |
| **Locket Viewfinder Tools** | Open camera controls from the viewfinder. |
| **Locket Volume Down Self-Timer** | Trigger a 3-second shutter countdown with Volume Down. |
| **Locket Volume Key Countdown** | Uses either volume key in Locket to display a 3-second countdown without taking a photo. |
| **Locket Volume Up Self-Timer** | Trigger a 3-second shutter countdown with Volume Up. |
| **Locket Weather Location Override** | Use the coordinates you set for weather captions. |
| **Locket Widget Battery Guard** | Pause widget updates automatically when battery saver is active. |
| **Locket Widget Double Tap Like** | Double tap a widget to send a heart for that moment. |
| **Locket Widget Friend Filter** | Show only selected friends on the widget. |
| **Locket Widget Image Styling** | Round widget photo corners or dim photos at night on their next update. |
| **Locket Widget Night Dimmer** | Dim widget photos automatically during night hours. |
| **Locket Widget Refresh &amp; Battery Guard** | Limit repeated updates separately for each home widget while battery saver is active. |
| **Locket Widget Refresh Guard** | Throttle frequent home-screen widget refresh calls. |
| **Locket Widget Rounded Corners** | Apply custom rounded corners to home-screen widget photos. |
| **Locket Year of the Horse Icon** | Unlock the Year of the Horse app icon option. |
| **Locket reCAPTCHA Gates Bypass** | Disable reCAPTCHA enforcement across auth and social actions. |

---

## Messenger (com.facebook.orca)

<img src="https://publicmetadata.co.uk/com.facebook.orca" width="48" height="48" alt="">

**Supported versions:** `591.1.0.72.94` `590.0.0.61.199`

| Patch | Details |
|---|---|
| **Accidental call confirmation prompt** | Shows a localized confirmation dialog before starting an audio or video call so accidental taps never ring anyone. [Toggle in Settings: Live] |
| **Advertising ID Strip** | Strip com.google.android.gms.permission.AD_ID from AndroidManifest.xml on Android 13+. |
| **Anti-expiry version code guard** | Raises android:versionCode in AndroidManifest.xml (default 2147483647) to stop Play Store auto-updates while preserving Messenger's real versionCode for its own internal self-reads (AppComponentManager/JobScheduler/ACRA).<br><sub>Options: Spoofed versionCode, Spoofed versionName (optional)</sub> |
| **Anti-scam &amp; spam message detector** | Detects common offline scam, fake courier, and phishing patterns in incoming messages and flags them with a high-visibility warning. [Toggle in Settings: Live] |
| **Auto media cache hygiene** | Reclaims gigabytes of stale temporary Messenger media cache older than 7 days while preserving login sessions and preferences. [Toggle in Settings: Live] |
| **Auto-archive played voice notes** | Automatically saves each voice message you play to Recordings/Messenger via non-root MediaStore (SHA-256 deduplicated). [Toggle in Settings: Live] |
| **Auto-collapse bottom bar on scroll** | Enables Messenger's native scroll-away behavior so the bottom navigation bar smoothly hides as you scroll down your chat list (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Auto-mute inline chat videos** | Automatically mutes MediaPlayer volume on inline chat videos so accidental taps never blast audio in public or offices. [Toggle in Settings: Live] |
| **Avatar HD zoom &amp; saver** | Lets you view and download full-resolution profile avatars through the Liquid Glass quality downloader with real file-size probing. [Toggle in Settings: Live] |
| **Batch chat select &amp; restricted alerts** | Enables bulk chat selection workflows and restores local alerts for conversations in your Restricted list. [Toggle in Settings: Live] |
| **Biometric &amp; PIN app lock** | Adds an opt-in non-root BiometricPrompt &amp; device-PIN lock with a fail-closed FLAG_SECURE shield that automatically re-locks after backgrounding (immune to Master Pause). [Toggle in Settings: Live] |
| **Block Meta AI thread initiation** | Stops direct conversations with Meta AI and AI bots from opening via search, links, or the chat list. [Toggle in Settings: Live] |
| **Block Meta Audience Network SDK** | Disables Meta Audience Network ad SDK activities in Messenger's manifest so third-party ad activities cannot launch. |
| **Block Meta client analytics telemetry** | Stops Analytics2 upload services/receivers (releasing starter wakelocks cleanly), in-process upload starters, and native XAnalytics flush timers. [Toggle in Settings: Live] |
| **Blur behind menus (Android 12+)** | Adds native GPU backdrop blur behind long-press message/chat menus, popup sheets, and dialogs on Android 12+. [Toggle in Settings: Live] |
| **Bottom navigation tab layout studio** | Unlocks granular live switches in Messenger Aurora Hub to hide Notifications/People tabs or reveal Instants, Menu, People, and Settings bottom tabs. [Toggle in Settings: Restart] |
| **Business &amp; AI chat clutter surgeon** | Strips 3D Avatar stickers, business quick-reply/typing suggestions, inline event prompts, and mini-games in calls via individual Hub switches. [Toggle in Settings: Restart] |
| **Bypass forced passkey login nag** | Skips passkey prompts during sign-in so re-signed builds avoid attestation loops and fall back to password or device approval. [Toggle in Settings: Live] |
| **Cellular media preload saver** | Detects metered 4G/5G cellular connections and pauses background high-resolution media preloading to conserve mobile data. [Toggle in Settings: Live] |
| **Chat &amp; Profile menu declutter suite** | Lets you hide header audio/video call buttons, thread info rows, Customize theme upsells, Mark as read in long-press menus, and noisy Profile drawer rows. [Toggle in Settings: Live/Restart] |
| **Chat QR &amp; VietQR instant bridge** | Detects VietQR banking payloads and surfaces a quick QR image bridge inside Messenger Aurora without leaving the app. [Toggle in Settings: Live] |
| **Chrome Custom Tabs link bridge** | Opens shared web links in Android Custom Tabs (Chrome / Brave) so you keep browser cookies and ad-blocking while returning straight to chat on Back. [Toggle in Settings: Live] |
| **Classic emoji drawer &amp; caption studio** | Restores the classic emoji drawer layout, pins emoji search to the Emoji tab, and supports placing photo captions above media. [Toggle in Settings: Live/Restart] |
| **Clean copy (Strip invisible trackers &amp; formatting)** | Automatically strips invisible zero-width tracking characters (ZWSP/BOM) and tracking URL parameters when copying text from Messenger. [Toggle in Settings: Live] |
| **Clean inbox subtabs &amp; anti-spinner guard** | Hides cluttered All/Unread/Groups/Channels inbox subtabs and automatically removes Messenger's stuck 'Loading more chats' pagination spinner. [Toggle in Settings: Live] |
| **Clean tracking URLs** | Unwraps l.facebook.com / l.messenger.com link shims and strips fbclid, utm_*, igsh, si, and referral tracking parameters before opening clicked links. [Toggle in Settings: Live] |
| **Clear unread tab badge counters** | Hides badges on tabs, the Facebook button and the Vivo launcher icon. Keeps message notifications. [Toggle in Settings: Restart] |
| **Clipboard image paste bridge** | Adds a one-tap bridge to paste copied images directly from the Android clipboard into your Messenger chat. [Toggle in Settings: Live] |
| **Clone package authority &amp; IPC shim** | Fixes encrypted backup prefs, TAM attachment authority checks, and push dedup provider URIs so renamed/cloned Messenger copies run cleanly. [Always active when applied] |
| **Coarse Location Gate** | Strip ACCESS_FINE_LOCATION from AndroidManifest.xml so Messenger only accesses approximate location. |
| **Coexist beside official Meta suite** | Namespaces shared Meta signature permissions in AndroidManifest and DEX so patched Messenger installs cleanly beside Facebook and other Meta apps without breaking component security. |
| **Compact inbox row density** | Reduces excess vertical row padding in the chat list so more conversations fit comfortably on screen at once. [Toggle in Settings: Live] |
| **Composer &amp; blocked-list privacy tidy** | Collapses secondary composer tools into the + drawer, hides the top new-message pencil button, and masks contact avatars on the Blocked Users list. [Toggle in Settings: Live] |
| **Confirm before quick reaction (Like 👍)** | Shows a confirmation dialog before sending accidental Hot Like / thumbs-up quick reactions in chats. [Toggle in Settings: Live] |
| **Contacts &amp; Secure Storage toolkit** | Enables sending Instants from device Gallery, surfaces direct Remove Contact actions, and unlocks E2EE Secure Storage reset controls. [Toggle in Settings: Live/Restart] |
| **Cross-app floating reference pin** | Pins clipboard text (bank accounts, addresses, order IDs) into a draggable Liquid Glass mini-card floating over other apps with 1-tap copy. [Toggle in Settings: Live] |
| **Custom Gallery picker package** | Targets a specific external Gallery or Photos app package (e.g. Google Photos or Samsung Gallery) when launching the media picker. [Packaging option]<br><sub>Options: Target Gallery package name</sub> |
| **Custom Messenger app name (Standard or Clone)** | Renames Messenger's home-screen launcher label independently (e.g., Notes, Work Chat, Messenger X0R) even without cloning the package. [Packaging option: static]<br><sub>Options: Custom launcher name</sub> |
| **Custom Messenger launcher icon** | Replaces Messenger's launcher icon with a custom PNG icon path on your device for personalization or home-screen disguise. [Packaging option: static]<br><sub>Options: Custom PNG icon path (optional)</sub> |
| **Custom chat audio studio** | Plays your custom notification chime or open-chat sound whenever a new message arrives in the active conversation. [Toggle in Settings: Live] |
| **Custom double-tap gesture** | Prevents accidental double-tap heart reactions while scrolling chat history or switches double-tap priority to copy/translate. [Toggle in Settings: Live] |
| **Custom home header** | Replaces the Messenger wordmark at the top of the chat list with your own custom title and optional centering. [Toggle in Settings: Live] |
| **Custom location pin share** | Creates clean shareable map pin links for any chosen meetup coordinates without exposing your real home GPS. [Toggle in Settings: Live] |
| **Declutter Friend Request prompts** | Hides inline Friend Request cards inside the main chat list. [Toggle in Settings: Restart] |
| **Declutter People You May Know cards** | Hides People You May Know suggestion sections at the top and bottom of your inbox. [Toggle in Settings: Restart] |
| **Declutter Search suggestion rows** | Removes null-state Suggested sections and People You May Know rows inside Messenger Search. [Toggle in Settings: Live] |
| **Decoy PIN panic vault mode** | Lets you configure a secondary decoy PIN on App Lock that opens Messenger in a clean facade while hiding sensitive threads and the Recalled Vault. [Toggle in Settings: Live] |
| **Deep telemetry &amp; Wi-Fi scan firewall** | Blocks Messenger from reading nearby Wi-Fi scan results and returns a zeroed, limit-ad-tracking advertising ID. [Toggle in Settings: Live] |
| **Deep telemetry &amp; dwell-time shield** | Drops attention/dwell-time analytics, inbox ad-click telemetry, MQTT live-connection logs, and installed-app/device-ID scans via individual Hub switches. [Toggle in Settings: Live] |
| **Direct Gallery-to-Composer bridge** | Injects photos and videos chosen from your external Gallery app straight into the active conversation composer without extra forwarding steps. [Toggle in Settings: Live] |
| **Direct Story media saver** | Adds Messenger's native Save option to the More options menu AND a floating ↓ HD multi-quality Story downloader with live file-size estimation (Original / High / Compact SD / Cover) on photo and video stories. [Toggle in Settings: Live] |
| **Disable auto-playing GIFs &amp; animated stickers** | Stops GIFs and animated sticker loops from playing automatically in chats to save battery and reduce distraction. [Toggle in Settings: Live] |
| **Disable disappearing messages swipe-up** | Prevents accidental upward overscroll gestures inside a chat from toggling disappearing messages mode. [Toggle in Settings: Live] |
| **Disable rich URL link previews** | Prevents generating or fetching rich link preview cards in chats to save mobile data and prevent preview-fetcher IP/metadata leaks. [Toggle in Settings: Live] |
| **Disguised direct-chat home shortcut** | Pins a neutral home-screen launcher shortcut (e.g. Quick Notes) that jumps directly into Messenger with custom disguise labeling. [Toggle in Settings: Live] |
| **E2EE pinned message banner** | Displays a compact floating pinned-message bar at the top of end-to-end encrypted conversations with one-tap view, copy, and unpin. [Toggle in Settings: Live] |
| **Enable chat heads &amp; split screen** | Unlocks Chat Heads and Android 11+ Native Bubbles (with Bubble keyboard inset fix) and enables full Android multi-window split-screen support in AndroidManifest. [Toggle in Settings: Restart] |
| **Encrypted Vault backup (AES-256)** | Exports your Recalled Message Vault into a password-protected PBKDF2 + AES-256-GCM .x0r backup file under Download/Zaxor/Messenger/Backups/. [Toggle in Settings: Live] |
| **Ephemeral capture &amp; stealth screenshot shield** | Unlocks screen capture, unlimited View-Once replay, and automatic X0R Vault archiving on View Once / ephemeral media while suppressing Android 14+ and legacy screenshot detection alerts. [Toggle in Settings: Live] |
| **Exact message timestamps (HH:mm:ss &amp; timezone)** | Displays exact sent hour:minute:second (HH:mm:ss) and configurable contact timezone under chat messages, plus exact recall time (HH:mm:ss) on recalled messages and Vault entries. [Toggle in Settings: Live] |
| **Expanded full-height peek preview** | Expands the long-press chat preview sheet to 65% of screen height with drag-to-scroll support. [Toggle in Settings: Live] |
| **Extended character limit for Notes** | Raises the 60-character limit in Messenger Notes up to 500 characters (configurable live in Messenger Aurora: 60 / 120 / 250 / 500). [Toggle in Settings: Live]<br><sub>Options: Default Note character limit</sub> |
| **Fix videos that won't send (xHE-AAC)** | Transparently re-encodes xHE-AAC audio tracks to AAC-LC using Android MediaCodec so shared and picked videos always send cleanly. [Toggle in Settings: Live] |
| **Fluid horizontal chat slide transitions** | Applies smooth iOS-style horizontal slide animations when opening and closing conversations without breaking chat heads or bubbles. [Toggle in Settings: Live] |
| **Free voice playback speed (0.75x-3.0x)** | Unlocks custom voice note playback speeds from 0.75x up to 3.0x via Android MediaPlayer PlaybackParams with a Liquid Glass speed picker. [Toggle in Settings: Live] |
| **Full-sensor landscape rotation** | Unlocks full-sensor landscape rotation on Messenger activities via manifest orientation unlock, virtual/super setRequestedOrientation guard, and safe ActivityLifecycleCallbacks. [Toggle in Settings: Live] |
| **Ghost read-receipt shield** | Prevents Messenger from sending 'Seen' read receipts in both standard and E2EE MSYS chats while preserving manual Mark as read and local unread clearing. [Toggle in Settings: Live] |
| **Group sticker flood collapser** | Collapses consecutive bursts of spam stickers in busy group chats so important messages never get buried. [Toggle in Settings: Live] |
| **Hands-free drive TTS reader** | Reads incoming messages aloud through Bluetooth headsets using Android Text-to-Speech while driving or riding. [Toggle in Settings: Live] |
| **Hide AI unread summaries** | Hides Meta AI 'Summarize N unread messages' floating pills, unread divider summary links, and inbox summary pills. [Toggle in Settings: Live] |
| **Hide Active Now green-dot carousel** | Hides the horizontal Active Now online friends bar while optionally keeping Stories intact. [Toggle in Settings: Live] |
| **Hide Broadcast Channel &amp; Community suggestions** | Removes unsolicited Broadcast Channel and Community recommendation cards from inbox and search. [Toggle in Settings: Live] |
| **Hide Create story tile** | Removes the Create story tile at the start of the stories and notes row (588/589 dynamic parameter discovery). [Toggle in Settings: Live] |
| **Hide Facebook buttons &amp; shortcuts** | Hides cross-app Facebook toolbar buttons, Marketplace/FB drawer shortcuts, profile links, and share-to-Facebook buttons. [Toggle in Settings: Restart] |
| **Hide Instants + button** | Hides the floating Instants/Quicksnap + button on the right edge of your chat list and under chat heads. [Toggle in Settings: Live] |
| **Hide Marketplace inbox banners** | Hides Marketplace commerce folder banners and promotional cards cluttering the main inbox. [Toggle in Settings: Live] |
| **Hide chosen chats from list** | Lets you hide selected conversations from the main inbox list and unhide them anytime inside the Messenger Aurora Vault. [Toggle in Settings: Live] |
| **Hide growth &amp; notes upsell prompts** | Hides growth promotion cards and repetitive Notes NUX upsell bottom sheets. [Toggle in Settings: Restart] |
| **Hide stories and notes tray** | Hides the horizontal Stories and Notes tray at the top of the Chats inbox. [Toggle in Settings: Restart] |
| **Hide strangers in Search** | Removes non-contact strangers and More People suggestions from Messenger Search results. [Toggle in Settings: Live] |
| **Icon-only bottom navigation bar** | Removes text labels beneath bottom navigation icons while keeping accessibility descriptions intact. [Toggle in Settings: Restart] |
| **In-app patch update checker** | Adds an on-demand KazeXor GitHub Releases update checker directly inside Messenger X0R Settings Hub (Zero PII). [Toggle in Settings: Live] |
| **Inbox &amp; Moments declutter suite** | Removes Chat Moments cards, joined community folders, recent Reels in Search, recent photo tray cards, Your Story share targets, and Quicksnap surfaces. [Toggle in Settings: Live/Restart] |
| **Incognito Story viewer mode** | Prevents Messenger from reporting Story views back to Meta servers. [Toggle in Settings: Live] |
| **Incognito keyboard (No keyboard learning)** | Sets Android's IME_FLAG_NO_PERSONALIZED_LEARNING on Messenger's chat composer so Gboard and Samsung Keyboard never learn or cache your private chat words. [Toggle in Settings: Live] |
| **Independent Messenger font scale** | Customizes text size (85%-130%) exclusively inside Messenger without changing your phone's global font scale. [Toggle in Settings: Live] |
| **Inline floating video player** | Plays shared YouTube, TikTok, Instagram Reel, and Facebook Watch links in a floating window over your chat after phishing safety checks pass. [Toggle in Settings: Live] |
| **Inline message translator** | Surfaces a quick Translate (X0R) action when long-pressing text messages with VI/EN/JA/KO/ZH target selection, local caching, and optional pinned [Translated] badges below bubbles. [Toggle in Settings: Live] |
| **Invisible online presence mode** | Hides your online presence across MSYS, DGW PresenceWriteRequest, and MQTT /set_client_settings while keeping other people's green active dots visible. [Toggle in Settings: Live] |
| **KazeXor AI Suppression Suite** | Suppress Meta AI search prompts, floating AI button, and AI drawer entry points. |
| **KazeXor Fragment Picker Bridge** | Route legacy Messenger photo picker dispatches through Fragment.startActivityForResult so external gallery pickers return properly. |
| **KazeXor Sibling Signer Bridge** | Preserve Meta sibling IPC trust, FBNS self-verification, and cross-app deep links on patched Messenger. |
| **Keep screen awake while reading chats** | Applies FLAG_KEEP_SCREEN_ON while reading long conversations or documents inside Messenger and releases it automatically on exit. [Toggle in Settings: Live] |
| **Keep taps in chat preview** | Prevents accidental taps on the long-press chat preview from opening the chat and sending Seen so you can safely scroll and interact inside the preview. [Toggle in Settings: Live] |
| **Keyword message shield** | Masks live chat messages matching your custom diacritic-insensitive keyword list to block spoilers or unwanted spam. [Toggle in Settings: Live] |
| **Late-night send confirmation guard** | Guards outgoing messages during configurable late-night hours (default 23:00-06:00) behind an extra confirmation step. [Toggle in Settings: Live] |
| **Launch chat URLs in external browser** | Opens clicked web links in your default external browser instead of Messenger's built-in in-app browser. [Toggle in Settings: Live] |
| **Liquid Glass accent color studio** | Customizes X0R Liquid Glass borders, glow badges, and controls live using 8 luxury palettes or any custom #RRGGBB hex code. [Toggle in Settings: Live] |
| **Liquid Glass chat quick-dock** | Adds an optional (default OFF) compact floating ✦ X0R Liquid Glass pill for 1-tap access to Notes, Reminders, Quick Macros, Any File Picker, Cache Cleaner, and AES-256 Vault Backup. [Toggle in Settings: Live] |
| **Liquid Glass smart inbox filter** | Adds a clean quick-filter bar for viewing Unread, Group, VIP, or Pinned conversations without Meta's cluttered inbox subtabs. [Toggle in Settings: Live] |
| **Live Messenger diagnostics cockpit (Zero PII)** | Adds a Liquid Glass diagnostics dashboard displaying live applied patch count, heap memory, Vault stats, and 1-tap redacted report copy. [Toggle in Settings: Live] |
| **Live call subtitles &amp; Android Auto bridge** | Provides an on-device live subtitle overlay for calls plus Android Auto and MicroG/GmsCore compatibility flags. [Toggle in Settings: Live] |
| **Live outgoing composer translator** | Translates your typed message directly inside the chat composer before sending so you can converse seamlessly across languages. [Toggle in Settings: Live] |
| **Local call duration ledger** | Maintains a private on-device call log recording Messenger caller names, exact HH:mm:ss timestamps, missed status, and duration. [Toggle in Settings: Live] |
| **Local consent-based call audio recorder** | Records both sides of voice and video calls via WebRTC Java audio threads into WAV files saved under Recordings/Messenger Calls with a floating Record/Stop pill. [Toggle in Settings: Restart] |
| **Long-press peek thread preview** | Enables Messenger's long-press chat preview so you can peek at messages without marking them read (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Lossless original-quality photo uploader** | Sends photos at maximum Ultra-HD quality (lossless JPEG passthrough + 98% anti-drop encoding for PNG/WebP/HEIC/4K, disabling UIT v1/v2 &amp; Jarvis quality throttling and raising PhotoQuality floor to 4096px). [Toggle in Settings: Live] |
| **Lossless zero-reencode video passthrough** | Keeps original video quality via zero-reencode passthrough (safe 24.5 MB anti-drop ceiling) and forces IS_HD high-bitrate encoding for larger videos so uploads stay crisp without dropping. [Toggle in Settings: Live] |
| **Mark as read button in chat** | Adds a floating blue checkmark button in chat: tap to mark the conversation read locally without sending Seen, or long-press to confirm sending a remote Seen receipt while Hide read receipts is active. [Toggle in Settings: Live] |
| **Mark chats read locally when opened** | Marks conversations read locally on your phone (clearing bold text and badge counts) whenever Hide read receipts holds back Seen on chat open. [Toggle in Settings: Live] |
| **Markdown bold &amp; italic chat composer** | Adds Bold and Italic Unicode formatting actions to the text selection menu inside Messenger's composer. [Toggle in Settings: Live] |
| **Material You dynamic theme** | Re-tints Messenger's dark surfaces and Mig DarkColorScheme with your Android 12+ Material You Monet wallpaper palette (graceful tinted palette on API 26-30) with zero hot-path overhead. [Toggle in Settings: Live] |
| **MediaView one-tap HD saver** | Adds a floating HD download button inside Messenger's fullscreen media viewer to save original photos and videos directly to Download/Zaxor/Messenger/ without root. [Toggle in Settings: Live] |
| **Message action menu editor** | Filters unused long-press message actions by label right out of Messenger's action builder list to keep your menu clean and thumb-friendly. [Toggle in Settings: Live] |
| **Message follow-up reminder** | Schedules local follow-up reminder notifications (15m / 1h / 3h / Tomorrow 08:00) via a Liquid Glass sheet so you never forget important messages. [Toggle in Settings: Live] |
| **Messenger 120Hz display refresh lock** | Requests your chosen display refresh rate (60Hz, 90Hz, 120Hz, or Max) for Messenger windows with zero extra DEX hooks. [Toggle in Settings: Live] |
| **Messenger Aurora Settings Hub** | Adds the bilingual (Vietnamese/English) 'Messenger X0R' control hub inside Messenger Settings, optional ⚙ X0R quick pill on Chats, launcher dynamic shortcut, and zaxor-messenger://settings deep link with live search, Master Pause, CrashGuard safe mode, Message Log viewer, and JSON backup/restore.<br><sub>Options: Default settings language</sub> |
| **Messenger MobileConfig &amp; Internal Developer Lab** | Adds a live privacy-guarded MobileConfig / Quick Experiments (QE) in-memory hook bridge, flag scanner, override studio, curated hidden Messenger presets, and structural Internal Developer Activity launcher inside Messenger X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Messenger True Black OLED Surface** | Applies pure #000000 AMOLED backgrounds, status bar, and navigation bar in Dark Mode at the Activity window layer with zero hot-path Context.getColor CPU overhead. [Toggle in Settings: Live] |
| **Messenger side-by-side clone package** | Renames Messenger's package name, providers, permissions, shortcuts, and self-targeted intents so a second independent Messenger copy installs cleanly beside stock Messenger. [Opt-in]<br><sub>Options: Cloned package name, Cloned app label</sub> |
| **Meta One &amp; hidden features unlocker** | Unlocks hidden Messenger features and Meta One paywall surfaces (Branded Chat Themes, native Accent Color, per-chat Fonts, Early Access, Quicksnap, Third-Party Chats, Custom Reactions, Status Pog) with quick-launchers in X0R Hub. [Toggle in Settings: Live] |
| **Meta One custom app icons switcher** | Unlocks all 7 built-in Meta One icons plus 5 KazeXor original Adaptive Vector icons (Aurora Cyan, AMOLED Black, Liquid Glass, Royal Violet, Stealth) with Material You monochrome, blocks auto-revert, and adds a live switcher in X0R Settings. [Toggle in Settings: Live] |
| **MicroG &amp; GmsCore push routing** | Routes Messenger push notifications cleanly through MicroG / GmsCore on Huawei and de-Googled devices without Google Play Services. [Packaging option] |
| **Mini Chat rotation &amp; detach guard** | Clamps floating Chat Head / Mini Chat coordinates inside current screen bounds after portrait-landscape rotation or foldable resize, and automatically clears saved overlay state on window detach. [Toggle in Settings: Live] |
| **Multi-photo to PDF bundler** | Combines multiple receipt or document photos into a single crisp on-device PDF file before sharing into Messenger. [Toggle in Settings: Live] |
| **Multi-select batch message unsend** | Populates the neutral 'Pick more' action in Messenger's Unsend dialog so you can select and unsend multiple own messages in one batch. [Toggle in Settings: Live] |
| **Native Android system emoji renderer** | Renders emoji using your phone's native system emoji font instead of Meta's bundled emoji while keeping Messenger's Like thumb intact. [Toggle in Settings: Restart] |
| **Native camera &amp; longer Story bridge** | Adds a quick native system camera launcher for sharper photos/videos and raises client-side Story video duration ceilings. [Toggle in Settings: Live] |
| **Native floating tab bar** | Enables Messenger's built-in floating pill navigation bar and overlay container using structural M4TabNavigationFragment discovery (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **On-device local read-state sync** | Clears bold unread indicators and unread badge counts locally on your phone when tapping Mark as read without notifying the sender, persisting across restarts and resetting on new messages or Mark as unread. [Toggle in Settings: Live] |
| **On-device storage &amp; chat insights** | Runs a 100% offline local scan breaking down cached photos, videos, voice notes, and temporary files with zero telemetry. [Toggle in Settings: Live] |
| **One-tap ghost eye switch** | Adds a one-tap quick toggle inside Messenger Aurora to switch instantly between Ghost Read (hiding Seen) and normal read receipts. [Toggle in Settings: Live] |
| **One-tap smart cache cleaner** | Measures Messenger's bloated image/video cache directories and reclaims storage in one tap via a Liquid Glass sheet while 100% preserving login and X0R Recalled Vault. [Toggle in Settings: Live] |
| **Open settings from logo &amp; menu** | Lets you long-press the top Chats wordmark or Menu header title to open the Messenger Aurora Control Hub directly. [Toggle in Settings: Live] |
| **Per-chat biometric vault lock** | Locks individual private conversations behind an opaque privacy curtain requiring biometric or device PIN verification before displaying messages. [Toggle in Settings: Live] |
| **Per-chat custom wallpaper** | Applies a custom local gallery image as a per-conversation chat wallpaper with an automatic dark readability scrim. [Toggle in Settings: Live] |
| **Per-contact private notes** | Saves encrypted-private on-device notes per conversation (phone numbers, addresses, birthdays, orders) via a Liquid Glass notepad sheet. [Toggle in Settings: Live] |
| **Phishing &amp; punycode link guard** | Inspects clicked URLs offline after unwrapping link shims and warns before opening Punycode (xn--), Cyrillic homographs, raw IP links, shorteners, or bank/Meta lookalike domains. [Toggle in Settings: Live] |
| **Pin inbox search bar permanently** | Keeps the full search bar at the top of your chat list instead of collapsing it into a toolbar icon (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Pin more chats locally** | Raises Messenger's pinned-conversation cap up to 20 chats locally and keeps overflow pinned chats ordered right below server pins (0 hardcoded MobileConfig IDs). [Toggle in Settings: Live] |
| **Pre-send photo anti-fraud watermark** | Stamps a customizable diagonal anti-theft / ID-verification watermark directly onto outgoing photos before send via a Liquid Glass Studio. [Toggle in Settings: Live] |
| **Preserve classic floating chat heads** | Prevents Messenger from demoting the chat notification channel importance to silent and automatically restores pop-ups unless lowered manually. [Toggle in Settings: Live] |
| **Prevent accidental pocket voice recordings** | Guards the composer microphone trigger against brief accidental brushes so you never send 1-second pocket audio clips. [Toggle in Settings: Live] |
| **Privacy anti-peep blur mode** | Applies a 1-tap Liquid Glass privacy blur shield over Messenger in public places or screen recordings with a 5-second tap-to-peek toggle. [Toggle in Settings: Live] |
| **Pure OLED black system bars** | Applies pure #000000 status and navigation bars on Messenger windows for seamless AMOLED and Liquid Glass immersion. [Toggle in Settings: Live] |
| **Quick macros &amp; slash commands** | Expands custom slash triggers (/stk, /dc, /calc 250000*4) inline in the chat composer and adds a Liquid Glass quick-reply snippet sheet. [Toggle in Settings: Live] |
| **Quicksnap Daily Replay Vault &amp; saver** | Automatically archives every received/viewed Quicksnap photo into a per-day vault (YYYY-MM-DD) so you can replay all photos from today or any past day and export them to Gallery. [Toggle in Settings: Live] |
| **Read-only Contacts Gate** | Strip WRITE_CONTACTS from AndroidManifest.xml while keeping optional contact read access. |
| **Recalled message vault (keep all unsent messages)** | Keeps recalled text, photos, videos, voice notes, stickers, files, and links visible in-chat with a crimson [Recalled] badge, restores inbox previews, and archives recalled items into a searchable on-device Vault Studio. [Toggle in Settings: Live] |
| **Repair chat-head inline video playback** | Uses TextureView over SurfaceView for videos in chat heads and Groot players to prevent black or stuck video frames (null-safe). [Toggle in Settings: Live] |
| **Scheduled message dispatch queue** | Queues timed local message dispatches with automatic clipboard staging and high-priority send reminders at your chosen time. [Toggle in Settings: Live] |
| **Scroll-position anchor lock** | Keeps your current reading position anchored when browsing older chat history so incoming messages never yank you back to the bottom. [Toggle in Settings: Live] |
| **Secure chat &amp; hide in Recents** | Applies FLAG_SECURE to Messenger activities to blank chat previews in Android Recents and block unauthorized screen capture. Conflict-aware with Allow screenshots. [Toggle in Settings: Live] |
| **See-through floating tab bar** | Applies configurable frosted translucency (30%-85%) to Messenger's floating tab bar fill, hairline border, and shadows while keeping active icons crisp. [Toggle in Settings: Live] |
| **Send any file attachment** | Unlocks Android's system document picker to attach and send arbitrary file formats (.zip, .pdf, .apk, .mp3, .docx) into Messenger chats. [Toggle in Settings: Live] |
| **Sender-folder media organizer** | Automatically saves downloaded photos and videos into per-sender subfolders under Download/Zaxor/Messenger for instant lookup. [Toggle in Settings: Live] |
| **Sensitive data leak guard (CCCD / Card / OTP)** | Detects payment card numbers (Luhn verified), 12-digit Vietnam CCCD IDs, and bank OTP codes offline in the chat composer before sending, with 1-tap redaction. [Toggle in Settings: Live] |
| **Shake-to-lock emergency shield** | Uses the phone's accelerometer to trigger the privacy blur shield instantly whenever you give your device a quick shake. [Toggle in Settings: Live] |
| **Shoulder-surf contact name mask** | Masks contact display names in inbox rows and chat headers behind neutral aliases for public privacy or screen recordings. [Toggle in Settings: Live] |
| **Show 40-character recovery code** | Restores the 40-character recovery code row inside end-to-end encrypted Message Storage settings (resolved dynamically from FRSC strings). [Toggle in Settings: Live] |
| **Silence Messenger in-app update prompts** | Suppresses Messenger's in-app Play Core update prompts so your patched installation runs without update nags. [Toggle in Settings: Live] |
| **Silent delivery receipt blocker** | Prevents Messenger from publishing /t_dr_batch delivery receipts after draining the batch safely (no queue pile-up). [Toggle in Settings: Live] |
| **Silent incoming call shield** | Silences incoming call ringing, vibration, and full-screen interruptions while preserving a quiet call notification. [Toggle in Settings: Live] |
| **Smart 24MB video compressor** | Calculates optimal video bitrates to compress large 4K clips cleanly beneath Messenger's 24MB upload ceiling while preserving crisp detail. [Toggle in Settings: Live] |
| **Smart auto-reply &amp; quiet mode** | Automatically replies to incoming messages matching your keyword rules or active Quiet Mode schedule via standard Android RemoteInput direct-reply with per-thread cooldown and anti-loop protection. [Toggle in Settings: Live] |
| **Smart bank &amp; parcel extractor** | Automatically detects bank account numbers and courier parcel tracking IDs in chat messages for effortless one-tap copying. [Toggle in Settings: Live] |
| **Smart call &amp; group noise shield** | Combines VIP keyword-only group alert filtering, stranger/spam call shielding, and automatic Bluetooth/gaming busy replies via individual Hub switches. [Toggle in Settings: Live] |
| **Smart text formatter &amp; splitter** | Formats numbered bullet lists and cleanly splits overly long text messages into readable chunks before sending. [Toggle in Settings: Live] |
| **Stealth contact avatar privacy mask** | Hides contact profile pictures in the inbox and chat headers for public-space privacy or clean screen recordings. [Toggle in Settings: Live] |
| **Stealth typing status blocker** | Prevents others from seeing 'Typing...' in both regular and E2EE MSYS conversations. [Toggle in Settings: Live] |
| **Stop MQTT telemetry** | Drops MQTT telemetry topics (/mqtt_health_stats, /fbns_exp_logging, /t_rtc_log) and switches health keepalives to plain pings. [Toggle in Settings: Live] |
| **Stop Meta PhoneID sync** | Stops cross-app Meta PhoneID package enumeration and ordered broadcasts between Meta apps. [Toggle in Settings: Live] |
| **Stories &amp; avatar geometry studio** | Bundles slim Story ring strokes, compact Stories &amp; Notes tray height, squircle contact avatars, ghost action buttons, and custom tab icon tinting. [Toggle in Settings: Live] |
| **Story auto-loop replay** | Continuously loops video Stories smoothly until you manually tap or swipe to the next Story. [Toggle in Settings: Live] |
| **Story freeze at end** | Holds the current Story on screen when its timer completes instead of auto-advancing to the next person, while preserving manual taps and swipes. [Toggle in Settings: Live] |
| **Stranger first-send confirmation guard** | Guards the first outgoing message to non-friend contacts behind an explicit confirmation step to prevent accidental sends. [Toggle in Settings: Live] |
| **Strip AI sticker creation tools** | Hides AI-generated sticker tabs and GenAI sticker suggestion rows in the sticker tray. [Toggle in Settings: Restart] |
| **Strip Messenger inbox sponsor units** | Filters sponsored ad threads (AdContextData) directly out of the Messenger inbox list on Messenger 588/589+. [Toggle in Settings: Live] |
| **Strip Meta ad-attribution parameters** | Removes extended Meta ad-attribution query parameters (mibextid, sfnsn, fb_source, fb_action_ids, __cft__, __tn__, ref) from outbound links. [Toggle in Settings: Live] |
| **Strip Stories bottom navigation tab** | Removes the Stories tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart] |
| **Strip in-thread sponsor promos** | Hides QuickPromotion banners inside open conversations. [Toggle in Settings: Restart] |
| **Strip inbox promo banners** | Hides QuickPromotion banners in your Messenger thread list. [Toggle in Settings: Restart] |
| **Strip photo GPS &amp; EXIF before send** | Losslessly strips GPS coordinates, camera make/model, serial number, timestamps, IPTC, and XMP metadata from JPEG photos before sending while preserving image pixels and orientation. [Toggle in Settings: Live] |
| **Suppress Reels &amp; Watch tab badges** | Suppresses Reels and Watch promotional badges and notification dots across navigation tabs and inbox surfaces. [Toggle in Settings: Live] |
| **Swipe between bottom tabs** | Wraps Messenger's main tab host so you can swipe left and right cleanly across bottom navigation tabs while respecting horizontal Stories carousels. [Toggle in Settings: Live] |
| **Tasker &amp; automation broadcast bridge** | Emits opt-in local Android broadcasts for VIP messages and call events so power users can build Tasker or MacroDroid automations (Zero PII by default). [Toggle in Settings: Live] |
| **Thread time-machine jump** | Adds a one-tap jump to the oldest loaded message in the active conversation without endless manual scrolling. [Toggle in Settings: Live] |
| **Translucent blurred chat bars** | Upgrades the in-chat header and floating composer into live GPU-refractive iOS 27.3 RC Liquid Glass on Android 12+ with multi-layer specular frosted glass fallback on Android 8-11. [Toggle in Settings: Live] |
| **Typing indicator in chat list** | Shows 'typing...' directly over a conversation's last message in your inbox list without opening the chat (0 hardcoded MobileConfig IDs). [Toggle in Settings: Restart] |
| **Universal view-once composer** | Enables the View-Once ephemeral photo capability across all chats where Messenger normally hides the option. [Toggle in Settings: Live] |
| **Unread mentions &amp; links digest** | Extracts @mentions, web URLs, and monetary amounts from long unread group threads into a concise Liquid Glass digest. [Toggle in Settings: Live] |
| **Use system or custom font** | Replaces Meta's bundled Optimistic and Roboto typefaces across Messenger's layout, repository, Roboto loader, and composer EditText with your system or custom .ttf/.otf font. [Toggle in Settings: Restart] |
| **VIP contact presence radar** | Tracks locally chosen VIP contacts and logs their latest observed activity with cooldown-protected alerts. [Toggle in Settings: Live] |
| **Vault HTML evidence exporter (Print PDF)** | Exports your Recalled Message Vault into a styled, XSS-safe, print-ready A4 .html evidence dossier under Download/Zaxor/Messenger/Exports/. [Toggle in Settings: Live] |
| **Vault retention &amp; auto-prune policy** | Configures automatic retention hygiene (Forever / 30 days / 90 days) for your local Recalled Message Vault via a Liquid Glass sheet. [Toggle in Settings: Live] |
| **Voice audio route lock** | Locks voice note playback to your chosen audio route (earpiece or speaker) to stop Messenger from suddenly switching to loudspeaker in public. [Toggle in Settings: Live] |
| **Voice message quick-save button** | Hooks Messenger's message More/context menu params so voice messages expose a direct non-root Save audio action into Music/Messenger. [Toggle in Settings: Live] |
| **Voice note offline transcriber** | Adds an on-device voice-to-text helper inside Messenger Aurora so you can read voice messages silently during meetings or classes. [Toggle in Settings: Live] |
| **Wrong-chat send warning guard** | Highlights sensitive work or family group chats with a warning accent and prompts before sending photos or files. [Toggle in Settings: Live] |
| **iOS 27 Dynamic Island Live Activity suite** | Adds a live ticking MM:SS ongoing-call island pill while multitasking plus an incoming Message Dynamic Island with inline RemoteInput ghost quick reply. [Toggle in Settings: Live] |
| **iOS 27 Liquid Glass PIN &amp; recall guard** | Provides a translucent circular iPhone-style Liquid Glass passcode keypad plus a local countdown reminder to unsend sensitive messages. [Toggle in Settings: Live] |
| **iOS 27 Liquid Glass bubbles &amp; reactions** | Upgrades chat message bubbles, long-press emoji reaction trays, inbox Story rings, and iOS 27 Taptic micro-haptics with translucent optical Liquid Glass polish. [Toggle in Settings: Live] |
| **iOS Liquid Glass incoming call island** | Renders a sleek frosted Dynamic Island pill below the display cutout for incoming Messenger calls with real caller avatar, spring entrance, and iOS Accept / Decline buttons. [Toggle in Settings: Live] |

---

## Netflix (com.netflix.mediaclient)

<img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="48" height="48" alt="">

**Supported versions:** `9.96.1 build 16 74920`

| Patch | Details |
|---|---|
| **120Hz Refresh, Thermal Governor &amp; Browse Typography** | Locks 120Hz refresh rate with thermal throttling governor, late-night grayscale browse filter, and custom browse typography scale. |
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
| **Cinema Loudness Boost, 5-Band EQ &amp; Channel Balance** | Hardware LoudnessEnhancer (+3..+15 dB), 5-Band Cinema EQ, Night DRC, stereo L/R balance, per-device DSP profiles, and Ear Health Guard.<br><sub>Options: Default volume boost gain (dB), Default Cinema DSP preset, Default stereo balance (%)</sub> |
| **Custom Subtitle Studio &amp; Dual Subs** | External .srt/.vtt and Dual Subtitles studio, [CC/SDH] noise cleaner, HyperOS anti-dim guard, and custom font/size/opacity.<br><sub>Options: Default subtitle color, Default subtitle font size (%), Default subtitle vertical bottom margin (%), +1 more</sub> |
| **Declutter Home Feed &amp; Anti-Spoiler Blur** | Filters noisy Home feed rows (Podcasts, Vertical Clips, Top 10/Coming Soon), deduplicates rows, applies local keyword blacklists, and adds Anti-Spoiler episode blur.<br><sub>Options: Hide top Billboard hero banner, Hide Coming Soon / Reminders / Trailers, Hide Top 10 rows, +2 more</sub> |
| **Default Fill-Screen Video Zoom** | Sets granular default video zoom (100%–135% and Fill-Screen crop-to-fill). |
| **Disable Player Pause Timeout** | Prevents the player from exiting back to browse after being paused for a long time. |
| **Disable Trailer &amp; Episode Autoplay** | Keeps trailers and the next episode from starting by themselves.<br><sub>Options: Trailers, Next episode</sub> |
| **Fail-Closed Biometric &amp; PIN Lock** | Secures Netflix profiles and watch history behind fail-closed BiometricPrompt and device PIN.<br><sub>Options: App Lock re-lock timeout</sub> |
| **Headphone Disconnect Auto-Pause** | Automatically pauses playback cleanly when wired or Bluetooth headphones disconnect. |
| **Hide Cluttered Player Buttons** | Selectively hides player overlay buttons (Moments, Cast, Lock, Report, Next Episode, Key Plays).<br><sub>Options: Hide Moments button, Hide Cast / Altcast button, Hide Lock button, +1 more</sub> |
| **Hide Household Verification Prompts** | Suppresses Netflix Household, misdetection, and travel verification prompts across CLCS interstitials and UMA alerts. |
| **Hide Netflix Games Rows** | Removes Netflix Games promotional shelves and cards from the Home feed. |
| **Hide Pause-Screen Ads** | Suppresses advertisements displayed when video playback is paused. |
| **Hide Play Store Rating Prompts** | Suppresses in-app Play Store review and rating prompt dialogs. |
| **Keep Screen Awake, Brightness &amp; Controls Timeout** | Sleep timer &amp; keep-awake, preserve system brightness, cinema night filter, custom controls timeout, and hide content advisory. |
| **MX Brightness/Volume Swipes, Seek &amp; Touch Lock** | Vertical brightness/volume swipes, horizontal swipe-to-seek, custom double-tap &amp; volume-key seek, and 1-tap child touch lock. |
| **Mask Device IDs, VPN &amp; Bluetooth** | Masks Android ID, WiFi MAC/SSID, carrier identifiers, VPN flags, and Bluetooth scan results.<br><sub>Options: Spoof Android ID, Zero Google Advertising ID (GAID), Minimize local network fingerprint, +6 more</sub> |
| **Mute Browse &amp; Home Trailers** | Keeps autoplaying browse and Home preview trailers muted by default. |
| **Netflix A/B Experiments &amp; Flag Lab** | Adds a Widevine-L1-safe, privacy-guarded FastProperty / A/B test in-memory hook bridge, flag scanner, override studio, curated playback/UI experiment presets, and internal Activity launcher inside Netflix X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Netflix Aurora Settings Hub** | Injects the Aurora v5.1 Spatial Glass Settings Hub (222+ languages, 1-Tap Scenarios, Safe Mode, Hook Health &amp; .kxprof Backup).<br><sub>Options: Default settings language</sub> |
| **Netflix Play Store update shield** | [Opt-In] • Bumps AndroidManifest versionCode by +10,000,000 so Google Play never silently overwrites your patched Netflix APK<br><sub>Options: versionCode offset</sub> |
| **Netflix custom app name** | [Opt-In] • Changes Netflix's launcher display label (default: Netflix Aurora) at patch time<br><sub>Options: App name</sub> |
| **Per-app SOCKS5 / HTTP proxy** | [1 Feature] • Routes Netflix OkHttp &amp; HttpURLConnection traffic through a live-configurable SOCKS5 or HTTP proxy (with optional auth) without system-wide VPN<br><sub>Options: Proxy protocol, Proxy host (optional), Proxy port (optional)</sub> |
| **Persistent 3.0x Playback Speed** | Expands playback speed range up to 3.0x and remembers your speed across episodes.<br><sub>Options: Default persistent playback speed</sub> |
| **Player Orientation &amp; System Rotation Lock** | Customizes player orientation lock (landscape/portrait/sensor) and respects Android system auto-rotate lock. |
| **Player Toolbox, A-B Loop, Bookmarks &amp; Downloads** | In-player Studio Toolbox with A-B loop, Anki export, scene timestamp bookmarks, surround offline downloads, and Smart Downloads blocker. |
| **Preferred Audio &amp; Clean Non-SDH Subs** | Persists your preferred audio and subtitle languages with automatic Clean Non-SDH track selection.<br><sub>Options: Preferred audio language, Preferred subtitle language</sub> |
| **Remove Unwanted Bottom Nav Tabs** | Hides unwanted bottom navigation bar tabs for a cleaner browse layout.<br><sub>Options: Hide Clips / Fast Laughs tab, Hide New &amp; Hot / Up Next tab, Hide Search tab, +2 more</sub> |
| **Sanitize Shared Tracking Links** | Strips trkid, shareUuid, and vlang tracking parameters from shared Netflix URLs.<br><sub>Options: Strip 2-letter locale path prefix</sub> |
| **Side-by-Side Netflix Clone Package** | [Opt-In] • Renames package ID (default: com.netflix.mediaclient.x0r) so patched Netflix installs beside stock Netflix.<br><sub>Options: Clone package name</sub> |
| **Skip 'Are You Still Watching?'** | Automatically dismisses 'Are you still watching?' idle prompts during binge sessions. |
| **Skip Startup Splash &amp; Tudum** | Skips the loud Netflix startup splash animation and Tudum intro sound. |
| **Smart Auto-Skip Intros &amp; Recaps** | Presses Skip Intro and Skip Recap for you, and can jump to the next episode.<br><sub>Options: Intros, Recaps, Next episode</sub> |
| **Split-Screen, Double-Back Exit &amp; Watchlist Notes** | Enables split-screen multi-window, double-back exit guard, haptic feedback silencer, and offline watchlist/episode notes. |
| **True-Black OLED Cinema Theme** | Remaps Netflix surfaces to true-black #000000 OLED backgrounds to save battery and eliminate gray glow.<br><sub>Options: Keep subtle elevated card contrast</sub> |
| **Uncapped Cellular Streaming Bitrate** | Removes the restrictive 600 kbps cellular bitrate ceiling with an optional manual cap (0.5–15 Mbps). |
| **Unlock Regional Catalog Languages** | Unlocks hidden regional audio and subtitle catalog tracks without requiring a VPN.<br><sub>Options: Default catalog locale</sub> |
| **Watch-Time Binge Guard &amp; Sparkline** | Tracks local 7-day watch-time sparklines and provides gentle binge-session and bedtime pacer alerts.<br><sub>Options: Watch-time reminder interval</sub> |
| **Zero-Telemetry &amp; Analytics Blocker** | Blocks Netflix telemetry beacons, AD_ID tracking, and background analytics.<br><sub>Options: Strip AD_ID &amp; Install Referrer permissions</sub> |
| **libkxguard.so Native Launch Guard** | Widevine-L1-safe native tamper bypass and 16 KB BTI/PAC launch guard. |

---

## SoundCloud (com.soundcloud.android)

<img src="https://publicmetadata.co.uk/com.soundcloud.android" width="48" height="48" alt="">

**Supported versions:** `2026.12.04-release`

| Patch | Details |
|---|---|
| **SoundCloud Android Auto Home Feed Unlocker** | Hooks DefaultMediaBrowserCatalog to expose Discovery, Stream, and Library shelves as the Android Auto MediaBrowser root. |
| **SoundCloud Cast &amp; Inbox Toolbar Declutter** | Hooks DefaultCastButtonInstaller and TitleBarInboxView to let you hide the Chromecast and Messages/Inbox toolbar icons live inside k4z3x0r Setting. |
| **SoundCloud Clean Stream, Waveform &amp; Icon Studio** | Hooks StreamDataSourceMapper to filter repost clutter and consecutive duplicate reposts, suppresses floating waveform comment bubbles, strips ?si= share trackers, and unlocks Classic / Sunset / Lavender launcher icons. |
| **SoundCloud Command Hub &amp; Declutter Suite** | Adds the flush native 'k4z3x0r Setting' entry inside SoundCloud Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter. |
| **SoundCloud Custom App Label &amp; Update Lock** | Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build. |
| **SoundCloud Media, Browser &amp; Power Tools** | Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting. |
| **SoundCloud OLED Display &amp; Hardware Studio** | Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting. |
| **SoundCloud OneTrust Consent &amp; CMP Suppressor** | Hooks OTPublishersHeadlessSDK to suppress repetitive OneTrust GDPR/CMP consent banners and startup dialogs. |
| **SoundCloud Playback Speed, Pitch &amp; DSP Studio** | Unlocks live 0.5x–2.5x Media3 playback speed with Pitch Lock / Vinyl Slowed / Nightcore modes, non-root 5-Band Equalizer, Sub-Bass Boost, DJ Mix Loudness Normalizer, and Logarithmic Sleep Fade-Out Timer. |
| **SoundCloud Privacy, Telemetry &amp; Ad Shield** | Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield. |
| **SoundCloud Side-by-Side Clone Package** | Renames the package and authorities so you can install a second independent SoundCloud instance beside the stock app. |

---

## Spotify (com.spotify.music)

<img src="https://publicmetadata.co.uk/com.spotify.music" width="48" height="48" alt="">

**Supported versions:** `9.2.8.2987`

| Patch | Details |
|---|---|
| **Android Auto &amp; Car Head Unit Bridge** | Expands SpotifyMediaBrowserService caller verification so patched and cloned Spotify builds work seamlessly on Android Auto, DHU, and Headunit Reloaded. |
| **Audio Clarity EQ, Sub-Bass Boost &amp; Stereo Balance** | Combines 5-Band Audio Clarity EQ, dedicated Sub-Bass Boost DSP (0–100%), and Stereo Balance / Single-Ear Mono downmix inside Aurora Hub. |
| **Audiophile DAC, A-B Loop, Shuffle+ &amp; Auto-Skipper** | Bundles Audiophile DAC/BT kHz telemetry, Track A-B Section Repeater, Fisher-Yates Queue Shuffler, Smart Track Auto-Skipper, and 1-tap Instant Blacklist inside Aurora Hub. |
| **Auto-Pause Shield, Multipoint Guard &amp; Focus Recovery** | Pauses on headphone disconnect, suppresses Bluetooth Multipoint pause/resume loops, and recovers playback after transient audio-focus interruptions. |
| **Biometric PIN Lock, Recents Shield &amp; Per-App Proxy** | Combines PBKDF2-HMAC-SHA256 PIN app lock, Recents FLAG_SECURE thumbnail privacy shield, and per-app HTTP/SOCKS5 proxy router — each toggleable inside Aurora Hub. |
| **Block playlist display ads &amp; ad telemetry** | Disables 19 verified Spotify flags for playlist display/HTML/sponsored-video ads, Premium upsell dialogs, and ComScore ad telemetry (live-toggleable in Aurora Hub). |
| **Chat, AI DJ, Jam &amp; Social Hidden Lab** | Bundles 5 independent hidden social/AI labs (AI DJ v2 &amp; Car Lossless, Free Jam Hosting &amp; Listen-Along, Direct Chat &amp; AI MiniChat, DJ Mixing &amp; AI Playlist, Curator Stats/Listening Party/Comments) — each toggleable individually inside Aurora Hub. [Off by default] |
| **Clean Spotify tracking share URLs** | Removes tracking parameters (si, utm_*, context) from Spotify links you share or copy. |
| **Custom Accent Studio, Vinyl DSP &amp; RoundyUI** | Bundles live Custom Accent Color Studio, Vinyl Pitch &amp; Slowed+Reverb DSP, and RoundyUI soft-corner outline polish — each toggleable inside Aurora Hub. |
| **Custom Spotify app name** | Changes Spotify's launcher display label (e.g. Spotify Aurora) so patched or cloned installs stand out cleanly.<br><sub>Options: Custom app display name</sub> |
| **Disable Canvas video loops** | Disables Spotify's Canvas background video loops to keep static album art, save battery and cut mobile data usage (live-toggleable in Aurora Hub). |
| **Disable Smart Shuffle defaults &amp; upsells** | Prevents Smart Shuffle from being forced as default on Liked Songs and playlists and suppresses shuffle upsells (live-toggleable in Aurora Hub). |
| **Driving HUD &amp; Compact Now-Playing Ticker** | Provides a floating big-button high-contrast Driving/Desk HUD with landscape lock plus an optional compact Now-Playing status ticker. |
| **Ear Health Guard &amp; Low-Battery Eco Mode** | Enforces a configurable safe headphone volume ceiling and activates Low-Battery Eco playback mode below 15% battery. |
| **Enable third-party &amp; MIUI launcher widgets** | Forces media-provider widget access and MIUI dynamic widget flags on to fix blank or unresponsive widgets on custom launchers. |
| **Force internal audio capture policy (DSP / EQ)** | Clamps Spotify's AudioAttributes capture policy to ALLOW_CAPTURE_BY_ALL so RootlessJamesDSP and external EQ apps can process playback non-root. |
| **Hide Create (+) navigation entry** | Turns off Spotify's Create (+) navigation entry flags for a cleaner bottom navigation bar (live-toggleable in Aurora Hub). |
| **Hide Home/Browse Brand Ads, Promos &amp; Watch Feed** | Filters BrandAds, PromotionV1/V3, Banners, CTAs, WatchFeed, Stories &amp; video carousels out of Home and Browse via zero-reflection ProtobufList filter. |
| **Hide audiobooks upsell &amp; podcast hero shelves** | Hides locked audiobook prompt strings and oversized Podcast Hero carousels from the Home feed (live-toggleable in Aurora Hub). |
| **Hide concerts, merch &amp; live-event clutter** | Hides concert campaigns, live-event shelves and merch prompts on Home and artist context menus (live-toggleable in Aurora Hub). |
| **Keep Screen Awake on Lyrics &amp; LRCLIB Fetcher** | Keeps screen awake on Lyrics, enables multi-language/car-player lyrics flags, and adds an open LRCLIB.net synced lyrics fetcher inside Aurora Hub. |
| **LAN Streamer, Songlink, Pomodoro &amp; HD Saver** | Bundles LAN/NAS personal audio server streaming, Cross-Platform Songlink/YouTube Music converter, Focus Pomodoro timer, and HD track metadata snapshot saver inside Aurora Hub. |
| **Listening Stats, Mini Wrapped &amp; Session M3U Backup** | Tracks offline listening time, bedtime curfew, live Top-Artists Mini Wrapped, and 1-tap session .M3U queue backup (zero telemetry). |
| **Local Quick-Pins Dock &amp; Double-Back Exit Guard** | Combines the on-device Quick-Pins launcher dock with Double-Back accidental exit guard — each toggleable inside Aurora Hub. |
| **Lyrics .LRC Exporter &amp; Custom Speed Studio** | Combines 1-tap full lyrics copy &amp; timed .lrc file export with live 0.5x–3.0x Music &amp; Podcast Speed Studio inside Aurora Hub. [Off by default] |
| **Mute heart &amp; UI touch haptics** | Turns off Spotify's heart-button haptic vibration flag for quieter tactile operation (live-toggleable in Aurora Hub). |
| **Native Home feed pull-to-refresh** | Turns on Spotify's built-in pull-to-refresh on the Home feed (live-toggleable in Aurora Hub). |
| **Now Playing Touch Lock, Scroll Lock &amp; Shake Gestures** | Combines Now Playing Touch Lock &amp; volume-key skip, Vertical Scroll Lock, and pocket-safe Shake-to-Skip accelerometer gestures — each toggleable inside Aurora Hub. |
| **OLED Bedtime Veil &amp; 120Hz Smooth Scroll Lock** | Combines hardware warm blue-light bedtime veil / extra-dim overlay with 90Hz/120Hz smooth refresh-rate lock — each toggleable inside Aurora Hub. |
| **Per-Device Audio &amp; Day/Night Profile Scheduler** | Saves per-device Bluetooth/wired volume profiles and runs automatic Day/Night audio &amp; bedtime veil scheduling (22:00–06:00). |
| **Playback, Karaoke &amp; AutoMix Hidden Lab** | Bundles 4 independent hidden audio labs (Karaoke Vocal Removal, Speed v2/Queue/Fade/EQ, AI AutoMix/Crossfade/Remote EQ, Beat-Matched Repeat &amp; Pro Queue) — each toggleable individually inside Aurora Hub. [Off by default] |
| **Podcast Sponsor Chapters** | Opt in to skip sponsored sections of matching Spotify podcast episodes via SponsorBlock. Off by default. |
| **Restore Spotify APK Signature &amp; Update Guard** | Restores Spotify's official signing certificate for self-package signature checks on re-signed builds (fixing blank Home &amp; auth errors) and adds update nag guard. |
| **Smart Sleep Timer Pro &amp; Fade-In Morning Alarm** | Combines countdown Sleep Timer Pro (20s fade-out + shake extend) with a Gentle Fade-In Morning Wake Alarm — each toggleable inside Aurora Hub. |
| **Smart audio-ad automatic volume mute** | Automatically mutes media volume whenever a server-injected audio ad plays and restores volume immediately when real music resumes (live-toggleable in Aurora Hub). |
| **Spotify Aurora Settings Hub** | Installs the in-app Aurora v6.0 Spatial Glass Control Hub, 1-tap Restart Spotify button, draggable floating Aurora pill, CrashGuard Safe Mode, redacted diagnostics, .kxprof backup, and live isApplied feature registry for Spotify.<br><sub>Options: Default settings language</sub> |
| **Spotify Remote Config &amp; Flag Explorer** | Adds a live privacy-guarded Remote Config / Properties in-memory hook bridge, flag scanner, override studio, curated client experiment presets, and internal Activity launcher inside Spotify X0R Hub. [Off by default, toggle live in Aurora X0R] |
| **Spotify clone package** | Installs the patched Spotify beside the stock app under a different package name. |
| **Strip Premium tab &amp; upgrade banners** | Turns off Spotify's Premium bottom-navigation tab and Premium marketing entry flags (live-toggleable in Aurora Hub). |
| **Suppress Player Upsells &amp; Block Video Ad Pre-Cache** | Turns off Now Playing promo badges, membership/paid-podcast banners, contextual upsells, and background video ad pre-caching — each toggleable inside Aurora Hub. |
| **Suppress Spotify in-app promo modals** | Stops Spotify's in-app message platform (upsell/promo popups, banners, bottom sheets) from showing. |
| **Track Notes, Podcast Bookmarks &amp; Anki Flashcards** | 100% offline vault inside Aurora Hub for track notes, timestamped podcast/audiobook bookmarks, and Anki-ready language study flashcards (.CSV). |
| **True Black OLED Audio Surface** | Replaces Spotify's dark grey base, elevated, drawer, settings, and sheet surfaces (#121212–#2a2a2a) with true OLED black (#000000). |
| **Ultra-Lite Image Blocker &amp; Safe Cache Cleaner** | Combines Coil3 Data Saver image blocking with a 1-tap safe offline cache cleaner (keeps downloaded Premium music intact) — each toggleable inside Aurora Hub. |
| **Unlock Library 20-pin capacity** | Lets Your Library show and accept more pinned items than Spotify's default limit. |
| **Video, Lyrics &amp; Transcripts Hidden Lab** | Bundles 3 independent hidden media labs (Podcast Transcripts &amp; Video PiP, Music Videos &amp; Full-Length Switch, Multi-Language Lyrics/Stickers/Car Player) — each toggleable individually inside Aurora Hub. [Off by default] |
| **Visual, Snake Game, Import &amp; Debug Hidden Lab** | Bundles 5 independent hidden power labs (Cover Art Snake &amp; Gestures, Custom Icons/Dynamic Colors/Widget, Import Music/Group Blends/Filters, Smart Glasses &amp; WearOS, Internal Developer &amp; Debug Tools) — each toggleable individually inside Aurora Hub. [Off by default] |
| **Zero Advertising ID &amp; telemetry hygiene** | Returns a zeroed UUID and limit-ad-tracking=true from AdvertisingIdClient$Info when toggled on in Aurora Hub. |
| **Zero-wait Esperanto ad slot interceptor** | Intercepts all 4 Spotify Esperanto ad-slot RPCs (GetAds, CreateSlot, PrepareSlot, TriggerSlot) with clean empty responses (live-toggleable in Aurora Hub). |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.01` `experimental 26.12.02` `experimental 26.12.02.r1`

| Patch | Details |
|---|---|
| **1-Tap Master Ghost Mode &amp; Stealth Receipts** | Activates 1-Tap Master Ghost Mode (6 stealth shields) and suppresses Read/Delivery/Typing receipts with per-chat stealth overrides. |
| **1-Tap Media, Story Saver &amp; Expired Media** | Adds 1-tap avatar, cover, Story, ZVideo, and HLS media downloads and keeps expired media accessible. |
| **44.1kHz Studio Voice Notes, Speed &amp; .m4a Saver** | Upgrades voice messages to crisp 44.1kHz studio audio with persistent playback speed control, on-device voice-to-text transcript, and 1-tap .m4a audio export. |
| **5x2 Contacts Grid, Focus Reader &amp; Profile MP3 Music** | Expands search recent contacts to a dense 5x2 grid, adds distraction-free Chat Focus Reader mode, and restores Profile MP3 Music. |
| **Accessible Share Actions** | Experimental. Labels Send and Retry for screen readers and scales the Continue label with Android font size. Select when patching. |
| **Ad-Free Inbox, Timeline, Stories &amp; ZVideo Blocker** | Removes inbox ZInstant ads, timeline sponsored cards, Story/Community/Adtima offline ads, ZVideo ads, rolled-media/reaction promos, mutual-feed surveys, and fixed notification-restriction nag banners. |
| **Adaptive Launcher Icon Studio** | [15+ Presets] • 11 Adaptive Icons (incl. Black Classic &amp; Black Inverted) + Live Disguise Aliases (Notes, Calculator, Calendar &amp; optional Alternate App Name) + Custom Icon Import • Live switching in Aurora v7.0 Hub without re-patching<br><sub>Options: Custom icon: foreground, Custom icon: monochrome, Custom icon: notification, +3 more</sub> |
| **Anti-Recall Keeper &amp; Recalled Message Vault** | Keeps incoming recalled messages visible in-place with clean inline badges and archives them in a local searchable Recalled Message Vault with TXT/JSON export. |
| **Biometric Chat &amp; App Lock** | Secures Zalo &amp; private chats with fail-closed biometric/PIN authentication. |
| **Bottom Navigation Customizer &amp; Minimal Top Bar** | Hides and reorders Zalo bottom navigation tabs and streamlines the top bar for a cleaner workspace. |
| **CRM Contact Notes, Bookmarks, Reminders &amp; Drafts** | Stores searchable offline CRM notes per contact, Group Focus Digest &amp; VN Money Tally, unlimited local message bookmarks, per-chat local follow-up reminders, and auto-saved composer drafts. |
| **Call, Send &amp; Sticker Confirmation Guards** | Prevents accidental taps with confirmation prompts before calling or sending messages/media/stickers (with 60s grace unlock), and hides chat-list call buttons. |
| **Chat Attachment Audit and PDF Export** | Measure recent attachments, find duplicates and export a local PDF from the chat menu. |
| **Chat Ergonomics, Multi-Select &amp; Pin Jump** | Auto-hides keyboard on scroll, expands input lines &amp; multi-select to 200/100, keeps screen awake, and adds 1-tap pin jump. |
| **Chat File Keeper &amp; Bulk Media Purge** | Auto-archives chat documents in Chat File Keeper and adds 1-tap per-chat Delete All Media. |
| **Clean Search, Private DNS &amp; Block Update/Rating Nags** | Removes OA promos from global search, bypasses built-in DoH so Android Private DNS / AdGuard work, and blocks rating &amp; update popups. |
| **Compact Close-Friend Birthday Cards** | Experimental. Hides the illustration on close-friend birthday cards. Keeps names, badges and actions. Select when patching. |
| **Composer Translation and Checked Copy** | Choose formatting shortcuts and confirm external translation or sensitive clipboard writes. |
| **Confirm Calls in Floating Chats** | Confirm outgoing calls inside the originating chat window. Closing the window cancels the prompt. |
| **Conversation Notification Groups and Quiet Hours** | Group ungrouped messages by account and chat, with scheduled redaction. |
| **Conversation Tints and Bubble Contrast** | Choose chat-specific bubble colors and tune their contrast. |
| **Custom &amp; Per-Contact Notification Ringtones** | Sets custom global alert sounds and distinct per-contact notification tones with Android 8+ channel sound-reset protection. |
| **Custom Location Picker (Map, Search &amp; Coordinates)** | Adds 'Send custom location' inside Zalo's chat location sheet with interactive map pinning, address search, coordinate/URL parsing, and recent pins. |
| **Custom Reactions, Thanos Delete &amp; Disable Chat FX** | Unlocks custom &amp; native expanded chat reaction emojis, hides quick media heart/forward icons (opt-in), adds Thanos snap instant-delete animations, and disables distracting chat effects. |
| **Custom System Message Pill** | Customizes in-chat group system event pills (member joined, approved, left, kicked) per group with {name}/{mention}/{group_name}/{member_count}/{inviter} templates, avatars/icons/banners, custom colors &amp; corner radius, burst batching, delay, and live preview studio. |
| **Custom Wallpaper, Typeface, Font Scale &amp; Timestamps** | Applies custom per-chat wallpapers with WCAG AAA high-contrast timestamps, loads custom .ttf/.otf typefaces, and fine-tunes global font scaling from 89% to 160%. |
| **Draft Countdown and Text Attachments** | Delay text sends, check the recipient and share long drafts as UTF-8 files after confirmation. |
| **Dynamic Accent Colors, Bubble Text &amp; Avatar Comet** | Personalizes header gradients, dynamic accent themes, 5-target chat text &amp; bubble colors, and animated avatar comet rings. |
| **EXIF Scrubber, CCCD Mosaic &amp; Local .kxv Vault** | Losslessly strips GPS/camera EXIF from shared photos, adds Privacy Mosaic &amp; CCCD Anti-Fraud Watermark Studio, and unlocks the Local Offline AES-256-GCM (.kxv) Vault with Decoy PIN. |
| **External Link Opener, Partial Copy &amp; Exact Time** | Opens links in external browser, unlocks partial substring &amp; zero-width-free copy, and shows exact HH:mm:ss timestamps. |
| **Floating Mini Chat Heads &amp; Foldable Bounds Guard** | Enables touch-safe floating Mini Chat Heads, smart screen-edge clamping across rotations, and opt-in adaptive Dual-Pane split Messages layout on foldables &amp; tablets. |
| **Glass Inbox Filter Chips, Tags &amp; Work Labels** | Adds Liquid Glass inbox filter chips, custom color chat tags, and unlocks Comm4Work chat classification labels. |
| **Google Photos Picker Redirect** | Open your chosen Photos picker from Zalo. Falls back to Zalo's original picker path when unavailable.<br><sub>Options: Photos package name</sub> |
| **Group Member Nicknames &amp; Quick Header Rename** | Enables custom group member nicknames and adds 1-tap quick contact rename in the chat header. |
| **Hidden Zalo Client Features Lab (Undo, HTTP/3, CameraX, PDF)** | Adds opt-in controls for partial quotes, pinned messages, GIF search, voice messages, media search, profile shortcuts and one-tap build information alongside the existing client labs. Some features require Zalo services or downloaded modules. |
| **Highlighted Chat Filter** | Highlight individual conversations and filter the inbox to saved marks. |
| **Inbox Privacy Declutter &amp; Compact Layout** | Adds per-chat inbox privacy declutter, local chat highlight flags, compact inbox row layout, and hides Media &amp; Business boxes. |
| **Inline 8-Language Chat Translator &amp; Smart Auto-Reply** | Translates chat messages inline across 8 languages and runs schedule-linked auto-reply profiles (Driving/After-Work/Meeting/Weekend + VIP skip). |
| **Local OA List and Timed Chat Mute** | Filter blocked IDs in inbox and alerts, and set per-chat mute deadlines. |
| **Lossless Original Photos &amp; Wall Picker** | Sends uncompressed full-resolution photos and enables 4-surface Wall/Comment Google Photos picking. |
| **Metered Network Photo Rules** | Prefer original photos on unmetered Wi-Fi and restore app defaults on cellular. |
| **MicroG Dynamite Google Maps Location Bridge** | Routes Zalo's in-app location sharing map cleanly through 16KB-page-size crash-safe MicroG Dynamite Google Maps or an optional custom Google Maps API key (no MicroG required).<br><sub>Options: Custom Google Maps API key</sub> |
| **MicroG-RE Drive Backup, OAuth, Intervals &amp; Media Age** | Restores Google Drive backup UI, bridges Drive tokens &amp; OAuth consent cleanly through MicroG-RE, bypasses Drive Contacts permission nags, unlocks 1h/3h/6h/12h intervals, and removes cloud media age cutoffs. |
| **My Cloud PIN Lock, 10-Chat &amp; Share Pinning** | Unlocks My Cloud PIN protection, raises pinned-chat limit to 10, and pins favorite chats at top of Share/Forward sheet. |
| **Non-Root Fast Push Accelerator &amp; Keep-Alive** | Optional FCM wake budget, bounded reconnect delay, and a separately controlled Keep-Alive service. |
| **Notification Burst Cooldown &amp; History Log** | Adds 500-entry offline notification history log and burst cooldown throttling. |
| **Notification Quick Mark-Read, Promo &amp; Stranger Filter** | Adds 1-tap Mark as Read directly on notifications, silences OA promo blasts, and controls stranger message alerts. |
| **OLED Night Comfort Dimmer &amp; 120Hz Refresh Lock** | Adds a touch-through OLED night and warm amber dimmer, plus a preferred refresh rate up to the display's supported maximum. |
| **Official Accounts &amp; zStyle Blocker** | Hides Official Accounts &amp; zStyle boxes from Messages with per-OA VN Bank/EVN allowlist support. |
| **Offline Chat Image Text Search** | Search recent chat images with the installed recognition engine and optional additional scripts. |
| **Offline HTML/TXT Chat History Exporter** | Exports complete Zalo conversation transcripts cleanly to offline HTML and plain-text archives via Android SAF. |
| **Offline VietQR Invoice, Bill Splitter &amp; Entity Studio** | Generates scannable VietQR Invoice PNG cards (45+ VN NAPAS banks, CRC-16), Group Bill Splitter, Multi-Photo A4 PDF Binder, Zero-Perm Calendar Meeting Extractor, and Chat Entity Extractor (VN STK/Phones/Couriers). |
| **On-Device Image OCR, QR Scanner &amp; Media Inspector** | Extracts Vietnamese/English text and scans QR/VietQR codes offline from chat images, and inspects resolution, file size, EXIF camera metadata, and GPS risk live on photos &amp; videos. |
| **Passcode Relock Grace Timer** | Configures background relock grace intervals before re-prompting for biometric/PIN lock. |
| **Per-Contact Call Auto-Record &amp; Auto-Mute** | Confirm recording by contact. Optionally request mute after connection for listed foreground voice or video calls. Initial audio may be heard. |
| **Per-Conversation Notifications &amp; Inbox Typing** | Separates message notifications into per-conversation stacks and displays live typing indicators directly on inbox conversation rows. |
| **Personal Maps SDK Credential** | Set an Android-restricted Maps SDK key in the patched manifest. The key is visible in the APK. (requires option)<br><sub>Options: Android-restricted Maps SDK key</sub> |
| **PrismGlass AGSL Nav Dock, Chat &amp; Context Menu** | Renders Cauchy-dispersion PrismGlass refractive glass across the navigation dock, chat chrome, and conversation context menus, plus an opt-in Full-Bleed iOS 26 Floating Glass mode. |
| **Pro Camera &amp; 1080p Video Capture** | Upgrades Camera2/CameraX capture JPEG quality (95%/100% Pro Lossless) and unlocks 1080p/60fps video uploads. |
| **Protected Chat Screenshot &amp; Copy Freedom** | Adds opt-in screenshot, screen recording, forwarding, and copy freedom in protected conversations. |
| **Punycode Anti-Phishing &amp; Link Redirect Sandbox** | Detects Punycode/IDN/VNeID/VN-Bank lookalike scam links with SSRF-safe HEAD preview, interactive redirect chain sandbox, and URL tracker stripping. |
| **Pure-Java 1:1 &amp; Group Voice/Video Call Recorder** | Records 1:1 and group voice/video calls cleanly in AAC/Opus/H.264/HEVC using 100% pure-Java MediaMuxer, plus per-contact Call Recordings history in the Messages long-press menu &amp; Chat Info filtered by direction and time. |
| **Quiet Reaction Picker** | Experimental. Hides the Choose reaction hint, with an option to also hide the Edit favorites hint.<br><sub>Options: Keep the Edit favorites hint</sub> |
| **Read-Only Composer Lock, Custom TTL &amp; E2EE** | Locks the message input box on chosen announcement/work chats, unlocks flexible disappearing message timers (10s–7d), and enables End-to-End Encryption controls across supported chats. |
| **Readable Chat Resume Button** | Experimental. Gives the native chat resume action a larger touch area and room for larger text. Select when patching. |
| **Readable Mention Jump Buttons** | Makes the existing mention jump buttons easier to read and tap. Select when patching. |
| **Readable Photo Selection Count** | Experimental. Scales the selected-photo count and opens the native preview from that count in the chat gallery. |
| **Recents Shield, Message Blur &amp; Lockscreen Redactor** | Blanks Zalo previews in Android Recents, adds 1-tap shoulder-surfing Message Privacy Blur, and redacts lockscreen previews. |
| **Rich Text Toolbar, Inline VN Calculator &amp; Quick Replies** | Adds Markdown/Rich Text toolbar (Aa), inline Vietnamese money/math calculator (=150k*3+30k + 1-tap VietQR), uncapped quick replies, and expandable input lines. |
| **Scheduled Message Queue &amp; Birthday Auto-Sender** | Type /hen followed by text to schedule a local draft once, daily or yearly. Review with /hen in the same chat and send manually. |
| **Sculpted Glass Chat Controls** | Add a gradient rim to glass chat controls. Includes the navigation glass renderer. |
| **Side-by-side app clone** | [Opt-In] • Isolated ARM64 Zalo clone package (com.zing.zalo.clone) with custom label so you can run a second account beside stock Zalo (requires option)<br><sub>Options: Clone package name, Clone app name</sub> |
| **Smart Media &amp; Cache Auto-Purge** | Review old internal cache files and their size before confirming deletion. No unattended deletion. |
| **Smartwatch Call Notice &amp; Bluetooth Audio Guard** | Enhances incoming call notifications with clean caller identity for smartwatches and blocks automatic Bluetooth audio route hijacking during speakerphone calls. |
| **Stealth Hidden Chat Search &amp; Biometric Shield** | Authenticate before opening bookmarks. Hide locked conversations in recent suggestions, contact results and compact message results. |
| **Stealth Story Viewer, Online Status &amp; Peek** | Views stories &amp; online status privately and adds Read-Only Peek &amp; Pop chat preview without triggering read receipts. |
| **Sticker/GIF Saver, Hidden Packs &amp; Compact Tray** | Saves stickers &amp; GIFs, shares hidden sticker packs, disables sticker autoplay &amp; suggestion clutter, and compacts the sticker tray. |
| **Timeline, Stories, zCloud &amp; UI Clutter Blocker** | Hides Stories bar, Feed Video &amp; ZVideo tab, disables video autoplay &amp; precache reload, holds stories at end, stops auto-sharing profile updates, and strips friend cards, tooltips, zCloud prompts, Birthday Hub &amp; Discovery dots. |
| **True-Black OLED Static Theme** | [Opt-In] • Static resource-level True-Black #000000 dark mode backgrounds with subtly lifted sheets/bubbles and optional pure-black call screen |
| **Unfriend &amp; Group Leave Protection** | Adds two-tap confirmation protection before unfriending a contact or leaving a group. |
| **VN Notification Keyword Rules &amp; @All Mute** | Adds Work-Hours Quiet Schedule with VIP/call bypass, Vietnamese diacritic-insensitive alert rules, and Group @All mute. |
| **Video Call Beauty, Rotation, Volume Boost &amp; HUD** | Adds GPU Bilateral Video Call Beauty Studio (6 presets, 5 sliders), smooth landscape rotation, live Wi-Fi/4G/5G call network quality HUD, earpiece/speaker volume boost, and silences Call-Ended toasts. |
| **Video Call Speaker Volume Fix** | [Opt-In] • Hardware workaround re-applying speaker audio routing after video call connect for devices with low speaker volume |
| **Visible Profile Image Export** | Confirm a local copy of a displayed avatar or cover. Protected windows are excluded. |
| **Voice Note Mic Gain &amp; Noise Gate DSP** | Trim downloaded voice notes, adjust gain, gate quiet samples and preview a 16 kHz AAC copy before saving. Does not process the live microphone. |
| **Wristwatch Video Speaker Routing** | Prefer the phone speaker when the only external call route is an identified watch. |
| **Zalo Core &amp; Aurora Hub** | [11 Features] • ARM64 ELF64 Native Signature Fix • Aurora v7.0 Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios &amp; Undo • 1-Tap Safe Mode • Live Hook Health &amp; Crash Flight Recorder • Opt-In Aurora Update Radar • Portable .kxprof Backup • Safe Category-Scoped Cache Sweeper • Chat Media Cache Breakdown • Optional Dev Tools Menu<br><sub>Options: Feedback gateway URL</sub> |
| **Zalo custom app name** | [Opt-In] • Customizes Zalo's home-screen launcher display name (e.g. Zalo Aurora) without cloning the package (requires option)<br><sub>Options: Launcher app name</sub> |
| **Zero-Telemetry, Background Trackers &amp; QoS Blocker** | Strips Advertising ID &amp; Firebase Crashlytics, silences background GPS/WebView/MainTab/Timeline/QoS trackers and ZaloSDK preload wakeups, and blocks Zalo QoS tracking endpoints. |

---
