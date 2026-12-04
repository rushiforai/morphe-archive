# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **85 patches** across **13 apps** · back to [README](README.md)

---

## Glassdoor (com.glassdoor.app)

**Supported versions:** `13.16.0` `13.15.1`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Disables Glassdoor's PairIP integrity/licence verification (full VM + native check), restores the real Application class, removes the licence activity, and restores the runtime strings the VM would have provided. |
| **Disable AppsFlyer** | No-ops AppsFlyer's start() and logEvent() entry points, so no install attribution or analytics events are sent. |
| **Disable tracker components** | Disables the AppsFlyer install-referrer receiver/provider and any Google measurement component, turns Crashlytics and Firebase/Google-Analytics collection off, and removes the install-referrer permission. FCM push is kept. |
| **Fix launcher theme (PairIP VM)** | Points the launcher activity at the AppCompat @style/AppTheme instead of the splash theme, whose runtime theme-swap lives in the removed PairIP VM. |
| **Remove ads** | Removes the advertising-ID, ad-services and install-referrer permissions (and disables any ad-SDK init provider). Glassdoor ships no third-party ad SDK. |

---

## Hutch (com.omobio.etisalatone)

**Supported versions:** `4.4.1`

| Patch | Details |
|---|---|
| **Disable SSL pinning** | Unpins the react-native-ssl-pinning OkHttp client so HTTPS traffic can be intercepted, and trusts user-installed CAs (targetSdk 35). Normal TLS validation stays intact. |
| **Disable security checks** | Stops Hutch from refusing to run on rooted, adb-enabled, developer-options or emulator devices. The device-integrity probes (jail-monkey + react-native-device-info) all answer "clean". |
| **Disable trackers** | Disables Google Analytics for Firebase collection (the app's only third-party analytics) and removes the advertising-ID permissions. Push notifications keep working. |
| **Remove ads** | Blocks Hutch's server-driven ads (the home banner carousel and the popup banner) by breaking their API routes in the Hermes bundle, so ad data is never fetched and the ad components render nothing. Hutch bundles no ad SDK; this covers the app's own ad delivery. |

---

## Jooble (jooble.org)

**Supported versions:** `1.49.0` `1.47.0`

| Patch | Details |
|---|---|
| **Disable AppsFlyer** | No-ops AppsFlyer's start() and logEvent() entry points, so no install attribution or analytics events are sent. |
| **Disable trackers** | Disables AppsFlyer/Facebook/Google measurement components, switches Facebook app events and Firebase/Crashlytics/Google-Analytics collection off, and removes the install-referrer permission. Push notifications are kept. |
| **Remove ads** | Stops Google Mobile Ads from initialising (removes the AdMob app id) and strips the advertising-ID, ad-services and install-referrer permissions. Ad slots in the Flutter UI cannot be removed, but they no longer fill. |

---

## Material Capsule (com.pryshedko.mtisland)

**Supported versions:** `17.3`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables Material Capsule's PairIP / Play licence verification so the app runs after Morphe re-signs it. Restores the real Application class (com.pryshedko.mtisland.App). |
| **Disable trackers** | Disables Google Analytics for Firebase measurement and switches off Firebase Analytics / Advertising-ID data collection via the official opt-out flags. |
| **Mock Pro (client-side)** | Forces the client-side Pro entitlement (custom colors, card/anim controls, full-size player, app search, widgets, gestures). Material Capsule's premium is a local flag derived from a Play purchase query and stored AES-encrypted on-device — it is NOT server-re-validated, so the whole set opens. No purchase is fabricated; real purchases and restore still work. |
| **Remove ads** | Material Capsule ships no ad SDK or ad placement; this additionally disables any ad-SDK auto-init provider and removes the advertising-ID / ad-services permissions so no advertising ID is exposed. |

---

## MyDialog (net.omobio.dialogsc)

**Supported versions:** `18.7.0` `18.6.5`

| Patch | Details |
|---|---|
| **Disable AppsFlyer** | Neutralizes AppsFlyer attribution/telemetry: the SDK is never initialized or started, and the JS bridge reports success as usual. |
| **Disable CleverTap** | Stops CleverTap session/activity tracking and push-click attribution. Push notifications themselves keep working. |
| **Disable Firebase Performance + installer check** | Makes Firebase Performance's connection wrapper a pass-through (no perf telemetry) and reports installs as Play-installed regardless of the actual installer. |
| **Disable SSL pinning** | Removes certificate pinning at both layers (OkHttp pin comparison and the platform network-security-config pin-set) and trusts user-installed CAs, so HTTPS traffic can be inspected with a MITM proxy. Normal TLS validation stays intact. |
| **Disable security checks** | Stops MyDialog from exiting itself on root/debug/emulator/adb detection and on Play Integrity failure. Signature verification is reported clean so patched builds pass. |
| **Disable trackers** | Disables Google Analytics measurement and Facebook SDK auto-init, and turns off Firebase Analytics/AdID data collection via their official opt-out flags. |
| **Fix SIM identifier access** | Replaces the IMSI lookup with the public getSimOperator() call so the pre-login flow passes on Android 11+ where re-signed builds lost carrier privileges ('App Error: NO IMSI'). Falls back to Dialog's 41305 on SIM-less devices. |
| **Inspect HTTPS traffic (adb reverse proxy)** | Routes RN network traffic through 127.0.0.1:8080 on the device (adb reverse tunnel to mitmproxy). Off by default; needs the tunnel and a trusted CA.<br><sub>Options: Proxy host, Proxy port</sub> |
| **Kill residual beacon traffic** | Silences the Facebook SDK's remaining phone-home: app-event uploads (/activities, /app) and the SDK config fetch (mobile_sdk_gk). The SDK class init stays alive (required by RN); only transmission dies. |
| **Remove AI assistant FAB (+ footer patch id)** | Removes the server-driven AI overlay FAB from every screen and surfaces the Morphe patch version on the side-menu footer ("ID ⚡&lt;version&gt;" next to the device id). |
| **Spoof stock signing cert hash** | Makes NativeUtils.setAppToken() return the stock app's certificate hash instead of the patched build's, so the server-side device/app integrity verdict ('App Error: NO IMSI') is not tripped by the re-signed APK. |
| **Unlock hidden feature flags** | Flips the server-sent feature flags showO2A/showO2AShop/showO2ABuy/showUber/showDeleteAccount to true in every API response before the JS sees it, revealing app screens the server hides. |

---

## Nike Run Club (com.nike.plusgps)

**Supported versions:** `4.80.0` `4.80.1`

| Patch | Details |
|---|---|
| **Disable tracker components** | Disables Adobe's extension-discovery service and messaging activities and sets the Firebase Analytics collection opt-outs. |
| **Disable trackers** | Disables Adobe (Omniture) analytics by stopping the Adobe Experience Platform extension registration, so no tracking payload is built or sent. |
| **Enable app-wide dark theme** | Extends Nike Run Club's dark theme to the View-based screens (top bar, toolbars, settings shell) by pointing the light theme alias at Nike's own shipped dark theme. Pairs with 'Enable dark mode', which covers the Compose surface. |
| **Enable dark mode** | Turns on Nike Run Club's built-in dark theme by forcing the DefaultDesignManager colour-mode gate, so the Compose UI renders dark. |
| **Nike obfuscator access-gate bypass** | Nike Run Club's libnike-obfuscator.so refuses to decrypt its client configuration when the APK is not signed with Nike's key, which breaks the OIDC login (accounts.nike.com answers HTTP 500). This patch forces the library's access gate to allow the transform in every ABI, so the OIDC client id decrypts correctly on re-signed builds. |
| **Remove ads** | Nike Run Club ships no ad SDK or placement; this disables any ad-SDK auto-init provider and removes the advertising-ID / ad-services / referrer permissions so no advertising ID is exposed. |

---

## Pdb (pdb.app)

**Supported versions:** `2.135.1`

| Patch | Details |
|---|---|
| **Allow standalone install (split-less APK)** | Removes Pdb's base-APK split requirement (requiredSplitTypes=base__abi,base__density) so the single patched APK installs. Required when patching the App Bundle's base APK. |
| **Bypass PairIP license check** | Disables Pdb's PairIP / Play licence verification so the app runs after Morphe re-signs it. Restores the real Application class (pdb.app.App). |
| **Chat button on profiles** | Adds a 'Chat' entry to the profile screen's ⋯ menu: opens your conversation with that user when one exists, otherwise their profile (channels are server-created — no fake channel making). |
| **Disable trackers** | Disables Google Analytics measurement and Yandex AppMetrica telemetry, and turns off Crashlytics/Analytics data collection via their official opt-out flags. |
| **Fix app icon** | Gives the default launcher icon a real foreground. The base APK ships an adaptive icon with a null foreground (the visible icon normally comes from a theme alias enabled at runtime). |
| **Floating power button** | Adds a draggable quick-actions bubble to the main screen (profile IDs / receipts / pause toggles, copy your profile id, open Pdb Extras). Toggle: Pdb Extras → Quick → 'Show floating power button'. |
| **Mock Pro (client-side)** | Forces the app's client-side pro flag (isProUser → true) and the local ProStatus model: premium-badge UI, client-gated perks (unlimited rewinds, hide online, extra IRL slots) and pro-only screens open. Honestly: features the SERVER re-validates (premium Soul filters, coins, boosts, some AI limits) still refuse — that is a backend check no client patch can lift. |
| **No profile-visitor limit** | Lifts Pdb's client-side cap of 3 profile-visitor views per hour (the 'slow down' sheet). Toggle: Pdb Extras → Limits → 'No profile-visitor limit'. The bytecode ships always-on and is inert until the switch is on. |
| **Pdb Extras feature menu** | Adds a single Pdb Extras entry to the top of Pdb's Settings screen. |
| **Relocate runtime MMKV copy** | Copies the bundled MMKV library to a fresh file name so a stale copy from another ABI can never be loaded (fixes emulator crashes; no effect on a clean device). |
| **Remove ads** | Disables Pdb's ad SDKs (GMS, AppLovin, Vungle, Yandex, Pangle) and turns off in-app ad initialisation. |
| **Show profile IDs on names** | Appends the numeric profile id (#1234567) after every profile name — Soul cards, chat headers, lists. Toggle: Pdb Extras → 'Show profile IDs on names'. The bytecode ships always-on and is inert until the switch is enabled, so the toggle works without rebuilding. |
| **Soul history** | Records every Soul profile you see or like into a local, on-device history (Pdb Extras / power button → 'Soul history'), so swipes survive the server's short feed window. |

---

## Pluralsight (com.pluralsight)

**Supported versions:** `2026.11.05`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables Pluralsight's PairIP / Play licence verification (including its custom-trial re-check) so the app runs after Morphe re-signs it. Launch gate only — subscriptions and course access are validated by Pluralsight's servers. |
| **Disable tracker components** | Disables Heap's two auto-init ContentProviders (behavioural session recording) and sets the Firebase analytics collection opt-outs. FCM push and remote config are kept. |
| **Disable trackers** | No-ops Pluralsight's own Firebase Analytics event sink (pa1.a), so no usage event and no analytics user-id is sent. SDK components are disabled by 'Disable tracker components'. Mux video analytics is deliberately left alone (see the docs): it is reachable only through suspend wrappers. |

---

## Runna (com.runbuddy.prod)

**Supported versions:** `8.63.0`

| Patch | Details |
|---|---|
| **Custom app name** | Renames the Runna app on your home screen (Settings &gt; Apps) to the value of the runnaAppName option. Leave the option empty to keep the original name.<br><sub>Options: Custom launcher name</sub> |
| **Disable Expo OTA updates** | Stops the app from downloading a production JavaScript bundle over the embedded one on every launch. Required by bundle patches so a later Expo update cannot replace the patched JavaScript, and removes a network round trip from each cold start. |
| **Disable analytics components** | Disables Firebase AppMeasurement and the Sentry startup providers in the manifest (they run before Application.onCreate), switches off Facebook automatic app-event logging and adds the official Firebase analytics opt-out flags. Less cold-start work, no native analytics collection. Crash reporting through Sentry stops. |
| **Disable startup trackers** | Stops Embrace (APM), Iterable (marketing messaging), AppsFlyer (attribution), Mixpanel (analytics) and the Sentry native bridge from initialising. They all hook app startup; disabling them shortens cold start and stops their background collection. Marketing push through Iterable and Sentry crash reporting stop working. Intercom is left alone so the Support tab keeps working. |
| **Extract native libraries (emulator support)** | Flips android:extractNativeLibs to true so the ARM-only libraries are unpacked to disk. Required to run Runna on x86_64 emulators with ARM translation (otherwise it dies at React startup with 'couldn't find DSO to load: libreactnative.so'). On real devices it only costs disk space. |
| **Remove Expo dev tools** | Strips the leftover expo-development-client deep links (staging/dev/prod schemes) from the production app, so it no longer advertises itself as an Expo development client. |
| **Unlock Premium** | Reports an active `premium` entitlement to Runna's JavaScript layer, clears the backend's client-side plan lock flags and subscription status, unlocking premium screens, all plan weeks and the plan footer without a Play purchase. |

---

## Shima+ Dynamic Island (com.piyush.island)

**Supported versions:** `0.5.1`

| Patch | Details |
|---|---|
| **Bypass PairIP** | Disables Shima+'s PairIP licence/trial verification, restores the real Application class and removes the licence activity. |
| **Disable trackers** | Adds the official analytics/Crashlytics collection opt-out flags, disables any Google measurement component and removes the install-referrer permission. Shima+ itself ships no telemetry SDK. |
| **Remove ads** | Shima+ ships no ad SDK or ad placement; this additionally disables any ad-SDK auto-init provider and removes the advertising-ID / ad-services / install-referrer permissions so no advertising ID is exposed. |
| **Unlock Pro** | Forces every "pro_unlock" entitlement check to true, unlocking the client-side Pro features without touching the signed purchase store.<br><sub>Options: Unlock Pro</sub> |

---

## Skillshare (com.skillshare.Skillshare)

**Supported versions:** `5.4.81`

| Patch | Details |
|---|---|
| **Disable Blueshift engagement SDK** | No-ops Blueshift's SDK initialisation, identification and event endpoints, so no campaign, push or in-app-message engagement data is sent. Off by default: Blueshift also drives rich push and the in-app inbox, so enabling this can stop in-app messages and inbox content from appearing. |
| **Disable trackers** | No-ops the crash-reporting (Sentry), attribution (Singular), the app-owned analytics event sink and the Crashlytics user-identity custom keys, so no crash report, install-attribution or usage event is sent and no username or membership flag is attached to crash reports. Firebase push and install-ID are left intact. |
| **Remove ads** | Skillshare ships no ad SDK or ad placement; this additionally disables any ad-SDK auto-init provider and removes the advertising-ID / ad-services permissions so no advertising ID is exposed. |
| **Unlock premium (client-side)** | Forces the app's client-side entitlement flags (isMember → true, isLocked → false) so premium badges, paywall CTAs and locked-lesson chrome are gone and every lesson row is playable/downloadable in the UI. Honestly: the video stream itself is served by Skillshare's backend, so premium lessons may still fail to play — that is a server-side check. |

---

## Strava (com.strava)

**Supported versions:** `490.15` `486.11` `486.9`

| Patch | Details |
|---|---|
| **AMOLED dark theme** | Replaces standard dark mode with pure black backgrounds on OLED/AMOLED screens — saves battery and looks cleaner at night. The dark surface colors (#141413 / #21211f / #43423f) are remapped to a black ladder; light mode is untouched. |
| **Custom app name** | Renames the Strava app on your home screen (Settings &gt; Apps) to the value of the stravaAppName option. Leave the option empty to keep the original name.<br><sub>Options: Custom launcher name</sub> |
| **Extra settings screen** | Adds a dedicated 'Extra Settings' menu at the top of the app Settings to toggle patch features on or off — theme mode switching, patch toggles and patch info. Accent color is a build-time option.<br><sub>Options: Accent color, Export SuperUser debug console, Unlock share overlay designs</sub> |
| **Extract native libraries (emulator support)** | Flips android:extractNativeLibs to true so the ARM-only libraries are unpacked to disk. Required to run Strava on x86_64 emulators with ARM translation (otherwise it dies at startup with 'couldn't find DSO to load'). On real devices it only costs disk space. |
| **Remove telemetry** | Blocks hidden background tracking: strips Sentry, Embrace, Facebook and Snowplow analytics, disables Firebase analytics, empties the advertising ID and suppresses the local analytics-event cache — better privacy and less background data. Push notifications keep working; the first-party Strava network sender remains active. |
| **Remove upsells &amp; promos** | Hides subscription banners, upgrade pop-ups, promo cards and feed clutter. Covers Strava's server-driven modular promos (matched by shape so new server types stay covered), the subscription bottom-sheet upsells and the dedicated upsell screens (Year in Sport 2026, Best Efforts Data Peek, Device Connect). Runtime toggles in Extra Settings; the Settings Subscriptions section is stripped. |
| **Unlock Premium** | Unlocks paid Strava Subscriber features — training analysis, advanced stats and the subscriber surfaces — by spoofing the PAID subscription state with a far-future expiry. Also re-enables password login after OTP. |

---

## We Love Deals (com.thina.welovedeals)

**Supported versions:** `1.2.0`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Disables We Love Deals' PairIP / Play licence verification (including its custom-trial re-check) so the app runs after Morphe re-signs it. Launch gate only — the Flutter deals logic and any server-side checks are untouched. |
| **Remove ads** | We Love Deals ships no ad SDK, no ad placement and no advertising permission. This only disables any ad-SDK auto-init provider for future builds and removes the vestigial Play-licence permission. |
| **Unlock premium** | Forces User.has_active_subscription to true in the Dart AOT snapshot (both JSON parse sites), the flag every premium gate branches on, and NOPs the redeem paywall's own branch (tbnz on the gate bool at 0x58eea0) so the redeem flow always runs. Vendor-issued redemption codes and anything the backend re-validates stay server-gated. |

---

## Universal

| Patch | Details |
|---|---|
| **Disable PairIP license check** | Disables PairIP license verification, VM checks, and repeated background checks. |
| **Disable root checks (RootBeer)** | Forces the RootBeer library's detection methods to report a non-rooted device, for apps that use it to refuse to run. Only affects RootBeer; app-specific root checks are not covered. |
| **Fix Firebase after re-signing** | Fixes Firebase services (push notifications, Remote Config, Firebase Auth) that break after Morphe re-signs the app with a different certificate. Apply with Original app certificate patch — no other config needed. |
| **GmsCore support (MicroG)** | Routes Google Play Services calls through MicroG instead of real GPS. Works for: Google apps (YouTube, Maps, News, Photos) and third-party apps using classic Google Sign-In (Android 13 and below). Does not work for: Android 14+ Credential Manager sign-in (most modern third-party apps), Play Integrity / SafetyNet checks, or apps with custom auth. Requires MicroG RE installed. Apply with Original app certificate patch.<br><sub>Options: MicroG package name, Main activity class (optional), Custom package name (optional)</sub> |
| **Override certificate pinning** | Trusts user-installed certificate authorities and disables declarative pin-set enforcement, so a debugging proxy can intercept HTTPS traffic. Covers network-security-config pinning only; in-code pinning (e.g. OkHttp CertificatePinner) needs its own patch. Normal TLS validation is otherwise unchanged. |
| **Provide Original app certificate** | Automatically reads the signing certificate from the APK you are patching — no original app installed or file provided needed. Only fill the options below if you are patching an APK that was already re-signed (e.g. a previously patched build): in that case point to the original APK file, or enter the certificate manually.<br><sub>Options: Path to original APK (if uninstalled), Certificate SHA-1 (manual), Certificate SHA-256 (manual), +1 more</sub> |
| **Remove privacy-sensitive permissions** | Strips selected capability permissions (notifications, camera, microphone, media/storage, location, contacts, calendar, nearby devices, sensors, installed-apps visibility) from the app's manifest. Off by default — disabling a permission the app needs breaks the feature that uses it.<br><sub>Options: Notifications, Camera, Microphone, +7 more</sub> |
| **Spoof Widevine / DRM level** | Reports Widevine L1 (hardware DRM) to apps that check DRM level locally. Useful for apps that refuse to play HD/4K content on L3 devices or after re-signing. Does not bypass server-side DRM - Netflix, Disney+ and similar are not affected.<br><sub>Options: Widevine security level to report, HDCP level to report</sub> |
| **Spoof app signature** | Makes the app think its signing certificate is unchanged after Morphe re-signs it. Useful when an app crashes or shows a tamper warning because it checks its own certificate. Does not bypass Play Integrity / SafetyNet hardware attestation. Apply with Original app certificate patch.<br><sub>Options: Package name override (optional)</sub> |
| **Spoof install source** | Makes the app think it was installed from a specific store (default: Google Play). Useful when an app blocks features or shows errors because it detects it was not installed from the Play Store. Only affects what the app itself sees - does not change the real system install record.<br><sub>Options: Store to impersonate</sub> |
