# Patches

> Generated from `patches-list.json` — **v2.5.0** (`main`) · **202 patches** across **15 apps** · back to [README](README.md)

---

## eSewa (com.f1soft.esewa)

**Supported versions:** `4.9.1.5`

| Patch | Details |
|---|---|
| **Allow app data backup** | Sets android:allowBackup to true so the app's data can be backed up. This lowers security, and modern Android ignores adb backup for most apps. |
| **Bypass root detection** | Makes the client-side root check return false, so the root detection dialog is not shown. Play Integrity verdicts are evaluated server-side and are unaffected. |
| **Disable Facebook SDK auto-init** | Turns off automatic Facebook SDK initialization. Facebook login will not work. |
| **Disable Firebase Analytics collection at app start** | Passes false to FirebaseAnalytics.setAnalyticsCollectionEnabled in AppController.onCreate so Firebase stops collecting analytics. |
| **Disable Firebase Analytics tracker events** | Drops events sent through the Firebase Analytics tracker. |
| **Disable Plotline tracking** | Drops events sent to Plotline. Plotline in-app messages and flows may stop working. |
| **Disable VPN detection** | Makes the client-side VPN check return false, so the blocking VPN dialog is not shown. |
| **Disable all analytics** | Drops every event before it reaches the trackers. Plotline messaging and Facebook tracking also stop. |
| **Disable app update prompt** | Makes the update check report that no update is required, ignoring the server response. |
| **Disable crash reporting** | Stops Timber-forwarded non-fatal errors from reaching Crashlytics. Fatal crash upload is handled by Crashlytics itself and is not disabled. |
| **Enable Chucker network inspector** | Forces the Chucker network inspector on, so requests and responses can be inspected in the app. |
| **Enable app debugging** | Adds android:debuggable to the application so a debugger can attach. The app may refuse to run on secure builds, and this is detectable server-side. |
| **Force dark theme** | Forces the app into night mode regardless of the selected theme. |
| **Unredact HTTP logs** | Stops adding header names to the HTTP logging redaction set. This exposes tpin, token and Authorization values in logs and is a security risk. |

---

## Foodmandu (com.app.foodmandu)

**Supported versions:** `5.4.2`

| Patch | Details |
|---|---|
| **Bypass Foodmandu OkHttp certificate pinning** | Skips OkHttp certificate pin checks so pinned connections are not rejected by the client. Server-side checks are unaffected. |
| **Disable Foodmandu Facebook IAP tracking** | Disables Facebook in-app purchase lifecycle tracking telemetry. Purchases and server-side billing are unaffected. |
| **Disable Foodmandu Firebase Analytics collection** | Disables Firebase Analytics collection, automatic screen reporting, and ad ID collection through manifest metadata. |
| **Disable Foodmandu Firebase Analytics instance ID** | Returns an empty Firebase Analytics instance ID to reduce analytics identifier exposure. |
| **Disable Foodmandu Firebase Analytics screen reporting** | Skips Firebase Analytics screen reporting calls so screen transitions are not reported to analytics. |
| **Disable Foodmandu in-app update prompt** | Ignores Play Core in-app update results so forced or suggested update prompts are not shown by the client. |
| **Hide Foodmandu payment promo banners** | Hides payment promo banner cards by returning zero items from the payment promo banner adapter. |
| **Hide Foodmandu store promo banners** | Hides store promo banner cards by returning zero items from the promo banner adapter. |
| **Hide Foodmandu store promo cards** | Hides store promo cards by returning zero items from the store promo adapter. |
| **Hide Foodmandu store subcategory banners** | Hides store subcategory banner cards by returning zero items from the subcategory banner adapter. |
| **Remove Foodmandu advertising ID permissions** | Removes Google advertising ID and ad services permissions from the manifest. Ads and telemetry endpoints are unaffected. |
| **Spoof Foodmandu advertising ID** | Returns a spoofed Google Advertising ID with limit-ad-tracking enabled to reduce ad tracking and attribution fingerprinting. |

---

## Hamro Nepali Keyboard (com.hamrokeyboard)

**Supported versions:** `5.4.4`

| Patch | Details |
|---|---|
| **Disable Facebook SDK analytics collection** | Disables Facebook SDK auto-initialization, automatic app event logging, and advertiser ID collection through manifest metadata. |
| **Disable Firebase Messaging auto-initialization** | Disables Firebase Cloud Messaging automatic initialization through manifest metadata. |
| **Disable Google Analytics SSAID collection** | Disables Google Analytics SSAID collection through manifest metadata. |
| **Disable Google Analytics advertising ID collection** | Disables Google Analytics advertising ID collection through manifest metadata. |
| **Disable Hamro Keyboard AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable Hamro Keyboard Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable Hamro Keyboard Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |
| **Disable MiniApp browser banner ads** | Forces the MiniAppBrowser banner-ad disable flag to true so the ad container stays hidden. Server-side subscription state is unaffected. |
| **Enable Android backup** | Enables Android app backup by setting allowBackup to true in the manifest. |
| **Unlock premium e-cards** | Unlocks premium e-card packs by forcing the premium flag check to return true. |
| **Unlock premium keyboard backgrounds** | Unlocks premium keyboard background images by forcing the premium flag check to return true. |
| **Unlock premium keyboard themes** | Unlocks premium keyboard themes by forcing the theme premium flag check to return true. |
| **Unlock premium message templates** | Unlocks premium message templates by forcing the premium flag check to return true. |
| **Unlock premium sticker packs** | Unlocks premium sticker packs by forcing sticker premium checks to return true. |

---

## Hamro Patro (com.hamropatro)

**Supported versions:** `10.7.34`

| Patch | Details |
|---|---|
| **Bypass update prompt** | Skips the deep-link update prompt by forcing the parsed version code to zero before it is compared. The server can still reject old clients. |
| **Close interstitial ad activity** | Finishes the interstitial ad activity as soon as it starts, using its own null-creative exit path. Interstitials that grant a reward will not grant it. |
| **Close roadblock ad activity** | Finishes the roadblock ad activity as soon as it starts. Content gated behind a roadblock may stay locked, so verify the app after applying it. |
| **Disable ads** | Blocks creatives returned by Hamro Patro's own ad fulfilment client, so Hamro-hosted banners, native and interstitial ads have nothing to render. Ad SDKs bundled in the app may still show their own ads. |
| **Disable all ad placements** | Returns an empty ad unit for every Hamro Patro ad placement, covering the banner, fullscreen, native and roadblock getters at once. Rewarded and ad-for-content flows stop working, and hardcoded ad units are not covered. |
| **Disable app data backup** | Sets allowBackup to false, so app data is not included in Android backups. |
| **Disable legacy Google Analytics hits** | Drops every legacy Google Analytics (GA v3) hit sent through Tracker.send. Google Tag Manager tags that use the same tracker also stop. |
| **Drop Firebase Analytics events** | Drops every Firebase Analytics event before it is logged. Firebase Auth, Messaging and Crashlytics are left alone. |
| **Hide profileable flag** | Removes the profileable flag, so shell tools cannot profile the app. |
| **Skip onboarding** | Treats onboarding as already completed, so the onboarding activity finishes instead of showing its screens. |
| **Unexport live activity** | Sets LiveActivitySingle exported to false. It has no intent filter, so same-app explicit intents still reach it. |
| **Unexport splash activity** | Sets SplashActivity exported to false. It has no intent filter, so same-app explicit intents still reach it. |

---

## Hamrobazar (com.hamrobazar.android)

**Supported versions:** `5.0.14`

| Patch | Details |
|---|---|
| **Bypass Hamrobazar certificate chain checks** | Returns the original certificate chain from the app trust-manager wrapper so strict client-side chain checks do not reject connections. Server-side checks are unaffected. |
| **Disable Hamrobazar AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable Hamrobazar Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable Hamrobazar Crashlytics registrar** | Returns an empty component list from the Crashlytics registrar so Crashlytics services are not registered. |
| **Disable Hamrobazar Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |
| **Disable Hamrobazar Firebase Analytics screen reporting** | Disables Firebase Analytics screen reporting by returning early from setCurrentScreen. |
| **Disable Hamrobazar Firebase Remote Config fetch** | Short-circuits Firebase Remote Config network fetch so remote flags fall back to cached or default values. |
| **Disable Hamrobazar Google Analytics ad ID collection** | Disables Google Analytics advertising ID and SSAID collection through manifest metadata. |
| **Disable Hamrobazar home ad models** | Forces home banner, in-between, and roadblock ad lists to empty and clears the ad-loading flag in the home state model. |
| **Hide Hamrobazar roadblock ad screen** | Skips rendering the roadblock ad screen so ad interstitial UI is not shown. |
| **Remove Hamrobazar advertising ID permissions** | Removes Google advertising ID and ad services permissions from the manifest. Ads and telemetry endpoints are unaffected. |
| **Spoof Hamrobazar emulator device state** | Forces the client-side emulator flag to false so emulator checks do not trigger UI or telemetry gates. |
| **Spoof Hamrobazar rooted device state** | Forces the client-side rooted-device flag to false so root checks do not trigger UI or telemetry gates. |

---

## IME Pay (com.swifttechnology.imepay)

**Supported versions:** `3.3.4`

| Patch | Details |
|---|---|
| **Disable IME Pay AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable IME Pay Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable IME Pay Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |

---

## Khalti (com.khalti)

**Supported versions:** `3.48.01`

| Patch | Details |
|---|---|
| **Disable AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable CleverTap lifecycle tracking** | Stops CleverTap from registering activity lifecycle callbacks; CleverTap in-app notifications may stop working. |
| **Disable Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |
| **Disable PairIP license check** | Disables the local PairIP license check; server-side checks are unaffected. |
| **Disable Sentry telemetry** | Drops the Sentry DSN so events and crash reports are not uploaded. |
| **Remove Sentry manifest providers** | Removes Sentry's manifest providers, disabling app-start performance instrumentation and NDK crash capture. |

---

## MeroShare (com.meroshare.app)

**Supported versions:** `2.0.5`

| Patch | Details |
|---|---|
| **Allow cleartext traffic** | Sets android:usesCleartextTraffic to true so the app can make non-HTTPS connections. |
| **Bypass WebView SSL errors** | Accepts WebView SSL errors in AdvancedWebView so certificate errors do not block page loads. |
| **Bypass certificate pinning** | Disables the client-side OkHttp certificate pinning check. Server-side checks are unaffected. |
| **Disable Crashlytics logging** | Disables Firebase Crashlytics runtime log and exception reporting calls. |
| **Disable Firebase Analytics events** | Disables Firebase Analytics event and user-property logging at runtime. |
| **Disable Firebase Analytics runtime collection** | Ignores runtime requests to enable Firebase Analytics collection. |
| **Disable Firebase init provider** | Disables FirebaseInitProvider so Firebase services do not auto-initialize at app startup. |
| **Disable MeroShare AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable MeroShare Crashlytics collection** | Disables Crashlytics collection through manifest metadata; crash reporting stops. |
| **Disable MeroShare Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |
| **Disable OneSignal** | Disables OneSignal SDK initialization so push registration and OneSignal network calls are not started. |
| **Disable OneSignal FCM components** | Disables OneSignal FCM receiver and services so push message entry points are not active. |
| **Disable OneSignal HMS service** | Disables the OneSignal HMS message service so Huawei push entry points are not active. |
| **Disable OneSignal boot receivers** | Disables OneSignal boot and upgrade receivers so the SDK does not restart on device boot or app upgrade. |
| **Disable OneSignal in-app messages** | Disables local OneSignal in-app message prompt display. |
| **Disable OneSignal notification dismiss receiver** | Disables the OneSignal notification dismiss receiver so dismiss callbacks are not processed. |
| **Disable OneSignal notification open components** | Disables OneSignal notification-open activities and receivers so notification taps do not route through OneSignal. |
| **Disable OneSignal sync services** | Disables OneSignal background sync services used for delayed registration and state sync. |
| **Disable WorkManager diagnostics receiver** | Disables the exported WorkManager diagnostics receiver used for debug dumps. |
| **Disable advertising ID** | Hides the Google advertising ID by returning an empty ID and reporting limit ad tracking as enabled. |
| **Disable allow backup** | Disables Android app backup so app data is not included in device backups. |
| **Enable app debugging** | Sets android:debuggable so a debugger can attach to the app. |
| **Skip splash delay** | Removes the splash screen delay so the app navigates to login immediately. |

---

## Mobile Legends: Bang Bang (com.mobile.legends)

**Supported versions:** `experimental 2.2.38.12583`

| Patch | Details |
|---|---|
| **Block AnalyticsSDK hooks** | Blocks AnalyticsSDK activity notification tracking calls. |
| **Block CPU and memory telemetry** | Stops scheduled CPU and memory usage telemetry collection. |
| **Block Fabric/Crashlytics SDK** | Prevents Fabric and Crashlytics initialization and event reporting. |
| **Block Java exception and crash handlers** | Prevents exception reporting handlers from installing and transmitting crashes. |
| **Block SDK report uploads** | Blocks SDK report and cold start upload transmissions. |
| **Block file observer registration** | Stops MobaFileObserver from tracking app asset modifications. |
| **Block in-app update manager** | Blocks in-app update manager prompts by default.. |
| **Block location collection** | Stops GoogleLocationUtil from requesting device location. |
| **Block logcat collection** | Stops exception and crash reporters from draining logcat. |
| **Block notification report callbacks** | Blocks notification report callbacks by default.. |
| **Block screenshot listener** | Prevents ScreenshotListener from registering screenshot callbacks. |
| **Bypass emulator and root detection** | Forces root and emulator detection checks to return false when enabled. |
| **Bypass native library verification** | Forces dynamic library verification checks to succeed. |
| **Disable Firebase Analytics collection** | Forces Firebase Analytics collection off when the app turns it on. |
| **Disable Firebase Analytics event logging** | Drops events sent to Firebase Analytics. |
| **Disable ads and promos** | Disables ad/promo SDK surfaces by default where supported.. |
| **Disable in-app update prompt** | Stops the in-app update check from reporting an available update. |
| **Disable vibration feedback** | Disables in-game vibration feedback by default.. |
| **Enable SSL pinning bypass toggle** | Enables SSL pinning bypass toggle by default for debugging/network testing.. |
| **Enable native profile A (no fog/cull)** | Enables native gameplay profile A (no fog/no cull static offsets) by default.. |
| **Enable native profile B (120 FPS cap)** | Enables native gameplay profile B (force 120 FPS cap static offset) by default.. |
| **Force 120 FPS profile** | Enables the 120 FPS native profile toggle by default.. |
| **Hide nickname locally** | Hides your nickname locally in the in-game UI by default.. |
| **In-game patch settings** | Adds an in-game button that opens switches for the client-side patches. |
| **Keep screen on during matches** | Keeps the screen awake during gameplay to prevent idle dimming.. |
| **Real-time FPS overlay** | Shows a real-time FPS counter overlay on screen during gameplay. |
| **Show FPS overlay** | Enables FPS overlay toggle by default in the in-game settings.. |
| **Spoof device identifiers** | Returns mock values for Android ID, MAC address and device identifiers. |
| **Unlock highest display refresh rate** | Selects the highest supported display refresh rate instead of capping it to the in-game FPS setting. |

---

## myWorldLink (np.com.worldlink.worldlinkapp)

**Supported versions:** `6.1.5`

| Patch | Details |
|---|---|
| **Bypass certificate pinning** | Disables the OkHttp certificate pinning check to allow local network inspection. Server-side checks are unaffected. |
| **Disable Firebase Analytics collection** | Disables Firebase Analytics collection by overriding existing manifest metadata. |
| **Disable Firebase Analytics runtime events** | No-ops Firebase Analytics collection and logEvent calls at runtime. |
| **Disable Firebase Remote Config fetch** | Treats cached Firebase Remote Config values as valid to prevent client-side remote fetches. |
| **Disable Smart WiFi action receiver** | No-ops the Smart WiFi action receiver to prevent automatic local WiFi actions. |
| **Disable app notification receivers** | No-ops the app FCM display interceptor and notification handler receivers to suppress local notification side effects. |
| **Override Firebase Remote Config values** | Forces Firebase Remote Config boolean, long, and double getters to return safe defaults locally. |
| **Spoof advertising ID** | Replaces the Google advertising ID with an empty value and reports limit ad tracking as enabled. |

---

## Nagarik App (com.yajtech.nagarikapp)

**Supported versions:** `2.0.112`

| Patch | Details |
|---|---|
| **Add InAppWebView FileProvider** | Declares the InAppWebView file provider the plugin already expects, using the existing provider_paths resource. Without it, camera capture in the WebView file chooser fails. |
| **Allow screenshots** | Clears the FLAG_SECURE constant used by screen_protector, so the app can be screenshotted and recorded. This exposes any screen the app marked as protected, including identity documents. |
| **Bypass RootBeer root check** | Makes the RootBeer root check always return false. |
| **Bypass safe_device root check** | Makes the safe_device isJailBroken check always return false. |
| **Disable Crashlytics crash reporting** | Adds firebase_crashlytics_collection_enabled=false to the manifest. Crash reporting stops, so crashes are no longer sent to Crashlytics. |
| **Disable Firebase Analytics collection metadata** | Adds firebase_analytics_collection_enabled=false to the manifest so the Analytics SDK does not collect at startup. This is separate from the event-logging patch. |
| **Disable Firebase Analytics event logging** | Drops events sent through FirebaseAnalytics.logEvent. |
| **Hide developer options and USB debugging status** | Reports developer options and USB debugging as disabled to the safe_device plugin. This only hides the status from the app; the system settings are unchanged. |
| **Hide root detection details** | Makes the safe_device root, emulator and su-path detail checks return false. This hides entries from the app's root report; it does not make the device unrooted. |
| **Ignore mock location flag** | Reports locations as not coming from a mock provider. This changes only the flag the app reads; the location request itself is untouched. |

---

## Ncell App (com.mventus.ncell.activity)

**Supported versions:** `8.4.0.0`

| Patch | Details |
|---|---|
| **Bypass Ncell certificate pinning** | Skips installation of the OkHttp certificate pinner built from the React Native pin config. Server-side checks are unaffected. |
| **Disable Ncell AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable Ncell Crashlytics collection** | Disables Firebase Crashlytics collection by overriding the existing manifest metadata. |
| **Disable Ncell Crashlytics reporting** | No-ops Firebase Crashlytics exception and log reporting calls. |
| **Disable Ncell Crashlytics runtime collection** | No-ops Firebase Crashlytics collection toggles so runtime calls cannot re-enable crash reporting. |
| **Disable Ncell Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting by overriding the existing manifest metadata. |
| **Disable Ncell Firebase Performance collection** | Disables Firebase Performance monitoring collection by overriding the existing manifest metadata. |
| **Disable Ncell Microsoft Clarity** | Prevents Microsoft Clarity session replay from initializing. |
| **Disable Ncell SSAID collection** | Disables Google Analytics SSAID collection by overriding the existing manifest metadata. |
| **Disable Ncell WebView debugging** | Prevents React Native WebView from enabling WebContents debugging. |
| **Disable Ncell advertising ID collection** | Disables Google Analytics advertising ID collection by overriding the existing manifest metadata. |
| **Disable Ncell app backup** | Forces android:allowBackup to false on the application manifest. |
| **Disable Ncell debuggable flag** | Forces android:debuggable to false on the application manifest. |

---

## Nepal Telecom (shirantech.android.nepaltelecom)

**Supported versions:** `4.0.50`

| Patch | Details |
|---|---|
| **Disable Firebase Analytics collection at runtime** | Forces Firebase Analytics collection to remain disabled at runtime. |
| **Disable Firebase Messaging auto init** | Disables Firebase Messaging automatic initialization through manifest metadata. |
| **Disable Firebase Messaging auto init at runtime** | Forces Firebase Messaging automatic initialization to remain disabled at runtime. |
| **Disable Google Analytics SSAID collection** | Disables Google Analytics SSAID collection through manifest metadata. |
| **Disable Google Analytics ad ID collection** | Disables Google Analytics advertising ID collection through manifest metadata. |
| **Disable Google Analytics ad personalization** | Disables Google Analytics ad personalization signals through manifest metadata. |
| **Disable Nepal Telecom AppMeasurement components** | Disables the Google Analytics AppMeasurement receiver and services, so queued events are not uploaded. |
| **Disable Nepal Telecom Firebase Analytics collection** | Disables Firebase Analytics collection and automatic screen reporting through manifest metadata. |
| **Disable app backup** | Disables Android app backup by setting allowBackup to false in the manifest. |
| **Enable InAppWebView debugging** | Forces WebView debugging to be enabled for the embedded InAppWebView. |
| **Ignore InAppWebView SSL errors** | Accepts InAppWebView SSL certificate errors instead of blocking the connection. |
| **Remove ad services permissions** | Removes Google ad services attribution and ad ID permissions from the manifest. |
| **Remove advertising ID permission** | Removes the Google advertising ID permission from the manifest. |
| **Spoof advertising ID** | Replaces the Google advertising ID with an empty value and reports limit ad tracking enabled. |

---

## QFX Cinemas (com.exolutus.qfxcinemas)

**Supported versions:** `3.5.41`

| Patch | Details |
|---|---|
| **Bypass QFX OkHttp certificate pinning** | Skips OkHttp certificate pin checks so pinned connections are not rejected by the client. Server-side checks are unaffected. |
| **Disable QFX AppsFlyer ad ID collection** | Skips AppsFlyer advertising ID enrichment so attribution does not read the device advertising identifier. |
| **Disable QFX Crashlytics collection** | No-ops Firebase Crashlytics collection toggles so runtime calls cannot enable crash reporting. |
| **Disable QFX Crashlytics reporting** | No-ops Firebase Crashlytics exception and log reporting to suppress crash telemetry. |
| **Disable QFX Firebase Analytics collection** | Disables Firebase Analytics collection so runtime calls cannot enable analytics tracking. |
| **Disable QFX Firebase Analytics event logging** | No-ops Firebase Analytics event logging to suppress telemetry events. |
| **Disable QFX Firebase Remote Config fetch** | Skips Firebase Remote Config activation so remote feature flags keep local defaults. Server-side enforcement is unaffected. |
| **Disable QFX OneSignal identity tracking** | No-ops OneSignal login and logout calls to reduce cross-session identity linkage. |
| **Disable QFX advertising ID** | Spoofs the Google Advertising ID and enables limit-ad-tracking to reduce ad tracking and attribution fingerprinting. |
| **Disable QFX app backup** | Disables Android app backup in the manifest to reduce local data extraction surface. |

---

## Vianet (com.app.vianet)

**Supported versions:** `3.2.3`

| Patch | Details |
|---|---|
| **Bypass Vianet TLS certificate pinning** | Skips the OkHttp certificate pinner check so pinned hosts are accepted without validating the configured pins. Server-side TLS is unaffected. |
| **Bypass forced Vianet in-app update** | Short-circuits the Play Core update callback and calls the app's normal completion handler directly so Splash resumes into the app instead of blocking on a forced update. |
| **Disable Vianet Crashlytics registrar** | Returns an empty component list from the Crashlytics registrar so crash reporting services are not registered. |
| **Disable Vianet Firebase Analytics screen tracking** | Skips Firebase Analytics screen reporting calls so screen transitions are not reported to analytics. |
| **Disable Vianet GA4 event logging** | Drops events sent through the AppMeasurement event sink so GA4 analytics events are not logged locally. |
| **Disable Vianet KYC update prompt flag** | Makes the login user model report that no KYC update is required, suppressing the client KYC prompt. Server-side KYC enforcement is unchanged. |
| **Fake Vianet package order status for UI** | Makes IPTV and package-renew response status getters return "0" so the client UI shows the success branch. UI-only: it does not provision packages, IPTV, or billing state on the server. |
| **Fallback to app after Vianet update cancel or failure** | Forces the cancelled and failed in-app update result paths to the normal app-completion handler instead of calling finishAffinity, so dismissing the update still enters the app. |
| **Harden Vianet WebView settings** | Disables scripted pop-up windows, universal file-URL access, and file access on the Vianet WebView while leaving JavaScript and DOM storage enabled. |
| **Ignore Vianet token-expired redirect** | Skips the LoginActivity launch in MainScreenActivity when the expired-token path runs. UI-only: server requests still require a valid session token. |
| **Redirect Vianet API base URL** | Rewrites the Retrofit base URL to http://10.0.2.2:8080/ so API requests target a local proxy host. |
| **Remove Vianet Authorization header** | Skips adding the Authorization header in the bearer auth interceptor so authenticated requests are sent without a token. |
| **Remove Vianet ad services permissions** | Removes the ad-services advertising ID and attribution permissions from the manifest. |
| **Remove Vianet platform header** | Skips adding the platform header in the request interceptor. The content-type header and request body are unchanged. |
| **Route Vianet deep-link targets to NotificationActivity** | Forces every non-empty target_page deep link to match the Notification route so Splash opens NotificationActivity instead of falling back to MainActivity. |
| **Suppress Vianet FCM push notifications** | Skips the FCM message handler so incoming push messages are not turned into system notifications. |
| **Suppress Vianet FCM token registration** | Skips the new-token callback so the Firebase messaging token is not sent to the app backend. |
| **Suppress Vianet dashboard notices** | Replaces the six server-driven dashboard notice messages with an empty string when the adapter binds them. UI-only: server data is unchanged. |
| **Suppress Vianet router restart dialog** | Returns from the default dashboard click path before the router-restart "Attention" dialog is built. Other click cases and server-side router controls are unchanged. |
| **Unexport Vianet NotificationActivity** | Sets NotificationActivity exported to false in the manifest so external apps cannot launch it with forged extras. In-app notification launches keep working. |

---
