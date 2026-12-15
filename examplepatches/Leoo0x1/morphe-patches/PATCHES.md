# Patches

> Generated from `patches-list.json` — **v1.2.0** (`main`) · **24 patches** across **2 apps** · back to [README](README.md)

---

## Discord (com.discord)

**Supported versions:** `351.11 - Stable`

| Patch | Details |
|---|---|
| **Block telemetry hosts** | Makes every TLS connection to Sentry, AppsFlyer, OneLink, Qualtrics, Firebase Analytics and Crashlytics fail, by adding these domains to the network security config without a trust anchor. Discord's own traffic is not affected. |
| **Disable Cronet media networking** | Makes media playback use ExoPlayer's own HTTP stack instead of the Cronet engine from Google Play services, so Google no longer sees CDN URLs and timings. |
| **Disable OTA bundle updates** | Stops Discord from downloading and applying a new JavaScript bundle at runtime. The bundle is verified with an MD5 hash from the same server, so a compromised certificate replaces the code that holds the login token. |
| **Disable Sentry crash reporting** | Stops crash reports, breadcrumbs and logcat buffers from being sent to Sentry by initialising the SDK with an empty DSN, the same way Discord's debug builds do. The SDK stays initialised, so nothing else breaks. |
| **Disable install attribution** | Stops Discord from initialising AppsFlyer and from collecting the Google Play install referrer, so installs are no longer attributed and no advertising or FCM identifiers leave the device. Regular discord.com and discord:// links still open the app. |
| **Disable installed app probing** | Stops Discord from checking whether other apps are installed and removes those apps from the manifest's package visibility list, so the app inventory cannot be used as a device fingerprint. |
| **Disable logcat capture** | Stops Discord from continuously reading the app's logcat output, which is uploaded with crash reports. Message fragments, channel IDs and URLs were part of that buffer. |
| **Disable screenshot detection** | Stops Discord from watching MediaStore for screenshots, so it no longer reads the names, paths and dates of images in shared storage. |
| **Disable touch telemetry** | Stops Discord from recording taps and inferring which conversation was touched, by making the touch analytics module inert in both directions. |
| **Harden exported components** | Stops other apps from binding Discord's RPC service, which accepts connections from any caller, and from launching its incoming call screen. Both components keep working for Discord itself. |
| **Narrow WebView file provider** | Limits the WebView's content provider to Discord's own external files directory. Its manifest root covered the whole of shared storage, so a URI grant could point at any file on the SD card. |
| **Remove Google Analytics components** | Removes the Firebase and Google Analytics background services and the datatransport upload machinery that ships with them. Push notifications are not affected; check the app after applying in case a library expects the component. |
| **Remove debug artifacts** | Deletes React Native development sample pages and coroutines debug resources that ship in the release build, and clears the internal build server address that is exposed as a string resource. |
| **Remove privacy-invasive permissions** | Removes the permissions Discord only needs for contact sync, advertising ID, install attribution, the in-call overlay and OEM cross-app data access. Reading contacts, the advertising ID and the install referrer then fail closed. |

---

## Pixel Camera (com.google.android.GoogleCamera)

**Supported versions:** `11.3.038.1034874806.21`

| Patch | Details |
|---|---|
| **Block telemetry and AI hosts** | Adds a network security config with an empty trust anchor for ClientTracing, C2PA registration/timestamping, Camera Coach (Pixel Daimon) and Google Analytics hosts, so TLS connections to them fail inside the camera app. Other destinations, including Aratea model downloads, are not affected. |
| **Disable Camera Coach** | Disables Pixel Camera's Camera Coach (Gemini / Pixel Daimon) at its master feature flag: the Phenotype key is renamed so the shipped config cannot override it, and its default is changed from true to false. The Coach guidance UI and its AI request paths stay off. |
| **Disable Content Credentials (C2PA)** | Forces Pixel Camera's C2PA Content Credentials feature gate off, so the app no longer provisions hardware-backed keys, requests C2PA certificates or timestamps from Google, or embeds Content Credentials metadata in captured media. |
| **Disable Google Primes telemetry** | Stops Pixel Camera's Google Primes stack from initialising its metric collectors, logging network and app events, transmitting Clearcut metric snapshots (including lifeboat crash uploads) and capturing native crashes. The camera still captures and processes photos normally. |
| **Disable app backup** | Turns off Android backup and removes Pixel Camera's custom backup agent, so its settings, databases and serialised camera data can no longer be uploaded through cloud backup or copied during device transfer. |
| **Disable optional background components** | Disables legacy Google Analytics v4, the Compose preview debug activity, retail-demo and Pact camera servers, Wear remote control, the Sideline camera-HAL updater and KeepAlive prewarm jobs. Wear remote shutter, Google Photos camera-server integration and retail-demo mode stop working; the camera itself is unaffected. |
| **Harden exported components** | Stops other apps from accessing Pixel Camera's exported debug providers, Pact camera server, Wear remote control, ProcessingBoost/retail demo services and store marketing deep-link alias. The components keep working inside the app. |
| **Open gallery instead of Google Photos** | Makes the thumbnail and review-photo buttons open the system image gallery instead of requiring Google Photos. A plain implicit VIEW intent with MIME type image/jpeg shows Android's Open-with resolver with Just once / Always, remembers the chosen gallery, and opens the gallery's all-media browser with photos and videos, so the Photos required dialog no longer appears. |
| **Remove privacy-invasive permissions** | Removes 19 permissions Pixel Camera only needs for geotagging, nearby Wi-Fi/local network features, Wear casting, the Sideline HAL updater, Primes storage metrics, Camera Coach (AICore) and C2PA timestamps. Camera, microphone and media permissions stay so the app still opens and captures normally. |

---

## Universal

| Patch | Details |
|---|---|
| **MicroG support** | Redirects Play services to microG RE, so the app uses microG on devices without Google Play services. microG RE must be installed. Apps that refuse to run without the original Play services signature may need their own patch as well. |
