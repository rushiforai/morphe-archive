<div align="center"> 

# 🧩 Morphe Patches for Polish Apps

[Morphe](https://morphe.software) patches for Android apps popular in Poland.

[![Release](https://img.shields.io/github/v/release/RikoDEV/morphed-pl?style=flat-square)](https://github.com/RikoDEV/morphed-pl/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/RikoDEV/morphed-pl/release.yml?branch=main&style=flat-square)](https://github.com/RikoDEV/morphed-pl/actions)
[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue?style=flat-square)](LICENSE)

**[➕ Add to Morphe](https://morphe.software/add-source?github=RikoDEV/morphed-pl)** · [Releases](https://github.com/RikoDEV/morphed-pl/releases) · [Issues](https://github.com/RikoDEV/morphed-pl/issues)

</div>

> [!WARNING]
> - **No affiliation.** This is an independent community project. It is not affiliated with, endorsed by any app developer, or the Morphe project.
> - **Trademarks.** Yanosik, Orange, InPost, Żabka, Lidl, OLX, Open FM, WP Poczta, Onet, GG, Blix, POLOmarket, Android Auto and all other product names, logos and brands belong to their respective owners. They are used here only to say which apps the patches work with.
> - **No app files.** This repository contains only patch code. It **does not** host or distribute any original or modified APKs. You need to get the app yourself from an official source.
> - **Your responsibility.** Modifying an app may break its terms of service, and some patches, change how paid features are offered. You are responsible for making sure your use follows the app's terms. If you find the app useful, consider supporting its developer.
> - **Road safety.** Patched apps may behave differently from the original, including alerts and Android Auto behaviour. Don't rely on them alone, follow traffic rules, and don't handle your phone while driving.
> - **No warranty.** The patches are provided "as is", without any warranty, as described in sections 15 and 16 of the GPLv3. The authors are not liable for any damage, data loss, account bans or other consequences of using them.

## 🚀 Quick start

1. Install [Morphe](https://morphe.software).
2. Open **[this link](https://morphe.software/add-source?github=RikoDEV/morphed-pl)** to add the patch source.
3. Pick the app, select the patches you want and patch it.

## 💊 Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.10.1](https://github.com/RikoDEV/morphed-pl/releases/tag/v1.10.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;86 patches total
<details open>
<summary>📦 Moja Biedronka&nbsp;&nbsp;•&nbsp;&nbsp;11 patches</summary>
<br>

**🎯 Supported versions:**

| 2.27.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Auto Shakeomat](#auto-shakeomat) | Plays the Shakeomat as soon as its screen opens, so there is no need to shake the phone or tap the button. |  |
| [Block telemetry](#block-telemetry) | Blocks Firebase Analytics, Crashlytics and Performance, Sentry, the app's own analytics event dispatcher and removes the advertising ID permissions. Push notifications are left on. |  |
| [Hide Wrapped](#hide-wrapped) | Removes the yearly Wrapped summary card from the home screen. |  |
| [Hide extra carousels](#hide-extra-carousels) | Removes the product and offer carousels from the home screen, except the first one, which holds the Shakeomat. The coupons and offers screens are unchanged. |  |
| [Hide leaflets](#hide-leaflets) | Removes the leaflets (gazetki) carousel from the home screen. |  |
| [Hide loyalty card](#hide-loyalty-card) | Removes the loyalty (Moja Biedronka card and points) section from the home screen. |  |
| [Hide promo banners](#hide-promo-banners) | Removes the promo banners (BH banner) from the home screen. |  |
| [Hide sponsored ads](#hide-sponsored-ads) | Removes the sponsored ad slot from the home screen. Its ad request and impression tracking are never made. |  |
| [Hide store header](#hide-store-header) | Removes the store section (your store, opening hours) from the home screen. |  |
| [Hide stories](#hide-stories) | Removes the stories row from the home screen. |  |
| [Hide what's new](#hide-what-s-new) | Removes the What's new section from the home screen. |  |

</details>

<details open>
<summary>📦 Lidl Plus&nbsp;&nbsp;•&nbsp;&nbsp;18 patches</summary>
<br>

**🎯 Supported versions:**

| 17.13.6 | 17.14.6 | 17.14.7 | 17.14.21 | 17.14.23 | 17.14.24 | 17.14.25 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Auto claim coupons](#auto-claim-coupons) | Activates every coupon that needs no article choice as soon as the coupon list loads. Each activation is the app's own "Activate" action, and refusals stay silent. |  |
| [Block telemetry](#block-telemetry) | Blocks Firebase Analytics, Crashlytics and Performance, AppsFlyer, Adjust, Marketing Cloud analytics, the app's own event tracker (including the one used by the React Native screens) and the digital leaflet activity reports. |  |
| [Custom Google Maps key](#custom-google-maps-key) | Replaces the app's Google Maps API key. The original key is locked to the developer's signing certificate, so maps stay grey in a re-signed app. Use a key you own that allows the app's package name and the SHA-1 of the key the patched app is signed with. | • Google Maps API key |
| [Dark mode](#dark-mode) | Makes Lidl Plus follow the system dark theme. Android's Force Dark darkens the window, native and React Native screens, and the Compose screens are recoloured through their paints. The loyalty card and code screens stay light so their QR codes keep scanning, and the launch screen turns dark. |  |
| [Enable deposits screen](#enable-deposits-screen) | Forces the deposits feature flag on, so the "My deposits" button opens the bottle deposit screen even when Firebase Remote Config is unavailable in a re-signed build. |  |
| [Hide home shortcuts](#hide-home-shortcuts) | Removes the round shortcut bubbles at the top of the home screen (WorldOfNeeds), the product catalog categories (productCatalog) and the small blue business model chips under the store header (businessModels). |  |
| [Hide info cards](#hide-info-cards) | Removes the dismissible info cards (tipcards) from the home screen, such as the verify data, notifications and location prompts. |  |
| [Hide leaflets](#hide-leaflets) | Removes the leaflet (brochures and digital leaflet) carousels from the home screen. |  |
| [Hide offers and promotions](#hide-offers-and-promotions) | Removes the offers and promotions carousels from the home screen. The Coupons tab is unchanged. |  |
| [Hide online shop cards](#hide-online-shop-cards) | Removes every online shop card from the home screen: the shop teaser, search, campaign and Deal of the Day variants (onlineshop1cx*). |  |
| [Hide online shop tab](#hide-online-shop-tab) | Removes the link to the online shop from the bottom navigation bar. |  |
| [Hide product carousels](#hide-product-carousels) | Removes the featured products, recommended products and product catalog starting page modules from the home screen. |  |
| [Hide product of the day](#hide-product-of-the-day) | Removes the online shop Deal of the Day card from the home screen. |  |
| [Hide promo banners and messages](#hide-promo-banners-and-messages) | Removes Lidl's promo banners, video banners and the home message from the home screen. |  |
| [Hide recipes and inspirations](#hide-recipes-and-inspirations) | Removes the recipes carousel and the product showcase (inspiration) carousels from the home screen. |  |
| [Hide sponsored ads](#hide-sponsored-ads) | Removes the sponsored brand deal slots (brandDeals_slot_a and brandDeals_slot_b) from the home screen. Their ad requests and view tracking are never made. |  |
| [Hide store header](#hide-store-header) | Removes the usual store header (store name, opening hours and store picker) from the home screen. |  |
| [Spoof signing certificate](#spoof-signing-certificate) | Reports Lidl's original signing certificate to Firebase, so features set up by remote configuration (such as the bottle deposit screen) work after the app is re-signed by patching. |  |

</details>

<details open>
<summary>📦 Yanosik&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**🎯 Supported versions:**

| 26.8.1 | 26.9.0 | 26.10.0 | 26.11.0 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block Yanosik telemetry](#block-yanosik-telemetry) | Blocks analytics, crash reporting, usage statistics, the notiOne SDK and Wi-Fi/cell tower data collection. Location reporting for POI alerts and traffic keeps working. |  |
| [Bypass Android Auto certificate checks](#bypass-android-auto-certificate-checks) | Bypasses the Car App Library host certificate validation so Yanosik works on Android Auto. |  |
| [Home screen dark mode](#home-screen-dark-mode) | Makes the home screen, user profile settings and achievements follow the system light or dark theme. |  |
| [Remove Yanosik ads](#remove-yanosik-ads) | Removes banner ads, splash/start adverts, voice adverts, sponsored map and route POIs and "Enable PRO" upsells, and selects the ad-free map style. |  |
| [Remove Yanosik radio](#remove-yanosik-radio) | Removes the built-in Radio Yanosik from the main screen and the map button, and stops its player, so the app no longer takes over the media controls (the player stays on 26.8.1 and 26.9.0). |  |
| [Remove map settings button](#remove-map-settings-button) | Removes the settings cog button from the map. |  |
| [Tiny map shelf](#tiny-map-shelf) | Leaves only a floating search box at the bottom of the map. |  |
| [Unlock Yanosik PRO](#unlock-yanosik-pro) | Reports an active premium entitlement and unlocks the PRO-only settings (view after launch, floating icon). |  |

</details>

<details open>
<summary>📦 eduVULCAN&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 26.08.00 (G) | 26.09.00 (G) | 26.09.01 (G) | 26.09.02 (G) |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block eduVULCAN telemetry](#block-eduvulcan-telemetry) | Blocks Firebase Analytics, Crashlytics, Performance and Sessions, plus the built-in Mnemos usage tracker. Push notifications and Firebase Remote Config keep working. |  |
| [Unlock premium](#unlock-premium) | Reports an active Premium capability on every student account and removes the premium lock overlays. Billing and the store stay available. |  |

</details>

<details open>
<summary>📦 Blix&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 5.63.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks proxi.cloud location tracking, Kochava, CleverTap, TikTok, Facebook, Firebase Analytics, Crashlytics, Performance and Sessions, the tracking pixels in leaflets and the ad blocker check, and removes the advertising ID permissions. Marketing messages sent through CleverTap stop as well. |  |
| [Remove ads](#remove-ads) | Removes the ad pages inserted into leaflets, the banners on the home screen, the sponsored search suggestions and products, and the Google and Blix banner ads. |  |

</details>

<details open>
<summary>📦 GG&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 4.39.18.20779 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks Firebase Analytics, Crashlytics, Sessions and the ML Kit usage logs, stops the reports about delivered push notifications (network type, charging state, GG number) and removes the advertising ID permissions. Push notifications are left on. |  |
| [Remove ads](#remove-ads) | Removes the banners in the contact list, chats and Lucky Pick (Szczęśliwy traf), the full screen ads and the ads in the people directory, and stops the Google and Meta ad SDKs from starting with the app. The optional button that resets the message limit after watching an ad keeps working. |  |

</details>

<details open>
<summary>📦 InPost Mobile&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**🎯 Supported versions:**

| 4.23.1 | 4.24.0 | 4.25.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks app analytics, Firebase Analytics, Crashlytics and Performance, Microsoft Clarity session recording, Adjust, Facebook app events and Synerise event tracking. |  |
| [Custom Google Maps key](#custom-google-maps-key) | Replaces the app's Google Maps API key. The original key is locked to the developer's signing certificate, so maps stay grey in a re-signed app. Use a key you own that allows the app's package name and the SHA-1 of the key the patched app is signed with. | • Google Maps API key |
| [Default to parcel tracking](#default-to-parcel-tracking) | Opens the parcel tracking tab instead of the home tab on startup. |  |
| [Hide Von Halsky](#hide-von-halsky) | Removes Von Halsky shopping: the Kupuj tab, the home search box, and the banners and promotions in parcel lists, details, the cart and the More menu. |  |
| [Hide promotional banners](#hide-promotional-banners) | Removes the promotional banner carousel from the home screen, blocks Synerise full-screen in-app ads, and suppresses the animated splash video. |  |

</details>

<details open>
<summary>📦 Meteo ICM&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 4.2.8 | 4.2.10 | 4.2.13 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Turns off Firebase Analytics, Crashlytics, Performance, In-App Messaging and Sessions, removes the advertising ID permissions and the Google datatransport upload backend. Push notifications (FCM), RevenueCat and the weather API keep working. |  |
| [Bypass license check](#bypass-license-check) | Removes the Google Play license check that shows "Get this app from Google Play" and closes the app when it was not installed from the Play Store. |  |
| [Remove ads](#remove-ads) | Removes the banner ads (WP ads / Google Ad Manager) and the interstitial ads, and stops the ad SDK from starting at launch. |  |
| [Unlock premium](#unlock-premium) | Injects an active premium entitlement into the RevenueCat response so the app reports premium tier without a subscription. Weather model UM 120h and ad-free mode become available. |  |

</details>

<details open>
<summary>📦 OLX&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 5.188.3 | 5.189.0 | 5.190.0 | 5.191.4 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks the Ninja/Hydra event tracker and everything it forwards to (Braze, Firebase, Adjust, Facebook), Braze, New Relic, Gemius audience measurement, ACRA crash reports, Adjust, Firebase Analytics, Crashlytics and Performance. |  |
| [Hide ads](#hide-ads) | Removes the advertising banners from the home feed, search results, ad pages and job offers, and blocks interstitial ads, in the native and the Flutter screens. |  |

</details>

<details open>
<summary>📦 Onet&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 4.1.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks Ring Publishing (Onet) tracking, Branch attribution, Sentry crash reporting, Bugsee screen recording and Firebase Analytics, and removes the advertising ID permissions. Push notifications are left on. |  |
| [Remove ads](#remove-ads) | Removes the ads in the mail list and messages, and tells the article pages that the reader has no ads. Paid articles stay paid. |  |
| [Skip subscription screen](#skip-subscription-screen) | Opens the app without the subscription offer that newer accounts cannot close, as older accounts do. The account is not marked as subscribed, so paid content stays paid. |  |

</details>

<details open>
<summary>📦 Open FM&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 4.5.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks Singular attribution and analytics, Sentry crash reporting, Firebase Analytics, and the web app's trackers (WP statistics, Google Tag Manager and Analytics, Facebook, Gemius, Mux and Sentry), and removes the advertising ID permissions. Push notifications keep working. |  |
| [Remove TV](#remove-tv) | Removes the TV channels: the home page carousel, the TV button in the header, the menu and footer links and the Pilot WP promos. A link to the TV page opens the home page. |  |
| [Remove ads](#remove-ads) | Removes the banner ads of the open.fm web app, the audio and video ads of its player and the Premium upsell banner, blocks header bidding and ad servers, and disconnects the Google Mobile Ads SDK from the WebView. Ads that a radio station puts into its own stream stay. |  |

</details>

<details open>
<summary>📦 Mój Orange&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 5.153.0.87591 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks Firebase Analytics and Crashlytics, Quantum Metric session replay, AppsFlyer, Synerise event tracking and sponsored offer reporting. |  |
| [Hide notification prompt](#hide-notification-prompt) | Stops the popup asking to turn on notifications. |  |
| [Hide offer carousels](#hide-offer-carousels) | Removes the offer carousels from the home screen. |  |
| [Hide stories](#hide-stories) | Removes the Instagram-style stories row at the top of the home screen. |  |

</details>

<details open>
<summary>📦 WP Poczta&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 6.1.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks WP statistics, the reports of opened and closed messages, the statistics identifier cookie, location statistics, the ad SDK's analytics, Survicate surveys, Firebase Analytics, Crashlytics and Performance, and removes the advertising ID permissions. Push notifications are left on. |  |
| [Bypass license check](#bypass-license-check) | Removes the Google Play license check that shows "Get this app from Google Play" and closes the app when it was not installed from the Play Store. |  |
| [Hide premium promotions](#hide-premium-promotions) | Hides the banner and the panel in the message list that advertise the paid premium mailbox. Premium can still be bought in the app. |  |
| [Remove ads](#remove-ads) | Removes the banner ads and sponsored links from the message list, removes the Pakiety (paid packages) tab from the bottom bar and stops the WP and Google ad SDKs from starting. |  |

</details>

<details open>
<summary>📦 POLOmarket&nbsp;&nbsp;•&nbsp;&nbsp;10 patches</summary>
<br>

**🎯 Supported versions:**

| 2.3.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks AppsFlyer, Firebase Analytics, Sentry and the usage events sent to User.com and Redlink, and removes the advertising ID permissions. Push notifications keep working. |  |
| [Hide FriKasy](#hide-frikasy) | Removes the FriKasy, FriKasowa oferta dnia and other loyalty campaign sections from the home screen. |  |
| [Hide leaflets](#hide-leaflets) | Removes the leaflet carousel from the home screen. The leaflets tab stays. |  |
| [Hide online shop tab](#hide-online-shop-tab) | Removes the online shop (E-zakupy) from the bottom navigation bar. |  |
| [Hide popups](#hide-popups) | Stops the popups that the server shows at startup, on chosen screens and after chosen actions. |  |
| [Hide product carousels](#hide-product-carousels) | Removes the product carousels (weekly hits, offers with the app or POLOkarta) from the home screen. |  |
| [Hide promo banners](#hide-promo-banners) | Removes the promotional and partner offer banners from the home screen. |  |
| [Hide recipes](#hide-recipes) | Removes the recipe sections from the home screen. They stay in the menu under "Na szlaku smaku". |  |
| [Hide store brands](#hide-store-brands) | Removes the store brands carousel from the home screen. |  |
| [Skip offer of the day animation](#skip-offer-of-the-day-animation) | Reveals the FriKasowa oferta dnia at once, without the video and shaking the phone. |  |

</details>

<details open>
<summary>📦 Żappka&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**🎯 Supported versions:**

| 4.50.0 | 4.51.2 | 4.52.1 | 4.53.2 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Block telemetry](#block-telemetry) | Blocks the Żabka CDP event pipeline (device, root, network and carrier data attached to every event), Sentry, AppsFlyer, Synerise event tracking, Firebase Analytics, Facebook app events and Google datatransport uploads. |  |
| [Custom Google Maps key](#custom-google-maps-key) | Replaces the app's Google Maps API key. The original key is locked to the developer's signing certificate, so maps stay grey in a re-signed app. Use a key you own that allows the app's package name and the SHA-1 of the key the patched app is signed with. | • Google Maps API key |
| [Hide home carousels and stories](#hide-home-carousels-and-stories) | Removes the hero banner carousel and its fallback photo at the top of the home feed, the autoplay/swipe banner carousels and the Instagram-style stories rows. Other home sections stay. |  |
| [Hide home shortcuts](#hide-home-shortcuts) | Removes chosen tiles from the home shortcut grid (Strefa kuponów, Menu Żabki, ...). Pick the tiles to hide in the patch options; by default only the "Strefa Gier Triki" tile. | • Hide "Strefa Gier Triki"<br>• Hide "Strefa kuponów"<br>• Hide "Wszystko za żappsy"<br>• Hide "Menu Żabki"<br>• Hide "Oferta Żabki"<br>• Hide "Strefa Partnerów"<br>• Hide "Alcostore w Żabce Jush!"<br>• Hide "Taxi"<br>• Hide "Paczki w Żabce"<br>• Hide "Zakupy z dostawą"<br>• Hide "Pakiety"<br>• Hide "Nano 24/7"<br>• Hide "Automaty vendingowe"<br>• Other tiles to hide |
| [Hide Żabka screen banner carousels](#hide-abka-screen-banner-carousels) | Removes the large swipeable banner carousels (with pager dots, e.g. "Sprawdź to!") from the Żabka tab screens (Strefa Żabki, Menu Żabki). Other sections stay. |  |
| [Spoof signing certificate](#spoof-signing-certificate) | Reports Żabka's original signing certificate to Firebase, so login works after the app is re-signed by patching. |  |

</details>

<details open>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Change app name](#change-app-name) | Changes the name of the app shown in the Android launcher. | • App name |
| [MicroG-RE maps support](#microg-re-maps-support) | Draws Google Maps with MicroG-RE's map renderer, which needs no API key and does not check the app's signing certificate. Fixes grey maps in a re-signed app. Needs MicroG-RE 7.0.0 or later installed. Without it the app keeps using Google Play Services. Only for apps that use the Google Maps SDK. |  |

</details>

<!-- PATCHES_END -->

> [!NOTE]
> **Bypass Android Auto certificate checks** also needs [Android-Auto-XLauncher-Unlocked](https://github.com/Rikj000/Android-Auto-XLauncher-Unlocked) (root + LSPosed). See [#2](https://github.com/RikoDEV/morphed-pl/issues/2).

## 🛠️ Development

### Building

```sh
./gradlew buildAndroid
```

The patch bundle is written to `patches/build/libs/patches-*.mpp`. Apply it with [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) or the Morphe CLI:

```sh
java -jar cli.jar patch --patches patches-*.mpp Yanosik_26.11.0.apkm
```

> [!IMPORTANT]
> The `app.morphe.patches` Gradle plugin comes from the Morphe GitHub Packages registry, so you need a personal access token with `read:packages`. Set it as the `gpr.user` / `gpr.key` Gradle properties or the `GITHUB_ACTOR` / `GITHUB_TOKEN` environment variables. See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation).

### Adding an app

1. Add a `Compatibility` constant for the app in [`shared/Constants.kt`](patches/src/main/kotlin/app/polishapps/patches/shared/Constants.kt).
2. Create `patches/src/main/kotlin/app/polishapps/patches/<app>/`.
3. Write the patches there, using the helpers in [`shared/Utils.kt`](patches/src/main/kotlin/app/polishapps/patches/shared/Utils.kt).

### Releases

Releases are automated from `main` with [semantic-release](https://semantic-release.gitbook.io/) and [Conventional Commits](https://www.conventionalcommits.org/):

| Commit type | Release |
| --- | --- |
| `feat:` | minor |
| `fix:`, `perf:`, `bump:` | patch |
| `chore:`, `docs:`, others | none (build check only) |

A releasing push runs [`release.yml`](.github/workflows/release.yml), which builds the `.mpp`, updates `patches-list.json`, `patches-bundle.json`, `CHANGELOG.md` and the patch list above, then publishes a GitHub release. Pull requests and other branches run [`build.yml`](.github/workflows/build.yml). CI authenticates to the Morphe registry with the built-in `GITHUB_TOKEN`.

## ⚖️ Legal

### License

Licensed under the [GNU General Public License v3.0](LICENSE), with the additional terms under section 7 in [NOTICE](NOTICE).

Built on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template), with prior work from [crimera/piko](https://github.com/crimera/piko) and [ReVanced](https://github.com/ReVanced).

Takedown requests or legal concerns: please [open an issue](https://github.com/RikoDEV/morphed-pl/issues) or contact mail in my profile.
