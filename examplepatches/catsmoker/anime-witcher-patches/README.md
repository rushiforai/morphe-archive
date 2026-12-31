# Anime Witcher Morphe Patches

## ❓ About

Patches for **Anime Witcher** (`com.anime.witcher`) **1.5.2** by [Catsmoker](https://catsmoker.is-a.dev/).

Google sign-in does not work in patched builds because the app is re-signed; use email/password or guest mode. The optional Start.io banner patch can be deselected in Expert Mode.

### How to use these patches

Click here to add these patches to Morphe: https://morphe.software/add-source?github=catsmoker/anime-witcher-patches

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.5.5](https://github.com/catsmoker/anime-witcher-patches/releases/tag/v1.5.5)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;8 patches total
<details open>
<summary>📦 Anime Witcher&nbsp;&nbsp;•&nbsp;&nbsp;8 patches</summary>
<br>

**🎯 Supported versions:**

| 1.5.2 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AMOLED black theme](#amoled-black-theme) | Sets the dark theme backgrounds (window, toolbars, cards, dialogs) to pure black (#000000) so OLED and AMOLED screens turn those pixels off and battery is saved. Light appearance is unchanged. Original APK: https://www.animewitcher.com/ |  |
| [Android TV support and D-pad navigation](#android-tv-support-and-d-pad-navigation) | Adds full Android TV / Fire TV support: manifest declarations, TV launcher entry and D-pad remote navigation (focusable content rows, focus out of the top bar, dialog focus). Original APK: https://www.animewitcher.com/ |  |
| [Disable VPN detection and alerts](#disable-vpn-detection-and-alerts) | Removes VPN/DNS detection and the VPN alert dialogs. Original APK: https://www.animewitcher.com/ |  |
| [Disable original ads](#disable-original-ads) | Stops the stock ad loaders and AppLovin initialization. Does not affect the optional Start.io banner. |  |
| [Play with external player](#play-with-external-player) | Opens episodes in a system intent chooser (VLC, MX Player, etc.) and reads manga chapters in a built-in reader instead of requiring the AW Player app. Original APK: https://www.animewitcher.com/ |  |
| [Rebranding](#rebranding) | Renames the app to Anime Witcher +, changes its package ID, badges the icon, and updates the Telegram links and About credit. | • Telegram handle<br>• Keep Google sign-in button<br>• About credit |
| [Remove startup popup](#remove-startup-popup) | Removes the update/changelog and appearance popups that appear when the app starts. Original APK: https://www.animewitcher.com/ |  |
| [Start.io banner ads](#start-io-banner-ads) | Adds a Start.io banner below the phone home screen. Banners never appear during playback. |  |

</details>

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

GPLv3
