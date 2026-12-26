# SledgeSune's Morphe Patches

> [!CAUTION]
> ## ⚠️ MADE BY AI, NOT BY ME ⚠️
>
> **Every patch and every line of code here was written by Claude (an AI by Anthropic), not by me.**
> I don't know how any of it works, and I won't fix it, support it or answer questions about it.
>
> **For my own personal use only.** Tested only on my own phone, if at all.
> It may break your app, lose your data or stop working at any time. **Use at your own risk.**
> No warranty of any kind (see the [license](LICENSE)).

My collection of [Morphe](https://github.com/MorpheApp) patches. Any patch I make goes here.

<a href="https://morphe.software/add-source?github=SledgeSune/morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or add `https://github.com/SledgeSune/morphe-patches` as a patch source in Morphe Manager.

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.7.1](https://github.com/SledgeSune/morphe-patches/releases/tag/v1.7.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;27 patches total
<details open>
<summary>📦 CP&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `pt.cp.mobiapp`

**🎯 Supported versions:**

| 2.3.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Allow sideloading](#allow-sideloading) | Stops the app sending you to the Play Store on startup because it wasn't installed from Play. Needed for any patched build to open. |  |
| [Dark mode](#dark-mode) | Darkens the app by inverting its colours (hues are kept). Choose Auto (follow the phone), Always dark, or Off. Note: brand colours look lighter, and photos and QR codes are inverted too. | • Mode |

</details>

<details open>
<summary>📦 Waze&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**Package name:** `com.waze`

**🎯 Supported versions:**

| 5.27.0.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable reroute auto-accept](#disable-reroute-auto-accept) | Removes the countdown from the "faster route found" prompt while driving, so the route only changes when you tap the button yourself. |  |
| [Keep Waze alive](#keep-waze-alive) | Lets Waze stay open in the background longer before it closes itself (Waze's "background timeout", normally set by Waze's servers). | • Time in the background |
| [Remove ads](#remove-ads) | Removes sponsored pins on the map, sponsored search results, the full-screen ad when stopped and promotional launch screens. |  |
| [Trip history](#trip-history) | Records how long each drive took and how far you drove. Shows it next to each place under Recent in "Where to?", and lists all drives under "Trip history" in the side menu. With "Stop the timer myself" on, the drive's timer keeps running when Waze says you've arrived, and a button lets you stop it when you've actually finished. | • Stop the timer myself |

</details>

<details open>
<summary>📦 Sync.ME&nbsp;&nbsp;•&nbsp;&nbsp;5 patches</summary>
<br>

**Package name:** `com.syncme.syncmeapp`

**🎯 Supported versions:**

| 4.71.2.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable tracking](#disable-tracking) | Stops usage analytics from being sent to Firebase, Mixpanel, Singular and Facebook. |  |
| [Hide ads](#hide-ads) | Removes all ads (banners, native, interstitial and app-open ads), the same way the "No Ads" purchase does. Other Premium features stay locked. |  |
| [Hide upgrade prompts](#hide-upgrade-prompts) | Skips the "Go Pro" screen after sign-up and hides Premium sales banners, the Premium sheet after SMS, Premium promo notifications and upgrade banners in the call history. |  |
| [Keep navigation bar](#keep-navigation-bar) | Stops "aggressive mode" from hiding the phone's navigation bar. |  |
| [Skip app promotions](#skip-app-promotions) | Removes the "free gift" card after calls and banners promoting other apps. |  |

</details>

<details open>
<summary>📦 pixiv&nbsp;&nbsp;•&nbsp;&nbsp;16 patches</summary>
<br>

**Package name:** `jp.pxv.android`

**🎯 Supported versions:**

| 6.207.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Discovery feed](#discovery-feed) | Adds a Discovery tab to the home screen that shows pixiv.net's recommended works, R-18 included (All / R-18 / Safe, plus New lists without artists you follow). Needs a one-time sign-in to pixiv.net on that tab and R-18 turned on in your pixiv.net settings. |  |
| [Double-tap to bookmark](#double-tap-to-bookmark) | Double-tap a picture to like (bookmark) it, with a heart animation: on a work's page, in lists, on the home feed and on the Discovery page. A single tap still opens the picture, just a moment later. |  |
| [Pixiv AI Work Flagger](#pixiv-ai-work-flagger) | Flags AI-generated works by Pixiv's own AI label, their tags and a list of AI artists: dims their thumbnails with an AI badge or hides them, and marks them on the work's page. Tap the badge or long-press the title to see why and to flag or trust the artist. Adjustable in the Pixiv-Patched page. |  |
| [Pixiv Adblocker](#pixiv-adblocker) | Removes the bottom banner frame on every screen, blocks AppLovin interstitials, suppresses rate-this-app dialogs, and keeps sponsored works out of feeds and off the illustration detail screen. |  |
| [Pixiv Bookmark Threshold](#pixiv-bookmark-threshold) | Drops works below the chosen bookmark count from search results on the device, for illusts and novels alike, and tops a short page up from the following pages so it does not turn blank. The request itself is left alone, so the floor works with search words in any language. Adjustable in the Pixiv-Patched page. |  |
| [Pixiv Browsing History](#pixiv-browsing-history) | Records the illustrations, manga and novels opened in the app into a history kept on the device, and takes over Pixiv's history screen with it (manga and novels on separate tabs). |  |
| [Pixiv Downloader](#pixiv-downloader) | Adds a save button to the illustration and manga detail screen that writes the original artwork to Pictures/Pixiv, named after the work id, title and author; multi-page works let you choose the pages. Animated works save Pixiv's frame archive as a zip into Download/Pixiv. Android 9 and older save into the app's private folder. |  |
| [Pixiv Enhanced Viewer & Instant Zoom](#pixiv-enhanced-viewer-instant-zoom) | Shows the standard-resolution artwork as an instant placeholder while the full-resolution image loads, so pinch-to-zoom and panning work right away and keep their position when the full image replaces the placeholder. |  |
| [Pixiv Novel Text Copy](#pixiv-novel-text-copy) | Re-enables text handling on the novel reader: long-press selection in the body, caption and series description, and a reader menu with copy title, copy author and download-full-text (title, caption, link and body saved as a .txt in Downloads). |  |
| [Pixiv OLED Dark Theme](#pixiv-oled-dark-theme) | Overrides the dark theme's surface and background colours with pure black (#ff000000). |  |
| [Pixiv Popular Search Trial](#pixiv-popular-search-trial) | Pins the 7-day popular-search trial countdown so a trial account keeps getting the trial version of the popular tab instead of falling back to the preview/paywall. Does not change what Pixiv returns for accounts without the trial. |  |
| [Pixiv Popular Search Unlock](#pixiv-popular-search-unlock) | Fakes the premium flag in the search pager so the app asks for popular_desc. Pixiv still answers a free account with date order. |  |
| [Pixiv Premium Features](#pixiv-premium-features) | Emulates Premium in the app. New tag and artist mutes are saved per account on this device and do not sync to other devices. |  |
| [Pixiv Search Ranking](#pixiv-search-ranking) | Fills the Popular search tab on a free account with Pixiv's free popularity preview (about 30 illusts or novels), for both illust and novel search. Adjustable in the Pixiv-Patched page. |  |
| [Pixiv-Patched Drawer Entry](#pixiv-patched-drawer-entry) | Adds a Pixiv-Patched item to Pixiv's home drawer. The page it opens holds the AI work display settings, the popular-search ranking and the bookmark threshold, shows the state of the other patches, and lists the browsing history kept on this device. |  |
| [Sort and search lists](#sort-and-search-lists) | Adds a Sort & search button to profiles, an artist's works and bookmark lists: newest, oldest or most bookmarked first, and search by title, tag or artist. Long lists take a moment, because the whole list has to be read first. Profiles also show how many public bookmarks someone has. |  |

</details>

<!-- PATCHES_END -->

## Privacy

- The patches only change the app on your phone. They don't send anything anywhere.
- "Disable tracking" stops analytics, but the patched app still talks to its own servers for its normal features
  (for Sync.ME: caller ID and contact sync).

## Build

Needs JDK 21, the Android SDK, and a GitHub token with `read:packages` set as `gpr.user` / `gpr.key`
in `~/.gradle/gradle.properties`.

```
./gradlew buildAndroid
```

The bundle ends up in `patches/build/libs/patches-*.mpp`. Load it in Morphe Manager or Morphe Desktop.

## Credits

- [Piracola/Pixiv-Patched](https://github.com/Piracola/Pixiv-Patched) (GPL-3.0): every pixiv patch except "Discovery
  feed" and "Double-tap to bookmark". Copied from v1.9.4 on 2026-12-25 and modified since; the AI flagger is largely
  rewritten. Please don't report problems with this version to them.
- [RookieEnough/De-Vanced](https://github.com/RookieEnough/De-Vanced) (GPL-3.0): the popular search unlock and
  interstitial ad blocking inside those patches.

## License

[GPLv3](LICENSE). Built from the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
