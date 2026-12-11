# Google Maps (`com.google.android.apps.maps`) — Clean-Room 23 Flagship Suites Catalog

> **Architecture:** 100% Original Clean-Room KazeXor Implementation (`modified_by = 0`, zero upstream packages, zero hardcoded obfuscated symbols)  
> **Target Version:** `26.49.00.1032234246` (`versionCode: 1068916962`, `minSdk: 29`) + Forward-Compatible Experimental Target  
> **Total Curated Suites:** **23** (**19 Recommended Default ON**, **4 Opt-In Default OFF**)  
> **Non-Root Compatibility:** **23 / 23 (100% Non-Root; zero `su`/Magisk/Xposed/LSPosed, zero `SYSTEM_ALERT_WINDOW`, zero `QUERY_ALL_PACKAGES`)**

---

## 1. Settings & Aurora Hub (1 Suite)

| # | Suite Name | Default | Key Clean-Room Capabilities |
| :---: | :--- | :---: | :--- |
| 1 | **Maps X0R Aurora v5.1 Hub & Android 18 Guard** | **ON** | Application lifecycle bootstrap, Android 15–18 Beta cutout/`PendingIntent`/`RECEIVER_NOT_EXPORTED` guard, Aurora X0R v5.1 Spatial Glass Hub (248 locales / 17 RTL), draggable Floating X0R Pill & `zaxor-maps://settings` deep link, 1-Tap Smart Scenarios & Undo, Safe Mode, Crash Flight Recorder, `.kxprof` & SAF JSON backup, opt-in Update Radar & PII-redacted diagnostics. |

---

## 2. Cockpit HUD, Saved Places, Speed Camera Radar & Road-Trip (7 Suites)

| # | Suite Name | Default | Key Clean-Room Capabilities |
| :---: | :--- | :---: | :--- |
| 2 | **Live GPS Cockpit HUD, Altitude/Slope & Speed Limit Suite** | **ON** | Real-time floating GPS speed & compass HUD (`km/h` & `mph`), EMA-smoothed altitude, road grade `%` & steep mountain pass warning (`>= 8%`), configurable personal speed limit alert, driving fatigue & break guard. |
| 3 | **Fuel/EV Range Guardian, Trip Computer & Split-Fare Studio** | **ON** | 100% offline Haversine trip computer & fuel/EV cost estimator (`VND`/`USD`/`EUR`), Fuel/EV range reserve guardian (`-15%` buffer & GREEN/AMBER/RED pit-stop alert), 1–20 rider toll/split-fare calculator + 6-item pre-drive safety checklist. |
| 4 | **Parked-Car Saver, Compass Radar & Emergency SOS Suite** | **ON** | Offline parked-car pin & countdown timer, sensor-driven digital compass & straight-line parked-car radar, 1-tap Emergency SOS GPS card (`EXTRA_IS_SENSITIVE` safe). |
| 5 | **Offline GPX Recorder, Waypoint Importer & Notes Vault** | **ON** | 100% offline GPX 1.1 trip recorder & Plus Code/DMS toolkit, XXE-free GPX waypoint importer, private on-device waypoint notes vault & offline route/stop notes vault. |
| 6 | **VietMap Live & WYN Non-Root Alert Widget Companion** | **ON** | 100% clean-room non-root `AppWidgetHost` bridge reading public VIETMAP LIVE / WYN speed-limit & camera alerts onto `MapsLiveHud` with strictly scoped `<queries>`. |
| 7 | **Local Saved Places Vault, Home/Work & Diacritic Search** | **ON** | 100% on-device Saved Places vault (`Home`/`Work`/`Favorites`/`WantToGo`/`Custom`, zero cloud), 1-tap Home & Work quick-route launch, Vietnamese diacritic-insensitive instant search (`Normalizer.Form.NFD` + `đ->d`), KML/GPX/GeoJSON/Takeout importer & KML export, opt-in Local Visit Timeline with GPX export. |
| 8 | **Offline Speed Camera Radar, ALPR & Multi-Alert Chime** | **ON** | 100% offline OSM speed-camera & ALPR/Flock radar (JSON/CSV/GPX import up to 10,000 nodes), spherical `±45°` forward heading-cone filter avoiding oncoming-lane false alarms, Waze-style speeding & camera approach chime with cooldown hysteresis, opt-in clean-room external road-alert broadcast receiver (`app.zaxor.maps.ROAD_ALERT`). |

---

## 3. Display, Thermal, OLED Power-Saver, Media & Audio (3 Suites)

| # | Suite Name | Default | Key Clean-Room Capabilities |
| :---: | :--- | :---: | :--- |
| 9 | **Cockpit Display, 120Hz Refresh, Night-Vision & Thermal Lab** | **ON** | Max 120Hz/144Hz display mode negotiation, Keep Screen Awake, outdoor brightness boost & scheduled auto night dimmer, Warm Amber / Cockpit Red night-vision tint & light-sensor tunnel auto-dimmer, touch-passthrough OLED comfort veil, WCAG AAA high-contrast turn cards, orientation lock & immersive mode, font scale & DPI, battery thermal shield & nav frame pacing governor, battery-saver GPS notice, mute UI haptics. |
| 10 | **Navigation Window, PiP, Live-Update & Audio/TTS Pro** | **ON** | Live Picture-in-Picture (PiP) guard, suppress promoted Live Update ongoing notification, navigation audio channel router, TTS warmup & synthesized speech preference, System TTS engine option (Sherpa-ONNX / Samsung TTS), double-back to exit protection. |
| 11 | **OLED Driving Power-Saver, Media Strip & Region/Proxy Lab** | **ON** | 1-tap minimal true-black `#000000` OLED Driving Power-Saver Cockpit (`MapsOledPowerSaverActivity`), zero-permission compact Now-Playing media strip (Spotify, YT Music, Poweramp, Zing MP3, TIDAL), live ISO-2 Map Region / Locale override, per-app Java HTTP/SOCKS5 `ProxySelector` router (loopback-bypass safe), optional Android Auto template-only head-unit mode. |

---

## 4. Privacy & Telemetry Hygiene (3 Suites)

| # | Suite Name | Default | Key Clean-Room Capabilities |
| :---: | :--- | :---: | :--- |
| 12 | **Privacy Vault: Biometric App Lock, Recents Shield & Clean Share** | **ON** | Fail-closed Biometric & PIN App Lock (`AuroraBackGuard` API 33–38), Recents thumbnail & `FLAG_SECURE` privacy shield, shared Maps tracking parameter sanitizer (`g_st`, `g_ep`, `utm_*`, `fbclid`), short Maps link expander, external map link offline `geo:` translator. |
| 13 | **Virtual GPS Mask & Location Privacy Jitter Shield** | **ON** | Live configurable virtual GPS coordinates & privacy jitter radius (`50m–5km`) via clean-room `LocationManager.getLastKnownLocation` hook & HUD/GPX transform. |
| 14 | **Update Prompt Guard, Play Installer Spoof & Telemetry Hygiene** | **ON** | Clean-room Play Store installer spoof (`getInstallerPackageName` & API 30+ `getInstallSourceInfo`), in-app update prompt guard, `AD_ID` & advertising telemetry manifest permission strip, optional Strict Non-Account permission strip profile. |

---

## 5. System, Packaging & Coexistence (5 Suites)

| # | Suite Name | Default | Key Clean-Room Capabilities |
| :---: | :--- | :---: | :--- |
| 15 | **Maps X0R Side-by-Side Clone Package** | **ON** | Coexists beside preinstalled stock Google Maps on Pixel / Android 15–18; relocates package, authorities, custom permissions, process names, activity-aliases, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, and matching DEX literals. |
| 16 | **Maps X0R GmsCore / MicroG-RE Compatibility Bridge** | **Opt-In** | Supports both ReVanced GmsCore / MicroG-RE (non-root side-by-side) AND Original MicroG ROMs (signature-spoofing ROMs) via selectable `microgVariant` option. |
| 17 | **Maps X0R Custom App Name & Vector Adaptive Icon Studio** | **Opt-In** | Split-safe custom launcher label (`Maps X0R`) and 6 original KazeXor geometric `<vector>` adaptive icons (zero third-party PNGs). |
| 18 | **Maps X0R Play Store Auto-Update Version Lock** | **Opt-In** | Raises manifest `android:versionCode` (default `2147483647`) to block silent Play Store / Aurora Store overwrites. |
| 19 | **Maps X0R HTTPS Proxy & User CA Certificate Trust** | **Opt-In** | Configures `network_security_config.xml` (`cleartextTrafficPermitted="false"`) to trust user CA certificates (`overridePins="true"`) for AdGuard HTTPS filtering or local proxies. |

---

## 6. Exclusive KazeXor Apex Original Labs (4 Suites — 0% Upstream Overlap)

| # | Suite Name | Default | Key Clean-Room Capabilities |
| :---: | :--- | :---: | :--- |
| 20 | **Windshield HUD Mirror Projection & Quick Cockpit Sheet** | **ON** | Pure-`#000000` OLED horizontally mirrored (`scaleX = -1f`) windshield reflection HUD (EMA-smoothed speed, limit amber/red color shift, compass, road grade `%`, speed-camera countdown, GNSS/DR, 4 night-vision palettes) + Floating X0R Pill long-press 1-tap Quick Cockpit Action Sheet. |
| 21 | **G-Force Friction Circle, Lean-Angle, Sprint & Impact Guard** | **ON** | Hardware accelerometer/gravity 3D G-force Canvas friction circle, motorbike/car lean-angle meter with 1-tap mount zero-calibration, eco-smoothness scorer (`0–100`), GPS `0–60 / 0–100 km/h` sprint stopwatch, and `>= 2.8g` severe-impact cancelable 15s auto-SOS prompt. |
| 22 | **Offline Multi-Stop Route Optimizer (TSP 2-Opt) & Arrival Alarm** | **ON** | 100% offline Nearest-Neighbor + 2-Opt TSP solver (up to 25 stops, open path or round-trip loop, `< 2 ms`, multi-leg Maps launcher & GPX 1.1 export) + offline proximity Geo-Fence wake-up alarm (up to 10 zones, pure-Java PCM siren, vibration & System TTS callout). |
| 23 | **GNSS Satellite Skyplot Radar, Anti-Spoof & Tunnel Dead-Reckoning** | **ON** | Multi-constellation `GnssStatus` polar Skyplot Canvas (GPS/GLONASS/Galileo/BeiDou/QZSS/NavIC + Dual-Frequency L5/E5a detection), GPS spoofing/jamming anomaly heuristic monitor, and decaying-velocity Tunnel Dead-Reckoning (`DR +m`) during GPS dropouts. |
