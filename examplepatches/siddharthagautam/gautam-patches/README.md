# Gautam Patches

Community-maintained patches for Android apps, built for [Morphe](https://github.com/MorpheApp).

## Add this source to Morphe

https://morphe.software/add-source?github=siddharthagautam/gautam-patches

[Vaporgram setup, Prism settings and device tests](docs/vaporgram.md)

## Available patches

<!-- PATCHES_START EXPANDED -->
> **[v1.1.0](https://github.com/siddharthagautam/gautam-patches/releases/tag/v1.1.0)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;14 patches total
<details open>
<summary>📦 Vaporgram Photo & Video Editor&nbsp;&nbsp;•&nbsp;&nbsp;11 patches</summary>
<br>

**🎯 Supported versions:**

| 9.0.7-major |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Choose startup tab](#choose-startup-tab) | Open Photo, Video or GIF on a fresh launch. Restored sessions keep their selected tab. | • Startup tab |
| [Disable publisher first-party ID](#disable-publisher-first-party-id) | Ask Google Mobile Ads to disable its publisher ID after initialization. Other identifiers are unchanged. |  |
| [Hide AD-marked effects and frames](#hide-ad-marked-effects-and-frames) | Collapse the entire thumbnail for ad-supported items. Does not unlock them. |  |
| [Hide share reminder](#hide-share-reminder) | Give the saved preview more space by hiding the yellow hashtag reminder. |  |
| [Prism settings](#prism-settings) | Change the startup tab, wallpaper and share screen controls from Vaporgram Settings. |  |
| [Remove automatic rating popup](#remove-automatic-rating-popup) | Keep the share screen open without scheduling the rating request. |  |
| [Skip GIF and artwork export interstitials](#skip-gif-and-artwork-export-interstitials) | Continue directly after saving GIFs and artwork. |  |
| [Skip app-open ads](#skip-app-open-ads) | Prevent Vaporgram from preloading a fullscreen ad for launch or return to the app. |  |
| [Skip creation tool completion interstitials](#skip-creation-tool-completion-interstitials) | Keep the existing completion actions for frame creation, sticker effects and background removal. |  |
| [Skip photo and video export interstitials](#skip-photo-and-video-export-interstitials) | Use the built-in no-ad continuation after saving photos and videos. |  |
| [Solid home background](#solid-home-background) | Replace the randomized home GIF with a solid color. Editor previews remain animated. | • Home color |

</details>

<details open>
<summary>📦 QR Scanner&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide banner ads](#hide-banner-ads) | Hides and collapses banner ads on the home and scan-result screens. |  |

</details>

<details open>
<summary>📦 Snapchat&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 14.35.1.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Hide the Quick Cut Lens+ offer](#hide-the-quick-cut-lens-offer) | Hide the Get Lens+ button on the Quick Cut editor screen. |  |
| [OLED black native backgrounds](#oled-black-native-backgrounds) | Use pure black for three native dark-theme background values in Snapchat 14.35.1.0. |  |

</details>

<!-- PATCHES_END -->

## Building locally

1. Set up JDK 21, Android SDK Platform 37 and Build Tools 36.0.0.
2. Run `./gradlew buildAndroid`.
3. Find the generated bundle at `patches/build/libs/patches-*.mpp`.
4. Apply it to the original supported APK using Morphe Desktop.

Do not redistribute third-party APKs. This repository distributes patch code and patch bundles only.

## License

Gautam Patches is licensed under the [GNU General Public License v3.0](LICENSE).
