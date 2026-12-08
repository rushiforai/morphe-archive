# Patches

> Generated from `patches-list.json` — **v1.5.0** (`main`) · **8 patches** across **2 apps** · back to [README](README.md)

---

## Anker Make (com.oceanwing.FDMPrint)

**Supported versions:** `v5.1.0_9454`

| Patch | Details |
|---|---|
| **Disable telemetry** | Disables ShenCe (SensorsData) event reporting and the Firebase Analytics, Crashlytics, Performance and Sessions collection flags. Push notifications keep working; scheduled log uploads to Anker support are left alone. |
| **Remove file handler registration** | Removes the VIEW intent filters of ReceiveFileActivity, so Anker Make stops offering itself in "Open with" for every file extension. Sharing files into the app keeps working. |
| **Remove promotional popups** | Stops the CMS popups the app shows over the home screen after launch. The news center, firmware notices and the rest of the CMS content keep working. |

---

## Glovo (com.glovo)

**Supported versions:** `2026.49.0`

| Patch | Details |
|---|---|
| **Dark mode (experimental)** | Experimental. Switches Glovo's Compose design system to a dark palette. Most screens turn dark, but Glovo has no dark theme of its own: the map stays light, backend images are not recoloured and some screens may still have unreadable elements. Off by default. |
| **Disable telemetry** | Disables Firebase Analytics, Crashlytics, Performance and Sessions, Google Analytics events, Adjust attribution/events, Perseus analytics and Datadog RUM. Push notifications and Firebase Messaging keep working. No residential-proxy SDK is present in this app version. |
| **Hide ads** | Removes the advertising components from the home feed and other BDUI screens, the sticky ad bar and the ad slot on the ongoing order screen. |
| **MicroG-RE maps support** | Draws Google Maps with MicroG-RE's Mapbox renderer, which needs no API key and does not check the app's signing certificate. Fixes the black map in a re-signed app. Needs MicroG-RE 7.0.0 or later installed. Without it the app keeps using Google Play Services. |
| **Skip splash intro** | Skips Glovo's animated launch screen and opens the main screen directly. |

---
