# Patches

> Generated from `patches-list.json` — **v1.2.0** (`main`) · **32 patches** across **6 apps** · back to [README](README.md)

---

## Expresso (pt.impresapub.expresso)

**Supported versions:** `7.0.4`

| Patch | Details |
|---|---|
| **Local subscriber** | Opens subscriber articles with no account: A local subscriber profile that exists only on the device, a session the app keeps accepting, full article text in place of the paywall, and no ad or tracker requests from the app or its WebView. |
| **Remove Firebase and analytics** | Neutralises Firebase Analytics, Crashlytics, Messaging, Sessions, Installations, Remote Config and DataTransport, so no analytics, crash reports or push tokens are collected or sent. |
| **Remove ads** | Stops Google Mobile Ads from starting and removes its components, the advertising ID permissions and the ad configuration from the app. |
| **Remove consent prompt** | Stops the Didomi consent SDK from starting, so the cookie notice never shows and no consent state is collected. |
| **Remove tracking** | Stops OneSignal, Gemius audience measurement, the Facebook SDK's event logging and ACRA crash reporting from starting, and removes their components. |

---

## Opto SIC (com.impresa.opta)

**Supported versions:** `4.6.3`

| Patch | Details |
|---|---|
| **Bypass geo restriction** | Resolves on-demand titles, live SIC and SIC Noticias, the FAST channels, catch-up and reels from public sources, so they play outside Portugal without a VPN. |
| **Local guest account** | Runs the app as a signed-in premium guest with no Opto account. Profiles (with avatars, PIN and parental rules), favorites, continue watching and watched state are stored privately on the device and never synced to a server. |
| **Remove Didomi consent screen** | Skips the Didomi privacy consent and preferences screens, so the app opens straight to its content with no consent prompt and no Didomi network traffic. |
| **Remove Firebase and analytics** | Stops Firebase from starting and neutralises Analytics, Crashlytics, Sessions, Installations, Remote Config and Messaging, so no analytics, crash reports or push tokens are collected or sent. |
| **Remove ads** | Turns off the IMA preroll and the ad tag, the Android TV inactivity ads, and stops the Google Mobile Ads SDK from starting. |
| **Remove tracking SDKs** | Disables Gemius audience measurement, Youbora (NPAW) playback analytics, the Kaltura Kava, Phoenix and TVPAPI analytics plugins and the app's own analytics events, so no audience, playback or usage tracking is initialised or sent. |

---

## Público (pt.publico.android)

**Supported versions:** `3.5.0` `3.5.2`

| Patch | Details |
|---|---|
| **Local subscriber** | Opens subscriber articles with no account: A local subscriber profile that exists only on the device, an anonymous API token the app keeps using, full article text in place of the paywall, print-edition covers that open the e-reader, a back button that returns to the previous page, and no ad or tracker requests from the app or its WebView. |
| **Remove Firebase and analytics** | Neutralises Firebase Analytics, Crashlytics, Messaging, In-App Messaging, Sessions and DataTransport, so no analytics, crash reports or push tokens are collected or sent. |

---

## RTP Play (pt.rtp.play)

**Supported versions:** `2.0.75` `2.0.76`

| Patch | Details |
|---|---|
| **Bypass geo restriction** | Adds a Portugal client IP header to media requests so streams that are normally blocked outside Portugal play without a VPN. |
| **Bypass playback rights check** | Treats every title as having online broadcast rights, so playback is never blocked by the client-side rights check. |
| **Content loading support** | Adds a component the content-loading fix needs. |
| **Continue watching on top** | Moves the continue-watching row to the top of the home screen, matching the TV layout. |
| **Local guest account** | Runs the app as a signed-in guest with no RTP account. Favorites and continue watching are stored privately on the device and never synced to an RTP server. |
| **Remove Didomi consent screen** | Skips the first-run Didomi privacy consent and preferences screens, so the app opens straight to its content with no consent prompt and no Didomi network traffic. |
| **Remove Firebase and analytics** | Turns off Firebase Analytics, Crashlytics and Performance data collection, so no analytics, crash reports or performance traces are collected or sent. Push notifications are left working. |
| **Remove ads** | Stops the Google Mobile Ads SDK from starting and keeps the app from attaching any video or audio preroll, so playback begins with no ads. |
| **Remove tracking SDKs** | Stops the Gemius, Conviva and Chartbeat analytics from initialising or sending, so no audience, playback or usage tracking leaves the device. |
| **Restore content loading** | A repackaged build otherwise fails to load content and video. This restores normal loading and playback. |

---

## RTP Play (Android TV) (pt.rtp.play)

**Supported versions:** `1.0.70`

| Patch | Details |
|---|---|
| **Bypass geo restriction** | Adds a Portugal client IP header to media requests so streams that are normally blocked outside Portugal play without a VPN. |
| **Bypass playback rights check** | Treats every title as having online broadcast rights, so playback is never blocked by the client-side rights screen. |
| **Local guest account** | Runs the app as a signed-in guest with no RTP account. Favorites and continue watching are stored privately on the device and never synced to an RTP server. |
| **Remove Didomi consent screen** | Skips the first-run Didomi privacy consent and preferences screens, so the app opens straight to its content with no consent prompt and no Didomi network traffic. |
| **Remove Firebase and analytics** | Stops Firebase from starting and neutralises Analytics, Crashlytics, Performance monitoring, Remote Config, Installations and Sessions, so no analytics, crash reports or performance traces are collected or sent. |
| **Remove ads** | Stops the Google Mobile Ads SDK from starting, blocks its AppMeasurement task, and drops the preroll ad tag from media playback. |
| **Remove tracking SDKs** | Disables the Gemius and Conviva analytics SDKs and the app's SSO telemetry, so no audience, playback or usage tracking is initialised or sent. |

---

## TVI Player (pt.iol.tviplayer.androidtv)

**Supported versions:** `2.0.12`

| Patch | Details |
|---|---|
| **Block ads and tracking** | Answers WebView requests to Google Ad Manager, Google Analytics and Tag Manager, Consentmanager, Radiant Media Player, JW Player telemetry and Titaniclog with an empty response, so none of them is ever contacted. |
| **Unlock web app** | Opens straight to the home screen with no cookie consent and no account: A local guest profile with every subscription, no rights or geo block, no ads or pre-rolls, and favorites and continue watching kept on the device. |

---
