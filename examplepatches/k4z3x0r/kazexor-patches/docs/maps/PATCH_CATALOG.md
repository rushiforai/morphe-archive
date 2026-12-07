# Google Maps (`com.google.android.apps.maps`) — Complete 97-Patch Catalog

> **Verified Target Versions:**
> - `26.47.00.1022347503` (`versionCode: 1068892333`, `minSdk: 29`, `arm64-v8a`)
> - `26.44.06.1006895251` (`versionCode: 1068856906`, `minSdk: 29`, `arm64-v8a`)
> **Total Public Patches:** **97** (**85 default-enabled**, **12 opt-in**)  
> **Non-Root Compatibility:** **97 / 97 (100% Non-Root; zero `su`/Magisk/Xposed/LSPosed required)**  
> **Strict Bytecode Validation:** Passed `morphe-desktop --validate`, `dexdump -c` (`14/14` DEX), and `apksigner verify` across both `26.47.00` Default (`85/85`) and `26.44.06` Default (`85/85`), plus `91/91` Full Opt-In compatibility verified across Wave 4 & Wave 5.

---

## 1. Core Foundation, Package, Accounts & Integrity (15 Patches)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 1 | **Bypass Play Services checks** | Yes | Structural | Ungoogled / JohnInNL — allows re-signed & microG-free execution with Cronet fallback and Play Protect dialog suppression. |
| 2 | **Change package name** | Yes | Build-time (`app.zaxor.android.apps.maps`) | Side-by-side install alongside stock Google Maps. |
| 3 | **Change app name** | Yes | Build-time (`Zaxor Maps` + icon choice) | Custom launcher name and icon style on light/dark backgrounds. |
| 4 | **Customization screen** | Yes | Always available | Zaxor Bilingual Customization Hub (`VI/EN/Auto`) injected into Maps' Account Sheet with Live Search, Master Pause, Clipboard & SAF `.json` Backup/Restore, Reset & Live Diagnostics. |
| 5 | **Remove telemetry** | Yes | Structural | Blocks Firebase Installations check-ins, ad impression/click pings, logging, surveys, and federated learning (auto-adapts with microG-RE). |
| 6 | **Remove permissions** | Yes | Structural | Strips 11 invasive permissions (background location, activity recognition, contacts, mic, camera, `AD_ID`, etc.; auto-adapts with microG-RE). |
| 7 | **Remove sign-in prompts** | Yes | Structural | Removes first-launch "Make it your map", search "Tired of typing?", and account sheet sign-in clutter. |
| 8 | **Trim account menu** | Yes | Structural | Removes Timeline, Location sharing, Your data, and Help & feedback rows on ungoogled builds (auto-adapts with microG-RE). |
| 9 | **Add microG-RE support** | Opt-in | Build-time | Google account sign-in via microG-RE / ReVanced GmsCore (non-root side-by-side) with both `Status.startResolutionForResult` and AndroidX `ActivityResultRegistry` `IntentSender` crash guards. |
| 10 | **Add original microG support** | Opt-in | Build-time | Google account sign-in on signature-spoofing ROMs using original microG (mutually exclusive with microG-RE). |
| 11 | **Device certification fix** | Yes | Structural | Fangkampanat — suppresses `UncertifiedDeviceActivity` Play Protect lockout so Maps runs cleanly on uncertified devices, custom ROMs, Chinese firmware, and Android head units. |
| 12 | **Bypass in-app update prompts** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 3** — blocks Play Core in-app update prompts (`Lbvpg;` / `Lbxyt;` / `Lahwh;`) so patched builds never nag to overwrite from Play Store. |
| 13 | **Spoof Play Store installer** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 3** — reports `com.android.vending` to Maps' internal installer source checks (`Lbdtd;->a` & `Lcanm;->a`) for clean sideload compatibility. |
| 14 | **Change version code** | Opt-in | Build-time (`2147483647` configurable) | **Zaxor Wave 3** — sets `android:versionCode` (default `2147483647`) to stop Play Store / OEM app stores from auto-overwriting patched builds. |
| 15 | **Trust user certificates** | Opt-in | Build-time | **Zaxor Wave 3** — merges `<certificates src="system"/>` and `<certificates src="user" overridePins="true"/>` into `res/xml/network_security_config.xml` (`cleartextTrafficPermitted="false"`) for advanced local TLS debugging/proxy setups. |

---

## 2. Ad Blocking, Clutter & Privacy Security (11 Patches)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 16 | **Hide ads and clutter** | Yes | Yes (per-category + Master Pause) | Hides promoted pins & sponsored search rows (filters BOTH protobuf oneof case `5` and case `10`), Gemini AI summaries, place-sheet business rows, Explore feed, and Explore/Contribute/You tabs. |
| 17 | **Account sheet cleanup** | Yes | Structural | Removes "More from this app" and preserves account sheet state returning from Settings/Customization. |
| 18 | **Hide screenshot share sheet** | Yes | Yes (+ Master Pause) | Bearinmind v2.10.4 — suppresses Maps' screenshot share sheet so Android scrolling screenshots work cleanly. |
| 19 | **Clean shared Maps links** | Yes | Yes (+ Master Pause) | **Zaxor Original** — strips `g_st`, `entry`, `coh`, `g_ep`, `utm_*`, `fbclid`, `gclid`, and tracking params from outgoing share intents. |
| 20 | **Hide Live View AR button** | Yes | Yes (Off by default + Master Pause) | **Zaxor Wave 3** — cleanly hides the Live View AR camera entry button (`LiveViewEntryViewModelImpl`, dual `()Z` & `()Ljava/lang/Boolean;` structural hook for 26.47 & 26.44) from search/map UI. |
| 21 | **Biometric & PIN app lock** | Yes | Yes (Off by default + re-lock timeout; NOT bypassed by Master Pause) | **Zaxor Wave 3** — process-wide biometric/device-credential lock across `MapsActivity`, all secondary activities (`MapsWindowSecurity`), external-link rewrites, and `NativeCarService` (`isLockedOrUnauthenticated`), fail-closed, anti-cancel-loop, accessibility-isolated shield, auth-gated settings disable/reset. |
| 22 | **Recents & screenshot privacy shield** | Yes | Yes (Off / Recents-Only API 33+ / Full `FLAG_SECURE` + Master Pause) | **Zaxor Wave 3** — blanks Maps in Android Recents (`setRecentsScreenshotEnabled(false)` on Android 13+) or applies full `FLAG_SECURE` via per-`Window` bitmask arbitrator `MapsWindowSecurity`. |
| 23 | **Proxy** | Yes | Yes (in Hub) | Routes all Maps HTTP & Cronet map-tile traffic through a user-configured HTTP proxy (e.g., Orbot `127.0.0.1:8118`) with fail-closed leak prevention. |
| 24 | **Disable surveys & shake feedback** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 4** — suppresses HaTS user-satisfaction survey popups (`force_disable_hats_surveys_for_testing` with verified `IF_NEZ` polarity) and accidental Shake-to-Send-Feedback dialogs (`shake_to_send_feedback_default_off` + `"ShakenDialog"`) on bumpy mounts. |
| 25 | **Hide Ask Maps & Gemini search promos** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 4** — structurally gates the `gen_ai_search_opt_in` eligibility getter across 26.44 and 26.47 to disable Ask Maps / generative AI search opt-in prompts. |
| 26 | **Disable video autoplay in places** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 4** — returns the structurally derived autoplay-OFF enum (verified via `Boolean.FALSE` + `IF_EQZ`) from Maps' `video_autoplay_preference` resolver to save mobile data and battery. |

---

## 3. UI, Display, Themes & Ergonomics (18 Patches)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 27 | **Black theme** | Yes | Yes (+ Master Pause) | True-black AMOLED dark theme across menus, navigation cards, and draw-time surfaces. |
| 28 | **Light map** | Yes | Yes (+ Master Pause) | Keeps map canvas light while menus stay dark/AMOLED. |
| 29 | **120 refresh rate** | Yes | Yes (Off by default) | Lifts Maps' internal 60 Hz frame-rate cap on 90/120/144 Hz displays. |
| 30 | **Rectangle shapes** | Yes | Yes (+ Master Pause) | Squares rounded UI corners and circular navigation buttons. |
| 31 | **Map region** | Yes | Yes (Country picker) | Overrides map country naming & border rendering region. |
| 32 | **Blue pin** | Yes | Structural | Chromium-blue flat map pin across product logos and search icon. |
| 33 | **Legacy icon** | Yes | Structural | Restores pre-2025 flat multicolor Google Maps pin icon. |
| 34 | **Keep screen awake** | Yes | Yes (Off by default + Master Pause) | **Zaxor Original** — applies standard `FLAG_KEEP_SCREEN_ON` even while browsing outside active navigation with post-startup re-assert. |
| 35 | **Disable UI haptics toggle** | Yes | Yes (Off by default + Master Pause) | **Zaxor Original** — suppresses UI haptic vibration feedback when enabled. |
| 36 | **Live GPS speed & compass HUD** | Yes | Yes (Off by default + Master Pause + km/h/mph) | **Zaxor Original** — draggable floating HUD (speed, bearing, altitude, accuracy, `[VIRTUAL]`/`[MASKED]`, `[P 60m]` parking timer, `TRIP` odometer/cost, `REC(n)` GPX indicators, 1-tap DMS / Google Plus Code / OSM / Waze / `geo:` external nav handoff) with zero system overlay permission. |
| 37 | **Always show map scale bar** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 3** — keeps `ScalebarView` permanently visible (`"always"` mode + suppresses fade-out animation) instead of hiding after zoom settles. |
| 38 | **Brightness boost & night dimmer** | Yes | Yes (Brightness 75/90/100% + Night Dimmer 20–75% + Master Pause) | **Zaxor Wave 3** — per-window outdoor brightness boost (`zero WRITE_SETTINGS`) and non-touchable AMOLED night dimmer scrim inside `DecorView` (`zero SYSTEM_ALERT_WINDOW`). |
| 39 | **Scheduled auto night dimmer** | Yes | Yes (Off by default + 4 dusk/dawn presets + Master Pause) | **Zaxor Wave 4** — automatically activates/clears the AMOLED night dimmer inside a configurable midnight-wrapping dusk-to-dawn window (e.g. `19:00–06:00`) with live foreground boundary transitions (`Handler` timer, zero extra permissions). |
| 40 | **Screen orientation & immersive mode** | Yes | Yes (5 Orientation Locks + Immersive Fullscreen + Master Pause) | **Zaxor Wave 3** — locks Portrait / Landscape / Reverse-Landscape / 360° Full Sensor and toggles edge-to-edge Immersive Fullscreen via API 30+ `WindowInsetsController` (with API 26–29 fallback). |
| 41 | **Custom UI font scale** | Yes | Yes (85%–145% + Master Pause) | **Zaxor Wave 3** — applies custom per-app font scaling cleanly in `Shapes.wrap()` without changing Android system font size. |
| 42 | **Custom UI display density (DPI)** | Yes | Yes (Auto / 80%–125% + Master Pause) | **Zaxor Wave 4** — applies sparse `Configuration.densityDpi` scaling (`120–800` clamped, preserving undefined `screenWidthDp`/`screenHeightDp`) inside `Shapes.wrap()` for compact map viewing or large car/mount displays. |
| 43 | **Hide map watermark** | Yes | Yes (Off by default + Master Pause) | **Zaxor Wave 4** — hides the floating Google watermark logo over the map canvas by hooking both `WatermarkLogoState.<init>(ZZ)V` and `WatermarkOverlay`'s `(Z)V` visibility updater via `addInstructionsAtLabel` (branch-label and 16-bit register safe). |
| 44 | **Double-back to exit** | Yes | Yes (Off by default + Master Pause) | **Zaxor Wave 3** — hooks `ComponentActivity` root Back fallback (`Lod;->z` / 26.44 equivalent) to require 2 Back presses within 2 seconds before exiting Maps. |

---

## 4. Turn-by-Turn Navigation, Voice & Media (22 Patches)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 45 | **Zoom controls in navigation** | Yes | Yes (+ Master Pause) | Adds `+`, `−`, and reset camera tiles during active turn-by-turn navigation. |
| 46 | **Show all map icons while navigating** | Yes | Yes (+ Master Pause) | Dan1el — retains POIs (gas, food, shops), Home/Work, saved places, and Find Hub pins during navigation. |
| 47 | **Navigation vehicle in all travel modes** | Yes | Yes (+ Master Pause) | Dan1el — displays 3D driving navatar in walking, cycling, two-wheeler, taxi, and transit modes. |
| 48 | **Review counts in navigation search** | Yes | Yes (+ Master Pause) | Bearinmind v2.10.4 (fixed for 26.47 `INVOKE_INTERFACE` & 26.44) — displays review count alongside ratings in navigation search. |
| 49 | **Picture-in-picture toggle** | Yes | Yes (Default ON + Master Pause) | ShindouAris — toggleable live PiP suppression when leaving active navigation. |
| 50 | **Disable Live Update notification** | Yes | Yes (Off by default + Master Pause) | ShindouAris — opts out of Android 15/16 promoted Live Update chips while preserving standard ongoing navigation notifications. |
| 51 | **Elevate right navigation buttons** | Yes | Yes (Toggle + live dp height + Master Pause) | ShindouAris (structural 26.44/26.47) — elevates right-side portrait nav buttons above media/bottom sheets. |
| 52 | **Unlock Speed Limits setting** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 3** — forces `"speed_limits_ever_shown"` true in Navigation Settings so the native Speed Limits toggle stays accessible worldwide. |
| 53 | **Unlock speed-cam full audio & alert options** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 4** — unlocks Maps' native `navigation_alert_options_setting` menu and overrides the region server flag guarding `navigation_play_speed_camera_full_audio_setting` (verified `IF_EQZ` polarity on both 26.47 & 26.44). |
| 54 | **Unlock 3D buildings in navigation** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 3** — bypasses server gate for `"three_dimensional_buildings"` in Navigation Settings and 3D render checks. |
| 55 | **GPX trip recorder & coordinate toolkit** | Yes | Yes (Start/Stop + SAF `.gpx` Export + Share + HUD Toolkit) | **Zaxor Wave 3** — 100% offline GPX 1.1 trip logger (`MapsGpxRecorder`, respects `MapsVirtualLocation`, zero storage permission via SAF `"wt"`), pure-Java Google Plus Code (OLC) & DMS formatter, and 1-tap handoff to OsmAnd / Waze / Organic Maps. |
| 56 | **Parking spot saver & timer** | Yes | Yes (Save 60m/120m/Note + Walk Back + Clear + Master Pause) | **Zaxor Wave 4** — 100% offline parked car pin, sanitized floor/bay note, live `[P 60m]` HUD countdown badge, and 1-tap walk-back `geo:` directions; `parking_*` PII strictly excluded from JSON backup/import and wiped on reset. |
| 57 | **Trip computer & fuel/EV cost estimator** | Yes | Yes (Start/Stop + 4 Vehicle Profiles + Reset + Master Pause) | **Zaxor Wave 4** — 100% offline Haversine odometer, moving duration, avg/max speed, and fuel (`L/100km`) or EV (`kWh/100km`) cost estimator (`VND`/`USD`/`EUR`) with standalone `LocationListener` when Live HUD is OFF, glitch/teleport rejection, and long-pause re-anchoring. |
| 58 | **Use the system voice for navigation** | Yes | Yes (Off by default + Master Pause) | JohnInNL + Zaxor `VoiceSynthesisRouter` — uses system TTS engine (Sherpa-ONNX, Samsung TTS, etc.) without colliding with ElevenLabs. |
| 59 | **ElevenLabs voice for navigation** | Yes | Yes (Off by default + Master Pause) | Fangkampanat + Zaxor `VoiceSynthesisRouter` — AI navigation voice with in-app config UI, voice favorites, model selector, and instant fallback to System TTS / Google voice. |
| 60 | **Any media app** | Yes | Structural | Bearinmind v2.10.4 — exposes every Android Auto-compatible media app (Poweramp, etc.) in Navigation Media Settings. |
| 61 | **Allow Morphe YouTube Music mini player** | Yes | Build-time (package option) | ShindouAris (hardened with scoped `<queries>`, zero `QUERY_ALL_PACKAGES`) — connects Maps' built-in YTM mini-player to modded YTM. |
| 62 | **Media panel can be closed** | Yes | Structural | Bearinmind v2.10.4 — keeps navigation media toggle accessible above controls and makes media app row scrollable. |
| 63 | **Follow playing media** | Opt-in | Yes (Notification Access) | Shows currently playing media from apps that refuse direct Maps integration (Pocket Casts, TIDAL, etc.). |
| 64 | **Power saving mode** | Yes | Yes (Pixel Power Saving options) | Ports Pixel's ultra-minimal black navigation power-saving screen to all Android devices with speedometer, idle auto-switch, and low-FPS options. |
| 65 | **Navigation audio channel & BYD routing** | Yes | Yes (5 channels + Master Pause) | Fangkampanat + Zaxor — automatically routes guidance to BYD DiLink stream `14` on BYD head units, and lets phone users pick Alarm / Notification / Voice Call / Stock channels to separate nav volume from music. |
| 66 | **Navigation TTS warmup & synthesized speech** | Yes | Yes (+ Master Pause) | Fangkampanat + Zaxor — pre-warms the active TTS engine once on launch so early prompts never drop, and prefers full spoken street names over canned clips while preserving canned fallback. |

---

## 5. Safety Cameras, Speeding & External Alerts (7 Patches)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 67 | **Speeding chime** | Yes | Yes (Off by default) | Plays Waze-style audio alert when exceeding speed limit. |
| 68 | **Speed cameras** | Yes | Yes (Off by default, radius selector) | Displays & alerts for fixed/red-light cameras from OpenStreetMap. |
| 69 | **Live mobile speed cameras (Blitzer.de)** | Yes | Yes (Off by default + Master Pause) | v1rtu0s — integrates live Blitzer.de/Atudo mobile radar alerts into Maps' camera overlay and chime system. |
| 70 | **Flock cameras** | Yes | Yes (Off by default) | Displays & chimes for Flock / ALPR cameras mapped by OpenStreetMap/DeFlock. |
| 71 | **Avoid Flock cameras** | Yes | Yes (Off by default) | Computes camera-free detours via BRouter when a route passes Flock cameras (drops detours >50% longer). |
| 72 | **Receive alerts from a third-party application** | Yes | Yes (Provider selector, Off by default) | JohnInNL — extendable road alert/speed/average-speed receiver supporting De-Waze, Flitsmeister, and bearinmind's Waze alert feed. |
| 73 | **VietMap Live, WYN & Waze Mod companion setup** | Yes | Yes (Provider selector & 1-tap access setup + Master Pause) | **Zaxor Wave 4** (inspired by ShindouAris v1.7.0) — declares strictly scoped `<queries>` for `vn.vietmap.live`, `com.wynauto.wyn`, `com.chisadin.wazemod`, `com.chisadin.linhtinh`, and `com.kaibatech.drivedeck.xadas` (zero `QUERY_ALL_PACKAGES`, zero unverified Binder IPC), detects installed alert-sharing APIs, and provides 1-tap zero-extra permission setup in Customization. |

---

## 6. Offline Maps, Local Saved Places & Location Privacy (9 Patches)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 74 | **Offline saved places** | Yes | Always available (`Local saved` row) | 100% on-device lists, notes, recent places, KML/Google Takeout `.zip` import/export, and local Timeline with GPX export. |
| 75 | **Better offline maps** | Yes | Yes (+ Master Pause) | Bearinmind v2.10.4 (fixed `v20` register bug) — removes area size cap, adds draggable selection edges/corners, multi-chunk splitting, and downloaded area visualization. |
| 76 | **Allow offline maps over mobile data** | Yes | Yes (Off by default + Master Pause) | **Zaxor Wave 4** — structurally overrides `offline_download_wifi_only` preference reads across 26.44 & 26.47 so offline map areas and updates can download directly over 4G/5G cellular data. |
| 77 | **Home and Work shortcuts** | Yes | Yes (+ Master Pause) | Selim Durmus — adds 1-tap Home & Work routing chips beside Maps' category carousel using Offline Saved Places. |
| 78 | **Label search suggestions** | Yes | Yes (+ Master Pause) | Selim Durmus — 100% on-device diacritic-insensitive matching of local Home, Work, labels, saved places, and recents at top of Maps search suggestions. |
| 79 | **Location provider toggle** | Yes | Yes (Android / microG-RE / Play Services) | Selects location backend cleanly and keeps Android network provider active indoors when fused providers are absent. |
| 80 | **Expand short Maps links** | Yes | Yes (+ Master Pause) | Fangkampanat + Zaxor — expands `https://maps.app.goo.gl/...` short links directly via a single validated HTTPS redirect hop without needing Play Services Firebase Dynamic Links. |
| 81 | **Open external map links** | Yes | Yes (Default ON + Master Pause) | **Zaxor Wave 4** — registers path-scoped `<intent-filter>`s on `MapsActivity` and translates Apple Maps, OpenStreetMap, Waze, Bing Maps, and Plus Codes URLs offline into validated `geo:` URIs (strict `java.net.URI` authority/port/userinfo checks, anchored full-precision coord parsing, BiDi stripping, and `MapsAppLock` fail-closed guard). |
| 82 | **Virtual GPS & location privacy mask** | Yes | Yes (Off / Privacy Jitter `±100m–5km` / Teleport Pin + Presets & Custom Lat/Lng + Master Pause) | **Zaxor Wave 3** — 100% in-app non-root location privacy mask & virtual teleport across `LocationListener`, `getLastKnownLocation`, GMS `LocationResult`, `MapsLiveHud`, `MapsGpxRecorder`, `MapsTripComputer`, and `MapsParkingSpot` (strips real extras/altitude/bearing; zero mock-location developer option needed). |

---

## 7. Android Auto, Automotive EV & Fun Extras (10 Patches)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 83 | **Native navigation for any Android Auto host** | Yes | Structural (`maps-car.mpe`, dual 26.47 & 26.44) | JohnInNL + Zaxor hardening — projects Maps' native car UI onto allowlisted Android Auto hosts (Google AA, GMS, DriveDeck, Gearslip, MyCar, Flywheel, BetterAuto, AARE) with strict `HostPolicy` allowlist, `MapsAppLock` fail-closed gate, sanitized `nativeIntent()` (strips untrusted caller extras), and explicit scoped `<queries>`. |
| 84 | **Android Auto options** | Yes | Yes (Satellite, Startup Satellite, Keep Navatar) | Live-toggleable Android Auto visual preferences without re-patching (structural `<clinit>` pref-key resolution across 26.44 & 26.47 supporting both inline and hoisted zero registers). |
| 85 | **Android Auto travel modes & crash guard** | Yes | Yes (Any mode, Two-wheeler default, Crash guard) | Shuili1013 (rewritten structurally for 26.44 & 26.47) — unlocks motorcycle/two-wheeler routes on Android Auto + prevents re-signed `CarConnectionHandler` `SecurityException` crash. |
| 86 | **Android Auto template-only app** | Opt-in | Build-time | Shuili1013 — restricts AA manifest declaration strictly to navigation template mode for quirky head units. |
| 87 | **Find Hub people on Android Auto** | Opt-in | Build-time (pin size option) | Dan1el — displays Find Hub shared-location friends as high-res photo pins on Android Auto (for signed-in/microG builds). |
| 88 | **BYD EV battery & range on navigation card** | Opt-in | Yes (+ Master Pause) | Fangkampanat / Kennyric — appends live BYD EV battery % & remaining km from `byd-open-remote` to the navigation card. |
| 89 | **Ditto 3D navigation vehicle** | Opt-in | In-app 3D vehicle picker | Dan1el — adds animated Ditto to Maps' 3D navigation vehicle selector. |
| 90 | **Pokémon GO auto-catcher stats** | Opt-in | Yes (Notification Access) | Dan1el — draggable compact card showing catches, spins, and runaways from Pokémon GO auto-catchers. |
| 91 | **BYD dead-reckoning motion sensors** | Opt-in | Yes (+ Master Pause) | Fangkampanat — bridges BYD DiLink 3's fixed `smi230` car IMU into Maps' inertial dead-reckoning stage with automatic quarter-turn axis calibration (auto-inactive on phones). |
| 92 | **EV arrival battery icon** | Opt-in | Yes (+ Master Pause) | Fangkampanat — draws EV arrival battery estimates (`BatteryOnArrivalInfo`) as a color-coded horizontal battery pill with the percentage inside (green ≥50%, amber 20–49%, red <20%). |

---

## 8. Wave 5 Driver Safety, Thermal Shield & Emergency Offline Suite (5 Patches)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 93 | **Personal speed limit alert** | Yes | Yes (`Off / 40–120 km/h` + chime toggle + Master Pause) | **Zaxor Wave 5** — 100% offline personal max-speed ceiling (`30–160 km/h` clamped) with `4 km/h` hysteresis, `15 s` audible beep cooldown (`ToneGenerator` with safe release), `>85 m/s` GPS glitch rejection, imperial/metric HUD badge (`!>80` / `!>50mph`) + red border flash, standalone GPS fallback when Live HUD is OFF, and `MapsAppLock` fail-closed containment. |
| 94 | **Driving fatigue & break guard** | Yes | Yes (`Off / 45 / 60 / 90 / 120 min` + Master Pause) | **Zaxor Wave 5** — 100% offline continuous driving timer (`>=10 km/h`) with automatic `>=10 min` stationary/pause-gap reset (`minDistance = 0f`), non-blocking `DecorView` rest-break banner (strictly below `MapsAppLock.TAG_SHIELD`, zero `SYSTEM_ALERT_WINDOW`) featuring live minutes refresh, `+15m` Snooze, and `Rested` reset. |
| 95 | **Battery thermal & overheat shield** | Yes | Yes (ON/OFF + `40/42/44/46 °C` threshold + 65% auto-dim + Master Pause) | **Zaxor Wave 5** — foreground-only `ACTION_BATTERY_CHANGED` monitor (`ApplicationContext` receiver, `RECEIVER_NOT_EXPORTED` on API 33+, zero permissions, sub-zero `-40..120 °C` range), live `°C / %⚡` HUD badge with `2.0 °C` cool-down hysteresis, and unified brightness reconciliation via `MapsScreenComfort.reconcileBrightness()` (65% overheat cap with zero flicker or boost clobber). |
| 96 | **Emergency SOS location card** | Yes | Yes (HUD + Hub + Master Pause) | **Zaxor Wave 5** — 100% offline high-contrast Emergency SOS Coordinate Card showing large-print Lat/Lng, DMS, Google Plus Code, Altitude, GPS Accuracy, live sticky Battery %, and explicit Virtual GPS active warning, with 1-tap `EXTRA_IS_SENSITIVE` Copy and safe SMS/App Share, protected by `FLAG_SECURE` dialog hardening & `MapsAppLock` auto-dismiss. |
| 97 | **Offline quick waypoint & place notes** | Yes | Yes (HUD + Hub + 5 Tags + Clear All + Master Pause) | **Zaxor Wave 5** — 100% offline private waypoint vault (up to `100` entries tagged `Pin`/`Fuel`/`Parking`/`Hazard`/`Favorite`) stored in dedicated `MODE_PRIVATE` prefs (`zaxor_maps_quick_notes`), excluded from portable JSON backups via triple isolation (separate file + allowlist omission + `quick_notes_*` denylist), sanitized against ISO control/Unicode `FORMAT`/Bidi/parentheses/dangling surrogates, `128 KB` JSON cap, monotonic IDs, 1-tap pinned `geo:` navigation, `EXTRA_IS_SENSITIVE` copy, and `MapsAppLock` + `FLAG_SECURE` dialog enforcement. |

---

## 9. Wave 6 Cockpit Vision, Stationary Radar, GPX Importer & 1-Tap Driving Profiles (4 Patches -> 101 Total)

| # | Patch Name | Default | Runtime Toggle | Primary Source / Notes |
|---|---|---|---|---|
| 98 | **Stationary digital compass & parked-car radar** | Yes | Yes (HUD + Hub + Master Pause) | **Zaxor Wave 6** — 100% offline `Sensor.TYPE_ROTATION_VECTOR` stationary digital compass + straight-line Parked-Car Radar (`MapsCompassRadar.java`) reading `MapsParkingSpot.getSpotCoords()`, zero GPS motion or network calls, with `MapsAppLock` fail-closed guard & `MapsWindowSecurity.secureDialog()` auto-dismiss. |
| 99 | **Cockpit night vision & tunnel auto-dimmer** | Yes | Yes (`Neutral / Warm Amber / Cockpit Red` + Tunnel Auto-Dimmer + Master Pause) | **Zaxor Wave 6** — extends `MapsScreenComfort.java` with Warm Amber (`#3A1D00`) & Cockpit Red (`#3D0402`) night-vision scrim tints plus `Sensor.TYPE_LIGHT` tunnel auto-dimmer (`< 15 lux` enter / `>= 45 lux` exit hysteresis) while preserving Wave 5's unified `reconcileBrightness()` thermal reconciler. |
| 100 | **Offline GPX waypoint importer** | Yes | Yes (HUD + Hub + Master Pause) | **Zaxor Wave 6** — 100% offline XXE-free bounded regex `<wpt>`/`<trkpt>` parser (`MapsGpxImporter.java`, max 100 waypoints / 512 KB, strips parens/ISO/BiDi/surrogates) with clipboard auto-detect and 1-tap `geo:` map launcher, guarded by `MapsAppLock` & `MapsWindowSecurity.secureDialog()`. |
| 101 | **1-tap driving profiles** | Yes | Yes (Hub Hero Strip: `Daily Commute / Night Driver / Privacy Shield / Pure Stock`) | **Zaxor Wave 6** — 1-tap curated driving presets directly inside `CustomizationActivity` toggling coordinated HUD, brightness, dimmer, privacy, and stock-parity configurations without manual multi-page hunting. |
