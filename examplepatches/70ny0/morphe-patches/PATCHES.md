# Patches

> Generated from `patches-list.json` — **v1.5.1** (`main`) · **90 patches** across **14 apps** · back to [README](README.md)

---

## Correio da Manhã (pt.cofina.cmandroid)

**Supported versions:** `5.0.4`

| Patch | Details |
|---|---|
| **Fix section tabs** | Gives menu tabs without an id a unique id from their link, so tapping a tab opens its section. |
| **Local profile** | Runs the app with a local profile on the device and its anonymous session, so articles open in full and the e-paper edition opens. |
| **Remove Firebase and analytics** | Removes the Firebase Analytics, Crashlytics, Sessions, AppMeasurement and DataTransport components and turns their collection off, so no analytics or crash reports are gathered or sent. Messaging stays, so push notifications still work. |
| **Remove ads** | Stops Google Mobile Ads from starting and removes its components, the advertising ID permissions and the ad configuration from the app, so no ad is requested or shown. |
| **Remove consent prompt** | Skips the Google UMP consent prompt, so the app opens straight to its content with no consent dialog and no consent network traffic. |
| **Remove tracking** | Silences Chartbeat, Gemius audience measurement, the Cofina analytics beacon and ACRA crash reporting, so none of them is set up or contacted. |

---

## Expresso (pt.impresapub.expresso)

**Supported versions:** `7.0.4`

| Patch | Details |
|---|---|
| **Local profile** | Runs the app with a local profile on the device and a session it keeps accepting, opens the full article text and keeps the app and its WebView free of ad and tracker requests. |
| **Remove Firebase and analytics** | Neutralises Firebase Analytics, Crashlytics, Messaging, Sessions, Installations, Remote Config and DataTransport, so no analytics, crash reports or push tokens are collected or sent. |
| **Remove ads** | Stops Google Mobile Ads from starting and removes its components, the advertising ID permissions and the ad configuration from the app. |
| **Remove consent prompt** | Stops the Didomi consent SDK from starting, so the cookie notice never shows and no consent state is collected. |
| **Remove tracking** | Stops OneSignal, Gemius audience measurement, the Facebook SDK's event logging and ACRA crash reporting from starting, and removes their components. |

---

## Folha de S.Paulo (br.com.folha.app)

**Supported versions:** `5.15.4`

| Patch | Details |
|---|---|
| **Local access** | Removes the client-side article overlay in the app's WebViews so articles open in full without a login. |
| **Local profile** | Runs the app with a local profile on the device, with an active subscription and edition entitlements, so the account menus and the digital edition reader work without a login. The gift action that needs a server entitlement is hidden. |
| **Remove Firebase and analytics** | Removes the Firebase Analytics connector, Measurement and Sessions components and turns Firebase Analytics and Crashlytics collection off, so no analytics or crash data is gathered or sent. Messaging, Installations and Remote Config stay, so push notifications and Remote Config keep working. |
| **Remove ads** | Removes the advertising-ID and ad-services permissions and the Ad Manager application id from the manifest, answers ad and tracker requests inside the app's WebViews with an empty response, and removes the interactive advertisement drawn over print edition pages. Folha and UOL content requests are left untouched. |
| **Remove tracking** | Opts the legacy Google Analytics tracker out so no screen or event hit is sent and removes its service components, and stops the Facebook SDK from auto-initialising by removing its init provider and its app-event logging and advertiser-id collection flags. Firebase is handled by a separate patch. |

---

## Jornal de Notícias (com.newspaperdirect.jn.android)

**Supported versions:** `7.3.260501`

| Patch | Details |
|---|---|
| **Allow emulator registration** | Reports a real phone's device details when running on an emulator, so the anonymous account can register. A real device is left untouched. |
| **Fix Android 15 layout insets** | Fixes the Home top gap, clipped bottom navigation tabs and extra article view padding on Android 15 and newer. |
| **Keep page image when PDF render is blank** | Falls back to the downloaded page image when the native PDF renderer returns an empty white page. |
| **Local access** | Makes every article open in full, with no sign-in prompt. |
| **Local profile** | Reports a registered local account on the device so account screens treat the app as signed in. |
| **Print editions** | Opens every print edition of the newspaper, not only the newest ones the anonymous account is granted. |
| **Remove Firebase and analytics** | Turns off Firebase Analytics, Crashlytics and In-App Messaging data collection, so no analytics, crash reports or promo campaign fetches are sent. Push notifications are left working. |
| **Remove ads** | Stops Google Mobile Ads from starting and from loading banners or interstitials in the app. |
| **Remove consent prompt** | Skips the "How we use your data" consent dialog, so the app opens straight to its content without a consent prompt. |
| **Remove license check** | Removes the Play Integrity licence check that blocks the app from opening when it is not installed from Google Play. |
| **Remove tracking** | Stops the AppsFlyer, comScore, Marfeel and Treasure Data SDKs and the Facebook SDK's automatic event logging and advertiser ID collection. |

---

## Notícias ao Minuto (com.noticiasaominuto.pt)

**Supported versions:** `2.0.7`

| Patch | Details |
|---|---|
| **Remove Firebase and analytics** | Removes the Firebase Analytics connector, Measurement and Sessions components, turns Firebase Analytics and Crashlytics collection off and silences the app's crash forwarder and analytics event sender, so no analytics or crash data is gathered or sent. Messaging and Installations stay, so OneSignal push keeps working. |
| **Remove ads** | Stops Google Mobile Ads from starting and removes its components, the advertising ID permission and the ad configuration, no-ops the app-open, banner and interstitial loaders so nothing is requested, and strips the SAPO and third-party ad and tracking markup from the article HTML before it is shown. |
| **Remove consent prompt** | Stops the InMobi Choice consent dialog from being shown on first launch, so no consent prompt appears. The app keeps its denied consent defaults. |
| **Remove tracking** | Starves the advertising-ID header that is otherwise added to every API request and removes the install-referrer binding used for attribution. OneSignal stays for push notifications and still registers the device. |

---

## O Jogo (com.newspaperdirect.ojogo.android)

**Supported versions:** `7.3.260501`

| Patch | Details |
|---|---|
| **Allow emulator registration** | Reports a real phone's device details when running on an emulator, so the anonymous account can register. A real device is left untouched. |
| **Fix Android 15 layout insets** | Fixes the Home top gap, clipped bottom navigation tabs and extra article view padding on Android 15 and newer. |
| **Keep page image when PDF render is blank** | Falls back to the downloaded page image when the native PDF renderer returns an empty white page. |
| **Local access** | Makes every article open in full, with no sign-in prompt. |
| **Local profile** | Reports a registered local account on the device so account screens treat the app as signed in. |
| **Print editions** | Opens every print edition of the newspaper, not only the newest ones the anonymous account is granted. |
| **Remove Firebase and analytics** | Turns off Firebase Analytics, Crashlytics and In-App Messaging data collection, so no analytics, crash reports or promo campaign fetches are sent. Push notifications are left working. |
| **Remove ads** | Stops Google Mobile Ads from starting and from loading banners or interstitials in the app. |
| **Remove consent prompt** | Skips the "How we use your data" consent dialog, so the app opens straight to its content without a consent prompt. |
| **Remove license check** | Removes the Play Integrity licence check that blocks the app from opening when it is not installed from Google Play. |
| **Remove tracking** | Stops the AppsFlyer, comScore, Marfeel and Treasure Data SDKs and the Facebook SDK's automatic event logging and advertiser ID collection. |

---

## Observador (pt.observador.mobile.android)

**Supported versions:** `4.12.3`

| Patch | Details |
|---|---|
| **Local access** | Makes every article open in full, with no reading overlay. |
| **Local profile** | Runs the app with a local profile on the device, with an active subscription and saved articles kept locally, so articles open in full, comments are available and account actions work without a login. |
| **Remove Firebase and analytics** | Neutralises Firebase Analytics, Crashlytics, Sessions, Measurement and DataTransport, so no analytics or crash reports are collected or sent. Messaging stays so push keeps working. |
| **Remove ads** | Stops Google Mobile Ads from starting and removes its components, the advertising ID permissions and the ad configuration from the app. |
| **Remove consent prompt** | Stops the Google User Messaging Platform consent form from being requested or shown, so the notice never appears and no consent state is collected. |
| **Remove tracking** | Stops Sentry, Chartbeat audience measurement, Gemius audience measurement and ACRA crash reporting from starting, and drops the app's analytics beacons before they leave the device. |

---

## Opto SIC (com.impresa.opta)

**Supported versions:** `4.6.3`

| Patch | Details |
|---|---|
| **Local profile** | Runs the app with a local profile on the device. Profiles, with avatars, PIN and parental rules, favorites, continue watching and watched state are stored privately on the device and never synced to a server. |
| **Region override** | Resolves on-demand titles, live SIC and SIC Noticias, the FAST channels, catch-up and reels from public sources, so they play outside Portugal without a VPN. |
| **Remove Firebase and analytics** | Stops Firebase from starting and neutralises Analytics, Crashlytics, Sessions, Installations, Remote Config and Messaging, so no analytics, crash reports or push tokens are collected or sent. |
| **Remove ads** | Turns off the IMA preroll and the ad tag, the Android TV inactivity ads, and stops the Google Mobile Ads SDK from starting. |
| **Remove consent prompt** | Skips the Didomi privacy consent and preferences screens, so the app opens straight to its content with no consent prompt and no Didomi network traffic. |
| **Remove tracking** | Disables Gemius audience measurement, Youbora (NPAW) playback analytics, the Kaltura Kava, Phoenix and TVPAPI analytics plugins and the app's own analytics events, so no audience, playback or usage tracking is initialised or sent. |

---

## Público (pt.publico.android)

**Supported versions:** `3.5.0` `3.5.2`

| Patch | Details |
|---|---|
| **Local profile** | Runs the app with a local profile on the device and an anonymous API session, opens full article text and print-edition covers, restores the back button and keeps the app and its WebView free of ad and tracker requests. |
| **Remove Firebase and analytics** | Neutralises Firebase Analytics, Crashlytics, Messaging, In-App Messaging, Sessions and DataTransport, so no analytics, crash reports or push tokens are collected or sent. |

---

## Record (pt.cofina.adroidrec)

**Supported versions:** `4.5.13`

| Patch | Details |
|---|---|
| **Autoplay videos** | Starts match videos as soon as the player opens instead of waiting for a tap on the poster image. |
| **Fix resumos scrolling** | Lets the resumos list scroll on its own instead of laying out every row at once, so large rounds no longer freeze the screen. |
| **Fix video thumbnails** | Shows the match video banner image when the first video has no image and adds the image CDN prefix to relative image paths. |
| **Local profile** | Runs the app with a local profile on the device, opens the full article text and lets the e-paper edition open. |
| **Remove Firebase and analytics** | Removes the Firebase Analytics, Crashlytics, Sessions, AppMeasurement and DataTransport components and turns their collection off, so no analytics or crash reports are gathered or sent. Messaging stays, so push notifications still work. |
| **Remove ads** | Stops Google Mobile Ads from starting and removes its components, the advertising ID permission and the ad configuration from the app, so no ad is requested or shown. |
| **Remove tracking** | Silences Gemius audience measurement, Flurry, legacy Google Analytics, the Cofina analytics beacon and ACRA crash reporting, so none of them is set up or contacted. |

---

## RTP Play (pt.rtp.play)

**Supported versions:** `2.0.75` `2.0.76`

| Patch | Details |
|---|---|
| **Content loading support** | Adds a component the content-loading fix needs. |
| **Continue watching on top** | Moves the continue-watching row to the top of the home screen, matching the TV layout. |
| **Local profile** | Runs the app with a local profile on the device. Favorites and continue watching are stored privately on the device and never synced to a server. |
| **Playback override** | Treats every title as having online broadcast rights, so playback is never blocked by the client-side rights check. |
| **Region override** | Adds a Portugal client IP header to media requests so streams that are normally blocked outside Portugal play without a VPN. |
| **Remove Firebase and analytics** | Turns off Firebase Analytics, Crashlytics and Performance data collection, so no analytics, crash reports or performance traces are collected or sent. Push notifications are left working. |
| **Remove ads** | Stops the Google Mobile Ads SDK from starting and keeps the app from attaching any video or audio preroll, so playback begins with no ads. |
| **Remove consent prompt** | Skips the first-run Didomi privacy consent and preferences screens, so the app opens straight to its content with no consent prompt and no Didomi network traffic. |
| **Remove tracking** | Stops the Gemius, Conviva and Chartbeat analytics from initialising or sending, so no audience, playback or usage tracking leaves the device. |
| **Restore content loading** | A repackaged build otherwise fails to load content and video. This restores normal loading and playback. |

---

## RTP Play (Android TV) (pt.rtp.play)

**Supported versions:** `1.0.70`

| Patch | Details |
|---|---|
| **Local profile** | Runs the app with a local profile on the device. Favorites and continue watching are stored privately on the device and never synced to a server. |
| **Playback override** | Treats every title as having online broadcast rights, so playback is never blocked by the client-side rights screen. |
| **Region override** | Adds a Portugal client IP header to media requests so streams that are normally blocked outside Portugal play without a VPN. |
| **Remove Firebase and analytics** | Stops Firebase from starting and neutralises Analytics, Crashlytics, Performance monitoring, Remote Config, Installations and Sessions, so no analytics, crash reports or performance traces are collected or sent. |
| **Remove ads** | Stops the Google Mobile Ads SDK from starting, blocks its AppMeasurement task, and drops the preroll ad tag from media playback. |
| **Remove consent prompt** | Skips the first-run Didomi privacy consent and preferences screens, so the app opens straight to its content with no consent prompt and no Didomi network traffic. |
| **Remove tracking** | Disables the Gemius and Conviva analytics SDKs and the app's SSO telemetry, so no audience, playback or usage tracking is initialised or sent. |

---

## TSF (com.newspaperdirect.tsf.android)

**Supported versions:** `7.4.260629`

| Patch | Details |
|---|---|
| **Allow emulator registration** | Reports a real phone's device details when running on an emulator, so the anonymous account can register. A real device is left untouched. |
| **Local access** | Makes every article open in full, with no sign-in prompt. |
| **Local profile** | Reports a registered local account on the device so account screens treat the app as signed in. |
| **Remove Firebase and analytics** | Turns off Firebase Analytics, Crashlytics and In-App Messaging data collection, so no analytics, crash reports or promo campaign fetches are sent. Push notifications are left working. |
| **Remove ads** | Stops Google Mobile Ads from starting and from loading banners or interstitials in the app. |
| **Remove consent prompt** | Skips the GDPR and Google consent prompts, so the app opens straight to its content without a consent screen. |
| **Remove license check** | Removes the Play Integrity licence check that blocks the app from opening when it is not installed from Google Play. |
| **Remove tracking** | Stops the AppsFlyer, comScore, Marfeel and Treasure Data SDKs and the Facebook SDK's automatic event logging and advertiser ID collection. |

---

## TVI Player (Android TV) (pt.iol.tviplayer.androidtv)

**Supported versions:** `2.0.12`

| Patch | Details |
|---|---|
| **Local profile** | Opens straight to the home screen with no consent prompt and no account: A local profile on the device, no region or rights blocks, no ads or pre-rolls, and favorites and continue watching kept on the device. |
| **Remove ads and tracking** | Answers WebView requests to Google Ad Manager, Google Analytics and Tag Manager, Consentmanager, Radiant Media Player, JW Player telemetry and Titaniclog with an empty response, so none of them is ever contacted. |

---
