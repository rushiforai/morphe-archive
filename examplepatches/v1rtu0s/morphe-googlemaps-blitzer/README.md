<p align="center">
  <img src="docs/banner.jpg" alt="Google Maps x Live-Blitzer — Blitzer.de, Waze, and OpenStreetMap speed camera data natively inside Google Maps" width="100%">
</p>

<h1><img width="48" src="docs/icons/pin-ungoogled.png" alt="Ungoogled Maps + Blitzer.de" align="absmiddle"> Ungoogled Maps — Live Blitzer.de Edition</h1>

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://www.gnu.org/licenses/gpl-3.0)
[![Built for Morphe](https://img.shields.io/badge/Built%20for-Morphe-1E5AA8?style=flat-square)](https://morphe.software)
[![Target Google Maps](https://img.shields.io/badge/Google%20Maps-26.36.04.973607363-34A853?style=flat-square)](docs/APK-SOURCES.md)

A **Google Maps–only** patch bundle for **Morphe Manager** that builds live **Blitzer.de** speed camera detection, always-visible map icons, and an intelligent route-aware warning system **directly inside Google Maps**—alongside the full suite of Ungoogled Maps privacy, AMOLED, offline, and UI patches.

No companion radar app, no floating system-alert windows, and no switching between apps while driving.

---

## Install in Morphe Manager (Automatic Updates)

### Option 1 — One-Tap Add (on Android)
If you already have [Morphe Manager](https://morphe.software) installed, tap below to add this source directly:

**[➕ Add Ungoogled Maps (Blitzer.de) to Morphe Manager](https://morphe.software/add-source?github=v1rtu0s/morphe-googlemaps-blitzer)**

### Option 2 — Add Manually in Morphe Manager
1. Install [Morphe Manager](https://morphe.software) if you haven't already.
2. Open **Morphe Manager**, go to the **Sources** tab in the bottom bar, and tap **+**.
3. Select **Remote**, paste the repository URL below, and tap **Add**:

```text
github.com/v1rtu0s/morphe-googlemaps-blitzer
```

*(Direct metadata JSON URL if needed: `https://raw.githubusercontent.com/v1rtu0s/morphe-googlemaps-blitzer/main/patches-bundle.json`)*

Morphe Manager automatically downloads the latest compiled `.mpp` bundle from GitHub and notifies you whenever a newer build is pushed here.

<details>
<summary>Prefer manual import? Direct <code>.mpp</code> download</summary>
<br>

- Download [`patches-2.9.9-blitzer-v7.mpp`](https://raw.githubusercontent.com/v1rtu0s/morphe-googlemaps-blitzer/main/bundles/patches-2.9.9-blitzer-v7.mpp).
- In Morphe Manager, go to **Sources → + → Local** and select the downloaded file (or open a newer `.mpp` from your Android file manager to update the existing local source in place).

</details>

---

## Blitzer.de Integration & Intelligent Warning System

### Speed Traps Inside Google Maps — At All Times
- **Always visible on both the main map and turn-by-turn navigation**: Live mobile speed cameras, multi-day enforcement trailers, fixed cameras, red-light cameras, and section-control zones render directly onto Google Maps' canvas as clean speed-limit roundels—never disappearing during navigation, reroutes, panning, or route overview.
- **On-route vs. surrounding visual hierarchy**: During navigation, traps along your active route stand out at full size and contrast, while nearby off-route traps stay clearly readable at slightly softer scale and opacity so you keep full situational awareness.
- **Smart overlap decluttering & sheet occlusion**: Tightly clustered cameras collapse into compact `+N` badges when zoomed out instead of stacking unreadable text, and all map pins clip smoothly behind Google Maps' pull-up Place Sheet, Explore drawer, and search results.
- **Rich Place Sheet details**: Tapping a camera shows the trap category, speed limit, street name, and live confirmation count directly in Maps' Place Sheet instead of raw coordinates.

### Intelligent Route-Locked & Road-Matched Warnings
- **Route-locked navigation alerts**: Hooks Google Maps' active driving route polyline so audio alerts, the top warning banner, and the vertical approach rail trigger **only** for traps actually along your driven path—filtering out cross-streets, bridges, and parallel roads.
- **Free-drive Watcher Mode (no destination required)**: Tap the draggable radar button on the main map to arm background **Watcher Mode**. Using OpenStreetMap road-graph traversal, heading alignment, and one-way filtering, it follows the road you are driving and automatically wakes your screen with a live alert HUD when a trap is ahead.
- **Speed-adaptive lookahead**: Dynamically adjusts warning distance based on your real-time speed (shorter in city traffic, extended lookahead on highways and Autobahns).
- **Live navigation HUD & vertical distance rail**: Shows a high-contrast approach banner with live distance, ETA countdown, confirmation count, smooth progress bar, off-screen directional edge beacon, and a vertical approach rail tracking your car up to the trap (plus a split-second crimson edge flash when entering range).
- **Pure 1 Hz OLED Power Saving (MinMode) support**: When using Google Maps' monochrome Power Saving navigation screen, speed trap pins and the alert card switch to pure black-and-white 1 Hz rendering with zero 60 Hz frame loops.
- **Blitzer.de-style audio & voice alerts**: Choose between the classic crisp double beep, subtle chime, spoken `"Blitzer!"` voice warning, or silent visual-only alerts—always respecting Google Maps' navigation mute state.

### Multi-Source Data & Battery Efficiency
- **Blitzer.de regional scan + cluster drill-down**: Scans a ~32 km area around your map or route and automatically drills down into dense clusters for exact camera coordinates, with optional police/hazard dispatches and red-light filtering.
- **Unified multi-source fusion**: Deduplicates and merges Blitzer.de mobile/fixed traps with OpenStreetMap fixed cameras and forwarded Waze alerts into a single clean map layer.
- **Built for daily battery life**: Runs at **0 FPS** when the map is static, caches projection geometry and fused sources, and includes an in-app **Battery saver** toggle that auto-pauses parked Watcher Mode after 25 minutes, relaxes cruise GPS polling, and caps overlay refresh rates while keeping screen-wake alerts active.

---

## Enabling Speed Cameras After Patching

1. Open your patched **Google Maps** app and tap your **profile/account icon**.
2. Open **Waze & external data source** (or **Customization**).
3. Enable **Mobile speed cameras**, choose your preferred **Alert sound**, and optionally turn on the **Watcher button on map** and **Battery saver**.

---

## All Included Google Maps Patches (35)

In addition to live Blitzer.de speed cameras, this bundle includes all 35 Ungoogled Maps privacy, visual, and usability patches:

- **Privacy & De-Googling**: Remove telemetry, remove unnecessary permissions, remove sign-in prompts, bypass Play Services checks, HTTP/Tor proxy routing, location provider toggle (Android / microG / Play Services), hide ads, sponsored pins, and Gemini AI clutter.
- **Navigation & Driving**: Always-visible live Blitzer.de speed cameras, OpenStreetMap fixed cameras, Flock LPR camera alerts & BRouter avoidance, Waze alert forwarding, speeding chime, navigation zoom controls, Pixel Power Saving mode on any Android phone, any Android Auto media app + follow playing media.
- **Display & Offline**: AMOLED pure-black theme, 120 Hz unlocked refresh rate, light map with dark menus, rectangle UI shapes, legacy flat pin icon, resizable unlimited offline map area downloads, and local on-device saved places + GPX Timeline (with optional microG-RE / original microG sign-in).

<!-- PATCHES_START -->
> **`v2.9.9-blitzer.7`**&nbsp;&nbsp;•&nbsp;&nbsp;Google Maps only&nbsp;&nbsp;•&nbsp;&nbsp;35 patches

<details>
<summary><img src="docs/icons/pin-google.png" width="20" height="20" align="top"> Google Maps&nbsp;&nbsp;-&gt;&nbsp;&nbsp;<img src="docs/icons/pin-ungoogled.png" width="20" height="20" align="top"> Ungoogled Maps&nbsp;&nbsp;•&nbsp;&nbsp;35 patches (click to expand full table)</summary>
<br>

<p>
<img src="docs/screenshots/com.google.android.apps.maps/1-account-menu.png" width="19%" alt="Account menu" title="Account menu">
<img src="docs/screenshots/com.google.android.apps.maps/2-customization.png" width="19%" alt="Customization" title="Customization">
<img src="docs/screenshots/com.google.android.apps.maps/3-offline-maps.png" width="19%" alt="Offline maps" title="Offline maps">
<img src="docs/screenshots/com.google.android.apps.maps/4-navigation.png" width="19%" alt="Navigation" title="Navigation">
<img src="docs/screenshots/com.google.android.apps.maps/5-navigation-zoomed-out.png" width="19%" alt="Navigation zoomed out" title="Navigation zoomed out">
</p>

**Supported version(s):** `26.36.04.973607363`

| Patch | Description | Options |
|----------|----------------|-----------|
| [(Blitzer.de) Live Speed Cameras & Smart Alerts](#blitzerde-live-speed-cameras--smart-alerts) | Turns Google Maps into a live Blitzer.de speed-trap & hazard detector — no separate app or floating widgets needed. Displays real-time mobile speed traps, enforcement trailers, fixed cameras, and traffic alerts directly on the map at all times: while browsing, comparing routes in Directions preview, and throughout Turn-by-Turn Navigation (on-route traps highlighted, off-route traps subtly softened). Includes route-locked approach warnings with voice/chime alerts, a live distance rail & top HUD, tap-to-inspect Place Sheet trap details & confirmations, and road-matched background Watcher Mode with automatic screen-on wakeup and OLED Power Saving support. |  |
| [(OSM) Fixed Speed & Red-Light Cameras](#osm-fixed-speed--red-light-cameras) | Adds offline-capable OpenStreetMap fixed speed & red-light cameras directly onto Google Maps with approach chimes and alert banners. Stays visible on the map while browsing, comparing routes in Directions preview, and throughout Turn-by-Turn Navigation — and plugs straight into Multi-Source Fusion alongside (Blitzer.de) Live Speed Cameras & Smart Alerts for combined fixed + live mobile coverage. Enable and pick your regional download radius (25–175 km) in Settings → Waze & external data source. |  |
| [120 refresh rate](#120-refresh-rate) | Lifts the 60 Hz limit Maps puts on itself, on the app and on the map, so it can run at your screen's full refresh rate (such as 120 Hz). Uses more battery, most of all while navigating. Off by default: switch it on on the Customization screen. |  |
| [Account sheet cleanup](#account-sheet-cleanup) | Removes the "More from this app" label from the account sheet, and keeps the sheet open when you come back from Settings or Customization or tap "Your profile", instead of dropping back to the map. |  |
| [Add microG-RE support](#add-microg-re-support) | Builds microG Maps, a separate app that signs in to your Google account through microG-RE (MicroG-RE or ReVanced GmsCore). Not for root installs; for original microG, use Add original microG support. |  |
| [Add original microG support](#add-original-microg-support) | Signs in through original microG on ROMs with signature spoofing. Keeps Maps' own package name; allow signature spoofing for it. |  |
| [Any media app](#any-media-app) | Navigation's Default media app (Settings > Navigation) offers every music and podcast app that works with Android Auto, such as Poweramp, also where Google switches media controls off. YouTube Music and Spotify only connect to Google's own Maps. |  |
| [Avoid Flock cameras](#avoid-flock-cameras) | Steers driving directions around Flock cameras: when Google's route passes one, a camera-free way is worked out with BRouter, an OpenStreetMap router, and Maps asks Google again for a route through it, so Google still times and navigates the trip, and keeps it through reroutes. A detour longer than half again the distance is dropped. Off until turned on in Waze & external data source, with Flock cameras; your route's start and end go to brouter.de. Trips with stops are left as they are. |  |
| [Better offline maps](#better-offline-maps) | Reworks the offline area picker: zooming out really selects more instead of being shrunk to Google's size cap, the box can be resized by dragging its edges and corners, a large area is split into several downloads whose true total size is shown, and areas already downloaded are drawn on the map. Can be turned off on the Customization screen. |  |
| [Black theme](#black-theme) | AMOLED-black theme. Pins Maps' own dark mode and its separate navigation colour scheme, and remaps colour resources, drawable fills and draw-time paints so no surface is left grey. |  |
| [Blue pin](#blue-pin) | Chromium-coloured flat map pin on every in-app product logo and the search bar's leading icon. |  |
| [Bypass Play Services checks](#bypass-play-services-checks) | Makes Maps' bundled Play services signature and availability checks always pass, so it runs re-signed and with Play services disabled or absent, and lets it load tiles, search and routing by sending Google's own package and certificate in the identity headers the Maps backend checks. Where Play services rejects the re-signed app, Maps degrades instead of crashing. Also skips Google's "isn't Play Protect certified" page, and with no Play services at all uses Android's own Cronet so the map still loads. |  |
| [Change app name](#change-app-name) | Sets the launcher and in-app app name. | • App name |
| [Change package name](#change-package-name) | Installs alongside stock Google Maps under its own package name. On by default, because stock Maps comes built into most phones and cannot be replaced by a patched copy. | • Package name |
| [Customization screen](#customization-screen) | Adds a Customization row under Settings on the account sheet, with switches for the patches here that can be turned back off inside the app. |  |
| [Flock cameras](#flock-cameras) | Puts Flock and other license plate reader cameras on the map, from OpenStreetMap -- the cameras DeFlock's volunteers map -- and chimes and shows a note when one is coming up ahead. Off until turned on in Waze & external data source, a row on the account sheet, because it downloads the ones near you from an OpenStreetMap server, over the same area as the speed cameras. |  |
| [Follow playing media](#follow-playing-media) | Navigation's media controls show what any app is playing (needs notification access). |  |
| [Hide ads and clutter](#hide-ads-and-clutter) | Hides promoted map pins (on the map, in search results and along a route) and "Sponsored" search results, Gemini's AI summaries ("Know before you go" and the review summary), the row of businesses under an address on its place sheet, the home tab's Explore feed and the Explore / Contribute / You tabs. Each can be switched back on on the Customization screen. |  |
| [Legacy icon](#legacy-icon) | Uses the flat multicolour pin Maps had before the 2025 gradient icon as the launcher icon and on the screen Maps opens with. With Add microG-RE support, microG's C sits in the pin's circle. |  |
| [Light map](#light-map) | Adds a Customization switch that keeps the map light while Maps' menus are dark. |  |
| [Location provider toggle](#location-provider-toggle) | Adds a Location source choice to the Customization screen: Android's own location providers, microG-RE's or Google Play services' fused provider. With Android, neither is ever asked for a location. A source that is missing or disabled is never used, so location keeps working without it. Also keeps the network (Wi-Fi/cell) provider registered when no fused provider answers, instead of GPS only, so a fix does not go stale indoors. | • Default to Play services location |
| [Map region](#map-region) | Adds a Customization option to pick the country the map's names and borders are shown for. |  |
| [Media panel can be closed](#media-panel-can-be-closed) | Navigation's media button stays above the media controls, so they can be closed again. |  |
| [Offline saved places](#offline-saved-places) | Save places without a Google account, kept only on the phone: Save opens Maps' own "Place saved" sheet (Want to go, Travel plans, Starred places, Favorites, your own lists, a note), and a "Local saved" row on the account sheet rebuilds Maps' You tab -- your recent places, your lists and labels (Home, Work, your own) -- with export and import (backup file, KML, Google Takeout's saved lists and Saved Places.json, several files or the whole Takeout .zip at once). It also has a Timeline: where the phone has been, grouped into days and visits, kept only on the phone, with GPX export. Recording is off until switched on there; it shows a notification while it runs. With Add microG-RE support, Maps' own Save keeps syncing to your account and Local saved instead copies the account's saved lists to the phone (Pull from Google account). |  |
| [Power saving mode](#power-saving-mode) | Brings the Pixel-only power saving mode to every phone: while driving with navigation, press the power button and Maps shows only key information such as the next turn on a black screen. Turn it on or off in Settings > Navigation > Power saving mode. Pixels that have it built in keep Google's own version unless Power saving mode is turned on in Power Saving Options, a row on the account sheet under Customization, which also has: a navigation button that opens the power saving screen without locking the phone, switching to it by itself when idle, a speedometer on it, a lower frame rate, and its black map in navigation or all over Maps. |  |
| [Proxy](#proxy) | Adds a Proxy screen to Customization that sends Maps' own traffic, map data included, through an HTTP proxy -- for example Orbot's (127.0.0.1:8118) to use Tor. Map data never falls back to a direct connection: if the proxy stops, Maps stops loading. Needs a recent Play services network engine (Cronet); Maps warns when it cannot take the proxy. |  |
| [Rectangle shapes](#rectangle-shapes) | Squares off rounded corners across the UI, including the two round navigation buttons. |  |
| [Remove permissions](#remove-permissions) | Removes permissions that only serve Google-account features or Google's data collection: background location, physical activity, contacts, microphone (voice search stops working), camera (Lens and Live View stop working), car speed, advertising ID, push messages and Google services settings. Left out with Add microG-RE support, whose account features need them. |  |
| [Remove sign-in prompts](#remove-sign-in-prompts) | Removes Google's sign-in prompts: the first-launch "Make it your map" page, the search screen's "Tired of typing?" card and the account sheet's "Sign in" pill. Tapping "Your profile" (or the pill, where it still shows) answers with a "Can't sign in" toast instead of nothing. With Add microG-RE support, which signs in, only the first-launch page and the card go. |  |
| [Remove telemetry](#remove-telemetry) | Points the Firebase Installations and Play services compliance check-ins at an unresolvable host, stops every ad impression and click ping from being sent, and deregisters Google's logging, performance-monitoring, survey and Location History libraries and the on-device federated-learning services. With Add microG-RE support, Firebase Installations and Location History are left alone, so Timeline, account sync and push messages keep working. |  |
| [Review counts in navigation search](#review-counts-in-navigation-search) | Places found while navigating show their review count next to the rating. |  |
| [Speeding chime](#speeding-chime) | Plays a chime when your speed passes the speed limit during navigation, as Waze does. Maps itself only turns its speedometer red. When it chimes is chosen in Waze & external data source, a row on the account sheet. |  |
| [Trim account menu](#trim-account-menu) | Removes Your Timeline, Location sharing, Your data in Maps and Help & feedback from the account sheet. Left out with Add microG-RE support, whose account features need them. |  |
| [Waze alerts](#waze-alerts) | Shows the alerts a Waze on the same phone is tracking -- police to begin with, and any of crashes, hazards, traffic jams, closures and speed cameras -- as pins on the map, with a chime and a note as one comes up ahead. Off until turned on in Waze & external data source. Waze has to be patched with Share alerts with Maps, signed in and open; in the background is enough. |  |
| [Zoom controls in navigation](#zoom-controls-in-navigation) | Adds +, − and reset tiles during turn-by-turn that change the navigation zoom while the camera keeps following the car. |  |

</details>

Can't find an APK in Morphe Manager? See [where to get each APK](docs/APK-SOURCES.md).

<!-- PATCHES_END -->

---

## Building From Source

To rebuild the compiled `.mpp` bundle locally:

```bash
rm -f bundles/patches-2.9.9-blitzer-v7.mpp
bash scripts/build-v6-bundle.sh
```

Based on [bearinmindcat/morphe-patches](https://github.com/bearinmindcat/morphe-patches) and built for [Morphe](https://morphe.software). Licensed under **GPL-3.0**.
