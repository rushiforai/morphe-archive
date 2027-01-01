# Beyonder Morphe Patches

## About

Custom patches by beyonder for apps I like.

> [!IMPORTANT]
> **Root required: StrongLifts, MacroFactor, MacroFactor Workouts, Apneo.** These apps must be mounted over the genuine Play-signed install — a normal sideload will not work (StrongLifts is also shielded by Google Play PairIP; Apneo's Google Sign-In is bound to the original signing certificate).

### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=callMeBeyonder/morphe-patches

## Patches list

Patches are pinned to the versions shown below. A newer app version may not work until support is added — open an issue with the app version if a supported app has updated.

<!-- PATCHES_START -->
> **[v1.52.0](https://github.com/callMeBeyonder/morphe-patches/releases/tag/v1.52.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;70 patches total

**Apps at a glance:**

| App | Versions | Input | Root | Patches |
| --- | --- | :---: | :---: | :---: |
| [Alpha Progression](#app-alpha-progression) | 7.7.1 | APKM |  | 3 |
| [Apneo](#app-apneo) | 1.5.13827 | XAPK | 🔒 | 1 |
| [Boostcamp](#app-boostcamp) | 273<br>267 | XAPK |  | 1 |
| [C25K](#app-c25k) | 144.27 | APK |  | 1 |
| [Calisteniapp](#app-calisteniapp) | 26.11.0 | XAPK |  | 1 |
| [Calisthenics Lab](#app-calisthenics-lab) | 2026.11.9 | APK |  | 2 |
| [Carbon](#app-carbon) | 2.78.6162 | APKS |  | 1 |
| [Couch to 10K](#app-couch-to-10k) | 117.19 | APK |  | 1 |
| [CRICFy TV](#app-cricfy-tv) | 7.5 | APK |  | 5 |
| [Crossrope](#app-crossrope) | 9.3.9 | XAPK |  | 1 |
| [Day One](#app-day-one) | 2026.25 | XAPK |  | 1 |
| [Gravl](#app-gravl) | 1.55.6 | APKS |  | 1 |
| [Gym Day](#app-gym-day) | 1.62.0 | APK |  | 2 |
| [Half Marathon 13.1](#app-half-marathon-13-1) | 96.03 | APK |  | 1 |
| [Health Tick](#app-health-tick) | 5.7.4 | APKS |  | 1 |
| [HealthifyMe](#app-healthifyme) | v32.0 | XAPK |  | 5 |
| [Home workouts BeStronger](#app-home-workouts-bestronger) | 7.8.2 | APKS |  | 1 |
| [Hybrid Calisthenics](#app-hybrid-calisthenics) | 3.49.0 | APKS |  | 3 |
| [JuggernautAI](#app-juggernautai) | 3.1.0 | APKS |  | 2 |
| [Jump Rope Challenge](#app-jump-rope-challenge) | 1.8.1 | XAPK |  | 1 |
| [KBMH+ - Kettlebell Workouts](#app-kbmh-kettlebell-workouts) | 5.2.1 | XAPK |  | 2 |
| [Lyfta](#app-lyfta) | 1.628 | APKS | 🔒 | 2 |
| [MacroFactor](#app-macrofactor) | 5.8.16 | XAPK | 🔒 | 2 |
| [MacroFactor Workouts](#app-macrofactor-workouts) | 1.6.0 | XAPK | 🔒 | 2 |
| [Marathon 26.2](#app-marathon-26-2) | 2.61 | APK |  | 1 |
| [Mi Fitness](#app-mi-fitness) | 3.60.0i | APKS |  | 5 |
| [MovieBox TV](#app-moviebox-tv) | 1.2.3.1113.03 | APK |  | 5 |
| [Notify for Xiaomi](#app-notify-for-xiaomi) | 25.0.4 | APKS |  | 2 |
| [RP Diet](#app-rp-diet) | 1.58.10 | APKS |  | 1 |
| [RP Hypertrophy](#app-rp-hypertrophy) | 1.11.0<br>1.12.0 | XAPK |  | 1 |
| [Runna](#app-runna) | 8.61.0 | APKS |  | 1 |
| [Stamina Triathlon Training](#app-stamina-triathlon-training) | 1.24.2 | APKS |  | 2 |
| [StrongLifts](#app-stronglifts) | 4.4.2 | APKM | 🔒 | 2 |
| [The Movement Athlete](#app-the-movement-athlete) | 1.70.64 | APKS |  | 1 |
| [Tracked](#app-tracked) | 8.6.3 | APKS |  | 2 |
| [TrainHeroic](#app-trainheroic) | 9.9.0 | APKS |  | 2 |
| [Zombies, Run!](#app-zombies-run) | 12.5.4 | XAPK |  | 2 |

> **Input:** APK = single APK · APKM/XAPK/APKS = split containers — patch the whole container, not the base APK. **Root:** must be mounted over the Play-signed install.

<a id="app-alpha-progression"></a>
<details>
<summary>Alpha Progression&nbsp;&nbsp;•&nbsp;&nbsp;3 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKM</summary>
<br>

**Supported versions:**

| 7.7.1 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Bypass PairIP checks**<br>*(off by default)* | Disables PairIP's native VM, signature check and Play licence verdicts so a re-signed build does not open the Play Store listing or crash, restores the VM-relocated string literals captured from the genuine build, and restores the Capacitor local-notification receivers gutted by the VM bypass. |  |
| **Enable Live Activity plugin** | Registers the app's unregistered local Capacitor plugin (`AlphaLiveActivityPlugin`), so the persistent rest-timer / Live Update notification is posted during workouts. |  |
| **Unlock Pro** | Unlocks all Pro features by forcing the web app's own client-side subscription gate (`proVersion.isActive` and the `pro-version` body class) to active. RevenueCat, Play Billing and the account's real server-side entitlement are left untouched. |  |

</details>

<a id="app-apneo"></a>
<details>
<summary>Apneo&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;XAPK&nbsp;&nbsp;•&nbsp;&nbsp;🔒 root</summary>
<br>

**Supported versions:**

| 1.5.13827 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Apneo Pro (Root)** | Unlocks all Pro features by forcing the web app's profile funnel (`fromRemoteUserProfile`) to report `subscriptionState=Subscribed` and `lockState=Unlocked`, regardless of the server-computed entitlement. Also falls back to Firebase guest sign-in (anonymous, then a generated email/password account) when Google Sign-In fails (e.g. on re-signed builds whose SHA-1 is not registered in the developer's Firebase project). Server-side receipt validation is left untouched. Requires root: use a mount install so Google Sign-In still sees the original signing certificate (standalone re-signed builds fail its SHA-1 check, and this project's Anonymous/Email providers are disabled). |  |

</details>

<a id="app-boostcamp"></a>
<details>
<summary>Boostcamp&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| 273 | 267 |
| :---: | :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks the Pro surfaces that are computed on-device (Strength Score, per-muscle volume heatmap, auto-progression and the analytics screens) by reporting an active RevenueCat entitlement to the app's JavaScript layer. Server-delivered coach programs still require a real subscription. |  |

</details>

<a id="app-c25k"></a>
<details>
<summary>C25K&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APK</summary>
<br>

**Supported versions:**

| 144.27 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks the Zen Unlimited Pass features: removes ads and enables workout stats, workouts, music, height/weight and achievement stats. |  |

</details>

<a id="app-calisteniapp"></a>
<details>
<summary>Calisteniapp&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| 26.11.0 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Calisteniapp Pro** | Unlocks Calisteniapp Pro by redirecting the Pro flag of the Dart AOT snapshot (libapp.so) from the locked pool object to the unlocked one. arm64-v8a only; the stock snapshot words are verified before patching. |  |

</details>

<a id="app-calisthenics-lab"></a>
<details>
<summary>Calisthenics Lab&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APK</summary>
<br>

**Supported versions:**

| 2026.11.9 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable PairIP license check** | Disables the PairIP Play licence and installer check so a re-signed build launches instead of opening the Play Store listing or shutting itself down after 30 seconds. Required for every build of this app. |  |
| **Unlock Calisthenics Lab Pro** | Unlocks Calisthenics Lab Pro by injecting an active `Pro` RevenueCat entitlement into the `CustomerInfo` map the `purchases_flutter` bridge already serialises for every Dart-side call. The real customer info, RevenueCat's native paywall UI and the account's server-side entitlement are left untouched. Requires the PairIP patch to launch. |  |

</details>

<a id="app-carbon"></a>
<details>
<summary>Carbon&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 2.78.6162 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks Carbon Premium by forcing the app's `isSubscribed` reads to true, stubbing `hasActiveSubscription()` and the RevenueCat entitlement readers (`activeProductId()`, `activeProductPlanId()`, `subscriptionState()`) to a canned active yearly entitlement. Account data the server owns is not affected. |  |

</details>

<a id="app-couch-to-10k"></a>
<details>
<summary>Couch to 10K&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APK</summary>
<br>

**Supported versions:**

| 117.19 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks the Zen Unlimited Pass: every plan week, the Zen Powered Music Mixes, the member Fitness Plans page and the Settings Unsubscribe entry, and hides the drawer's buy-product item. Billing is untouched. |  |

</details>

<a id="app-cricfy-tv"></a>
<details>
<summary>CRICFy TV&nbsp;&nbsp;•&nbsp;&nbsp;5 patches&nbsp;&nbsp;•&nbsp;&nbsp;APK</summary>
<br>

**Supported versions:**

| 7.5 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Bypass integrity check**<br>*(off by default)* | Disables the native tamper check that makes a re-signed build fail to decrypt the server configuration on startup. |  |
| **Fix next/previous channel buttons** | Makes the player's on-screen next/previous buttons and the TV remote's channel up/down keys switch through every channel of the list in order, instead of cycling a shuffled subset or not switching at all. |  |
| **Remove ads** | Removes the sponsor ads (banner and gate screens) and the full-screen ads. The locked channel dialog is kept. |  |
| **Remove bandwidth sharing (CashRaven)** | Disables the CashRaven P2P bandwidth-sharing SDK: no opt-in, no consent dialog, no background sharing service, no restart on boot, and the sharing menu entry is hidden. |  |
| **Remove unnecessary permissions** | Removes the boot-persistence, advertising-ID, install-referrer and package-query permissions the patched build no longer needs. |  |

</details>

<a id="app-crossrope"></a>
<details>
<summary>Crossrope&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| 9.3.9 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Reports the account as premium by forcing the stored `is_premium` check to true and the `membership_tier` getter to the `Standard` tier, which unlocks the paid workout, class, program, benchmark and profile surfaces. Billing is untouched; media the server refuses to serve to free accounts may still fail to load. |  |

</details>

<a id="app-day-one"></a>
<details>
<summary>Day One&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| 2026.25 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Day One Premium** | Unlocks the client-side Day One Premium gates: sets the subscription tier to Gold, enables every feature entitlement with unlimited limits, turns on every remote feature flag (including AI/Labs flags and per-feature Superwall entitlements), and unlocks the pre-login tier. Day One's server-issued entitlement is unchanged, so features the server validates per account (AI summaries, daily chat, sync/backup) may still be refused for a free account. |  |

</details>

<a id="app-gravl"></a>
<details>
<summary>Gravl&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 1.55.6 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Gravl Pro** | Unlocks Gravl Pro (including the macros-pro entitlement) by forcing the RevenueCat entitlement checks, the paywall state flows and the cached paywall flag to true. |  |

</details>

<a id="app-gym-day"></a>
<details>
<summary>Gym Day&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APK</summary>
<br>

**Supported versions:**

| 1.62.0 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Force Premium Writes**<br>*(off by default)* | Stores true on every write of the PREMIUM_ENABLED preference, so RevenueCat entitlement callbacks and the purchase coroutine can never clear the local premium flag. |  |
| **Unlock Premium** | Unlocks the premium surfaces gated by the app's local PREMIUM_ENABLED flag: premium schedules and workouts, unlimited custom schedules/workouts, statistics ranges, notes, AI exercise tips, coach weeks, export, sign-in, photo upload and the plate calculator. |  |

</details>

<a id="app-half-marathon-13-1"></a>
<details>
<summary>Half Marathon 13.1&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APK</summary>
<br>

**Supported versions:**

| 96.03 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks the Zen Unlimited Pass: every plan week, the Zen Powered Music Mixes, the member Fitness Plans page and the Settings Unsubscribe entry, and hides the drawer's buy-product item. Billing is untouched. |  |

</details>

<a id="app-health-tick"></a>
<details>
<summary>Health Tick&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 5.7.4 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Health Tick Premium** | Unlocks Health Tick Premium by forcing the Dart AOT payment status (libapp.so) to onGoingPlan at every verified status write site. Also disables Shorebird OTA auto-updates in shorebird.yaml so an update cannot replace the patched snapshot. arm64-v8a only; build-id and stock words are verified before patching. |  |

</details>

<a id="app-healthifyme"></a>
<details>
<summary>HealthifyMe&nbsp;&nbsp;•&nbsp;&nbsp;5 patches&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| v32.0 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Bypass Root Detection** | Removes the root-detection block so the app can be used on rooted devices. |  |
| **Disable update nags** | Disables the hard force-update screen and the soft Play Core update prompt, so the app no longer blocks or asks for updates. Users may miss security updates. |  |
| **Remove analytics** | Stops Firebase Analytics and CleverTap event reporting, AppsFlyer attribution and property/UID collection, and Facebook automatic app events/advertiser-ID collection. CleverTap push/in-app initialisation is disabled by default (an option keeps CleverTap campaigns with events still off); first-party HME analytics is optionally blocked. Crash reporting and Branch deep links are kept. | • Keep CleverTap push/in-app campaigns<br>• Block first-party HME analytics |
| **Unlock Premium** | Unlocks premium and freemium features in the app, including the full macro and micronutrient breakdown, dashboard freemium card locks, locked-state CTAs (e.g. "Unlock Macros"), expired-trial tag chips, Insights upsell banners and "out of free Suggestions" cards, the SnapHome expired-trial banner, and the meal/calorie-budget editor and budget edit lock states, and the food-log "Unlock Suggestions" meal-suggestion lock. Server-delivered content such as diet plans, coaching, and AI features may still require a real subscription. |  |
| **Unlock premium workouts** | Unlocks the client-side premium workout locks: workout categories, workout sets, workout details, and the workout set detail response are always treated as unlocked, so lock badges and paywall overlays are removed. Media playback and workout content may still be gated by the server. |  |

</details>

<a id="app-home-workouts-bestronger"></a>
<details>
<summary>Home workouts BeStronger&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 7.8.2 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock BeStronger Pro** | Unlocks BeStronger Pro by appending a synthetic Play Billing purchase for the annual Pro product to the purchase list react-native-iap hands to JavaScript, and by keeping the billing callback from failing the flow on a re-signed build. |  |

</details>

<a id="app-hybrid-calisthenics"></a>
<details>
<summary>Hybrid Calisthenics&nbsp;&nbsp;•&nbsp;&nbsp;3 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 3.49.0 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable Expo OTA updates** | Stops expo-updates from downloading a production JavaScript bundle over the embedded one. Required by the premium bundle patch so a later Expo update cannot replace the patched JavaScript. |  |
| **Show Premium in RevenueCat** | Injects an active `Premium` entitlement into the RevenueCat `CustomerInfo` map handed to JavaScript, so the Subscription screen and sale/upsell checks match the main Premium unlock. Server-side account state and the real RevenueCat backend are untouched. |  |
| **Unlock Hybrid Calisthenics Premium** | Unlocks Hybrid Calisthenics Premium by rewriting every verified `isPremium` property read (and the `hasEbook` read) in the Hermes bytecode bundle to constant true and refreshing the bundle's SHA-1 trailer. The stock bundle is verified before patching. Expo OTA updates are disabled so a downloaded bundle cannot overwrite the patched one. Server-side account state and purchases are not affected. |  |

</details>

<a id="app-juggernautai"></a>
<details>
<summary>JuggernautAI&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 3.1.0 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable Expo OTA updates** | Stops the app from downloading a production JavaScript bundle over the embedded one. Required by bundle patches so a later Expo update cannot replace the patched JavaScript. |  |
| **Unlock Premium** | Unlocks all premium programs by initialising the app's own `SUBSCRIPTION_ENABLED` config flag to false at module init. That is the flag the paywall, the Subscription screen guard, the IAPHUB sync and the walkthrough check all read, so the app runs in its "subscriptions not live" mode: no paywall, premium programs selectable. Expo OTA updates are disabled so a downloaded JS bundle cannot overwrite the patched one. Store and server-side data are not affected. |  |

</details>

<a id="app-jump-rope-challenge"></a>
<details>
<summary>Jump Rope Challenge&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| 1.8.1 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks all premium content by forcing every premium gate ("true"===this.state.premium) and every premium flag seed to true in the web bundle. |  |

</details>

<a id="app-kbmh-kettlebell-workouts"></a>
<details>
<summary>KBMH+ - Kettlebell Workouts&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| 5.2.1 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable PairIP license check** | Disables the PairIP Play licence and installer check so a re-signed build launches instead of opening the Play Store listing or shutting itself down after 30 seconds. Required for every build of this app. |  |
| **Unlock Premium** | Unlocks KBMH+ premium features that are gated on RevenueCat entitlements by injecting active entitlement entries into the `EntitlementInfos` and `CustomerInfo` maps the `purchases_flutter` bridge serialises for Dart, and by appending synthetic product ids to `activeSubscriptions`. The account's real server-side entitlement is left untouched. Requires the PairIP patch to launch. |  |

</details>

<a id="app-lyfta"></a>
<details>
<summary>Lyfta&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKS&nbsp;&nbsp;•&nbsp;&nbsp;🔒 root</summary>
<br>

**Supported versions:**

| 1.628 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium (Root)** | Unlocks all premium features by forcing the local subscription access state to "premium". Requires root and mount: the patched build must be mounted over the genuine Play-signed install; a re-signed sideload is not supported because Lyfta 1.628 is protected by PairIP Variant C. |  |
| **Unlock Premium (Sideload)** | Unlocks all premium features on a normal re-signed sideload (no root) by disabling PairIP, restoring the 1,339 VM-relocated strings and the 20 virtualized method stubs from the captured 1.628 build, and forcing the local subscription access state to "premium". Not for root + mount installs. |  |

</details>

<a id="app-macrofactor"></a>
<details>
<summary>MacroFactor&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;XAPK&nbsp;&nbsp;•&nbsp;&nbsp;🔒 root</summary>
<br>

**Supported versions:**

| 5.8.16 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Stub App Check tokens**<br>*(off by default)* | Makes Firebase App Check's Play Integrity token fetch succeed with a throwaway token, so the app no longer reports "Device integrity can't be verified". The server still rejects the token, so AI features keep failing there. Client-side check only. |  |
| **Unlock Premium (Root)** | Unlocks all premium features. Requires root: the patched build must be mounted over the genuine Play-signed install - a re-signed sideload will not work. |  |

</details>

<a id="app-macrofactor-workouts"></a>
<details>
<summary>MacroFactor Workouts&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;XAPK&nbsp;&nbsp;•&nbsp;&nbsp;🔒 root</summary>
<br>

**Supported versions:**

| 1.6.0 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Stub App Check tokens**<br>*(off by default)* | Makes Firebase App Check's Play Integrity token fetch succeed with a throwaway token, so the app no longer reports "Device integrity can't be verified". The server still rejects the token, so AI features keep failing there. Client-side check only. |  |
| **Unlock Premium (Root)** | Unlocks all premium features. Requires root: the patched build must be mounted over the genuine Play-signed install - a re-signed sideload will not work. |  |

</details>

<a id="app-marathon-26-2"></a>
<details>
<summary>Marathon 26.2&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APK</summary>
<br>

**Supported versions:**

| 2.61 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks the Zen Unlimited Pass: every plan week, the Zen Powered Music Mixes, the member Fitness Plans page and the Settings Unsubscribe entry, and hides the drawer's buy-product item. Billing is untouched. |  |

</details>

<a id="app-mi-fitness"></a>
<details>
<summary>Mi Fitness&nbsp;&nbsp;•&nbsp;&nbsp;5 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 3.60.0i |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable Crashlytics** | Adds firebase_crashlytics_collection_enabled=false to the manifest so Crashlytics does not collect crash reports even when Firebase is initialized for push messaging. The keepCrashlytics option (default off) skips the manifest edit so stock Crashlytics collection stays enabled. For standard non-root re-signed installs only (unavailable on root mount installs); signature-gated Xiaomi account and system services remain unavailable. | • Keep Firebase Crashlytics |
| **Fix device connection (local core)** | Forces the app's bundled local wear-core instead of the remote com.xiaomi.mi_connect_service system service, which rejects the re-signed build's signature and leaves the Device tab Connect button a silent no-op. For standard non-root re-signed installs only (unavailable on root mount installs); signature-gated Xiaomi account and system services remain unavailable. |  |
| **Remove analytics and telemetry** | Stops the app's Firebase Analytics event and user-property reporting, disables the Xiaomi OneTrack SDK and DFX log upload pipeline, skips the MiWearTrack wrapper init (local hardening), and skips Sentry initialization. Firebase is still initialized for FCM push; Crashlytics is handled by the separate Disable Crashlytics patch. Options keepFirebaseAnalytics, keepOneTrack and keepSentry independently skip each group to keep the stock behavior (all off by default). For standard non-root re-signed installs only (unavailable on root mount installs); signature-gated Xiaomi account and system services remain unavailable. | • Keep Firebase Analytics<br>• Keep Xiaomi OneTrack and DFX telemetry<br>• Keep Sentry crash reporting |
| **Unlock membership (client-side)** | Forces the client-side membership entitlement checks (VipInfo.getActive() to true and MembershipHelperImpl.getVipInfo to a synthetic active VipInfo) so local VIP gates treat the account as an active member. Client-side gate bypass only: server-side memberships, paid watch faces, VIP courses and ECG/AI entitlements are not unlocked. For standard non-root re-signed installs only (unavailable on root mount installs); signature-gated Xiaomi account and system services remain unavailable. |  |
| **Use app-local Xiaomi account (non-root login)** | Switches the app from the system Xiaomi account service to its bundled app-local Xiaomi account stack and login UI (Xiaomi ID/password, phone/OTP, SNS over HTTPS), because standard non-root re-signed builds are refused a system service token (ERROR_APP_PERMISSION_FORBIDDEN). Verified on device (3.60.0i) to restore the login token, profile nickname/avatar and cloud sync; requires signing in again once after patching. Local band sync and health data keep working. For standard non-root re-signed installs only (unavailable on root mount installs). |  |

</details>

<a id="app-moviebox-tv"></a>
<details>
<summary>MovieBox TV&nbsp;&nbsp;•&nbsp;&nbsp;5 patches&nbsp;&nbsp;•&nbsp;&nbsp;APK</summary>
<br>

**Supported versions:**

| 1.2.3.1113.03 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Custom seek step** | Lets you choose how far the player skips when seeking, from the player settings. | • Default seek step (seconds) |
| **Disable forced update** | Hides the blocking update dialog and the update prompt. |  |
| **Prefer highest resolution** | Starts videos at the highest available quality instead of 480p. |  |
| **Serve requested resolution** | Makes quality selection work: 480p, 720p, 1080p and 4K actually switch to that resolution. |  |
| **Unlock VIP** | Unlocks VIP-only content and removes region restrictions. |  |

</details>

<a id="app-notify-for-xiaomi"></a>
<details>
<summary>Notify for Xiaomi&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 25.0.4 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable ads** | Disables banner and interstitial ads. Banners are never created or loaded, interstitials are never shown (the post-ad action still runs), and the pre-ad confirmation dialog is suppressed. The rewarded ad that grants AI credits is left untouched because it is server-verified. |  |
| **Unlock premium** | Unlocks PRO/EXT features by returning licensed states from the app's license-module entry points (EXT and PRO modules return their valid state bytes; blocked-only modules return a sentinel that never matches the blocked state). This bypasses the modules' signing-certificate checks, which would otherwise lock every gate on a re-signed build. Play Billing purchases are not forged: billing and server-side entitlements (e.g. watchface upload) remain subject to the vendor server. |  |

</details>

<a id="app-rp-diet"></a>
<details>
<summary>RP Diet&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 1.58.10 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks RP Diet premium access by rewriting the client-side subscription gates in the Hermes bytecode bundle: the onboarding `showSubscribeModal` check that routes to the Subscribe screen, the `validateSubscription` thunk that throws `SubExpiredError` for accounts without a diet subscription, and the periodic `PurchaseManager.check` validator. The stock bundle is verified before patching and the bundle's SHA-1 trailer is refreshed. Server-side account data and Google Play Billing are not affected. |  |

</details>

<a id="app-rp-hypertrophy"></a>
<details>
<summary>RP Hypertrophy&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| 1.11.0 | 1.12.0 |
| :---: | :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks the premium training features by answering the web app's subscription request with an active `training` subscription, and disables the PairIP license check so the re-signed build does not open its paywall. Account data that the server owns is not affected. |  |

</details>

<a id="app-runna"></a>
<details>
<summary>Runna&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 8.61.0 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Reports an active `premium` entitlement to Runna's JavaScript layer, clears the backend's client-side plan lock flags and subscription status, unlocking premium screens, all plan weeks and the plan footer without a Play purchase. |  |

</details>

<a id="app-stamina-triathlon-training"></a>
<details>
<summary>Stamina Triathlon Training&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 1.24.2 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable PairIP license check** | Neutralises PairIP's Play licence verification, so a re-signed build does not open the Play Store listing, show a licence error, or shut down on launch. |  |
| **Unlock Stamina Pro** | Unlocks Stamina Pro by injecting an active `pro` RevenueCat entitlement into the `CustomerInfo` map the React Native bridge already builds, and by no-opping the purchase sync that can fail on a re-signed build. RevenueCat's native paywall UI and the account's real server-side entitlement are left untouched. |  |

</details>

<a id="app-stronglifts"></a>
<details>
<summary>StrongLifts&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKM&nbsp;&nbsp;•&nbsp;&nbsp;🔒 root</summary>
<br>

**Supported versions:**

| 4.4.2 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Pro (Root)** | Unlocks all Pro and PowerPack features by forcing the StrongLifts 4.4.2 PurchaseStatus entitlement to active Pro with the PowerPack past purchase. Requires root and mount: the patched build must be mounted over the genuine Play-signed install; a re-signed sideload is not supported. |  |
| **Unlock Pro (Sideload)** | Unlocks all Pro and PowerPack features by forcing the StrongLifts 4.4.2 PurchaseStatus entitlement to active Pro with the PowerPack past purchase. For a normal re-signed sideload install (no root): disables PairIP and restores its relocated string literals and virtualized lifecycle methods from a capture of the genuine build. Not for root + mount installs. |  |

</details>

<a id="app-the-movement-athlete"></a>
<details>
<summary>The Movement Athlete&nbsp;&nbsp;•&nbsp;&nbsp;1 patch&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 1.70.64 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Unlock Premium** | Unlocks premium features by forcing every `isPremiumUser` / `isPremiumFromProfile` check in the Hermes bundle to return true. Content generated server-side for premium accounts is not affected. |  |

</details>

<a id="app-tracked"></a>
<details>
<summary>Tracked&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 8.6.3 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable PairIP license check** | Disables the PairIP Play licence check so a re-signed build launches instead of opening the Play Store listing or shutting itself down. Required for every re-signed build of this app. |  |
| **Unlock Premium** | Unlocks Tracked Pro by reporting an active `Pro` RevenueCat entitlement to the app's JavaScript layer, unlocking the paid UI and client-side pro feature gates. Limitation: the account's real server-side entitlement, Play Billing, RevenueCat's native paywall and server-validated features (such as AI features and meal-photo results) remain unchanged and may still require a paid subscription. Requires the PairIP patch to launch. |  |

</details>

<a id="app-trainheroic"></a>
<details>
<summary>TrainHeroic&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;APKS</summary>
<br>

**Supported versions:**

| 9.9.0 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Disable CodePush OTA updates** | Stops the Revopush CodePush client from downloading or activating an OTA JavaScript bundle, and pins the React host to the embedded assets/index.android.bundle. Required by bundle patches so an OTA update cannot replace the patched JavaScript. |  |
| **Unlock Athlete Pro** | Unlocks the client-side Athlete Pro features by forcing the app's `hasAthleteProAccess` selector in the Hermes bytecode bundle to true. Paid coach programs are server-licensed and remain locked. CodePush OTA updates are disabled so a downloaded bundle cannot replace the patched one. |  |

</details>

<a id="app-zombies-run"></a>
<details>
<summary>Zombies, Run!&nbsp;&nbsp;•&nbsp;&nbsp;2 patches&nbsp;&nbsp;•&nbsp;&nbsp;XAPK</summary>
<br>

**Supported versions:**

| 12.5.4 |
| :---: |

| Patch | Description | Options |
|----------|----------------|-----------|
| **Remove pre-roll adverts** | Stops the first-party pre-roll audio advert from being attached to the next runnable episode, so runs start without the promo clip. Post-run advert cards and the in-app promotional banners are not touched. Unlocking the membership already suppresses pre-rolls for members; this patch also works on its own. |  |
| **Unlock Membership** | Reports the top Zombies, Run! membership tier (Vip) and the top Marvel Move tier (Founder) to every tier check in the app, and grants the memberships content check unconditionally. Episodes, virtual races, supply-drop rarity, the upsell state and the pre-roll advert gate then behave as for a full member. The Play purchase flow is left untouched (purchases and restore still fail on a re-signed build) and the server keeps its own entitlement data. |  |

</details>

<!-- PATCHES_END -->

### Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## License

Beyonder Morphe Patches are licensed under the [GNU General Public License v3.0](LICENSE)
