# Patches

> Generated from `patches-list.json` — **v1.0.1** (`main`) · **17 patches** across **1 app** · back to [README](README.md)

---

## VKontakte (com.vkontakte.android)

**Supported versions:** `10.0`

| Patch | Details |
|---|---|
| **App icon colors** | Recolors the VK Zen launcher artwork: the glow around the logo and the background plate.<br><sub>Options: Icon glow color, Icon background color</sub> |
| **Bypass VPN detection** | Bypasses VPN and proxy detection across the application so features and calls work smoothly over VPN. |
| **Bypass security and package checks** | Bypasses package verification in AuthBridge and BuildInfo to prevent profile crash and unofficial client warnings, disables dangerous app detection, and disables VPN detection in music. |
| **Clone app** | Clones VK under the com.vkontakte.android.morphe package and restores the VK app label so it can be installed side-by-side with the official VK app.<br><sub>Options: Package name</sub> |
| **Customize navigation bar** | Adds a full tab customization screen for the bottom navigation bar, allowing tabs such as Clips, Services (Hub), Music, Friends and others to be shown or hidden. |
| **Disable audio ads** | Disables audio ads in the VK music player by routing to the built-in stub ads component. |
| **Disable telemetry** | Disables MyTracker analytics. VK's internal AppStartReporter / BaseAnalyticsSender are intentionally left intact because they carry notification-sync/heartbeat traffic (stubbing them made the unread badge stick and delayed message pushes). |
| **Fix file upload hang** | Fixes VK 10.0 file uploads hanging or failing: streams upload bodies to EOF, resolves content:// file sizes, bypasses the Knet/Cronet HTTP/2 upload path and sends uploads through OkHttp over HTTP/1.1 without Connection: close. |
| **Fix push notifications** | Sends the official package name and signing certificate in Firebase requests, so a re-signed or cloned app gets an FCM token and receives push notifications in the background. |
| **Hide chat list banners** | Removes promotional and info banners above the chat list (for example "Подарок ко Дню хоккея", friends birthday banners, promo links and midscreen banners). |
| **Hide clips ads** | Removes commercial video ads, market promos, and sponsored content from VK Clips. |
| **Hide feed ads** | Hides sponsored posts, promo articles, and recommended mini-apps in newsfeed. |
| **Native anti-tamper bypass** | Neutralizes signature and integrity checks in libvkcore.so and libvkmedia.so to prevent crashing on custom-signed APKs. |
| **Unlock background music playback** | Removes background playback restrictions, disables screen-off pause, and disables restriction popups. |
| **Unlock offline music downloads** | Makes the native download buttons (player icon and the "download" menu action) work without a VK Music subscription, so tracks are saved to VK's offline cache and appear in the "Downloaded" section for offline listening. Also re-enables the music player disk cache. |
| **Video ads** | Blocks video player in-stream advertisements (prerolls, midrolls, postrolls, ad overlays), attached promo ad cards below videos, and VK Video / RuStore download prompts. |
| **Video quality preference** | Automatically applies the user's preferred video playback quality (1080p, 720p, 480p, 360p) instead of falling back to Auto adaptive bitrate. |

---
