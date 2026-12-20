<!-- HEADER_START -->
# <img src="../../assets/icons/com.cricbuzz.android.png" width="36" height="36" align="top" alt=""> Cricbuzz

![version](https://img.shields.io/badge/version-16.13.00-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-1-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APK-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-More%20tab-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.cricbuzz.android`&nbsp;&nbsp;•&nbsp;&nbsp;[v1.10.6](https://github.com/official-Arvind/Jigar-Morphe/releases/tag/v1.10.6)

**🎯 Supported versions:** `16.12.00` · `16.13.00`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| 🚫 **Hide ads (Cricbuzz)** | Cricbuzz requests its ad placements from its own database — one entry per placement (banner, interstitial, native, splash, pull-to-refresh, carousel). The patched app starts with that cache empty, and both of its lookups answer "no ad for this page" with no fallback elsewhere. No ad is ever requested, on any screen. |
| 🧩 **Jigar Morphe entry** | A "Jigar Morphe" row at the top of the More tab. Always included, not a separate patch. |

## How-to

### Patch it

Download the **APK** of Cricbuzz (APKMirror or APKPure) and patch it with Morphe Manager. Tick **Hide ads
(Cricbuzz)** and, to stop the ad and analytics SDKs from ever starting, also tick **Remove ads and trackers**.
Both patches know about each other: the universal one skips its manifest work on Cricbuzz because the cache patch
already covers the ads.

### Check the ads are gone

Open any match page, the scorecard, the news feed and the app's start screen: no banners, no native cards, no
splash or interstitial. The Jigar Morphe screen (top of the More tab) lists Hide ads as applied.

## FAQ

**Do Cricbuzz Plus videos or live streams unlock?**
No. This bundle does not touch subscriptions. The ads are removed; the paid content is not opened.

**Why is my score or page layout unchanged?**
Only ad placements are removed. Everything else is Cricbuzz's own code, untouched.

## Patches

<!-- PATCHES_START -->
| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|---|---|---|
| **Hide ads (Cricbuzz)** | Empties the ad cache, so no banner, interstitial, native or splash ad is requested, and hides Home's Go Premium button. |  |
<!-- PATCHES_END -->
