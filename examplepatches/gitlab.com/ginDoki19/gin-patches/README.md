<div align="center">

<img src="assets/icon.png" width="96" alt="Gin Patches icon" />

# Gin Patches

**Android app patches for [Morphe](https://morphe.software/).**

[Add to Morphe Manager](https://morphe.software/add-source?gitlab=ginDoki19/gin-patches) · [GitLab releases](https://gitlab.com/ginDoki19/gin-patches/-/releases)

</div>

This source tree contains the patch set from GinArena stable v3.2.0. GitLab releases use their own version numbers. The catalog below describes **this source tree**, not necessarily the latest published GitLab bundle. Download a release to use its matching catalog and app versions.

<!-- PATCHES_START -->
> **Source catalog**&nbsp;&nbsp;•&nbsp;&nbsp;`source`&nbsp;&nbsp;•&nbsp;&nbsp;71 patches total&nbsp;&nbsp;•&nbsp;&nbsp;**[Published GitLab releases](https://gitlab.com/ginDoki19/gin-patches/-/releases)**
<details>
<summary>📦 FCTV33&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**🎯 Supported versions:**

| 3.0.325 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a, Android 5.0+), build 325 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Add fullscreen back button](#add-fullscreen-back-button) | Adds a fullscreen back button and hides the embedded back arrow along with the player controls. |  |
| [Allow patched install](#allow-patched-install) | Lets the app open after it has been re-signed. Without this it closes itself on the splash screen. |  |
| [Enable player swipe controls](#enable-player-swipe-controls) | Swipe vertically on the left for brightness or the right for volume. Live-stream seeking remains disabled. |  |
| [Fit or stretch video in fullscreen](#fit-or-stretch-video-in-fullscreen) | The expansion button switches between fit and stretch without cropping. Stretch may distort the picture. |  |
| [Remove forced update](#remove-forced-update) | Stops the app from requiring an update before it opens. The update prompt can be dismissed and the app keeps working. |  |
| [Remove stream ads](#remove-stream-ads) | Stops the full-screen ad that appears when you tap a stream. Playback is not affected, videos start straight away. |  |

</details>

<details>
<summary>📦 MX Player&nbsp;&nbsp;•&nbsp;&nbsp;6 patches</summary>
<br>

**🎯 Supported versions:**

| 3.7.1 |
| :---: |
| Standalone APK (arm64-v8a / armeabi-v7a, Android 7.0+), build 2001003591 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bring back network stream](#bring-back-network-stream) | Restores the offline Network Stream feature: mpvRx-styled Play Link sheet (Cancel / Play + History), optional Me-tab tile, mpvRx-style FAB speed dial, and the chip rename to "Network Stream". | • Place in Me tab<br>• mpvRx-style FAB menu |
| [Bring back online subtitle](#bring-back-online-subtitle) | Brings back both stock online-subtitle entries that MX hides at runtime: the player-menu "Search" item and the Subtitle panel's "Online subtitles" header link. Both open the built-in OpenSubtitles search for the video being played. |  |
| [Custom codec](#custom-codec) | Bundles an MX Player custom codec; official v3.1.0_r1 codecs are verified. | • Custom codec file<br>• Allow unverified codecs |
| [Immersive playback](#immersive-playback) | Keeps the notification and navigation bars hidden during playback — a tap only shows the playback controls — with a compact single-line scrolling (marquee) title. |  |
| [Remove ads & bloat](#remove-ads--bloat) | Removes ads and online extras like Live TV, Tube, Shorts, and Games for a clean local player. |  |
| [Remove bottom navigation bar](#remove-bottom-navigation-bar) | Removes the bottom navigation bar and moves Me to the top-right corner. |  |

</details>

<details>
<summary>📦 CRICFy TV&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 7.6 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 7.0+), build 56 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass native integrity check](#bypass-native-integrity-check) | Allows Live Events and playlist data to work in modified builds. No native libraries are removed. |  |
| [Improve Search & Playback Experience](#improve-search--playback-experience) | Fixes search focus, hides playback controls at stream open and fullscreen changes, improves Android TV control focus, and hides the player app logo. Choose each change independently. | • Fix search keyboard focus<br>• Hide playback controls at stream open<br>• Improve Android TV playback controls<br>• Hide player app logo |
| [Pin favourite categories to the top](#pin-favourite-categories-to-the-top-cricfy-tv) | Long-press categories to pin, reorder or unpin them. Your order is saved. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-cricfy-tv) | Removes ad and sponsor interruptions, promo messages, and push notifications (silent Remote Config refreshes remain). Optional switches bypass forced-update and clone/sniffer checks and can auto-decline a fresh CashRaven consent request. | • Hide promo message card<br>• Skip forced-update block<br>• Block push notifications<br>• Bypass clone and sniffer checks<br>• Auto-decline fresh CashRaven consent |

</details>

<details>
<summary>📦 Way2News&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 9.7 |
| :---: |
| Base APK, version 9.7 (415) |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Clean the feed](#clean-the-feed) | Hide feed logos and share branding, and prevent automatic screenshot sharing. | • Hide logo from feed<br>• Hide logo from videos<br>• Hide logo from image cards<br>• Disable automatic screenshot sharing<br>• Hide branding in shared cards |
| [Copy news text](#copy-news-text) | Long-press a normal news headline or description to copy both together. |  |
| [Suppress third-party feed ad requests](#suppress-third-party-feed-ad-requests) | Independently control third-party feed requests, internal panel ads, and backfill promotions. | • Block third-party feed ad requests<br>• Suppress internal panel ads<br>• Suppress backfill and promoted feed rows |

</details>

<details>
<summary>📦 PlayZ TV&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 2.6 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 10 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Clear search on navigation](#clear-search-on-navigation) | Closes search before navigating back and clears it when changing screens. |  |
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-playz-tv) | Prevents automatic controls from appearing when a stream opens or switches between fullscreen and embedded. Controls remain available on touch or remote input. |  |
| [Pin favourite categories to the top](#pin-favourite-categories-to-the-top-playz-tv) | Long-press categories to pin, reorder or unpin them. Your order is saved. |  |
| [Remove ads and restrictions](#remove-ads-and-restrictions) | Removes ad prompts, blocking checks, and push notifications while preserving playback and config fetching. | • Remove push notifications |

</details>

<details>
<summary>📦 AdGuard Mini&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 3.1.1 |
| :---: |
| Universal APK (arm64-v8a, armeabi-v7a, x86, x86_64), Android 9+, build 30705001 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable AdGuard Mini analytics](#disable-adguard-mini-analytics) | Disables crash-reporting and telemetry settings and Sentry entry points. Optional. |  |
| [Unlock AdGuard Mini Premium](#unlock-adguard-mini-premium) | Unlocks local Premium features and suppresses license and upgrade prompts. |  |

</details>

<details>
<summary>📦 AdGuard&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 4.16.2 |
| :---: |
| Universal APK (arm64-v8a, armeabi-v7a, x86, x86_64), Android 9+ — phone build 42422001, Android TV build 42422002 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable update check](#disable-update-check) | Stops the app checking for updates, so it never downloads the stock APK over the patched one. |  |
| [Unlock AdGuard Premium](#unlock-adguard-premium) | Opens the paid features and removes the license prompts. The app then reports a lifetime family license, so no purchase screen appears. |  |

</details>

<details>
<summary>📦 Daylio&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 1.74.0 |
| :---: |
| Universal APKM (arm64-v8a / armeabi-v7a / x86 / x86_64, 480–640 dpi, Android 8.0+), build 297 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Google Drive backup through MicroG-RE](#google-drive-backup-through-microg-re) | Enables Daylio Google Drive sign-in and backup through Morphe MicroG RE 8+. Off by default; requires a Google account in MicroG RE. |  |
| [Hide in-app app promotions](#hide-in-app-app-promotions) | Hides Daylio app-promotion banners and the BetterHelp corner icon and popup. On by default. |  |
| [Unlock premium](#unlock-premium) | Unlocks all premium features locally. |  |

</details>

<details>
<summary>📦 WPS Office&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 26.12.1 |
| :---: |
| Standalone APK (arm64-v8a, Android 7.0+), build 1661, APKMirror |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Google sign-in through MicroG RE](#google-sign-in-through-microg-re) | Enables Google sign-in in WPS through Morphe MicroG RE 8+. A Google account is required. | • Use WPS identity for sign-in<br>• Route Google services through MicroG<br>• Enable Google services availability<br>• Route notifications through MicroG<br>• Allow WPS to find MicroG |
| [Reduce WPS ad and promo clutter](#reduce-wps-ad-and-promo-clutter) | Blocks WPS ads and hides selected upgrade promotions by default in WPS Office 26.12.1. Sign-in and premium access remain separate. | • Block ads<br>• Hide storage and export prompts<br>• Hide Me-tab campaigns<br>• Hide Pro+ promotions |
| [Unlock premium features](#unlock-premium-features) | Unlocks selected premium tools and hides related upgrade prompts. Sign in to WPS first. | • Unlock premium tools<br>• Show a Pro account<br>• Open Pro menus<br>• Pass ownership checks<br>• Remove ads<br>• Hide membership popup<br>• Hide tool-page upgrade banner<br>• Unlock Compress & Share<br>• Unlock scan editor tools<br>• Unlock premium scan effects<br>• Limit AI premium access<br>• Skip the ad check<br>• Use stock identity for analytics |

</details>

<details>
<summary>📦 FalconCast&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 4.3.4 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 14 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide FalconCast logo in player](#hide-falconcast-logo-in-player) | Hides the FalconCast icon watermark in the player without changing the app icon or other layouts. |  |
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-falconcast) | Disables Media3 auto-show before the first player attachment and hides at stream start, fullscreen changes, and PiP return. Controls remain user-accessible. |  |
| [Pin FalconCast categories](#pin-falconcast-categories) | Long-press a category to pin it, move it, or unpin it. The order is saved. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-falconcast) | Removes FalconCast ad and promo surfaces, with optional notification, update, environment-check, and native/telemetry controls. | • Hide promo announcement bar<br>• Remove push notifications<br>• Bypass update & force-update screen<br>• Bypass root & sniffer checks<br>• Strip native & telemetry bloat |

</details>

<details>
<summary>📦 SK Tech TV&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 2.8 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 18 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-sk-tech-tv) | Controls stay hidden when a stream opens or the player switches to fullscreen. Still reachable by remote. Experimental: works, but untested on a device. |  |
| [Improve Android TV playback controls](#improve-android-tv-playback-controls-sk-tech-tv) | Helps the Android TV remote reveal native playback controls and focus the seekbar when available. Live streams may not be seekable. |  |
| [Pin favourite categories to the top](#pin-favourite-categories-to-the-top-sk-tech-tv) | Long-press categories to pin, reorder or unpin them. Your order is saved. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-sk-tech-tv) | Removes ads, tracking, and forced updates, and keeps channels working after patching. | • Remove push notifications<br>• Bypass update & force-update screen<br>• Bypass root & sniffer checks<br>• Strip native & telemetry bloat<br>• Disable WebActivity (potential ad surface)<br>• Show a marquee in the player<br>• Marquee wording |

</details>

<details>
<summary>📦 CricPK TV&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.5 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 8 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-cricpk-tv) | Keeps playback controls hidden when a stream opens or switches between embedded and fullscreen. The controls remain available. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-cricpk-tv) | Suppresses in-app banners/startup promos and playback-launched external ads, removes the automatic Telegram join prompt, and provides push, update, environment and native/telemetry controls. | • Hide promo announcement bar<br>• Remove push notifications<br>• Bypass update & force-update screen<br>• Bypass root & sniffer checks<br>• Strip native & telemetry bloat |

</details>

<details>
<summary>📦 AK47 Sports&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 1.7 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 8 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-ak47-sports) | Keeps playback controls hidden when a stream opens or the player switches between embedded and fullscreen. The controls remain available. |  |
| [Improve Android TV playback controls](#improve-android-tv-playback-controls-ak47-sports) | On Android TV, prefers the seekbar over play/pause when controls open. Seeking depends on the stream. |  |
| [Pin favourite categories to the top](#pin-favourite-categories-to-the-top-ak47-sports) | Long-press categories to pin, reorder or unpin them. Your order is saved. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-ak47-sports) | Reduces ads and promo popups and offers optional restriction and debloat controls. | • Hide promo announcement bar<br>• Remove push notifications<br>• Bypass update & force-update screen<br>• Bypass root & sniffer checks<br>• Strip native & telemetry bloat |

</details>

<details>
<summary>📦 CrexiFy TV&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 4.5 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 12 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-crexify-tv) | Keeps playback controls hidden when a stream opens or the player switches between embedded and fullscreen. The controls remain available. |  |
| [Improve Android TV playback controls](#improve-android-tv-playback-controls-crexify-tv) | Helps the Android TV remote reveal native playback controls and focus the seekbar when available. Live streams may not be seekable. |  |
| [Pin favourite categories to the top](#pin-favourite-categories-to-the-top-crexify-tv) | Long-press categories to pin, reorder or unpin them. Your order is saved. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-crexify-tv) | Suppresses configured startup/banner ads, push notifications, the Telegram prompt and message ticker. |  |

</details>

<details>
<summary>📦 LivXow&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 2.5 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 7 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-livxow) | Keeps playback controls hidden when a stream opens or the player switches between embedded and fullscreen. The controls remain available. |  |
| [Improve Android TV playback controls](#improve-android-tv-playback-controls-livxow) | Helps the Android TV remote reveal native playback controls and focus the seekbar when available. Live streams may not be seekable. |  |
| [Pin favourite categories to the top](#pin-favourite-categories-to-the-top-livxow) | Long-press categories to pin, reorder or unpin them. Your order is saved. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-livxow) | Reduces ads and promo popups and offers optional restriction and debloat controls. | • Hide promo announcement bar<br>• Remove push notifications<br>• Bypass update & force-update screen<br>• Bypass root & sniffer checks<br>• Strip native & telemetry bloat |

</details>

<details>
<summary>📦 Playfy TV&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 1.7 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 5.0+), build 8 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-playfy-tv) | Keeps playback controls hidden when a stream opens or the player switches between embedded and fullscreen. The controls remain available. |  |
| [Improve Android TV playback controls](#improve-android-tv-playback-controls-playfy-tv) | On Android TV, prefers the seekbar over play/pause when controls open. Seeking depends on the stream. |  |
| [Pin favourite categories to the top](#pin-favourite-categories-to-the-top-playfy-tv) | Long-press categories to pin, reorder or unpin them. Your order is saved. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-playfy-tv) | Removes ads and tracking, and hides the player app logo. | • Remove push notifications<br>• Bypass update & force-update screen<br>• Bypass sniffer-app check<br>• Strip native & telemetry bloat |

</details>

<details>
<summary>📦 CricZ TV&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 7.4 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 11 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-cricz-tv) | Keeps playback controls hidden when a stream opens or the player switches between embedded and fullscreen. The controls remain available. |  |
| [Improve Android TV playback controls](#improve-android-tv-playback-controls-cricz-tv) | Helps the Android TV remote reveal native playback controls and focus the seekbar when available. Live streams may not be seekable. |  |
| [Pin favourite categories to the top](#pin-favourite-categories-to-the-top-cricz-tv) | Long-press categories to pin, reorder or unpin them. Your order is saved. |  |
| [Remove ads & restrictions](#remove-ads--restrictions-cricz-tv) | Reduces ads and promo popups and offers optional restriction and debloat controls. | • Hide promo announcement bar<br>• Remove push notifications<br>• Bypass update & force-update screen<br>• Bypass root & sniffer checks<br>• Strip native & telemetry bloat |

</details>

<details>
<summary>📦 TFLIX&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 4.0 |
| :---: |
| Universal APK (arm64-v8a / armeabi-v7a / x86 / x86_64, Android 6.0+), build 12 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide playback controls at stream open](#hide-playback-controls-at-stream-open-tflix) | Starts streams with playback controls hidden; tap the video to show them. |  |
| [Improve favorites navigation](#improve-favorites-navigation) | Adds a Favorites back control and returns to the previous section when leaving favorites. |  |
| [Remove sponsor ads](#remove-sponsor-ads) | Skips sponsor ads and offers controls for ad banners, the promo bar, update prompts, and the welcome prompt. | • Hide ad banners<br>• Bypass update prompts & force-update<br>• Hide promo announcement bar<br>• Disable welcome prompt by default |

</details>

<details>
<summary>📦 1DM&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 21.0 |
| :---: |
| Universal APKM (160-640 dpi, Android 7.0+), build 30271 |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Preset browser settings](#preset-browser-settings) | Sets Brave as the default search engine on fresh installs. You can change it anytime in 1DM. | • Search engine<br>• Search suggestions<br>• Search by image |
| [Remove ads and promotions](#remove-ads-and-promotions) | Suppresses ads, promotions and server notifications while retaining download notifications. |  |
| [Suppress browser setup prompts](#suppress-browser-setup-prompts) | Suppresses browser setup prompts and add-to-home suggestions without changing saved settings. |  |

</details>

<details>
<summary>📦 Xodo PDF&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 11.4.0 |
| :---: |
| Standalone APK, Android 7+ — two per-ABI builds: armeabi-v7a 32-bit (build 111040001) & arm64-v8a 64-bit (build 211040001) |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Spoof Xodo APK signature](#spoof-xodo-apk-signature) | Makes Xodo signature queries return the original certificate. Optional on version 11.4.0. |  |
| [Unlock Xodo PDF Pro](#unlock-xodo-pdf-pro) | Unlocks local Pro features and bypasses the self-signature check that can crash re-signed builds. |  |

</details>

<!-- PATCHES_END -->

<details>
<summary><b>🗺️ Supported Apps at a Glance</b> — 20 apps, exact target builds &amp; input formats</summary>
<br>

| App | Package | Target Version (Build) | Input Format |
|---|---|---|---|
| **1DM** | `idm.internet.download.manager` | `21.0` (`30271`) | Universal APKM |
| **MX Player** | `com.mxtech.videoplayer.ad` | `3.7.1` (`2001003591`) | Standalone APK |
| **WPS Office** | `cn.wps.moffice_eng` | `26.12.1` (`1661`) | Standalone APK (`arm64-v8a`) |
| **AdGuard** | `com.adguard.android` | `4.16.2` (`42422001` phone / `42422002` TV) | Universal APK (phone + Android TV builds) |
| **AdGuard Mini** | `com.adguard.android.contentblocker` | `3.1.1` (`30705001`) | Universal APK |
| **Xodo PDF** | `com.xodo.pdf.reader` | `11.4.0` (`111040001` 32-bit / `211040001` 64-bit) | Standalone APK (`armeabi-v7a` / `arm64-v8a`, separate builds) |
| **AK47 Sports** | `app.aksports.live` | `1.7` (`8`) | Universal APK (phone + Android TV) |
| **CRICFy TV** | `com.cricfytv.sports` | `7.6` (`56`) | Universal APK (phone + Android TV) |
| **CricPK TV** | `com.pro.cricpk` | `2.5` (`8`) | Universal APK (phone + Android TV) |
| **CricZ TV** | `com.pro.cricztv` | `7.4` (`11`) | Universal APK (phone + Android TV) |
| **Daylio** | `net.daylio` | `1.74.0` (`297`) | Universal APKM |
| **CrexiFy TV** | `com.crexify.tv` | `4.5` (`12`) | Universal APK (phone + Android TV) |
| **PlayZ TV** | `com.playz.tv` | `2.6` (`10`) | Universal APK (phone + Android TV) |
| **SK Tech TV** | `com.live.sktechtv` | `2.8` (`18`) | Universal APK (phone + Android TV) |
| **Playfy TV** | `com.playfy.tv` | `1.7` (`8`) | Universal APK (phone + Android TV) |
| **LivXow** | `com.livxow.tv` | `2.5` (`7`) | Universal APK (phone + Android TV) |
| **FCTV33** | `com.fctv77.app` | `3.0.325` (`325`) | Universal APK |
| **FalconCast** | `com.falconnew.live` | `4.3.4` (`14`) | Universal APK (phone + Android TV) |
| **TFLIX** | `com.tflix.rebuilt` | `4.0` (`12`) | Universal APK (phone + Android TV) |
| **Way2News** | `sun.way2sms.hyd.com` | `9.7` (`415`) | Base APK (Android 5.0+) |

</details>

---

## 📖 App & Patch Guides

<details>
<summary><b>📦 Daylio</b> (<code>1.74.0</code>, build <code>297</code>) — local Premium, optional MicroG-RE backup &amp; promo removal</summary>
<br>

Supports **Daylio** (`net.daylio`) version **1.74.0**, build **297**, universal APKM. Other Daylio versions are not supported.

#### Unlock premium

*On by default.* Enables Daylio's local Premium state and prevents its local expiration/revocation handlers from clearing that state. This does not create a purchase, receipt, or billing token; the real Play Billing flow remains untouched. The patch was statically validated against the target DEX; on-device behavior has not been independently verified.

#### Google Drive backup through MicroG-RE

*Off by default.* Routes Daylio's Google sign-in and Drive-backup calls through **Morphe MicroG RE 8+** (`app.morphe.android.gms`). Enable only if MicroG RE 8 or newer is installed and the Google account is already added there. Legacy ReVanced MicroG 7.x is not supported. Leave off when using Google Play services. Runtime compatibility remains to be verified with the test MPP; this opt-in patch is separate from Premium.

#### Hide in-app app promotions

*On by default.* Hides Daylio's in-app cross-promotion banners and BetterHelp corner icon/popup. It does not change Premium or the MicroG-RE sign-in patch.

| Field | Value |
|---|---|
| Package &amp; version | `net.daylio` — **1.74.0**, build `297` (Android 8.0+) |
| Stock APKM | [APKMirror — Daylio 1.74.0 (2)](https://www.apkmirror.com/apk/habitics/daylio-diary-journal-mood-tracker/daylio-journal-mood-tracker-1-74-0-release/daylio-journal-mood-tracker-1-74-0-2-android-apk-download/) |
| Input format | Universal APKM (base + split APKs) |

</details>

<details>
<summary><b>📺 Shared TV Patches</b> — category pinning, playback controls, TV search &amp; debloat matrix</summary>
<br>

<a id="hide-playback-controls-at-stream-open-crexify-tv-android-tv"></a>
<a id="hide-playback-controls-at-stream-open-crexify-tv"></a>
<a id="hide-playback-controls-at-stream-open-cricfy-tv-android-tv"></a>
<a id="hide-playback-controls-at-stream-open-cricfy-tv"></a>
<a id="hide-playback-controls-at-stream-open-cricz-tv-android-tv"></a>
<a id="hide-playback-controls-at-stream-open-cricz-tv"></a>
<a id="hide-playback-controls-at-stream-open-playfy-tv-android-tv"></a>
<a id="hide-playback-controls-at-stream-open-playfy-tv"></a>
<a id="hide-playback-controls-at-stream-open-playz-tv-android-tv"></a>
<a id="hide-playback-controls-at-stream-open-playz-tv"></a>
<a id="hide-playback-controls-at-stream-open-sk-tech-tv-android-tv"></a>
<a id="hide-playback-controls-at-stream-open-sk-tech-tv"></a>
<a id="hide-playback-controls-at-stream-open-livxow-android-tv"></a>
<a id="hide-playback-controls-at-stream-open-livxow"></a>
<a id="hide-playback-controls-at-stream-open-cricpk-tv"></a>
<a id="hide-playback-controls-at-stream-open-ak47-sports"></a>

### Hide playback controls at stream open

*On by default* for **CricZ TV, CrexiFy TV, SK Tech TV, Playfy TV, LivXow, PlayZ TV, CricPK TV 2.5, and AK47 Sports 1.7**. Keeps player controls hidden when a stream opens or switches between embedded and fullscreen; controls remain available via touch or remote. CRICFy TV 7.6 (build 56) exposes this behavior as the **Hide playback controls at stream open** option in **Improve Search & Playback Experience**.

<a id="improve-android-tv-playback-controls-cricfy-tv-android-tv"></a>
<a id="improve-android-tv-playback-controls-cricfy-tv"></a>
<a id="improve-android-tv-playback-controls-playfy-tv-android-tv"></a>
<a id="improve-android-tv-playback-controls-playfy-tv"></a>
<a id="improve-android-tv-playback-controls-cricz-tv-android-tv"></a>
<a id="improve-android-tv-playback-controls-cricz-tv"></a>
<a id="improve-android-tv-playback-controls-playz-tv-android-tv"></a>
<a id="improve-android-tv-playback-controls-playz-tv"></a>
<a id="improve-android-tv-playback-controls-crexify-tv-android-tv"></a>
<a id="improve-android-tv-playback-controls-crexify-tv"></a>
<a id="improve-android-tv-playback-controls-sk-tech-tv-android-tv"></a>
<a id="improve-android-tv-playback-controls-sk-tech-tv"></a>
<a id="improve-android-tv-playback-controls-livxow-android-tv"></a>
<a id="improve-android-tv-playback-controls-livxow"></a>
<a id="improve-android-tv-playback-controls-ak47-sports"></a>

### Improve Android TV playback controls

*On by default* for **CricZ TV 7.4, CrexiFy TV 4.5, SK Tech TV 2.8, Playfy TV 1.7, LivXow 2.5, and AK47 Sports 1.7** (depends on **Hide playback controls at stream open**). Prefers the seekbar over play/pause on TV when controls open and restores player focus across transitions. CRICFy TV 7.6 (build 56) provides this as the **Improve Android TV playback controls** option in **Improve Search & Playback Experience**. Seeking depends on stream support; SK Tech still needs a real-device playback/remote check.

<a id="pin-favourite-categories-to-the-top-crexify-tv-android-tv"></a>
<a id="pin-favourite-categories-to-the-top-crexify-tv"></a>
<a id="pin-favourite-categories-to-the-top-cricfy-tv-android-tv"></a>
<a id="pin-favourite-categories-to-the-top-cricfy-tv"></a>
<a id="pin-favourite-categories-to-the-top-cricz-tv-android-tv"></a>
<a id="pin-favourite-categories-to-the-top-cricz-tv"></a>
<a id="pin-favourite-categories-to-the-top-playfy-tv-android-tv"></a>
<a id="pin-favourite-categories-to-the-top-playfy-tv"></a>
<a id="pin-favourite-categories-to-the-top-playz-tv-android-tv"></a>
<a id="pin-favourite-categories-to-the-top-playz-tv"></a>
<a id="pin-favourite-categories-to-the-top-sk-tech-tv-android-tv"></a>
<a id="pin-favourite-categories-to-the-top-sk-tech-tv"></a>
<a id="pin-favourite-categories-to-the-top-livxow-android-tv"></a>
<a id="pin-favourite-categories-to-the-top-livxow"></a>
<a id="pin-favourite-categories-to-the-top-ak47-sports"></a>
<a id="pin-falconcast-categories"></a>
<a id="pin-falconcast-categories-falconcast"></a>

<a id="pin-favourite-categories"></a>

### Pin favourite categories to the top

*On by default* across all nine supported streaming apps, including **FalconCast 4.3.4**.

- **Pin / Unpin & Reorder:** Long-press any category to pin it to the top of the list; long-press a pinned category to reorder (`Arrange`, `Move to top`, `Move left/right`, `Move up/down` on TV; one-step move & `Unpin` on phones).
- **Local & non-intrusive:** Order is stored locally in app preferences; nothing moves until you pin something, and stock long-press on non-category items is untouched.
- **Shared extension:** Powered by one shared `extensions/playfy.mpe` module (`Pins`) hooked per app at patch time; the MPE is bundled inside the MPP.
- **FalconCast 4.3.4:** Pins categories by their exact provider API identity rather than display label, so duplicate labels stay distinct and URL/API keys are not case-folded. The profile preserves FalconCast's selector row and uses the app's list setter when reordering.

<a id="clear-search-on-navigation"></a>

### Clear search on navigation

*On by default.* Closes the expanded search bar before navigating back or switching screens, so a previous query does not remain on screen. Back dismisses the keyboard without clearing the query when the keyboard handles it; the next Back closes search and stays on the current list. The search cross remains available to clear text.

### Fix search keyboard focus

*On by default* as an option for **CRICFy TV 7.6 (build 56)** within **Improve Search & Playback Experience**. Opens search on Android TV, keeps the soft keyboard connected during category searches on TV/phones, and clears TV search when navigating away or closing the search bar (hiding only the keyboard preserves the query).

<a id="remove-ads--restrictions-crexify-tv-android-tv"></a>
<a id="remove-ads--restrictions-crexify-tv"></a>
<a id="remove-ads--restrictions-cricfy-tv-android-tv"></a>
<a id="remove-ads--restrictions-cricfy-tv"></a>
<a id="remove-ads--restrictions-cricz-tv-android-tv"></a>
<a id="remove-ads--restrictions-cricz-tv"></a>
<a id="remove-ads--restrictions-playfy-tv-android-tv"></a>
<a id="remove-ads--restrictions-playfy-tv"></a>
<a id="remove-ads--restrictions-playz-tv-android-tv"></a>
<a id="remove-ads--restrictions-playz-tv"></a>
<a id="remove-ads--restrictions-sk-tech-tv-android-tv"></a>
<a id="remove-ads--restrictions-sk-tech-tv"></a>
<a id="remove-ads--restrictions-livxow-android-tv"></a>
<a id="remove-ads--restrictions-livxow"></a>
<a id="remove-ads--restrictions-cricpk-tv"></a>
<a id="remove-ads--restrictions-ak47-sports"></a>

### Remove ads & restrictions

*On by default* for **PlayZ TV 2.6, CrexiFy TV 4.5, CricZ TV 7.4, CricPK TV 2.5, SK Tech TV 2.8, Playfy TV 1.7, LivXow 2.5, and AK47 Sports 1.7** — offers ad, promo, notification and restriction controls:

| Option | PlayZ TV | CrexiFy TV | CricZ TV | CricPK TV | SK Tech TV | Playfy TV | LivXow | AK47 Sports | Notes |
|---|:---:|:---:|:---:|:---:|:---:|:---:|:---:|:---:|---|
| Hide promo announcement bar | — | — | **on** | **on** | — | **on** | **on** | **on** | Hides the scrolling promo card on Events and Player |
| Remove push notifications | **on** | **on** | **on** | **on** | **on** | **on** | **on** | **on** | Disables app push delivery and skips the permission prompt; CricZ retains Firebase providers |
| Bypass update & force-update screen | — | — | **on** | **on** | **on** | **on** | **on** | **on** | Skips forced update lockouts |
| Bypass root & sniffer checks | — | — | off | off | off | — | off | off | Enable only if stock refuses to open on your device |
| Bypass sniffer-app check | — | — | — | — | — | off | — | — | Enable only if blocked by installed network tools |
| Strip native & telemetry bloat | — | — | off | off | off | off | off | off | Removes selected components and libraries; not a guarantee of no telemetry |
| Disable WebActivity (potential ad surface) | — | — | — | — | off | — | — | — | Blocks in-app web views (score pages also close)

</details>

<details>
<summary><b>📦 1DM</b> (<code>21.0</code>, build <code>30271</code>) — ads, promotions &amp; browser setup</summary>
<br>

Supports free **1DM 21.0** (`idm.internet.download.manager`) only. These patches do not unlock paid 1DM+ features.

#### Remove ads and promotions

*On by default.* Suppresses banner and interstitial ads, sponsored browser tiles, promotional strips, the upgrade footer and sale subtitle. It suppresses server-delivered notifications, including non-promotional announcements; local download and service notifications are retained. Notification behavior can vary with Android or Play Services, so check it on your device.

#### Suppress browser setup prompts

*Off by default.* Suppresses browser onboarding prompts and add-browser-to-home suggestions, including shortcut-menu setup. Existing settings are not changed; browser settings and manually created shortcuts remain available.

#### Preset browser settings

*Off by default.* On fresh installs, defaults normal and incognito search to Brave, matching suggestions, and reverse-image search to Google. Search engine, suggestions and reverse-image provider can be changed in the patch options. Existing saved or imported choices are not overwritten.

| Field | Value |
|---|---|
| Package & version | `idm.internet.download.manager` — **21.0**, build `30271` |
| Stock APKM | [APKMirror — 1DM 21.0 (build 30271), universal APKM](https://www.apkmirror.com/apk/vicky-bonick/idm-download-video-movie-music-anime-torrent/1dm-browser-video-download-21-0-release/1dm-browser-video-download-21-0-2-android-apk-download/) |
| Tested APKM SHA-256 | `b098a12fd464065725b2f1db1429ce76ceba9c7e55220f37d5efb8423228073d` |
| Tested `base.apk` SHA-256 | `ad081a22e206f340981a433e13c2d5c3598fa8a1269c8ef9d47240b1eef07eb8` |
| Tested signing certificate SHA-256 | `9f48b6b2741fe7e4f78ea7375f469e99086c07f45a6c7f38407f0483d2451ce7` |

The APKM and base APK hashes are from the tested sample; the APKMirror download has not been independently hash-verified.

<!-- Compatibility anchors for links in the last released, CI-generated patch catalog.
     The release workflow replaces that catalog when it generates the next release. -->
<a id="adblocker-turbo--userscript-bundle"></a>
<a id="browser-setup-prompts-only-once"></a>
<a id="optimize-cold-start-and-battery"></a>

</details>

<details>
<summary><b>📦 MX Player</b> (<code>3.7.1</code>) — Ad-free local player, custom codec &amp; stock APKs</summary>
<br>

Turns free **MX Player** (`com.mxtech.videoplayer.ad`) into a lightweight local player with minimal toggles. *(For deep customization, see [BlazeFTL/FTL-Patches](https://github.com/BlazeFTL/FTL-Patches).)*

#### Bring back network stream

*On by default.* Restores the offline **Network Stream** feature: an mpvRx-styled **Play Link** sheet (Cancel / Play + History) opened from the **Me-tab tile** or the folders **FAB speed-dial** menu (Open File / Recently Played / Open Link), and renames the chip to **Network Stream** in all lists. The **Place in Me tab** and **mpvRx-style FAB menu** options control the two entrances.

#### Bring back online subtitle

*On by default.* Brings back both stock **online-subtitle** entries that MX hides at runtime: the player-menu **Search** item and the Subtitle panel's **Online subtitles** header link. Both open the built-in OpenSubtitles search for the video being played.

#### Immersive playback

*On by default.* Keeps the **notification and navigation bars hidden** while the player is open — a tap shows only the playback controls, and touching the screen never brings the system bars back. Adds a compact single-line scrolling (marquee) title.

<a id="remove-ads-bloat"></a>
#### Remove ads & bloat

*On by default.* Removes all ads and disables **Live TV**, **OTT**, **MX Tube**, **Shorts**, and **Games**, keeping **Local Music**, **Continue Watching**, and all **32 Classic Themes**.


#### Remove bottom navigation bar

*Off by default.* Hides the bottom bar for a full-height folder view and moves **Me** to the top-right.

#### Custom codec

*Off by default.* Bundles official `v3.1.0_r1` **AIO**, **ARMv7**, or **ARM64** codec ZIPs (dual-ABI APKs fetch and verify the companion codec automatically when online). Unverified codecs require **Allow unverified codecs** and must cover all APK ABIs.

> [!IMPORTANT]
> Download the **standalone `.apk`** (~108 MB), **not** an `.xapk`, `.apkm`, or split `BUNDLE`.

| Field | Value |
|---|---|
| Package & Version | `com.mxtech.videoplayer.ad` — **3.7.1** (`2001003591`), standalone APK (`arm64-v8a` + `armeabi-v7a`, Android 7.0+). `3.4.3` and `3.4.1` are dropped. |
| Stock APK | [APKMirror (`3.7.1-4` standalone APK)](https://www.apkmirror.com/apk/amazon-mobile-llc/mx-player/mx-player-3-7-1-release/mx-player-3-7-1-4-android-apk-download/) *(the exact stock APK this patch targets)* |
| `3.7.1` APK SHA-256 | `01fdf4ab673c939f5d02ca808a8a21b929be243ab03a467568b7a3dd31c4d862` |
| Signing Cert SHA-256 | `0d9b4c778672e753d45aba4f10df31e1d10bf75b1245469131ef01b82f0f91b6` |
| Optional Codec (`v3.1.0_r1`) | [`aio-v3.1.0_r1.zip`](https://github.com/iDNA420/MX-FFmpeg/releases/tag/v3.1.0_r1) (`SHA-256: ebb0bd5db0f855caca6167747987a229836d7cc0062a2d5c23dbf91d057c617b` — keep zipped) |

</details>

<details>
<summary><b>📦 CRICFy TV</b> (<code>7.6</code>, build <code>56</code>) — ads, Live Events, search/playback &amp; category pinning</summary>
<br>

Supports **CRICFy TV 7.6 (build 56)** only, for phones, tablets, and Android TV. Use the exact stock universal APK and verify its hash before patching.

<a id="bypass-native-integrity-check"></a>
#### Bypass native integrity check

*On by default.* Applies the 7.6 native-integrity workaround for Live Events and playlist data in re-signed builds. It does **not** delete native libraries.

<a id="improve-search--playback-experience"></a>
#### Improve Search & Playback Experience

*On by default.* Consolidates four independently selectable options, all on by default:
- **Fix search keyboard focus:** opens search on Android TV and keeps the keyboard connected during category searches.
- **Hide playback controls at stream open:** hides controls when a stream opens and after fullscreen changes; tap the player to show them again.
- **Improve Android TV playback controls:** prefers the seekbar and helps retain focus across source changes. Seeking depends on the stream.
- **Hide player app logo:** hides the CricFy watermark alpha while retaining the view and its initialization; broadcaster and channel logos are not removed.

#### Pin favourite categories to the top

*On by default.* Long-press categories to pin, reorder, or unpin them. The order is stored locally and uses the shared `extensions/playfy.mpe` module.

#### Remove ads & restrictions

*On by default.* Removes ad and sponsor interruptions and startup promo dialogs. Its options control the remaining interruptions:
- **On by default:** hide promo message card, skip forced-update block, block push notifications, and auto-decline fresh CashRaven consent.
- **Off by default:** bypass clone/sniffer checks.

**Auto-decline fresh CashRaven consent** (`autoDeclineCashRavenOnFreshInstall`) is **on by default**. On the verified Splash startup path, it declines when no consent decision is saved; manual requests and saved decisions keep the stock flow. "No saved decision" is not a literal first-install check. Otherwise, CashRaven/proxy behavior remains unchanged. Silent Remote Config refreshes, TV detection, and notification-permission handling remain. This card does not strip native or Unity libraries.

| Field | Value |
|---|---|
| Package & Version | `com.cricfytv.sports` — **7.6** (build `56`, universal APK). Only `7.6` is supported. |
| Input | Universal APK (`arm64-v8a` / `armeabi-v7a` / `x86` / `x86_64`), Android 7.0+ (minSdk 24) |
| Stock Download | [cricfyapk.io/download/](https://cricfyapk.io/download/) or official Telegram — confirm the exact 7.6/build 56 file |
| APK SHA-256 | `873ff1ff281d65977d9017520cf862daf6b12f8d0958d959e98c7761a45883bf` |
| Signing Cert SHA-256 | `f2cd86fcbc92461a3300cec47b6f74d20f0c89dd7162ecc333b3dd2c16e79841` |

> [!NOTE]
> Static patch-application checks do not prove device behavior. Test the patched app on your device, especially Live Events, playlist loading, search, and TV playback controls.

</details>

<details>
<summary><b>📦 CricPK TV</b> (<code>2.5</code>, build <code>8</code>) — Ad removal, playback controls &amp; stock APK</summary>
<br>

**Remove ads &amp; restrictions** is on by default. It clears CricPK-controlled event/startup promo configuration, skips the playback external-ad browser launch, and disables the automatic Telegram join prompt. It preserves normal stream loading and manual navigation. Five options separately control the promo ticker, push notifications, update gates, environment checks, and selected native/telemetry components.

**Hide playback controls at stream open** is a separate default-on patch. It disables Media3 automatic controller display on the main player and re-hides the controls after both fullscreen transition paths. The controller buttons are not removed and remain available on demand.

| Field | Value |
|---|---|
| Package &amp; Version | `com.pro.cricpk` — **2.5** (build `8`, universal APK; Android 6.0+). Only build 8 is supported. |
| Stock Download | Official Telegram: [t.me/downloadCricpktv](https://t.me/downloadCricpktv) |
| Patches | **Remove ads &amp; restrictions** plus **Hide playback controls at stream open**. Select both for the combined setup. |
| APK SHA-256 | `7906b51574b9ca3a2d907b0fb5986d8750dab59f3eb2129d0b7df432b38ebeae` |
| Signing Cert SHA-256 | `9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2` |

</details>

<details>
<summary><b>📦 TFLIX</b> (<code>4.0</code>, build <code>12</code>) — Sponsor ads, favorites &amp; playback</summary>
<br>

<a id="remove-sponsor-ads"></a>
<a id="improve-favorites-navigation"></a>
<a id="hide-playback-controls-at-stream-open-tflix"></a>

**Three patches, all on by default:**

- **Remove sponsor ads** bypasses the sponsor-visit gate and hides the feed ad banner. Its four default-on options control the feed banner, both update-prompt paths, the website/Firestick promo bar, and the community welcome prompt's default. The welcome prompt defaults to off for fresh installs; an existing preference is respected and the in-app setting can re-enable it. Community links and manual updates remain available.
- **Improve favorites navigation** adds a focusable back control and restores the previous section when leaving favorites, preserving the existing saved favorites mechanism. The category-detail screen does not expose the Favorites star.
- **Hide playback controls at stream open** disables Media3's automatic controller display; controls remain available on demand.

**Remove sponsor ads options** (all on by default):

- **Hide ad banners:** Hides the feed advertisement / sponsor banner.
- **Bypass update prompts &amp; force-update:** Suppresses both update dialog paths and the force-update gate.
- **Hide promo announcement bar:** Hides the scrolling website and Firestick announcement.
- **Disable welcome prompt by default:** Defaults the welcome prompt to off without overriding a saved preference.

To change patch options, patch the fresh stock APK again. Reapplying an existing patch with different options is rejected to prevent a mixed configuration.

| Field | Value |
|---|---|
| Package &amp; version | `com.tflix.rebuilt` — **4.0** (build `12`, universal APK; Android 6.0+). Only this build is supported. |
| Official sources | [Official site](https://tflix.vip/) · [Official Telegram](https://t.me/t24512) |
| APK SHA-256 | `86f96a033036bf13ab83b899fa1d87e6025a857a0e7a955bac348e8d5369fdcb` |
| Signing cert SHA-256 | `c3ec2135f691da1bd85cb572b6cf6add530c775d5ca997106adfbcce1607fbfa` |
| Verification | Loader, APK apply, re-apply, static checks, and reported phone testing; the new welcome default and TV remote behavior still need device confirmation. |

</details>


<details>
<summary><b>📦 Way2News</b> (<code>9.7</code>, build <code>415</code>) — feed cleanup, text copying &amp; stock APK</summary>
<br>

Supports **Way2News** (`sun.way2sms.hyd.com`) version **9.7**, build **415**, base APK (Android 5.0+). Other versions and builds are not supported.

#### Clean the feed

*On by default.* Five independent options are on by default:

- **Hide logo from feed:** Hides the Way2News mark on regular NewsNormal feed cards, while leaving video posters to their own option.
- **Hide logo from videos:** Hides the Way2News mark on normal-feed video poster overlays.
- **Hide logo from image cards:** Hides the built-in Way2News fallback mark in the image-card writer block; other reporter photos are unchanged.
- **Disable automatic screenshot sharing:** Prevents the app from opening its share dialog when a screenshot is taken. The system screenshot controls remain available.
- **Hide branding in shared cards:** Hides the share strip and watermark in the targeted sharing paths while keeping manual sharing available.

#### Copy news text

*On by default.* Long-press the headline or description on a normal news card to copy both together. The patch reads the currently displayed text and shows a confirmation. Other card layouts and text embedded in images are not covered by this control.

#### Suppress third-party feed ad requests

*On by default.* Three independent ad-suppression options are on by default:

- **Block third-party feed ad requests:** Disables the shared feed ad-request gate used by Google, Meta, and other providers.
- **Suppress internal panel ads:** Disables the app-managed panel-ad insertion callbacks.
- **Suppress backfill and promoted feed rows:** Disables the identified backfill fetch/insertion paths and promo-row insertion.

These controls target the identified feed and sharing paths; they do not remove ad SDK libraries or change push behavior. The Way2News test bundle was applied to the audited 9.7 APK, and the user reported that the feed cleanup and text copying worked on their phone. This does not establish coverage of every card or sharing path.

| Field | Value |
|---|---|
| Package &amp; target | `sun.way2sms.hyd.com` — **9.7** (`415`), base APK, Android 5.0+ |
| Stock APK download | [APKCube — Way2News Daily News App](https://apkcube.com/way2news-daily-news-app/sun.way2sms.hyd.com/download) |
| Signing certificate SHA-256 | `768cac508e58f01b8d369e76d37a4ffabfcb34ae2fc85525623c8e5acb622992` |

</details>

<details>
<summary><b>📦 FalconCast</b> (<code>4.3.4</code>, build <code>14</code>) — Ads, playback controls, logo &amp; category pinning</summary>
<br>

<a id="remove-ads--restrictions-falconcast"></a>
<a id="hide-playback-controls-at-stream-open-falconcast"></a>
<a id="hide-falconcast-logo-in-player"></a>

**Four patches, all on by default:**

- **Remove ads &amp; restrictions** suppresses FalconCast's app-controlled promo/ad surfaces and adapts the signer-bound response decoder for a re-signed build. It preserves content/config requests. Options: *on* — hide the promo announcement bar, remove push notifications, and bypass the update screen; *off* — bypass root/sniffer checks and strip selected native/telemetry components. Firebase Remote Config remains.
- **Hide playback controls at stream open** disables Media3 auto-show before the first player attachment and hides controls at stream start, fullscreen changes, and PiP return. The controls remain available on demand.
- **Hide FalconCast logo in player** hides only the small player watermark; the app icon and other layouts are untouched.
- **Pin FalconCast categories** lets you long-press a category to pin it, then long-press a pinned category to move it or unpin it. The order is local. Pins use the provider's exact API identity rather than the displayed title, so duplicate labels stay distinct; the app's selector row and non-category lists keep their normal behavior. The shared `Pins` extension is bundled inside the MPP.

| Field | Value |
|---|---|
| Package & Version | `com.falconnew.live` — **4.3.4** (build `14`, universal APK; Android 6.0+). Only this build is supported. |
| Stock Download | [Official site](https://falconcast.to/) · [Official Telegram](https://t.me/falconcast) |
| Patch set | Remove ads &amp; restrictions; hide playback controls at stream open; hide player logo; pin categories. |
| APK SHA-256 | `9fe253dae3c9e123a944ed1cc4933847bded10055bb256832d4583a68d137194` |
| Signing Cert SHA-256 | `7859132d7a4b8162405f6d94d4e2582a478137b83a76a34b029612e9f5e5e00c` |
| Verification | Morphe loader and strict stock-APK patch application passed. The user reports successful device testing. |
| Technical guide | [FalconCast 4.3.4 category-pinning audit](docs/falconcast-4.3.4.md) |

</details>

<details>
<summary><b>📦 CricZ TV</b> (<code>7.4</code>, build <code>11</code>) — Ad removal &amp; stock APK</summary>
<br>

Four patches: hide controls at stream open, improve TV remote controls, pin favourite categories,
and reduce ads and restrictions. The ad patch offers five options: hide the promo bar, remove push
notifications, bypass update screens, bypass root/sniffer checks, and strip selected native/telemetry
components. The last two are off by default. Firebase providers remain for compatibility; this is not
a guarantee that all telemetry is disabled. Use a fresh stock APK when changing patch options.

| Field | Value |
|---|---|
| Package & Version | `com.pro.cricztv` — **7.4** (build `11`, universal APK). Only `7.4` is supported. |
| Stock Download | Official Telegram: [t.me/cricztvapp](https://t.me/cricztvapp) |
| APK SHA-256 | `49a870a3de7a3459f81849f5fb652355addab4b205d82c1713ac82886d273443` |
| Signing Cert SHA-256 | `9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2` |

</details>

<details>
<summary><b>📦 CrexiFy TV</b> (<code>4.5</code>, build <code>12</code>) — Ad removal, signer fix &amp; stock APK</summary>
<br>

#### Remove ads & restrictions

*On by default.* Suppresses startup/banner ads, the automatic Telegram prompt, and the promo ticker (including other server notices on the ticker; manual links remain). Also adapts the signer-bound decoder and disables its startup integrity check for re-signed builds.

- **Remove push notifications — on by default.** Unregisters CrexiFy's `PushService`, Firebase Messaging and the C2DM receiver, blanks the receive handler, and skips the FCM token request that would otherwise crash once the component is gone. The Android 13+ permission prompt is skipped with it.

| Field | Value |
|---|---|
| Package & Version | `com.crexify.tv` — **4.5** (build `12`, universal APK). Only `4.5` is supported. |
| APK SHA-256 | `76f9bac391a3b109025f465dd922b6d14555acd4806dd994e2156022c0bc76c7` |
| Signing Cert SHA-256 | `17e2ae241663794ce890f350e1e0d884c59727418bac22518a62ac2e66131062` |

</details>

<details>
<summary><b>📦 PlayZ TV</b> (<code>2.6</code>, build <code>10</code>) — Ad/popup removal &amp; stock APK</summary>
<br>

#### Remove ads and restrictions

*On by default.* Sanitizes ad/banner config values, disables timed popunder and automatic Telegram promo paths, and bypasses the verified root/companion-app blocking checks while keeping playback and config fetching intact.

- **Remove push notifications — on by default.** Removes PlayZ's notification/FCM receive permission declarations and makes its app-level message/token callbacks no-ops. Firebase's shared components remain for Remote Config. The remaining permission-request launchers and complete FCM suppression still need device verification; the patch does not claim those paths are fully suppressed on every Android version.
- **What still works:** channels, search, categories, playback, config fetching, and manual Telegram links/buttons.

| Field | Value |
|---|---|
| Package & Version | `com.playz.tv` — **2.6** (build `10`, universal APK). Only `2.6` is supported. |
| Stock Download | [playztvapp.com](https://playztvapp.com/) · [Official v2.6 update](https://t.me/playztvdb/10) |
| APK SHA-256 | `42bcbc8d35d4590dcf2f355a333665b4787d25decba1591377bfef341b88c493` |
| Signing Cert SHA-256 | `05ecca660d7656ce2c65a878c9e49a169558c2a44976f26c369393eccf9dc44b` |

</details>

<details>
<summary><b>📦 SK Tech TV</b> (<code>2.8</code>, build <code>18</code>) — Ad/telemetry removal &amp; stock APK</summary>
<br>

Uses **Remove ads, telemetry & restrictions** *(on by default)* to skip ads and sponsor gates so streams open directly in the player. Includes optional toggles for root/sniffer bypass, native bloat stripping, and disabling `WebActivity` *(off by default; also closes score pages)*.

| Field | Value |
|---|---|
| Package & Version | `com.live.sktechtv` — **2.8** (build `18`, universal APK). Only `2.8` is supported. |
| Stock Download | [sktech.site](https://sktech.site/) · [Official download page](https://downloadsktech.pages.dev/download) |
| APK SHA-256 | `a7999aab90edf0cda3d2175d7f4bf5eff989eed2ac1a198ef6ecf48c4110f742` |
| Signing Cert SHA-256 | `9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2` |

</details>

<details>
<summary><b>📦 Playfy TV</b> (<code>1.7</code>, build <code>8</code>) — Ad/telemetry removal &amp; stock APK</summary>
<br>

Uses **Remove ads, telemetry & restrictions** *(on by default)* to remove pre-roll/banner/sponsor ads, the startup Telegram popup, the player app logo, forced updates, and installed-app checks while keeping channels working.

- **Hide promo announcement bar — on by default.** Collapses the scrolling announcement card on the Events list and in the player. The card is filled by a single method that reads one server-supplied string, and that method is the choke point: it now reads an empty string and hides the card, so nothing is left to scroll and its link cannot open.
- **Remove push notifications — on by default.** Playfy already unregistered FCM; this is unchanged and stays on.

*(Note: on one tested device Playfy stayed on the splash screen — still under investigation.)*

| Field | Value |
|---|---|
| Package & Version | `com.playfy.tv` — **1.7** (build `8`, universal APK). Only `1.7` is supported. |
| Stock Download | [playfytv.vip](https://playfytv.vip/) |
| APK SHA-256 | `2a05ce967df3eb355de8f64b3c675cbc6e97b768e80fd10c54bdb6c7ac80df51` |
| Signing Cert SHA-256 | `38cde288f060fa8f476ab6811ff215767c35117bf6248fd8ad157cd4566898cc` |

</details>

<details>
<summary><b>📦 LivXow</b> (<code>2.5</code>, build <code>7</code>) — TV remote, promo marquee &amp; ad removal</summary>
<br>

Four patches: hide controls at stream open, improve Android TV playback controls, pin favourite
categories, and remove ads & restrictions. The ad patch offers five options: hide the promo
announcement bar, remove push notifications, bypass update screens, bypass root/sniffer checks, and
strip selected native/telemetry components (the last two are off by default). The same universal APK
runs on Android TV and phones. Use a fresh stock APK when changing patch options.

| Field | Value |
|---|---|
| Package & Version | `com.livxow.tv` — **2.5** (build `7`, universal APK). Only `2.5` is supported. |
| Stock Download | [livxow.site](https://livxow.site/) |
| APK SHA-256 | `79eb5e0957918b081558ac94aa1b909ecc3a91e1f2899050ebb61876fc5fec81` |
| Signing Cert SHA-256 | `9ff349c0c047abd68e169980484b43926b6ff2d251a430fe44e3ae3e2930e1d2` |

</details>

<details>
<summary><b>📺 FCTV33</b> (<code>3.0.325</code>, build <code>325</code>) — Player improvements, ad removal, forced-update removal &amp; stock APK</summary>
<br>

All six patches are on by default:

- **Allow patched install** bypasses the launch-time signature check and marks TV support optional
  so the universal APK can be installed on phones. The phone and TV launchers are retained.
- **Remove stream ads** disables the player interstitial, its preload and the DirectLink ad.
  Home-screen banners are outside this patch's scope.
- **Enable player swipe controls** adjusts brightness on the left and volume on the right.
  Horizontal live-stream seeking remains disabled.
- **Fit or stretch video in fullscreen** changes the expansion button to toggle between fit and
  stretch rather than zooming and cropping. Stretch may distort the picture; fit can show bars.
- **Add fullscreen back button** adds a top-left fullscreen exit and makes the embedded player's
  back arrow follow the player controls. Tap the video to show the controls when hidden.
- **Remove forced update** lets the app open without updating when the server marks the current
  build as too old. The update prompt can still be shown and dismissed.

The new player controls target the phone player; the separate TV player is unchanged.

| Field | Value |
|---|---|
| Package & Version | `com.fctv77.app` — **3.0.325** (build `325`, universal APK). Only `3.0.325` is supported. |
| Stock Download | [fctv app download page](https://app96.ycutt15mm.cfd/apk-download-fctv-app) |
| APK SHA-256 | `1bf2e26cc00fa85d45c582606f7a158d4907d2137a75a35f40c48cda98d355ab` |
| Signing Cert SHA-256 | `9dc7d4202e31b81fcef60937d02cfeac67e260559c299b47d82cc0c521f9117e` |

</details>

<a id="add-fullscreen-back-button"></a>
<a id="allow-patched-install"></a>
<a id="enable-player-swipe-controls"></a>
<a id="fit-or-stretch-video-in-fullscreen"></a>
<a id="remove-stream-ads"></a>
<a id="remove-forced-update"></a>


<details>
<summary><b>📦 AK47 Sports</b> (<code>1.7</code>, build <code>8</code>) — Events restore, category pinning &amp; stock APK</summary>
<br>

Makes **AK47 Sports 1.7** (`app.aksports.live`) load its full Events/Upcoming catalogue again — stock decrypts that feed with a native routine that fails on modern devices — and adds category pinning, hidden startup controls, the TV remote focus fix, and ad/promo cleanup.

#### Remove ads & restrictions

*On by default.* Restores the stock Events/Upcoming lists and live logos, suppresses promo banners and the automatic Telegram join prompt, and offers five options for push notifications, update gates, environment checks, and selected native/telemetry components.

#### Hide playback controls at stream open

*On by default.* Keeps player controls hidden when a stream opens or the player switches between embedded and fullscreen; touch and remote still reveal them.

#### Pin favourite categories to the top

*On by default.* Long-press a category to pin it to the top of the list; long-press again to reorder or unpin. The order is saved locally.

#### Improve Android TV playback controls

*On by default.* On Android TV, prefers the seek bar over play/pause when the controls open.

| Field | Value |
|---|---|
| Package & Version | `app.aksports.live` — **1.7** (build `8`) |
| Signing Cert SHA-256 | `98b7f4eeb9cfc4f723d1d1fc2b210d07254e714db29f9069ccc4d4eac3b794f9` |

</details>

<details>
<summary><b>📦 WPS Office</b> (<code>26.12.1</code>, build <code>1661</code>) — Local Pro tools, MicroG sign-in &amp; stock APK</summary>
<br>

> [!IMPORTANT]
> Supports only WPS Office **26.12.1 (1661)**, standalone arm64-v8a. Back up local files, uninstall stock WPS, install the patched build, and **sign in** — WPS reports no membership while signed out. If Google One Tap stalls on first launch, back out and use the regular login screen underneath.

#### Unlock premium features

*On by default.* Unlocks selected client-side premium checks and local tools, including PDF split/merge/compress, image export, watermark-free save, local OCR, and bundled Pro fonts/templates. Cloud AI, cloud conversion/OCR, cloud storage, and remote `func_switch`/`/auth_query` features remain server-authorized. The scan-editor entitlement checks are separate from image processing; Remove Handwriting export has been verified on-device. Compress & Share has also been tested on this build: its client-side Pro+ prompt is bypassed and the existing compression/share continuation is resumed. Server-side cloud restrictions and network requirements still apply.

| Option | Default | Effect |
|---|:---:|---|
| **Unlock premium tools (main switch)** | **on** | Answers covered local entitlement checks as Pro |
| Show a Pro account / Open Pro menus / Pass ownership checks | **on** | Displays Pro status and opens local tools, fonts, templates, and covered PDF tools |
| Remove ads / Hide membership popup / Hide tool-page upgrade banner | **on** | Removes ad requests and the covered membership/upgrade prompts |
| **Unlock Compress & Share** | **on** | Skips its client-side cloud-entitlement upsell and resumes the existing flow; WPS cloud services may still require network access |
| Unlock scan editor tools | **on** | Completes the scan editor's callback-based membership check |
| Unlock premium scan effects | **on** | Resolves covered diamond-effect checks such as Remove Handwriting; image processing/export is not rewritten |
| Limit AI premium access / Skip the ad check / Use stock identity for analytics | **off** | Optional AI entitlement filter, ad-status behavior, and analytics-only setting; coverage is limited to the named checks |

<a id="google-sign-in-through-microg-re"></a>

#### Google sign-in via MicroG RE

*Off by default* — enable only with Morphe MicroG RE **8 or newer** (`app.morphe.android.gms`); leave off with standard Google Play Services. Legacy ReVanced MicroG 7.x (`app.revanced.android.gms`) is not supported. Keeps all 5 sub-options on: spoofs original package/cert to MicroG, routes calls/notifications through MicroG, reports Play Services available, and adds Android 11+ visibility.

| Field | Value |
|---|---|
| Package & Version | `cn.wps.moffice_eng` — **26.12.1** (build `1661`, standalone `arm64-v8a` APK, Android 7.0+). |
| Stock Download | [APKMirror — WPS Office 26.12.1 (1661)](https://www.apkmirror.com/apk/wps-software-pte-ltd/wps-office-pdf/wps-office-pdf-word-sheet-26-12-1-release/wps-office-pdf-word-sheet-26-12-1-4-android-apk-download/) (standalone arm64-v8a APK) |
| Stock APK SHA-256 (audited input) | `4edf91ebcac0065ebbe22db5c97d04cbf6640a850a9749223e2c80b23e603525` |
| Signing Cert SHA-256 | `643990878d3ca83952a5be5f3e58d9f8bb6cdc57bf0f228700212071c68db3d7` |

#### Reduce WPS ad and promo clutter

*On by default.* Blocks WPS ads and hides the selected upgrade/promo surfaces in WPS Office 26.12.1. Sign-in and premium access remain separate patches and are not changed.

| Option | Default | Effect |
|---|:---:|---|
| Block ads | **on** | Stops covered in-app ad requests |
| Hide storage and export prompts | **on** | Hides the selected storage/export upgrade tip bar |
| Hide Me-tab campaigns | **on** | Hides campaign cards on the Me tab |
| Hide Pro+ promotions | **on** | Hides covered Pro+ promotion cards/banners |

</details>

<details>
<summary><b>📦 AdGuard</b> (<code>4.16.2</code>) — Lifetime family state, HTTPS CA guide &amp; stock APK</summary>
<br>

#### Unlock AdGuard Premium

*On by default.* Sets AdGuard's single licence store to a lifetime family licence and ignores free-tier server overwrites, unlocking Ad blocking, DNS/HTTPS filtering, and Firewall/per-app rules without extra switches. One patch covers both `4.16.2` builds — phone (`adguard-4.16.2.apk`) and Android TV (`adguard-tv-4.16.2.apk`); the phone build is tested on-device and the TV build passes the same apply gates.

**HTTPS filtering & Personal CA:** This patch modifies 3 classes and leaves all 32 native libraries untouched — AdGuard still generates its own local `Adguard Personal CA` on your device. Because switching from stock requires uninstalling first (deleting the old private key), export custom rules beforehand, remove any leftover old *"Adguard Personal CA"* under *Settings → Security → Encryption & credentials → User credentials*, and install the new certificate generated by the patched app (or leave HTTPS filtering off and use DNS filtering).

| Field | Value |
|---|---|
| Package & Target | `com.adguard.android` — **4.16.2**: phone (`42422001`) and Android TV (`42422002`) builds, universal APK, Android 9+. `4.16.1` and older are dropped. |
| Stock phone 4.16.2 (`42422001`) | [GitHub Releases — `adguard-4.16.2.apk`](https://github.com/AdguardTeam/AdguardForAndroid/releases/tag/v4.16.2) · SHA-256 `5233f0f13860005cd1a8feb0982f2003bb2501cbe31596da3954c7363d66cf6d` |
| Stock TV 4.16.2 (`42422002`) | [GitHub Releases — `adguard-tv-4.16.2.apk`](https://github.com/AdguardTeam/AdguardForAndroid/releases/tag/v4.16.2) · SHA-256 `46ee5f0d6cae5a5b24721d1c576a4131755ac89a5a84fab4a461751e958b68d5` |
| Signing Cert SHA-256 | `bdcc3c69c26d4627773ae6d7e7e5b2c89e94ed8dc02261525ff80ac4c9412db7` |

#### Disable update check

*On by default.* Stops ApplicationUpdateManager from asking AdGuard's server whether a newer build exists: the update-check task jumps straight to its own "up to date" result, so no request is made, no update notification or in-app update card can appear, and the app never downloads the stock APK over the patched one. Nothing else changes — filter updates and the rest of the app keep working as before. One patch covers both `4.16.2` builds — phone and Android TV.

</details>

<details>
<summary><b>📦 AdGuard Mini</b> (<code>3.1.1</code>) — Premium unlock &amp; stock APK</summary>
<br>

#### Unlock AdGuard Mini Premium

*On by default.* Forges the locally-built licence models into a valid lifetime Premium subscription — the same mechanism the audited 3.1.1 mod uses, rebuilt as verified bytecode patches: the four licence-response enum factories (key status → `Valid`, licence type → `Premium`, status → `Premium`, subscription state → `Active`), the response-model constructors (`MobileStatusResponse` → Premium/Valid/"Lifetime"/1 device/10 max devices/lifetime; `SubscriptionStatusResponse` → Active/Yearly), both activation-state constructors (source → `License`), the promo-screen display state (→ `Premium`), and the licence-expiration/promo notification schedulers (no-op). No licence-checking method, no billing class, no manifest entry, no native library is touched — filtering and DNS protection behave exactly as stock, and "Restore purchase" keeps working (any real purchase response is forged to Premium on arrival).

Targets the phone APK (`adguard-mini-3.1.1.apk`, GitHub release `AdguardTeam/ContentBlocker v3.1.1`); the user-provided "stock" 3.1.0 APK uses a different AdGuard signing certificate and is not a target.

#### Disable AdGuard Mini analytics

*Off by default.* Forces the crash-reporting and telemetry settings off at the storage layer (getters always read `FALSE`, setters cannot write `TRUE`) and neuters the Sentry client (`isEnabled` → `false`), the Sentry init provider and the Sentry NDK entry points. The unlock patch works fine without it.

| Field | Value |
|---|---|
| Package & Targets | `com.adguard.android.contentblocker` — **3.1.1** (`30705001`), universal APK (arm64-v8a, armeabi-v7a, x86, x86_64), Android 9+ |
| Stock 3.1.1 (`30705001`) | [GitHub Releases — `adguard-mini-3.1.1.apk`](https://github.com/AdguardTeam/ContentBlocker/releases/download/v3.1.1/adguard-mini-3.1.1.apk) · SHA-256 `ab9a435296bed150cfde6246d2d05c1b07e55d40ac1c928d9a16684c551e2d8c` |
| Signing Cert SHA-256 | `7e23148da1c93e19d3b1d7e96e3d30741af07b2dacc19cf2a4251c542b4db7c3` |

</details>


<details>
<summary><b>📦 Xodo PDF</b> (<code>11.4.0</code>, 32-bit &amp; 64-bit) — Pro unlock, optional signature spoof &amp; stock APKs</summary>
<br>

#### Unlock Xodo PDF Pro

*On by default.* Forces the single Pro gate `XodoProStatus.isPro()` to always return `true` — the local check used by Pro features. All 30 premium-gated consumers (viewer, themes, settings, billing UIs) read that one method, so every Pro feature unlocks with no licence data forged. The obfuscated ProStatus class is derived at patch time from a readable upsell card and cross-checked against an independent caller, and the patch fails closed if any shape drifts.

This patch also neuters Xodo's hidden self-verification (`XodoVerificationHelper`): it digests the app's signing certificates and — on mismatch, which is always the case after re-signing — schedules a random-delayed (0–14 s) native crash seconds after entering the app. A field-tested crash; the neuter removes it entirely. Only five classes are modified — every native library (PDFNet, Scanbot, ML Kit), asset and resource stays byte-identical to stock.

**32-bit &amp; 64-bit:** Xodo ships two standalone per-ABI builds of this release — `armeabi-v7a` 32-bit (build `111040001`) and `arm64-v8a` 64-bit (build `211040001`); the ABI is the leading digit of the build number. Their dex bytecode is identical (checked class-by-class against both stock builds), so this one patch covers both — pick the APK matching your device's architecture.

#### Spoof Xodo APK signature

*Off by default.* Hooks `PackageManager` so every signature query — including the `SigningInfo` path the self-verification digests — observes Xodo's original certificate even after re-signing (no extra dex — the hook lives inside an unused marker class and starts from the app's `Application` chain). The Pro unlock works without this patch (its tamper-check neuter already removes the crash); enable it if another feature needs the original certificate response.

| Field | Value |
|---|---|
| Package & Targets | `com.xodo.pdf.reader` — **11.4.0**, two per-ABI builds: 32-bit `armeabi-v7a` (`111040001`) &amp; 64-bit `arm64-v8a` (`211040001`), Android 7+ |
| Stock Download | [Google Play — Xodo PDF Reader &amp; Editor](https://play.google.com/store/apps/details?id=com.xodo.pdf.reader) serves the build matching your device; per-ABI APKs are also on APK mirror sites — verify the build number: `111040001` (32-bit) / `211040001` (64-bit) |
| Audited Builds | 32-bit SHA-256 `7e55f9262ed74aaf80e2ca8a211275411d6f2fba59184f64094ad0471c5b8cf6` · 64-bit SHA-256 `d68fbbb444dbe221df4add208d7c17f7624e1758f8c6eaf19d6e008cb8f2a8b3` |
| Signing Cert SHA-256 | `4b64ff7b9eabd688754309e19167b3db49cd327577f37081c9bcbf19deab10a3` (identical in both builds) |

</details>


---

<details>
<summary><b>🚀 How to Use (Morphe Manager)</b> — step-by-step setup, updating &amp; rules</summary>
<br>

1. Add this repo in Morphe Manager via the [Add Patch Source](https://morphe.software/add-source?gitlab=ginDoki19/gin-patches) link or `gitlab.com/ginDoki19/gin-patches`. *(If third-party sources/patches are hidden, enable **Expert Mode** in Morphe settings.)*
2. Download the exact **stock** `.apk` or `.apkm` matching the app section above (and verify its SHA-256).
3. In Morphe Manager, choose **Select from storage** and pick the downloaded stock file (for MX Player's optional **Custom codec**, tap its gear icon and pick `aio-v3.1.0_r1.zip` directly without unzipping).
4. Review options, patch, and install. *(Keep your Morphe signing key backed up — updating in place requires the same signing key.)*

> [!IMPORTANT]
> - **Never re-patch an already-patched APK.** Always start from the clean stock file above.
> - **Do not force-patch unsupported versions** in Expert Mode; new versions require a fingerprint audit.
> - Apps that are already working do not need re-patching just because the bundle version bumped.

</details>

<details>
<summary><b>❓ FAQ &amp; Troubleshooting</b> — signature conflicts, MicroG RE &amp; server checks</summary>
<br>

- **Why does Android say "App not installed / conflicts with existing package"?**
  Patched APKs are signed with your Morphe key, not the original developer key. Back up your app data first, uninstall the stock build, then install the patched build.
- **When do I enable the MicroG RE patch (WPS)?**
  Only with Morphe MicroG RE **8 or newer** (`app.morphe.android.gms`). Legacy ReVanced MicroG 7.x is not supported. Leave the patch **off** on devices with standard Google Play Services.
- **Why aren't server-side AI or cloud features unlocked?**
  Client patches only modify on-device checks. Features verified or executed by a remote server (cloud storage, cloud AI, Play entitlements) cannot be unlocked locally.

</details>

<details>
<summary><b>🛠️ Building &amp; Contributing</b> — Gradle build, semantic commits &amp; CI release flow</summary>
<br>

**Requirements:** JDK 21 and network access to the configured Gradle plugin and dependency repositories. GitLab CI also uses Python and Node.js.

```powershell
.\gradlew.bat :patches:buildAndroid
# output: patches/build/libs/patches-*.mpp
```

- **Commit convention:** `feat:`, `fix:`, `chore:`. GitLab releases run only when the protected-branch pipeline rules and release settings permit them.
- **Generated files:** `patches-list.json` and the catalog section of this README are generated from the source. Release metadata is prepared by the GitLab release job.

</details>

<details>
<summary><b>🙏 Credits, Disclaimer &amp; License</b> — upstream acknowledgements &amp; GPL-3.0</summary>
<br>

### Credits

- [Epxec/android-patches](https://github.com/Epxec/android-patches) — original Daylio premium patch idea (`1.69.2`, re-derived for `1.71.1` and `1.72.0`).
- [BlazeFTL/FTL-Patches](https://github.com/BlazeFTL/FTL-Patches) — inspiration for MX Player patches.
- [Riteshp2001/mpvRx](https://github.com/Riteshp2001/mpvRx) — UI design reference for the Play Link sheet and the folders FAB speed-dial menu.
- [hoo-dles/morphe-patches](https://github.com/hoo-dles/morphe-patches) — earlier WPS Office & AdGuard patch ideas (rebuilt from scratch for current builds).
- [callMeBeyonder/morphe-patches](https://github.com/callMeBeyonder/morphe-patches) — initial CRICFy TV patch inspiration.
- [rushiranpise/morphe-patches](https://github.com/rushiranpise/morphe-patches) — earlier AdGuard patch reference.
- [heval99/Heval-Morphe-Patches](https://github.com/heval99/Heval-Morphe-Patches) — disable-update-check idea for AdGuard: jump the update-check task straight to its up-to-date result so the server is never asked (rebuilt for the `4.16.2` phone and Android TV builds).
- [Morphe](https://morphe.software/) — Morphe Patcher and Morphe Manager.

### Disclaimer & License

These patches modify app files locally on your device for personal/educational use. Support app developers by purchasing official paid editions (such as 1DM+) when you enjoy their software.

Licensed under the [GNU General Public License v3.0](LICENSE).

</details>
